package com.cookie.schedule

import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private var day = 1
    private var lessons: MutableList<Lesson> = mutableListOf()
    private lateinit var adapter: BaseAdapter
    private val tabs = ArrayList<TextView>()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun pill(t: String, fill: Int = 0x33FFFFFF): TextView {
        val v = TextView(this)
        v.text = t
        v.setTextColor(Color.WHITE)
        v.textSize = 14f
        v.gravity = Gravity.CENTER
        v.setPadding(dp(12), dp(8), dp(12), dp(8))
        val g = GradientDrawable()
        g.setColor(fill)
        g.cornerRadius = dp(20).toFloat()
        v.background = g
        return v
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF21103F.toInt()
        window.navigationBarColor = 0xFF09051A.toInt()
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        day = Store.dayOf(Store.nowMsk())

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFF2E1A5E.toInt(), 0xFF0B1026.toInt())
        )
        root.setPadding(dp(14), dp(30), dp(14), dp(14))

        val head = LinearLayout(this)
        head.gravity = Gravity.CENTER_VERTICAL
        val cat = ImageView(this)
        cat.setImageResource(R.drawable.cookie_cat)
        head.addView(cat, LinearLayout.LayoutParams(dp(56), dp(56)))
        val title = TextView(this)
        title.text = "Куки-Расписание"
        title.textSize = 22f
        title.setTextColor(Color.WHITE)
        title.setTypeface(null, Typeface.BOLD)
        title.setPadding(dp(8), 0, 0, 0)
        head.addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(head)

        val btns = LinearLayout(this)
        val bellsBtn = pill("⏰ Звонки")
        bellsBtn.setOnClickListener { showBells() }
        val widBtn = pill("🎨 Виджет")
        widBtn.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        val lp1 = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp1.setMargins(0, dp(10), dp(4), dp(10))
        val lp2 = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp2.setMargins(dp(4), dp(10), 0, dp(10))
        btns.addView(bellsBtn, lp1)
        btns.addView(widBtn, lp2)
        root.addView(btns)

        val row = LinearLayout(this)
        Store.DAYS.forEachIndexed { i, d ->
            val t = pill(d)
            t.setPadding(0, dp(8), 0, dp(8))
            t.setOnClickListener { day = i + 1; reload() }
            tabs.add(t)
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            lp.setMargins(dp(2), 0, dp(2), dp(10))
            row.addView(t, lp)
        }
        root.addView(row)

        val list = ListView(this)
        list.divider = ColorDrawable(Color.TRANSPARENT)
        list.dividerHeight = dp(8)
        adapter = object : BaseAdapter() {
            override fun getCount() = lessons.size
            override fun getItem(i: Int): Any = lessons[i]
            override fun getItemId(i: Int): Long = i.toLong()
            override fun getView(i: Int, v: View?, p: ViewGroup?): View {
                val l = lessons[i]
                val sp = Store.spanOf(this@MainActivity, l, i)
                val mark = if (l.s >= 0 || l.e >= 0) "  ✎" else ""
                val tv = pill("${i + 1}. ${l.name}\n${Store.fmt(sp.s)}–${Store.fmt(sp.e)}$mark", 0x22FFFFFF)
                tv.gravity = Gravity.START
                tv.textSize = 16f
                tv.setPadding(dp(16), dp(12), dp(16), dp(12))
                return tv
            }
        }
        list.adapter = adapter
        list.setOnItemClickListener { _, _, i, _ -> editLesson(i) }
        root.addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val add = pill("+ Урок", 0x55FFFFFF)
        add.setOnClickListener { addLesson() }
        root.addView(add)
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        reload()
    }

    private fun reload() {
        lessons = Store.load(this, day)
        adapter.notifyDataSetChanged()
        tabs.forEachIndexed { i, t ->
            val sel = i + 1 == day
            (t.background as GradientDrawable).setColor(if (sel) 0x99FFFFFF.toInt() else 0x33FFFFFF)
            t.setTextColor(if (sel) 0xFF2E1A5E.toInt() else Color.WHITE)
        }
        CookieWidget.refreshAll(this)
    }

    private fun save() {
        Store.save(this, day, lessons)
        reload()
    }

    private fun editLesson(i: Int) {
        val l = lessons[i]
        val sp = Store.spanOf(this, l, i)
        var s = sp.s
        var e = sp.e
        var auto = l.s < 0 && l.e < 0

        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(dp(20), dp(8), dp(20), 0)
        val et = EditText(this)
        et.setText(l.name)
        val sBtn = Button(this)
        val eBtn = Button(this)
        fun upd() {
            sBtn.text = "Начало: ${Store.fmt(s)}"
            eBtn.text = "Конец (до скольки): ${Store.fmt(e)}"
        }
        upd()
        sBtn.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                s = h * 60 + m
                auto = false
                upd()
            }, s / 60, s % 60, true).show()
        }
        eBtn.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                e = h * 60 + m
                auto = false
                upd()
            }, e / 60, e % 60, true).show()
        }
        box.addView(et)
        box.addView(sBtn)
        box.addView(eBtn)

        AlertDialog.Builder(this).setTitle("${i + 1} урок").setView(box)
            .setPositiveButton("Сохранить") { _, _ ->
                l.name = et.text.toString().trim().ifEmpty { "Окно" }
                if (auto) {
                    l.s = -1
                    l.e = -1
                } else {
                    if (e <= s) {
                        e = s + Store.getInt(this, "len", 45)
                        Toast.makeText(this, "Конец был раньше начала, поправил", Toast.LENGTH_SHORT).show()
                    }
                    l.s = s
                    l.e = e
                }
                save()
            }
            .setNeutralButton("Удалить") { _, _ ->
                lessons.removeAt(i)
                save()
            }
            .setNegativeButton("Отмена", null).show()
    }

    private fun addLesson() {
        val et = EditText(this)
        et.hint = "Например: Математика"
        AlertDialog.Builder(this).setTitle("Новый урок").setView(et)
            .setPositiveButton("Добавить") { _, _ ->
                lessons.add(Lesson(et.text.toString().trim().ifEmpty { "Окно" }))
                save()
            }
            .setNegativeButton("Отмена", null).show()
    }

    private fun showBells() {
        val items = arrayOf(
            "Начало 1 урока: ${Store.fmt(Store.start(this, 0))}",
            "Длина урока: ${Store.getInt(this, "len", 45)} мин",
            "Перемена: ${Store.getInt(this, "brk", 10)} мин",
            "Сбросить свои времена уроков"
        )
        AlertDialog.Builder(this).setTitle("Звонки по умолчанию (МСК)").setItems(items) { _, i ->
            when (i) {
                0 -> {
                    val s = Store.start(this, 0)
                    TimePickerDialog(this, { _, h, mi ->
                        Store.putInt(this, "start", h * 60 + mi)
                        bellsDone()
                    }, s / 60, s % 60, true).show()
                }
                1 -> askNum("Длина урока, мин", "len", 45)
                2 -> askNum("Перемена, мин", "brk", 10)
                else -> {
                    Store.resetTimes(this)
                    bellsDone()
                }
            }
        }.setNegativeButton("Закрыть", null).show()
    }

    private fun askNum(title: String, key: String, def: Int) {
        val et = EditText(this)
        et.inputType = InputType.TYPE_CLASS_NUMBER
        et.setText(Store.getInt(this, key, def).toString())
        AlertDialog.Builder(this).setTitle(title).setView(et)
            .setPositiveButton("OK") { _, _ ->
                val v = et.text.toString().toIntOrNull()
                if (v != null && v in 1..180) Store.putInt(this, key, v)
                bellsDone()
            }
            .setNegativeButton("Отмена", null).show()
    }

    private fun bellsDone() {
        reload()
        showBells()
    }
}
