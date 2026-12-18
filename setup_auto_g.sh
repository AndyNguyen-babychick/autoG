#!/bin/bash
set -e

echo "=== Đang khởi tạo project Auto G ==="

mkdir -p .github/workflows
mkdir -p app/src/main/java/com/andy/autog
mkdir -p app/src/main/res/layout
mkdir -p app/src/main/res/values
mkdir -p app/src/main/res/xml

# 1. settings.gradle
cat << 'INNER' > settings.gradle
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "AutoG"
include ':app'
INNER

# 2. build.gradle (root)
cat << 'INNER' > build.gradle
plugins {
    id 'com.android.application' version '8.2.2' apply false
    id 'org.jetbrains.kotlin.android' version '1.9.22' apply false
}
INNER

# 3. gradle.properties
cat << 'INNER' > gradle.properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
INNER

# 4. app/build.gradle
cat << 'INNER' > app/build.gradle
plugins {
    id 'com.android.application'
    id 'org.jetbrains.kotlin.android'
}

android {
    namespace 'com.andy.autog'
    compileSdk 34

    defaultConfig {
        applicationId "com.andy.autog"
        minSdk 26
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }

    buildTypes {
        release {
            minifyEnabled false
        }
    }
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = '17'
    }
}

dependencies {
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
}
INNER

# 5. AndroidManifest.xml
cat << 'INNER' > app/src/main/AndroidManifest.xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <queries>
        <intent>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent>
    </queries>

    <application
        android:allowBackup="true"
        android:label="Auto G"
        android:supportsRtl="true"
        android:theme="@style/Theme.Material3.DayNight">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <service
            android:name=".AutoGService"
            android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"
            android:exported="true">
            <intent-filter>
                <action android:name="android.accessibilityservice.AccessibilityService" />
            </intent-filter>
            <meta-data
                android:name="android.accessibilityservice"
                android:resource="@xml/accessibility_service_config" />
        </service>
    </application>
</manifest>
INNER

# 6. accessibility_service_config.xml
cat << 'INNER' > app/src/main/res/xml/accessibility_service_config.xml
<?xml version="1.0" encoding="utf-8"?>
<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android"
    android:description="@string/accessibility_service_description"
    android:accessibilityEventTypes="typeWindowStateChanged|typeWindowContentChanged"
    android:accessibilityFlags="flagDefault|flagRetrieveInteractiveWindows"
    android:accessibilityFeedbackType="feedbackGeneric"
    android:notificationTimeout="100"
    android:canPerformGestures="true"
    android:canRetrieveWindowContent="true" />
INNER

# 7. strings.xml
cat << 'INNER' > app/src/main/res/values/strings.xml
<resources>
    <string name="app_name">Auto G</string>
    <string name="accessibility_service_description">Dịch vụ tự động chạm và làm nhiệm vụ cho game Dungeon Rush.</string>
</resources>
INNER

# 8. activity_main.xml
cat << 'INNER' > app/src/main/res/layout/activity_main.xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:padding="20dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Auto G - Dungeon Rush"
            android:textSize="22sp"
            android:textStyle="bold"
            android:layout_marginBottom="8dp" />

        <TextView
            android:id="@+id/tvStatus"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Trạng thái: Chưa bật quyền Hỗ trợ tiếp cận"
            android:textSize="14sp"
            android:layout_marginBottom="16dp" />

        <Button
            android:id="@+id/btnPermission"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="1. Bật quyền Accessibility cho Auto G"
            android:layout_marginBottom="12dp" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Package name game (tự điền sẵn hoặc sửa nếu khác):"
            android:textSize="13sp" />

        <EditText
            android:id="@+id/etPackage"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Ví dụ: com.lavalabs.dungeonrush"
            android:text="com.lavalabs.dungeonrush"
            android:layout_marginBottom="12dp" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Tỷ lệ thắng/thua PvP: Chọn nút bắt đầu (+5)"
            android:textSize="13sp" />

        <Spinner
            android:id="@+id/spPvpStart"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginBottom="16dp" />

        <Button
            android:id="@+id/btnStart"
            android:layout_width="match_parent"
            android:layout_height="56dp"
            android:text="2. MỞ GAME &amp; CHẠY AUTO"
            android:textStyle="bold"
            android:layout_marginBottom="8dp" />

        <Button
            android:id="@+id/btnStop"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="DỪNG AUTO" />

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:textSize="12sp"
            android:text="Kịch bản chạy tự động:\n1. Mở Dungeon Rush\n2. Đóng Combat summary / Mining offer / popup\n3. Vào tab Nhiệm vụ (giữa) -> Quick Clear 1, 2, 3\n4. Vào tab thứ 4 -> PvP -> Challenge -> +5 (nếu thua tự lùi +4, +3, +2, +1)\n5. Vào Boss Rush (mục 3) -> Fight -> đợi 30s x 5 lần." />

    </LinearLayout>
</ScrollView>
INNER

# 9. MainActivity.kt
cat << 'INNER' > app/src/main/java/com/andy/autog/MainActivity.kt
package com.andy.autog

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var etPackage: EditText
    private lateinit var spPvpStart: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        etPackage = findViewById(R.id.etPackage)
        spPvpStart = findViewById(R.id.spPvpStart)

        val prefs = getSharedPreferences("autog_prefs", Context.MODE_PRIVATE)
        etPackage.setText(prefs.getString("game_pkg", "com.lavalabs.dungeonrush"))

        val pvpOptions = arrayOf("+5", "+4", "+3", "+2", "+1")
        spPvpStart.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, pvpOptions)

        findViewById<Button>(R.id.btnPermission).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            val pkg = etPackage.text.toString().trim()
            prefs.edit()
                .putString("game_pkg", pkg)
                .putInt("pvp_start_index", spPvpStart.selectedItemPosition)
                .apply()

            if (AutoGService.instance == null) {
                Toast.makeText(this, "Vui lòng bật quyền Accessibility cho Auto G trước!", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                return@setOnClickListener
            }

            // Mở game
            val launchIntent = packageManager.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                startActivity(launchIntent)
                AutoGService.instance?.startMacro(spPvpStart.selectedItemPosition)
                Toast.makeText(this, "Đang mở game & bắt đầu chạy Auto...", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Không tìm thấy package game: $pkg\nVẫn bắt đầu chạy sau 3 giây nếu bạn tự mở game.", Toast.LENGTH_LONG).show()
                AutoGService.instance?.startMacro(spPvpStart.selectedItemPosition)
            }
        }

        findViewById<Button>(R.id.btnStop).setOnClickListener {
            AutoGService.instance?.stopMacro()
            Toast.makeText(this, "Đã dừng Auto G", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (AutoGService.instance != null) {
            tvStatus.text = "Trạng thái: Sẵn sàng (Quyền Accessibility ĐÃ BẬT)"
        } else {
            tvStatus.text = "Trạng thái: Chưa bật quyền Accessibility"
        }
    }
}
INNER

# 10. AutoGService.kt
cat << 'INNER' > app/src/main/java/com/andy/autog/AutoGService.kt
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
INNER

# 11. GitHub Actions Workflow (.github/workflows/build.yml)
cat << 'INNER' > .github/workflows/build.yml
name: Build Auto G APK

on:
  push:
    branches: [ main, master ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Setup Gradle
        uses: gradle/gradle-build-action@v3
        with:
          gradle-version: 8.5

      - name: Build Debug APK
        run: gradle assembleDebug

      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: AutoG-debug-apk
          path: app/build/outputs/apk/debug/app-debug.apk
INNER

echo "=== Đang push lên GitHub để tự động build APK ==="
git add .
git commit -m "Initial Auto G Dungeon Rush macro app" || true
git push origin HEAD

echo "=== HOÀN TẤT! Vào tab Actions trên GitHub để tải AutoG-debug-apk ==="
