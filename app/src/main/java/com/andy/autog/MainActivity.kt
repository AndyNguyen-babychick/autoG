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
