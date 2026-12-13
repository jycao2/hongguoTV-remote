package com.hongguo.remote.ui.remote

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.hardware.Sensor
import android.os.Handler
import android.os.Looper
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView

/**
 * 陀螺仪（空中鼠标）桥：把手机姿态换算成**屏幕绝对位置**，回灌给电视的 pointer-abs 命令。
 *
 * 为什么用绝对而不是相对位移：相对位移要电视端一路累加，丢一帧、抖一下、撞一次死区，
 * 误差就永久留在光标位置上；绝对映射每帧都给目标坐标，手往哪儿指光标就在哪儿，
 * 抬手就能到角落，也不会越走越偏（2026-12-13 用户反馈「不流畅、到不了位置」后改的）。
 *
 * 姿态用 TYPE_GAME_ROTATION_VECTOR（陀螺仪+加速度计，不需要磁力计）：
 * 启动/归中时记一个基准姿态，之后按「相对基准的偏角」线性映射到屏幕比例。
 */
class GyroBridge(private val context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val sensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    /** JS 接口跑在 JavaBridge 线程（没有 Looper），注册传感器与改 View 都必须在主线程。 */
    private val mainHandler = Handler(Looper.getMainLooper())

    private var webView: WebView? = null
    private var activity: Activity? = null

    /** 灵敏度 1.0 时：横向 ±22° 覆盖整屏，纵向 ±12°（电视 16:9，竖向不需要转那么多） */
    private var halfRangeX = 22f
    private var halfRangeY = 12f

    private var listening = false
    private var wanted = false

    private var baseYaw = Float.NaN
    private var basePitch = Float.NaN
    private var smoothX = 0.5f
    private var smoothY = 0.5f
    private var lastSentX = -1f
    private var lastSentY = -1f
    private var lastFlushAt = 0L
    private var frames = 0

    private val rotation = FloatArray(9)
    private val orientation = FloatArray(3)

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            SensorManager.getRotationMatrixFromVector(rotation, event.values)
            SensorManager.getOrientation(rotation, orientation)
            val yaw = Math.toDegrees(orientation[0].toDouble()).toFloat()
            val pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
            if (baseYaw.isNaN()) {
                baseYaw = yaw
                basePitch = pitch
                return
            }
            val offYaw = normDeg(yaw - baseYaw)                       // 左右指
            val offPitch = (pitch - basePitch).coerceIn(-45f, 45f)    // 上下指

            // 目标比例：0..1（左上角为 0,0）
            val u = (offYaw / halfRangeX).coerceIn(-1f, 1f)
            val v = (-offPitch / halfRangeY).coerceIn(-1f, 1f)        // pitch 增大 = 低头 = 光标下移
            val targetX = (u + 1f) / 2f
            val targetY = (1f - v) / 2f

            // 一阶低通：压手抖；系数别太低，否则大范围挥动会有「拖影」
            smoothX += (targetX - smoothX) * 0.5f
            smoothY += (targetY - smoothY) * 0.5f

            val now = System.currentTimeMillis()
            if (now - lastFlushAt < 33L) return
            lastFlushAt = now
            if (Math.abs(smoothX - lastSentX) < 0.002f && Math.abs(smoothY - lastSentY) < 0.002f) return
            lastSentX = smoothX
            lastSentY = smoothY
            frames++
            val js = if (frames % 12 == 0) {
                "window.__hgGyroDbg&&window.__hgGyroDbg($frames,$smoothX,$smoothY);window.__hgGyroAbs&&window.__hgGyroAbs($smoothX,$smoothY)"
            } else {
                "window.__hgGyroAbs&&window.__hgGyroAbs($smoothX,$smoothY)"
            }
            webView?.post { runCatching { webView?.evaluateJavascript(js, null) } }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    fun attach(view: WebView) {
        webView = view
    }

    /** 锁竖屏要真 Activity，applicationContext 改不了方向。 */
    fun bindActivity(host: Activity?) {
        activity = host
    }

    fun detach() {
        stopGyro()
        mainHandler.post { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
        webView = null
        activity = null
    }

    private fun normDeg(value: Float): Float {
        var v = value
        while (v > 180f) v -= 360f
        while (v < -180f) v += 360f
        return v
    }

    // ---------------------------------------------------------------- 页面可调用的接口

    @JavascriptInterface
    fun gyroSupported(): Boolean = sensor != null

    /** sensitivity 取页面「指针速度」滑杆：越大，同样手腕角度走过的屏幕越大。 */
    @JavascriptInterface
    fun startGyro(sensitivity: Float) {
        if (sensor == null) return
        val s = sensitivity.coerceIn(0.4f, 3f)
        halfRangeX = 22f / s
        halfRangeY = 12f / s
        recenter()
        wanted = true
        mainHandler.post {
            if (!listening) {
                listening = sensorManager?.registerListener(
                    listener, sensor, SensorManager.SENSOR_DELAY_GAME, mainHandler
                ) == true
                Log.i("HgGyro", "start listening=$listening rangeX=$halfRangeX rangeY=$halfRangeY")
            }
        }
    }

    /**
     * 指向模式要求竖屏：躺着/横着拿手机时页面跟着转会把方向轮盘挤变形，
     * 干脆由页面请求锁定。关闭时恢复系统默认（不强制横竖）。
     */
    @JavascriptInterface
    fun lockOrientation(portrait: Boolean) {
        mainHandler.post {
            activity?.requestedOrientation = if (portrait) {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    @JavascriptInterface
    fun stopGyro() {
        wanted = false
        mainHandler.post {
            if (listening) {
                sensorManager?.unregisterListener(listener)
                listening = false
                Log.i("HgGyro", "stop")
            }
        }
        recenter()
    }

    /**
     * 归中：把当前姿态当作「屏幕正中」（重新标定中位）。
     * 绝对映射下这就是「我现在指着哪，哪就是中心」，页面同时会发 center 指令把光标摆回中间。
     */
    @JavascriptInterface
    fun recenter() {
        baseYaw = Float.NaN
        basePitch = Float.NaN
        smoothX = 0.5f
        smoothY = 0.5f
        lastSentX = -1f
        lastSentY = -1f
    }

    fun pause() {
        mainHandler.post {
            if (listening) {
                sensorManager?.unregisterListener(listener)
                listening = false
            }
        }
    }

    fun resume() {
        mainHandler.post {
            if (wanted && !listening && sensor != null) {
                listening = sensorManager?.registerListener(
                    listener, sensor, SensorManager.SENSOR_DELAY_GAME, mainHandler
                ) == true
            }
        }
    }
}

/** 从 Compose 的 Context 里找出真正的 Activity（可能被 ContextThemeWrapper 包着）。 */
fun Context.findActivity(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}
