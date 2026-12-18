package com.andy.autog

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.accessibility.AccessibilityEvent

class AutoGService : AccessibilityService() {

    companion object {
        var instance: AutoGService? = null
    }

    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false
    private var currentStep = 0
    private var pvpTier = 0 // 0=+5, 1=+4, 2=+3, 3=+2, 4=+1
    private var pvpCount = 0
    private var bossRushCount = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        stopMacro()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopMacro()
        instance = null
    }

    fun startMacro(startPvpTier: Int = 0) {
        stopMacro()
        isRunning = true
        currentStep = 0
        pvpTier = startPvpTier
        pvpCount = 0
        bossRushCount = 0
        scheduleNext(4000) // Đợi game load
    }

    fun stopMacro() {
        isRunning = false
        handler.removeCallbacksAndMessages(null)
    }

    private fun scheduleNext(delayMs: Long) {
        if (!isRunning) return
        handler.postDelayed({ runStep() }, delayMs)
    }

    private fun tapRatio(xRatio: Float, yRatio: Float) {
        val metrics: DisplayMetrics = resources.displayMetrics
        val x = metrics.widthPixels * xRatio
        val y = metrics.heightPixels * yRatio
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 100))
            .build()
        dispatchGesture(gesture, null, null)
    }

    private fun runStep() {
        if (!isRunning) return

        when (currentStep) {
            // 0-1: Đóng Combat summary / Mining offer / popup đầu game
            0 -> {
                tapRatio(0.50f, 0.85f)
                currentStep = 1
                scheduleNext(1200)
            }
            1 -> {
                tapRatio(0.82f, 0.25f)
                currentStep = 2
                scheduleNext(1200)
            }
            // 2: Mở tab Dungeons (giữa)
            2 -> {
                tapRatio(0.50f, 0.94f)
                currentStep = 3
                scheduleNext(1500)
            }
            // 3-5: Dragon's Hoard -> Quick Clear -> Đóng
            3 -> {
                tapRatio(0.50f, 0.34f)
                currentStep = 4
                scheduleNext(1200)
            }
            4 -> {
                tapRatio(0.30f, 0.68f) // Quick Clear
                currentStep = 5
                scheduleNext(1500)
            }
            5 -> {
                tapRatio(0.79f, 0.38f) // Nút X đóng popup
                currentStep = 6
                scheduleNext(1000)
            }
            // 6-8: Zombie Outbreak -> Quick Clear -> Đóng
            6 -> {
                tapRatio(0.50f, 0.58f)
                currentStep = 7
                scheduleNext(1200)
            }
            7 -> {
                tapRatio(0.30f, 0.68f)
                currentStep = 8
                scheduleNext(1500)
            }
            8 -> {
                tapRatio(0.79f, 0.38f)
                currentStep = 9
                scheduleNext(1000)
            }
            // 9-11: Cultist Ritual -> Quick Clear -> Đóng
            9 -> {
                tapRatio(0.50f, 0.80f)
                currentStep = 10
                scheduleNext(1200)
            }
            10 -> {
                tapRatio(0.30f, 0.68f)
                currentStep = 11
                scheduleNext(1500)
            }
            11 -> {
                tapRatio(0.79f, 0.38f)
                currentStep = 12
                scheduleNext(1000)
            }
            // 12: Mở tab Events (tab thứ 4)
            12 -> {
                tapRatio(0.70f, 0.94f)
                currentStep = 13
                scheduleNext(1500)
            }
            // 13: Chọn PvP (mục đầu tiên)
            13 -> {
                tapRatio(0.50f, 0.28f)
                currentStep = 14
                scheduleNext(1500)
            }
            // 14: Bấm nút Challenge (bảng Grandmaster)
            14 -> {
                tapRatio(0.50f, 0.81f)
                currentStep = 15
                scheduleNext(1500)
            }
            // 15: Chọn nút Challenge tương ứng +5, +4, +3, +2, +1
            15 -> {
                if (pvpCount < 5 && pvpTier <= 4) {
                    val yPositions = floatArrayOf(0.42f, 0.50f, 0.58f, 0.66f, 0.74f)
                    tapRatio(0.76f, yPositions[pvpTier])
                    pvpCount++
                    currentStep = 16
                    scheduleNext(8000) // Chờ trận PvP
                } else {
                    currentStep = 17
                    scheduleNext(1500)
                }
            }
            // 16: Đóng màn hình kết quả PvP & quay lại đánh tiếp
            16 -> {
                tapRatio(0.50f, 0.85f)
                currentStep = 14 // Mở lại bảng Choose an Opponent
                scheduleNext(2000)
            }
            // 17: Đóng bảng Grandmaster (nút X góc trên phải)
            17 -> {
                tapRatio(0.79f, 0.19f)
                currentStep = 18
                scheduleNext(1200)
            }
            // 18: Chọn Boss Rush (mục thứ 3)
            18 -> {
                tapRatio(0.50f, 0.72f)
                currentStep = 19
                scheduleNext(1500)
            }
            // 19: Boss Rush -> Fight -> đợi 30s x 5 lần
            19 -> {
                if (bossRushCount < 5) {
                    tapRatio(0.50f, 0.81f) // Nút Fight 5/5
                    bossRushCount++
                    currentStep = 20
                    scheduleNext(32000) // Đợi đánh hết 30s + 2s buffer
                } else {
                    stopMacro()
                }
            }
            // 20: Đóng kết quả Boss Rush rồi đánh tiếp
            20 -> {
                tapRatio(0.50f, 0.85f)
                currentStep = 19
                scheduleNext(2000)
            }
        }
    }
}
