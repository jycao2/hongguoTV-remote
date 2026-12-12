package com.hongguo.remote.ui.remote

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.util.Log

/**
 * 陀螺仪（空中鼠标）桥：把手机姿态变化算成光标位移，回灌给网页里已有的 pointer 协议。
 *
 * 为什么放在 App 而不是网页里：电视遥控页是 http://局域网IP，浏览器在非安全上下文里
 * 不触发 deviceorientation；WebView 里由原生读传感器就没有这条限制，也不用给电视装证书。
 *
 * 姿态用 TYPE_GAME_ROTATION_VECTOR（陀螺仪+加速度计，不依赖磁力计）：拿到的是「相对姿态」，
 * 记一个基准姿态后用「相对基准的偏角」算位移，所以静止时不会自己漂，且「归中」只是重置基准。
 *
 * 页面侧只需要：window.__hgGyro(dx,dy) 收到位移、调用 HongguoRemote.startGyro/stopGyro/recenter。
 */
class GyroBridge(private val context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val sensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)

    private var webView: WebView? = null

    /** 角度 → 协议单位：1 单位 ≈ 0.22 屏。0.055 ≈ 手腕转 80° 走完一屏（原来 0.13 太快） */
    private var unitPerDegree = 0.055f
    private var listening = false
    /** 页面是否要求开启（后台回来时要按这个意图恢复监听）。 */
    private var wanted = false

    private var baseYaw = Float.NaN
    private var basePitch = Float.NaN
    private var sentYaw = 0f
    private var sentPitch = 0f
    private var pendingX = 0f
    private var pendingY = 0f
    private var lastFlushAt = 0L
    // 平滑后的偏角；直接发原始差值会抖，尤其手持微颤
    private var smoothYaw = 0f
    private var smoothPitch = 0f
    private var lastMoveAt = 0L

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
                sentYaw = 0f
                sentPitch = 0f
                return
            }
            // 偏角相对基准；yaw 会绕 ±180 翻转，先归一到 ±180 再算差
            val rawYaw = normDeg(yaw - baseYaw)
            val rawPitch = (pitch - basePitch).coerceIn(-70f, 70f)
            // 一阶低通：手抖与传感器噪声都压在这里
            smoothYaw += (rawYaw - smoothYaw) * 0.35f
            smoothPitch += (rawPitch - smoothPitch) * 0.35f
            val dYaw = smoothYaw - sentYaw
            val dPitch = smoothPitch - sentPitch
            val nowMs = System.currentTimeMillis()
            // 死区：手抖级别（<0.15°）不动光标
            if (kotlin.math.abs(dYaw) < 0.15f && kotlin.math.abs(dPitch) < 0.15f) {
                // 静止够久就把当前姿态当新基准：陀螺仪没有磁力计，yaw 会慢慢漂，
                // 不补偿的话手不动光标也在走（用户反馈的「到处飘」）
                if (lastMoveAt != 0L && nowMs - lastMoveAt > 2200L) {
                    baseYaw = yaw; basePitch = pitch
                    smoothYaw = 0f; smoothPitch = 0f
                    sentYaw = 0f; sentPitch = 0f
                }
                return
            }
            lastMoveAt = nowMs
            sentYaw = smoothYaw
            sentPitch = smoothPitch
            // 手机往右转（yaw 增大）光标往右走；pitch 增大对应低头方向，所以取正号才是「抬头=光标上移」
            pendingX += dYaw * unitPerDegree
            pendingY += dPitch * unitPerDegree
            flushIfDue()
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    fun attach(view: WebView) {
        webView = view
    }

    fun detach() {
        stop()
        webView = null
    }

    private fun flushIfDue() {
        val now = System.currentTimeMillis()
        if (now - lastFlushAt < 45L) return
        if (kotlin.math.abs(pendingX) < 0.004f && kotlin.math.abs(pendingY) < 0.004f) return
        lastFlushAt = now
        val dx = pendingX.coerceIn(-1f, 1f)
        val dy = pendingY.coerceIn(-1f, 1f)
        pendingX = 0f
        pendingY = 0f
        val js = "window.__hgGyro&&window.__hgGyro($dx,$dy)"
        webView?.post { runCatching { webView?.evaluateJavascript(js, null) } }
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

    /** sensitivity 取页面「指针速度」滑杆（0.4~3.0），直接乘到单位换算上。 */
    @JavascriptInterface
    fun startGyro(sensitivity: Float) {
        if (sensor == null) return
        unitPerDegree = 0.055f * sensitivity.coerceIn(0.3f, 3.5f)
        recenter()
        wanted = true
        if (!listening) {
            listening = sensorManager?.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME) == true
            Log.i("HgGyro", "start listening=$listening unit=$unitPerDegree")
        }
    }

    @JavascriptInterface
    fun stopGyro() = stop()

    @JavascriptInterface
    fun recenter() {
        baseYaw = Float.NaN
        basePitch = Float.NaN
        sentYaw = 0f
        sentPitch = 0f
        pendingX = 0f
        pendingY = 0f
    }

    /** 切到后台：暂停监听，但记住页面还想用，回前台自动恢复。 */
    fun pause() {
        if (listening) {
            sensorManager?.unregisterListener(listener)
            listening = false
        }
    }

    fun resume() {
        if (wanted && !listening && sensor != null) {
            listening = sensorManager?.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME) == true
        }
    }

    private fun stop() {
        wanted = false
        if (listening) {
            sensorManager?.unregisterListener(listener)
            listening = false
            Log.i("HgGyro", "stop")
        }
        recenter()
    }
}
