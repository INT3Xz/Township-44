package com.example.aitownshipmanager

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val projectionRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        refreshStatus()
    }

    private fun buildUi() {
        val pad = (20 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val title = TextView(this).apply {
            text = "AI Township Manager"
            textSize = 26f
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            textSize = 15f
            setPadding(0, pad, 0, pad)
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(actionButton("1) تفعيل صلاحية التحكم باللمس") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        layout.addView(actionButton("2) السماح بقراءة الشاشة") { requestScreenCapture() })
        layout.addView(actionButton("إيقاف الأتمتة فورًا") {
            TownshipAccessibilityService.stopAutomation()
            stopService(Intent(this, ScreenCaptureService::class.java))
            Toast.makeText(this, "تم إرسال أمر الإيقاف", Toast.LENGTH_SHORT).show()
            refreshStatus()
        })
        layout.addView(actionButton("فحص جاهزية النظام") {
            refreshStatus()
            Toast.makeText(this, "راجع حالة الصلاحيات بالأعلى", Toast.LENGTH_SHORT).show()
        })
        val note = TextView(this).apply {
            text = "\nمهم: هذا إصدار تأسيسي آمن. لا ينقل المباني تلقائيًا بعد؛ يجب أولًا معايرة رؤية اللعبة والتأكد من مواقع عناصرها قبل السماح بأي سحب."
            textSize = 14f
        }
        layout.addView(note)
        setContentView(layout)
    }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

    private fun requestScreenCapture() {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(manager.createScreenCaptureIntent(), projectionRequest)
    }

    @Deprecated("Uses the platform activity result callback for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == projectionRequest && resultCode == RESULT_OK && data != null) {
            val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data)
            }
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(serviceIntent)
            else startService(serviceIntent)
            Toast.makeText(this, "تم منح إذن التقاط الشاشة", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshStatus() {
        val accessibility = TownshipAccessibilityService.isConnected
        status.text = "حالة النظام:\nالتحكم باللمس: ${if (accessibility) "متصل" else "غير مفعّل"}\nالتقاط الشاشة: يتم طلبه بشكل منفصل عند الحاجة."
    }
}
