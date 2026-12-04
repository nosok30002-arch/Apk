package com.cookie.schedule

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import java.util.Calendar

class MainActivity : Activity() {
    private var items: List<Ev> = emptyList()
    private lateinit var adapter: BaseAdapter

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(0xFFFFF8EC.toInt())
        root.setPadding(dp(16), dp(32), dp(16), dp(16))

        val head = LinearLayout(this)
        head.gravity = Gravity.CENTER_VERTICAL
        val title = TextView(this)
        title.text = "🐱 Куки-Расписание"
        title.textSize = 22f
        title.setTextColor(0xFF5A3E2B.toInt())
        head.addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val widgetBtn = Button(this)
        widgetBtn.text = "Виджет"
        widgetBtn.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        head.addView(widgetBtn)

        val list = ListView(this)
        list.divider = ColorDrawable(Color.TRANSPARENT)
        list.dividerHeight = dp(8)
        adapter = object : BaseAdapter() {
            override fun getCount() = items.size
            override fun getItem(i: Int): Any = items[i]
            override fun getItemId(i: Int): Long = items[i].id
            override fun getView(i: Int, v: View?, p: ViewGroup?): View {
                val e = items[i]
                val tv = TextView(this@MainActivity)
                tv.text = "${e.icon}  ${e.title}\n${e.date.substring(8)}.${e.date.substring(5, 7)}  ${e.time}"
                tv.textSize = 16f
                tv.setTextColor(if (e.done) 0xFF9A8A7A.toInt() else 0xFF5A3E2B.toInt())
                tv.setPadding(dp(16), dp(12), dp(16), dp(12))
                val bg = GradientDrawable()
                bg.setColor(0xFFFFE8BF.toInt())
                bg.cornerRadius = dp(18).toFloat()
                tv.background = bg
                if (e.done) tv.paintFlags = tv.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                return tv
            }
        }
        list.adapter = adapter
        list.setOnItemClickListener { _, _, i, _ ->
            val e = items[i]
            Store.save(this, items.map { if (it.id == e.id) it.copy(done = !it.done) else it })
            reload()
        }
        list.setOnItemLongClickListener { _, _, i, _ ->
            val e = items[i]
            AlertDialog.Builder(this).setTitle("Удалить «${e.title}»?")
                .setPositiveButton("Удалить") { _, _ ->
                    Store.save(this, items.filter { it.id != e.id })
                    reload()
                }
                .setNegativeButton("Отмена", null).show()
            true
        }

        val add = Button(this)
        add.text = "+ Событие"
        add.setOnClickListener { addEvent() }

        root.addView(head)
        root.addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(add)
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        reload()
    }

    private fun reload() {
        items = Store.events(this)
        adapter.notifyDataSetChanged()
        CookieWidget.refreshAll(this)
    }

    private fun addEvent() {
        val input = EditText(this)
        input.hint = "Название"
        AlertDialog.Builder(this).setTitle("Новое событие").setView(input)
            .setPositiveButton("Дальше") { _, _ -> pickDate(input.text.toString().trim()) }
            .setNegativeButton("Отмена", null).show()
    }

    private fun pickDate(title: String) {
        if (title.isEmpty()) return
        val c = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d -> pickTime(title, String.format("%04d-%02d-%02d", y, m + 1, d)) },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun pickTime(title: String, date: String) {
        TimePickerDialog(
            this,
            { _, h, mi -> pickIcon(title, date, String.format("%02d:%02d", h, mi)) },
            9, 0, true
        ).show()
    }

    private fun pickIcon(title: String, date: String, time: String) {
        val icons = arrayOf("🍪", "🥐", "☕", "🧁", "🐱")
        AlertDialog.Builder(this).setTitle("Иконка").setItems(icons) { _, i ->
            Store.save(this, items + Ev(System.currentTimeMillis(), title, date, time, icons[i], false))
            reload()
        }.show()
    }
}
