package com.andy.autog

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Path
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.Display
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

    /**
     * Chụp màn hình kiểm tra chữ "Defeat" (màu đỏ) tại vùng x: 0.40..0.60, y: 0.42..0.48
     */
    private fun checkPvpDefeatAndContinue() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            takeScreenshot(
                Display.DEFAULT_DISPLAY,
                mainExecutor,
                object : TakeScreenshotCallback {
                    override fun onSuccess(result: ScreenshotResult) {
                        val hwBuffer = result.hardwareBuffer
                        val colorSpace = result.colorSpace
                        val bitmap = Bitmap.wrapHardwareBuffer(hwBuffer, colorSpace)
                            ?.copy(Bitmap.Config.ARGB_8888, false)
                        hwBuffer.close()

                        var redPixels = 0
                        var yellowPixels = 0
                        if (bitmap != null) {
                            val w = bitmap.width
                            val h = bitmap.height
                            for (x in (w * 0.40).toInt()..(w * 0.60).toInt() step 4) {
                                for (y in (h * 0.42).toInt()..(h * 0.48).toInt() step 4) {
                                    val c = bitmap.getPixel(x, y)
                                    val r = Color.red(c)
                                    val g = Color.green(c)
                                    val b = Color.blue(c)
                                    // Chữ Defeat đỏ rực (r cao, g và b thấp)
                                    if (r > 180 && g < 90 && b < 90) redPixels++
                                    // Chữ Victory vàng (r cao, g cao, b thấp)
                                    if (r > 190 && g > 170 && b < 110) yellowPixels++
                                }
                            }
                            bitmap.recycle()
                        }

                        if (redPixels > yellowPixels && redPixels > 10) {
                            // Thua -> lùi bậc (+5 -> +4 -> +3 -> +2 -> +1)
                            pvpTier++
                        }

                        // Bấm nút Continue xanh
                        tapRatio(0.50f, 0.65f)
                        currentStep = if (pvpCount < 5 && pvpTier <= 4) 14 else 17
                        scheduleNext(2000)
                    }

                    override fun onFailure(errorCode: Int) {
                        // Fallback: cứ bấm Continue
                        tapRatio(0.50f, 0.65f)
                        currentStep = if (pvpCount < 5 && pvpTier <= 4) 14 else 17
                        scheduleNext(2000)
                    }
                }
            )
        } else {
            tapRatio(0.50f, 0.65f)
            currentStep = if (pvpCount < 5 && pvpTier <= 4) 14 else 17
            scheduleNext(2000)
        }
    }

    private fun runStep() {
        if (!isRunning) return

        when (currentStep) {
            // 0: Đóng Combat summary (nút X giống Dragon's Hoard)
            0 -> {
                tapRatio(0.79f, 0.38f)
                currentStep = 1
                scheduleNext(1200)
            }
            // 1: Mở tab Dungeons (giữa) -> Mining offer cũng tự động biến mất
            1 -> {
                tapRatio(0.50f, 0.94f)
                currentStep = 2
                scheduleNext(1500)
            }
            // 2-4: Dragon's Hoard -> Quick Clear -> Đóng
            2 -> {
                tapRatio(0.50f, 0.34f)
                currentStep = 3
                scheduleNext(1200)
            }
            3 -> {
                tapRatio(0.30f, 0.68f) // Quick Clear
                currentStep = 4
                scheduleNext(1500)
            }
            4 -> {
                tapRatio(0.79f, 0.38f) // Nút X
                currentStep = 5
                scheduleNext(1000)
            }
            // 5-7: Zombie Outbreak -> Quick Clear -> Đóng
            5 -> {
                tapRatio(0.50f, 0.58f)
                currentStep = 6
                scheduleNext(1200)
            }
            6 -> {
                tapRatio(0.30f, 0.68f)
                currentStep = 7
                scheduleNext(1500)
            }
            7 -> {
                tapRatio(0.79f, 0.38f)
                currentStep = 8
                scheduleNext(1000)
            }
            // 8-10: Cultist Ritual -> Quick Clear -> Đóng
            8 -> {
                tapRatio(0.50f, 0.80f)
                currentStep = 9
                scheduleNext(1200)
            }
            9 -> {
                tapRatio(0.30f, 0.68f)
                currentStep = 10
                scheduleNext(1500)
            }
            10 -> {
                tapRatio(0.79f, 0.38f)
                currentStep = 11
                scheduleNext(1000)
            }
            // 11: Mở tab Events (tab thứ 4)
            11 -> {
                tapRatio(0.70f, 0.94f)
                currentStep = 12
                scheduleNext(1500)
            }
            // 12: Chọn PvP (mục đầu tiên)
            12 -> {
                tapRatio(0.50f, 0.28f)
                currentStep = 13
                scheduleNext(1500)
            }
            // 13-14: Bấm nút Challenge (bảng Grandmaster)
            13, 14 -> {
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
                    scheduleNext(9000) // Chờ trận PvP kết thúc
                } else {
                    currentStep = 17
                    scheduleNext(1200)
                }
            }
            // 16: Kiểm tra Victory (vàng) / Defeat (đỏ) rồi bấm Continue
            16 -> {
                checkPvpDefeatAndContinue()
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
                tapRatio(0.50f, 0.65f)
                currentStep = 19
                scheduleNext(2000)
            }
        }
    }
}
