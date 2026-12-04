package com.cookie.schedule

import android.content.Context
import org.json.JSONArray
import java.util.Calendar
import java.util.TimeZone

class Now(val head: String, val main: String, val sub: String, val rest: List<String>)

object Store {
    val THEMES = listOf("Закат", "Космос", "Океан", "Конфета")
    val DAYS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    val MSK: TimeZone = TimeZone.getTimeZone("Europe/Moscow")

    private fun p(c: Context) = c.getSharedPreferences("cookie", Context.MODE_PRIVATE)
    fun getInt(c: Context, k: String, d: Int): Int = p(c).getInt(k, d)
    fun putInt(c: Context, k: String, v: Int) = p(c).edit().putInt(k, v).apply()

    // day: 1 = Пн ... 7 = Вс
    fun names(c: Context, day: Int): MutableList<String> {
        if (!p(c).contains("d$day")) {
            return if (day <= 5) mutableListOf("Математика", "Русский язык", "Литература", "Английский", "Физкультура")
            else mutableListOf()
        }
        val a = JSONArray(p(c).getString("d$day", "[]")!!)
        return MutableList(a.length()) { a.getString(it) }
    }

    fun setNames(c: Context, day: Int, l: List<String>) {
        p(c).edit().putString("d$day", JSONArray(l).toString()).apply()
    }

    fun fmt(min: Int): String = String.format("%02d:%02d", (min / 60) % 24, min % 60)
    fun start(c: Context, n: Int): Int = getInt(c, "start", 510) + n * (getInt(c, "len", 45) + getInt(c, "brk", 10))
    fun end(c: Context, n: Int): Int = start(c, n) + getInt(c, "len", 45)

    fun nowMsk(): Calendar = Calendar.getInstance(MSK)
    fun dayOf(cal: Calendar): Int {
        val d = cal.get(Calendar.DAY_OF_WEEK)
        return if (d == Calendar.SUNDAY) 7 else d - 1
    }
    private fun minOf(cal: Calendar): Int = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

    fun state(c: Context): Now {
        val cal = nowMsk()
        val min = minOf(cal)
        val nm = names(c, dayOf(cal))
        if (nm.isEmpty()) return Now("Сегодня", "Уроков нет 🎉", "Отдыхаем!", emptyList())
        fun line(i: Int) = "${i + 1}. ${fmt(start(c, i))} ${nm[i]}"
        for (i in nm.indices) {
            val s = start(c, i)
            val e = end(c, i)
            val rest = (i + 1 until nm.size).map { line(it) }
            if (min < s) {
                return if (i == 0) Now("Скоро уроки", nm[0], "1 урок в ${fmt(s)}", rest)
                else Now("Перемена · дальше", nm[i], "${i + 1} урок в ${fmt(s)}", rest)
            }
            if (min < e) return Now("${i + 1} урок", nm[i], "до ${fmt(e)}", rest)
        }
        return Now("Готово", "Уроки закончились 🎉", "Пора к коту 🐱", emptyList())
    }

    // Когда в следующий раз надо обновить виджет (по МСК)
    fun nextTick(c: Context): Long {
        val cal = nowMsk()
        val min = minOf(cal)
        val nm = names(c, dayOf(cal))
        var best = -1
        for (i in nm.indices) {
            for (t in intArrayOf(start(c, i), end(c, i))) {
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
