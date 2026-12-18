package com.andy.autog

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoGService : AccessibilityService() {

    companion object {
        var instance: AutoGService? = null
    }

    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false
    private var currentStep = 0
    private var pvpTier = 0 // 0=+5, 1=+4, 2=+3, 3=+2, 4=+1
    private var bossRushCount = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Không cần xử lý liên tục, dùng vòng lặp Handler chủ động
    }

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
        bossRushCount = 0
        scheduleNext(3500) // Đợi game load
    }

    fun stopMacro() {
        isRunning = false
        handler.removeCallbacksAndMessages(null)
    }

    private fun scheduleNext(delayMs: Long) {
        if (!isRunning) return
        handler.postDelayed({ runStep() }, delayMs)
    }

    /**
     * Chạm theo tỷ lệ màn hình (xRatio, yRatio từ 0.0 -> 1.0)
     */
    private fun tapRatio(xRatio: Float, yRatio: Float) {
        val metrics: DisplayMetrics = resources.displayMetrics
        val x = metrics.widthPixels * xRatio
        val y = metrics.heightPixels * yRatio
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 120))
            .build()
        dispatchGesture(gesture, null, null)
    }

    /**
     * Tự động tìm và bấm nút theo text nếu game có accessibility node
     */
    private fun clickByText(target: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val nodes = root.findAccessibilityNodeInfosByText(target)
        for (node in nodes) {
            if (node.isClickable) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                return true
            }
            var parent = node.parent
            while (parent != null) {
                if (parent.isClickable) {
                    parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return true
                }
                parent = parent.parent
            }
        }
        return false
    }

    private fun runStep() {
        if (!isRunning) return

        when (currentStep) {
            // Bước 1: Đóng Combat summary hoặc Mining offer hoặc bất kỳ popup nào
            0 -> {
                if (!clickByText("Close") && !clickByText("OK") && !clickByText("Skip")) {
                    // Fallback tap vùng trống / nút X góc trên phải popup
                    tapRatio(0.50f, 0.85f)
                }
                currentStep = 1
                scheduleNext(1500)
            }
            // Bước 2: Đóng tiếp thông báo thứ 2 nếu có
            1 -> {
                if (!clickByText("Skip") && !clickByText("Later") && !clickByText("Close")) {
                    tapRatio(0.88f, 0.18f)
                }
                currentStep = 2
                scheduleNext(1500)
            }
            // Bước 3: Chọn tab Nhiệm vụ (tab ở giữa dưới đáy)
            2 -> {
                tapRatio(0.50f, 0.94f)
                currentStep = 3
                scheduleNext(1800)
            }
            // Bước 4: Quick clear nhiệm vụ 1
            3 -> {
                if (!clickByText("Quick clear")) tapRatio(0.78f, 0.30f)
                currentStep = 4
                scheduleNext(1500)
            }
            // Bước 5: Quick clear nhiệm vụ 2
            4 -> {
                if (!clickByText("Quick clear")) tapRatio(0.78f, 0.45f)
                currentStep = 5
                scheduleNext(1500)
            }
            // Bước 6: Quick clear nhiệm vụ 3
            5 -> {
                if (!clickByText("Quick clear")) tapRatio(0.78f, 0.60f)
                currentStep = 6
                scheduleNext(1800)
            }
            // Bước 7: Chọn tab thứ 4 (từ trái sang)
            6 -> {
                tapRatio(0.72f, 0.94f)
                currentStep = 7
                scheduleNext(1800)
            }
            // Bước 8: Chọn mục đầu tiên: PvP
            7 -> {
                if (!clickByText("PvP")) tapRatio(0.50f, 0.25f)
                currentStep = 8
                scheduleNext(1500)
            }
            // Bước 9: Bấm nút Challenge vào danh sách đối thủ
            8 -> {
                if (!clickByText("Challenge")) tapRatio(0.50f, 0.80f)
                currentStep = 9
                scheduleNext(1500)
            }
            // Bước 10: Chọn chữ Challenge dưới số +5, +4, +3, +2, +1
            9 -> {
                val yPositions = floatArrayOf(0.28f, 0.40f, 0.52f, 0.64f, 0.76f)
                val targetY = yPositions.getOrElse(pvpTier) { 0.76f }
                tapRatio(0.78f, targetY)
                currentStep = 10
                scheduleNext(6000) // Đợi trận PvP kết thúc
            }
            // Bước 11: Kiểm tra thắng/thua PvP (nếu thua lùi bậc +4 -> +3 -> +2 -> +1)
            10 -> {
                val rootText = rootInActiveWindow?.toString()?.lowercase() ?: ""
                if (rootText.contains("defeat") || rootText.contains("lose")) {
                    pvpTier++
                }
                // Đóng kết quả trận
                tapRatio(0.50f, 0.85f)
                if (pvpTier <= 4) {
                    currentStep = 9 // Tiếp tục đánh bậc hiện tại hoặc bậc đã lùi
                    scheduleNext(2000)
                } else {
                    // Xong hết các bậc PvP -> quay lại chọn Boss Rush
                    currentStep = 11
                    scheduleNext(2000)
                }
            }
            // Bước 12: Quay lại tab 4 & chọn cái thứ 3 (Boss Rush)
            11 -> {
                tapRatio(0.72f, 0.94f)
                currentStep = 12
                scheduleNext(1500)
            }
            12 -> {
                if (!clickByText("Boss rush") && !clickByText("Boss Rush")) {
                    tapRatio(0.50f, 0.60f)
                }
                currentStep = 13
                scheduleNext(1500)
            }
            // Bước 13: Boss Rush -> Fight -> đợi 30s x 5 lần
            13 -> {
                if (bossRushCount < 5) {
                    if (!clickByText("Fight")) tapRatio(0.50f, 0.80f)
                    bossRushCount++
                    currentStep = 14
                    scheduleNext(31000) // Đợi 30s + 1s buffer
                } else {
                    // Hoàn thành toàn bộ!
                    stopMacro()
                }
            }
            14 -> {
                // Đóng kết quả Boss Rush rồi đánh tiếp
                tapRatio(0.50f, 0.85f)
                currentStep = 13
                scheduleNext(2000)
            }
        }
    }
}
