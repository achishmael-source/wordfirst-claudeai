package com.wordfirst
import android.app.*
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.*
import android.content.pm.ServiceInfo
import android.os.*

class LockService : Service() {
    private val h = Handler(Looper.getMainLooper())
    private var cur = ""
    private var lastLaunch = 0L
    private val rx = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) { if (Store.until(c) < System.currentTimeMillis()) gate() }
    }
    private val tick = object : Runnable { override fun run() { check(); h.postDelayed(this, 700) } }
    override fun onBind(i: Intent?): IBinder? = null
    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int = START_STICKY
    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("wf", "Word First", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "wf").setContentTitle("Word First is guarding your apps")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock).setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE) else startForeground(1, n)
        val f = IntentFilter(Intent.ACTION_USER_PRESENT)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(rx, f, Context.RECEIVER_NOT_EXPORTED) else registerReceiver(rx, f)
        h.post(tick)
    }
    override fun onDestroy() { h.removeCallbacks(tick); unregisterReceiver(rx); super.onDestroy() }
    private fun check() {
        val um = getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager
        val n = System.currentTimeMillis()
        val e = um.queryEvents(n - 4000, n)
        val ev = UsageEvents.Event()
        while (e.hasNextEvent()) { e.getNextEvent(ev); if (ev.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) cur = ev.packageName }
        if (cur in Store.locked(this) && Store.until(this) < n) gate()
    }
    private fun gate() {
        val n = System.currentTimeMillis()
        if (GateActivity.showing || n - lastLaunch < 2500) return
        lastLaunch = n
        startActivity(Intent(this, GateActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP))
    }
}
