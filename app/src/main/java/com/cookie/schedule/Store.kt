package com.cookie.schedule

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class Ev(
    val id: Long,
    val title: String,
    val date: String,
    val time: String,
    val icon: String,
    val done: Boolean
)

object Store {
    val BG = intArrayOf(0xFFFFF3D6.toInt(), 0xFFE8B56B.toInt(), 0xFF6B4A3A.toInt(), 0xFFC9DDB0.toInt())
    val FG = intArrayOf(0xFF5A3E2B.toInt(), 0xFF4A2C14.toInt(), 0xFFFFF1E0.toInt(), 0xFF3A4A2A.toInt())
    val THEMES = listOf("Ваниль", "Карамель", "Какао", "Матча")
    val MODES = listOf("Сегодня", "3 дня", "Неделя")
    val DAYS = intArrayOf(1, 3, 7)

    private fun p(c: Context) = c.getSharedPreferences("cookie", Context.MODE_PRIVATE)
    fun getInt(c: Context, k: String, d: Int): Int = p(c).getInt(k, d)
    fun putInt(c: Context, k: String, v: Int) = p(c).edit().putInt(k, v).apply()

    fun events(c: Context): List<Ev> {
        val a = JSONArray(p(c).getString("events", "[]")!!)
        return (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            Ev(
                o.getLong("id"), o.getString("title"), o.getString("date"),
                o.getString("time"), o.getString("icon"), o.getBoolean("done")
            )
        }.sortedWith(compareBy({ it.date }, { it.time }))
    }

    fun save(c: Context, list: List<Ev>) {
        val a = JSONArray()
        list.forEach {
            a.put(
                JSONObject().put("id", it.id).put("title", it.title).put("date", it.date)
                    .put("time", it.time).put("icon", it.icon).put("done", it.done)
            )
        }
        p(c).edit().putString("events", a.toString()).apply()
    }

    fun upcoming(c: Context, days: Int): List<Ev> {
        val f = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val from = f.format(cal.time)
        cal.add(Calendar.DAY_OF_MONTH, days - 1)
        val to = f.format(cal.time)
        return events(c).filter { !it.done && it.date >= from && it.date <= to }
    }
}
