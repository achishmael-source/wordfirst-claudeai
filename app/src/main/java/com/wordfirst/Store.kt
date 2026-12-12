package com.wordfirst
import android.content.Context

class Q(val q: String, val o: List<String>, val a: Int)

object Store {
    const val TITLE = "Psalm 23"
    const val TEXT = "1 The Lord is my shepherd; I shall not want.\n\n2 He maketh me to lie down in green pastures: he leadeth me beside the still waters.\n\n3 He restoreth my soul: he leadeth me in the paths of righteousness for his name's sake.\n\n4 Yea, though I walk through the valley of the shadow of death, I will fear no evil: for thou art with me; thy rod and thy staff they comfort me.\n\n5 Thou preparest a table before me in the presence of mine enemies: thou anointest my head with oil; my cup runneth over.\n\n6 Surely goodness and mercy shall follow me all the days of my life: and I will dwell in the house of the Lord for ever."
    val QS = listOf(
        Q("\"The Lord is my ___; I shall not want.\"", listOf("shepherd", "king", "rock", "light"), 0),
        Q("Where does He make me lie down?", listOf("On a high mountain", "In green pastures", "By the sea", "In the temple"), 1),
        Q("He leadeth me beside the ___ waters.", listOf("deep", "rushing", "still", "living"), 2),
        Q("\"Yea, though I walk through the valley of the ___\"", listOf("dry bones", "shadow of death", "fiery furnace", "great deep"), 1),
        Q("Thou preparest a table before me in the presence of mine ___.", listOf("friends", "kings", "enemies", "elders"), 2)
    )
    private fun p(c: Context) = c.getSharedPreferences("wf", Context.MODE_PRIVATE)
    fun locked(c: Context): Set<String> = p(c).getStringSet("locked", emptySet())!!.toSet()
    fun setLocked(c: Context, s: Set<String>) = p(c).edit().putStringSet("locked", s).apply()
    fun until(c: Context) = p(c).getLong("until", 0L)
    fun streak(c: Context) = p(c).getInt("streak", 0)
    fun pass(c: Context, mins: Int) {
        val d = System.currentTimeMillis() / 86400000L
        val last = p(c).getLong("day", -1L)
        var s = p(c).getInt("streak", 0)
        if (last != d) s = if (last == d - 1) s + 1 else 1
        p(c).edit().putLong("until", System.currentTimeMillis() + mins * 60000L).putLong("day", d).putInt("streak", s).apply()
    }
}
