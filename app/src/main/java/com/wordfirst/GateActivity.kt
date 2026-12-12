package com.wordfirst
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.*

class GateActivity : Activity() {
    companion object { @Volatile var showing = false }
    private lateinit var root: LinearLayout
    private lateinit var sv: ScrollView
    private var i = 0
    private var score = 0
    private val NIGHT = Color.parseColor("#0E1330"); private val PARCH = Color.parseColor("#F6EFE0")
    private val GOLD = Color.parseColor("#F2B84B"); private val MIST = Color.parseColor("#AEB4DD")
    private val TEAL = Color.parseColor("#3CCFA4"); private val CORAL = Color.parseColor("#F0716B")
    private val OPT = Color.parseColor("#262E6B"); private val INK = Color.parseColor("#1D1B2E")

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        showing = true
        sv = ScrollView(this)
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(56), dp(24), dp(28)) }
        sv.addView(root); setContentView(sv)
        intro()
    }
    override fun onDestroy() { showing = false; super.onDestroy() }
    override fun onBackPressed() { home() }
    private fun dp(x: Int) = (x * resources.displayMetrics.density).toInt()
    private fun screen(bg: Int) { sv.setBackgroundColor(bg); root.removeAllViews(); sv.scrollTo(0, 0) }
    private fun tv(t: String, sz: Float, c: Int, serif: Boolean = false, bold: Boolean = false) = TextView(this).apply {
        text = t; textSize = sz; setTextColor(c); setLineSpacing(0f, 1.25f); setPadding(0, dp(6), 0, dp(6))
        if (serif) typeface = Typeface.SERIF
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }
    private fun btn(t: String, bg: Int, fg: Int, f: (Button) -> Unit) = Button(this).apply {
        text = t; isAllCaps = false; textSize = 17f; setTextColor(fg)
        background = GradientDrawable().apply { cornerRadius = dp(16).toFloat(); setColor(bg) }
        setPadding(dp(16), dp(16), dp(16), dp(16))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) }
        setOnClickListener { f(this) }
    }
    private fun paint(b: Button, c: Int) { (b.background as GradientDrawable).setColor(c) }
    private fun home() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }
    private fun intro() {
        screen(NIGHT)
        root.addView(tv("Word first, then the world.", 32f, Color.WHITE, true, true))
        root.addView(tv("Day streak: " + Store.streak(this), 16f, GOLD))
        root.addView(tv("Read today's passage and answer 5 questions to open your apps.", 17f, MIST))
        root.addView(btn("Read today's Word", GOLD, Color.parseColor("#241800")) { read() })
        root.addView(btn("Not now", Color.TRANSPARENT, MIST) { home() })
    }
    private fun read() {
        screen(PARCH)
        root.addView(tv(Store.TITLE, 30f, INK, true, true))
        root.addView(tv(Store.TEXT, 21f, INK, true))
        root.addView(btn("I've read it. Start the quiz", NIGHT, Color.WHITE) { i = 0; score = 0; quiz() })
    }
    private fun quiz() {
        screen(NIGHT)
        val q = Store.QS[i]
        root.addView(tv("Question ${i + 1} of 5", 14f, MIST))
        root.addView(tv(q.q, 24f, Color.WHITE, true, true))
        val bs = mutableListOf<Button>()
        var answered = false
        val note = tv("", 16f, MIST)
        q.o.forEachIndexed { k, t ->
            val b = btn(t, OPT, Color.WHITE) {
                if (!answered) {
                    answered = true
                    if (k == q.a) score++ else paint(bs[k], CORAL)
                    paint(bs[q.a], TEAL)
                    note.text = if (k == q.a) "Correct." else "Not quite."
                    root.addView(btn(if (i < 4) "Next question" else "See my result", GOLD, Color.parseColor("#241800")) {
                        if (i < 4) { i++; quiz() } else result()
                    })
                }
            }
            bs.add(b); root.addView(b)
        }
        root.addView(note)
    }
    private fun result() {
        screen(NIGHT)
        if (score >= 4) {
            root.addView(tv("Lamp lit.", 34f, GOLD, true, true))
            root.addView(tv("$score of 5 correct. Keep my apps open for:", 18f, Color.WHITE))
            for ((label, m) in listOf("30 minutes" to 30, "1 hour" to 60, "3 hours" to 180))
                root.addView(btn(label, OPT, Color.WHITE) { Store.pass(this, m); finish() })
        } else {
            root.addView(tv("$score of 5", 34f, CORAL, true, true))
            root.addView(tv("You need 4 to unlock. Read the passage once more and try again.", 18f, Color.WHITE))
            root.addView(btn("Read it again", GOLD, Color.parseColor("#241800")) { read() })
        }
    }
}
