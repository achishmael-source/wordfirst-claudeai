package com.wordfirst
import android.app.Activity
import android.app.AppOpsManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
    override fun onResume() { super.onResume(); build() }
    private fun usageOk(): Boolean {
        val ao = getSystemService(APP_OPS_SERVICE) as AppOpsManager
        return ao.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName) == AppOpsManager.MODE_ALLOWED
    }
    private fun build() {
        val dp = resources.displayMetrics.density
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding((20 * dp).toInt(), (40 * dp).toInt(), (20 * dp).toInt(), (24 * dp).toInt()) }
        fun t(s: String, sz: Float = 16f) = TextView(this).apply { text = s; textSize = sz; setTextColor(Color.parseColor("#1D1B2E")); setPadding(0, 12, 0, 12) }
        fun b(s: String, f: () -> Unit) = Button(this).apply { text = s; isAllCaps = false; setOnClickListener { f() } }
        root.addView(t("Word First", 30f))
        root.addView(t("Set up in 4 steps, then pick the apps to lock."))
        root.addView(t("1. Usage access: " + if (usageOk()) "ON" else "OFF"))
        root.addView(b("Open usage access settings") { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) })
        root.addView(t("2. Display over other apps: " + if (Settings.canDrawOverlays(this)) "ON" else "OFF"))
        root.addView(b("Open overlay settings") { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) })
        root.addView(t("3. Choose apps to lock"))
        val pm = packageManager
        val apps = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
            .distinctBy { it.first }.filter { it.first != packageName }.sortedBy { it.second.lowercase() }
        val sel = Store.locked(this)
        for ((pkg, label) in apps) root.addView(CheckBox(this).apply {
            text = label; isChecked = pkg in sel
            setOnCheckedChangeListener { _, on ->
                val s = Store.locked(this@MainActivity).toMutableSet()
                if (on) s.add(pkg) else s.remove(pkg)
                Store.setLocked(this@MainActivity, s)
            }
        })
        root.addView(t("4. Start"))
        root.addView(b("Start Word First") {
            if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
            startForegroundService(Intent(this, LockService::class.java))
            Toast.makeText(this, "Word First is on. Open a locked app to test.", Toast.LENGTH_LONG).show()
        })
        root.addView(b("Stop Word First") { stopService(Intent(this, LockService::class.java)) })
        root.addView(b("Preview the gate now") { startActivity(Intent(this, GateActivity::class.java)) })
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
