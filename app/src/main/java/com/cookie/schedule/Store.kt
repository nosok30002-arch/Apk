package com.cookie.schedule

import android.content.Context
import org.json.JSONArray
import java.util.Calendar
import java.util.TimeZone

class Now(val head: String, val main: String, val sub: String, val rest: List<String>)

// s/e = -1 значит "время по умолчанию из настроек звонков"
class Lesson(var name: String, var s: Int = -1, var e: Int = -1)

class Span(val name: String, val s: Int, val e: Int)

object Store {
    val THEMES = listOf("Закат", "Космос", "Океан", "Конфета")
    val DAYS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    val MSK: TimeZone = TimeZone.getTimeZone("Europe/Moscow")
    val FONTS = listOf("sans-serif", "cursive", "casual", "serif")
    val FONT_NAMES = listOf("Обычный", "Рукописный", "Округлый", "Классика")
    val TCOL = intArrayOf(0xFFFFFFFF.toInt(), 0xFF1A1030.toInt(), 0xFFFFD66B.toInt(), 0xFFB8FFE0.toInt())
    val TCOL_NAMES = listOf("Белый", "Тёмный", "Золото", "Мята")

    private fun p(c: Context) = c.getSharedPreferences("cookie", Context.MODE_PRIVATE)
    fun getInt(c: Context, k: String, d: Int): Int = p(c).getInt(k, d)
    fun putInt(c: Context, k: String, v: Int) = p(c).edit().putInt(k, v).apply()

    // day: 1 = Пн ... 7 = Вс
    private fun names(c: Context, day: Int): List<String> {
        if (!p(c).contains("d$day")) {
            return if (day <= 5) listOf("Математика", "Русский язык", "Литература", "Английский", "Физкультура")
            else emptyList()
        }
        val a = JSONArray(p(c).getString("d$day", "[]")!!)
        return List(a.length()) { a.getString(it) }
    }

    fun load(c: Context, day: Int): MutableList<Lesson> {
        val nm = names(c, day)
        val ta = JSONArray(p(c).getString("t$day", "[]")!!)
        return MutableList(nm.size) { i ->
            val s = if (i < ta.length()) ta.getJSONArray(i).getInt(0) else -1
            val e = if (i < ta.length()) ta.getJSONArray(i).getInt(1) else -1
            Lesson(nm[i], s, e)
        }
    }

    fun save(c: Context, day: Int, l: List<Lesson>) {
        val tt = JSONArray()
        l.forEach { tt.put(JSONArray().put(it.s).put(it.e)) }
        p(c).edit()
            .putString("d$day", JSONArray(l.map { it.name }).toString())
            .putString("t$day", tt.toString())
            .apply()
    }

    fun fmt(min: Int): String = String.format("%02d:%02d", (min / 60) % 24, min % 60)

    // время урока n по умолчанию (из "Звонков")
    fun start(c: Context, n: Int): Int = getInt(c, "start", 510) + n * (getInt(c, "len", 45) + getInt(c, "brk", 10))

    fun spanOf(c: Context, l: Lesson, i: Int): Span {
        val s = if (l.s >= 0) l.s else start(c, i)
        val e = if (l.e >= 0) l.e else s + getInt(c, "len", 45)
        return Span(l.name, s, e)
    }

    fun spans(c: Context, day: Int): List<Span> =
        load(c, day).mapIndexed { i, l -> spanOf(c, l, i) }.sortedBy { it.s }

    fun resetTimes(c: Context) {
        for (d in 1..7) {
            val l = load(c, d)
            l.forEach { it.s = -1; it.e = -1 }
            save(c, d, l)
        }
    }

    fun nowMsk(): Calendar = Calendar.getInstance(MSK)
    fun dayOf(cal: Calendar): Int {
        val d = cal.get(Calendar.DAY_OF_WEEK)
        return if (d == Calendar.SUNDAY) 7 else d - 1
    }
    private fun minOf(cal: Calendar): Int = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

    fun state(c: Context): Now {
        val cal = nowMsk()
        val min = minOf(cal)
        val sp = spans(c, dayOf(cal))
        if (sp.isEmpty()) return Now("Сегодня", "Уроков нет 🎉", "Отдыхаем!", emptyList())
        fun line(i: Int) = "${i + 1}. ${fmt(sp[i].s)} ${sp[i].name}"
        for (i in sp.indices) {
            val rest = (i + 1 until sp.size).map { line(it) }
            if (min < sp[i].s) {
                return if (i == 0) Now("Скоро уроки", sp[0].name, "1 урок в ${fmt(sp[0].s)}", rest)
                else Now("Перемена · дальше", sp[i].name, "${i + 1} урок в ${fmt(sp[i].s)}", rest)
            }
            if (min < sp[i].e) return Now("${i + 1} урок", sp[i].name, "до ${fmt(sp[i].e)}", rest)
        }
        return Now("Готово", "Уроки закончились 🎉", "Пора к коту 🐱", emptyList())
    }

    // Когда в следующий раз обновить виджет (МСК)
    fun nextTick(c: Context): Long {
        val cal = nowMsk()
        val min = minOf(cal)
        var best = -1
        for (x in spans(c, dayOf(cal))) {
            for (t in intArrayOf(x.s, x.e)) {
                if (t > min && (best < 0 || t < best)) best = t
            }
        }
        val t = nowMsk()
        t.set(Calendar.SECOND, 5)
        t.set(Calendar.MILLISECOND, 0)
        if (best >= 0) {
            t.set(Calendar.HOUR_OF_DAY, best / 60)
            t.set(Calendar.MINUTE, best % 60)
        } else {
            t.add(Calendar.DAY_OF_MONTH, 1)
            t.set(Calendar.HOUR_OF_DAY, 0)
            t.set(Calendar.MINUTE, 5)
        }
        return t.timeInMillis
    }
}
