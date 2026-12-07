package com.cookie.schedule

import android.app.Activity
import android.app.Dialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.BaseAdapter
import android.widget.ArrayAdapter
import android.widget.Spinner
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

    private val bgTop = 0xFF251047.toInt()
    private val bgBottom = 0xFF090719.toInt()
    private val purple = 0xFF8B35E8.toInt()
    private val purpleLight = 0xFFB36BFF.toInt()
    private val textMain = 0xFFF9F4FF.toInt()
    private val textMuted = 0xFFD4C7E9.toInt()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun shape(
        colors: IntArray,
        radius: Int = 20,
        stroke: Int = 0x447F55C8,
        strokeWidth: Int = 1
    ): GradientDrawable = GradientDrawable(GradientDrawable.Orientation.TL_BR, colors).apply {
        cornerRadius = dp(radius).toFloat()
        if (strokeWidth > 0) setStroke(dp(strokeWidth), stroke)
    }

    private fun panel(radius: Int = 22) = shape(
        intArrayOf(0xCC432477.toInt(), 0xCC21113F.toInt()), radius, 0x665F3B91
    )

    private fun setSystemBars() {
        window.statusBarColor = 0xFF190B35.toInt()
        window.navigationBarColor = 0xFF08051B.toInt()
        window.decorView.systemUiVisibility = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    private fun label(text: String, size: Float, color: Int = textMain, bold: Boolean = false): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
    }

    private fun action(text: String, colors: IntArray, onClick: () -> Unit): TextView {
        val v = label(text, 15f, textMain, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(13), dp(12), dp(13))
            background = shape(colors, 24, 0x668D58D6)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                animate().scaleX(0.97f).scaleY(0.97f).setDuration(75).withEndAction {
                    animate().scaleX(1f).scaleY(1f).setDuration(90).start()
                    onClick()
                }.start()
            }
        }
        return v
    }

    private fun headerIcon(emoji: String): TextView = label(emoji, 21f).apply {
        gravity = Gravity.CENTER
        background = shape(intArrayOf(0xFF9A42F1.toInt(), 0xFF5C1FBC.toInt()), 18, 0x88C58CFF.toInt())
        layoutParams = LinearLayout.LayoutParams(dp(46), dp(46))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSystemBars()
        day = Store.dayOf(Store.nowMsk())

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF301454.toInt(), 0xFF17102F.toInt(), 0xFF080718.toInt())
            )
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        val head = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(2), dp(2), dp(8))
        }
        val cat = ImageView(this).apply {
            setImageResource(R.drawable.cookie_cat)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        head.addView(cat, LinearLayout.LayoutParams(dp(58), dp(58)))
        val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        heading.addView(label("Куки-Расписание", 22f, textMain, true))
        heading.addView(label("Твоё расписание на каждый день", 11f, textMuted))
        val headingLp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        headingLp.leftMargin = dp(10)
        head.addView(heading, headingLp)
        root.addView(head)

        val btns = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val bellsBtn = action("⏰  Звонки", intArrayOf(0xFF7135C7.toInt(), 0xFF42206F.toInt())) { showBells() }
        val widBtn = action("🎨  Виджет", intArrayOf(0xFF56318F.toInt(), 0xFF2D1A52.toInt())) {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        val lp1 = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp1.setMargins(0, dp(7), dp(5), dp(12))
        val lp2 = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp2.setMargins(dp(5), dp(7), 0, dp(12))
        btns.addView(bellsBtn, lp1)
        btns.addView(widBtn, lp2)
        root.addView(btns)

        val dayRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        Store.DAYS.forEachIndexed { i, d ->
            val t = TextView(this).apply {
                text = d
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(textMain)
                setPadding(0, dp(11), 0, dp(11))
                background = shape(intArrayOf(0x553F2867, 0x44351C59), 22, 0x446F4BA6)
                setOnClickListener { day = i + 1; reload() }
            }
            tabs.add(t)
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            lp.setMargins(dp(2), 0, dp(2), dp(10))
            dayRow.addView(t, lp)
        }
        root.addView(dayRow)

        val list = ListView(this).apply {
            divider = ColorDrawable(Color.TRANSPARENT)
            dividerHeight = dp(9)
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            setPadding(0, dp(2), 0, dp(8))
            setBackgroundColor(Color.TRANSPARENT)
        }
        adapter = object : BaseAdapter() {
            override fun getCount() = lessons.size
            override fun getItem(i: Int): Any = lessons[i]
            override fun getItemId(i: Int): Long = i.toLong()
            override fun getView(i: Int, recycled: View?, parent: ViewGroup?): View {
                val l = lessons[i]
                val span = Store.spanOf(this@MainActivity, l, i)
                val row = LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = panel(22)
                    setPadding(dp(16), dp(13), dp(14), dp(13))
                    minimumHeight = dp(76)
                }
                val accent = View(this@MainActivity).apply {
                    background = shape(intArrayOf(0xFFD18CFF.toInt(), 0xFF7E36E8.toInt()), 8, 0, 0)
                }
                row.addView(accent, LinearLayout.LayoutParams(dp(4), dp(42)))
                val textCol = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL }
                val name = label("${i + 1}. ${l.name}", 16f, textMain, true)
                val time = label("${Store.fmt(span.s)}–${Store.fmt(span.e)}", 14f, textMuted)
                val nameLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                nameLp.leftMargin = dp(12)
                textCol.addView(name, nameLp)
                val timeLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                timeLp.leftMargin = dp(12)
                timeLp.topMargin = dp(3)
                textCol.addView(time, timeLp)
                val colLp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                row.addView(textCol, colLp)
                row.addView(label("›", 25f, 0xFFB98AF0.toInt()).apply { gravity = Gravity.CENTER })
                row
            }
        }
        list.adapter = adapter
        list.setOnItemClickListener { _, _, i, _ -> editLesson(i) }
        root.addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val add = action("＋  Добавить урок", intArrayOf(0xFF9A3DEA.toInt(), 0xFF5F25B9.toInt())) { addLesson() }
        val addLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54))
        addLp.topMargin = dp(4)
        root.addView(add, addLp)
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        reload()
    }

    private fun reload() {
        lessons = Store.load(this, day)
        if (::adapter.isInitialized) adapter.notifyDataSetChanged()
        tabs.forEachIndexed { i, t ->
            val selected = i + 1 == day
            t.background = if (selected) {
                shape(intArrayOf(0xFFE1B7FF.toInt(), 0xFF9E54E9.toInt()), 22, 0xFFCDA0FF.toInt())
            } else {
                shape(intArrayOf(0x553F2867, 0x44351C59), 22, 0x446F4BA6)
            }
            t.setTextColor(if (selected) 0xFF291044.toInt() else textMain)
        }
        CookieWidget.refreshAll(this)
    }

    private fun save() {
        Store.save(this, day, lessons)
        reload()
    }

    private fun showDialog(panel: View): Dialog {
        val d = Dialog(this)
        d.setContentView(panel)
        d.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        d.window?.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        d.window?.attributes = d.window?.attributes?.apply { dimAmount = 0.72f }
        d.show()
        d.window?.setLayout(
            (resources.displayMetrics.widthPixels - dp(34)).coerceAtMost(dp(430)),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        d.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return d
    }

    private fun dialogPanel(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = shape(intArrayOf(0xFF432174.toInt(), 0xFF1D103A.toInt(), 0xFF160D2D.toInt()), 26, 0xFF9A62DB.toInt(), 1)
        setPadding(dp(18), dp(18), dp(18), dp(18))
    }

    private fun addDialogHeading(parent: LinearLayout, icon: String, title: String, subtitle: String) {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        row.addView(headerIcon(icon))
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val titleView = label(title, 19f, textMain, true)
        val subView = label(subtitle, 11f, textMuted)
        col.addView(titleView)
        col.addView(subView)
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp.leftMargin = dp(12)
        row.addView(col, lp)
        parent.addView(row)
    }

    private fun infoRow(icon: String, title: String, value: String, onClick: () -> Unit): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = shape(intArrayOf(0x664F2A81, 0x55311B60), 19, 0x445C3C96)
            setPadding(dp(11), dp(10), dp(13), dp(10))
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        val iconView = label(icon, 19f).apply {
            gravity = Gravity.CENTER
            background = shape(intArrayOf(0xFF8138DD.toInt(), 0xFF5420A5.toInt()), 14, 0x887D54C5.toInt())
        }
        row.addView(iconView, LinearLayout.LayoutParams(dp(42), dp(42)))
        val titleView = label(title, 13f, textMuted, false)
        val valueView = label(value, 16f, textMain, true)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(titleView)
        col.addView(valueView)
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp.leftMargin = dp(11)
        row.addView(col, lp)
        row.addView(label("›", 22f, 0xFFC59AFF.toInt()))
        return row
    }

    private fun closeButton(text: String = "ЗАКРЫТЬ", onClick: () -> Unit): TextView = action(
        text, intArrayOf(0xFF9D43EF.toInt(), 0xFF6426C4.toInt()), onClick
    ).apply {
        setPadding(dp(22), dp(11), dp(22), dp(11))
    }

    private fun showBells() {
        var bellsDialog: Dialog? = null
        val dialogContent = dialogPanel()
        addDialogHeading(dialogContent, "🔔", "Звонки (время МСК)", "Настрой параметры учебного дня")
        val start = Store.start(this, 0)
        val len = Store.getInt(this, "len", 45)
        val brk = Store.getInt(this, "brk", 10)
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val rowLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        rowLp.topMargin = dp(15)
        rows.addView(infoRow("▶", "Начало 1 урока", Store.fmt(start)) {
            TimePickerDialog(this, { _, h, m ->
                Store.putInt(this, "start", h * 60 + m)
                reload()
                showBells()
            }, start / 60, start % 60, true).show()
            bellsDialog?.dismiss()
        }, rowLp)
        val lp2 = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp2.topMargin = dp(8)
        rows.addView(infoRow("◷", "Длина урока", "$len минут") {
            bellsDialog?.dismiss()
            askNum("Длина урока", "len", 45)
        }, lp2)
        val lp3 = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp3.topMargin = dp(8)
        rows.addView(infoRow("Ⅱ", "Перемена", "$brk минут") {
            bellsDialog?.dismiss()
            askNum("Перемена", "brk", 10)
        }, lp3)
        dialogContent.addView(rows)

        val reset = action("↻  Сбросить свои времена уроков", intArrayOf(0x665A4388, 0x55452A70)) {
            Store.resetTimes(this)
            reload()
            bellsDialog?.dismiss()
            showBells()
        }
        val resetLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        resetLp.topMargin = dp(13)
        dialogContent.addView(reset, resetLp)
        val close = closeButton { }
        val closeLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        closeLp.gravity = Gravity.END
        closeLp.topMargin = dp(12)
        dialogContent.addView(close, closeLp)
        bellsDialog = showDialog(dialogContent)
        close.setOnClickListener { bellsDialog?.dismiss() }
    }

    private fun askNum(title: String, key: String, def: Int) {
        val content = dialogPanel()
        addDialogHeading(content, "⏱", title, "Укажи значение в минутах")
        val et = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(Store.getInt(this@MainActivity, key, def).toString())
            setTextColor(textMain)
            setHintTextColor(textMuted)
            textSize = 18f
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = shape(intArrayOf(0x664D2A7B, 0x55301B57), 16, 0x665B3A92)
        }
        val etLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        etLp.topMargin = dp(18)
        content.addView(et, etLp)
        val buttons = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val cancel = action("Отмена", intArrayOf(0x66513A79, 0x55402A65)) { }
        val saveBtn = action("Сохранить", intArrayOf(0xFF9D43EF.toInt(), 0xFF6426C4.toInt())) { }
        val p1 = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        p1.setMargins(0, dp(14), dp(5), 0)
        val p2 = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        p2.setMargins(dp(5), dp(14), 0, 0)
        buttons.addView(cancel, p1)
        buttons.addView(saveBtn, p2)
        content.addView(buttons)
        val d = showDialog(content)
        cancel.setOnClickListener { d.dismiss() }
        saveBtn.setOnClickListener {
            val value = et.text.toString().toIntOrNull()
            if (value != null && value in 1..180) {
                Store.putInt(this, key, value)
                reload()
                d.dismiss()
                showBells()
            } else {
                Toast.makeText(this, "Введи число от 1 до 180", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun editLesson(i: Int) {
        val l = lessons[i]
        val span = Store.spanOf(this, l, i)
        var start = span.s
        var end = span.e
        var auto = l.s < 0 && l.e < 0

        val content = dialogPanel()
        addDialogHeading(content, "✎", "${i + 1} урок", "Измени предмет и время занятия")
        val nameLabel = label("ПРЕДМЕТ", 10f, textMuted, true)
        val et = EditText(this).apply {
            setText(l.name)
            setTextColor(textMain)
            setHintTextColor(textMuted)
            textSize = 16f
            singleLine = true
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = shape(intArrayOf(0x774D2A7B, 0x66301B57), 16, 0x775B3A92)
        }
        val nameLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nameLp.topMargin = dp(17)
        content.addView(nameLabel, nameLp)
        val inputLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        inputLp.topMargin = dp(6)
        content.addView(et, inputLp)

        val times = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val startBtn = action("◷  НАЧАЛО\n${Store.fmt(start)}", intArrayOf(0x774F2A87, 0x66301B5C)) { }
        val endBtn = action("◷  КОНЕЦ\n${Store.fmt(end)}", intArrayOf(0x774F2A87, 0x66301B5C)) { }
        fun updateTimes() {
            startBtn.text = "◷  НАЧАЛО\n${Store.fmt(start)}"
            endBtn.text = "◷  КОНЕЦ\n${Store.fmt(end)}"
        }
        startBtn.textSize = 12f
        endBtn.textSize = 12f
        startBtn.setOnClickListener {
            TimePickerDialog(this, { _, h, m -> start = h * 60 + m; auto = false; updateTimes() }, start / 60, start % 60, true).show()
        }
        endBtn.setOnClickListener {
            TimePickerDialog(this, { _, h, m -> end = h * 60 + m; auto = false; updateTimes() }, end / 60, end % 60, true).show()
        }
        val t1 = LinearLayout.LayoutParams(0, dp(62), 1f)
        t1.setMargins(0, dp(12), dp(5), 0)
        val t2 = LinearLayout.LayoutParams(0, dp(62), 1f)
        t2.setMargins(dp(5), dp(12), 0, 0)
        times.addView(startBtn, t1)
        times.addView(endBtn, t2)
        content.addView(times)
        content.addView(label("Оставь время без изменений, чтобы использовать настройки звонков", 10f, textMuted).apply {
            setPadding(dp(2), dp(7), dp(2), 0)
        })

        val actions = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val delete = action("Удалить", intArrayOf(0xFFE34A78.toInt(), 0xFFAF244F.toInt())) { }
        val cancel = action("Отмена", intArrayOf(0x66513A79, 0x55402A65)) { }
        val saveBtn = action("Сохранить", intArrayOf(0xFF9D43EF.toInt(), 0xFF6426C4.toInt())) { }
        delete.textSize = 12f
        cancel.textSize = 12f
        saveBtn.textSize = 12f
        val a1 = LinearLayout.LayoutParams(0, dp(48), 0.9f); a1.setMargins(0, dp(16), dp(4), 0)
        val a2 = LinearLayout.LayoutParams(0, dp(48), 0.9f); a2.setMargins(dp(4), dp(16), dp(4), 0)
        val a3 = LinearLayout.LayoutParams(0, dp(48), 1.2f); a3.setMargins(dp(4), dp(16), 0, 0)
        actions.addView(delete, a1)
        actions.addView(cancel, a2)
        actions.addView(saveBtn, a3)
        content.addView(actions)
        val d = showDialog(content)
        cancel.setOnClickListener { d.dismiss() }
        delete.setOnClickListener {
            lessons.removeAt(i)
            save()
            d.dismiss()
        }
        saveBtn.setOnClickListener {
            l.name = et.text.toString().trim().ifEmpty { "Окно" }
            if (auto) {
                l.s = -1
                l.e = -1
            } else {
                if (end <= start) {
                    end = start + Store.getInt(this, "len", 45)
                    Toast.makeText(this, "Конец был раньше начала, поправил", Toast.LENGTH_SHORT).show()
                }
                l.s = start
                l.e = end
            }
            save()
            d.dismiss()
        }
    }

    private fun addLesson() {
        val content = dialogPanel()
        addDialogHeading(content, "＋", "Новый урок", "Выбери предмет для расписания")

        val subjects = listOf(
            "Математика", "Алгебра", "Геометрия", "Русский язык", "Литература",
            "Английский язык", "Иностранный язык", "История", "Обществознание",
            "География", "Биология", "Физика", "Химия", "Информатика",
            "Физкультура", "ОБЖ", "Технология", "Музыка", "ИЗО", "Черчение",
            "Классный час", "Окно"
        )
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, subjects).also {
                it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = shape(intArrayOf(0x774D2A7B, 0x66301B57), 16, 0x775B3A92)
        }
        val label = TextView(this).apply {
            text = "Предмет"
            setTextColor(textMuted)
            textSize = 14f
        }
        val labelLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        labelLp.topMargin = dp(18)
        content.addView(label, labelLp)
        val spinnerLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54))
        spinnerLp.topMargin = dp(8)
        content.addView(spinner, spinnerLp)

        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val cancel = action("Отмена", intArrayOf(0x66513A79, 0x55402A65)) { }
        val saveBtn = action("Добавить", intArrayOf(0xFF9D43EF.toInt(), 0xFF6426C4.toInt())) { }
        val p1 = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f); p1.setMargins(0, dp(14), dp(5), 0)
        val p2 = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f); p2.setMargins(dp(5), dp(14), 0, 0)
        row.addView(cancel, p1)
        row.addView(saveBtn, p2)
        content.addView(row)
        val d = showDialog(content)
        cancel.setOnClickListener { d.dismiss() }
        saveBtn.setOnClickListener {
            lessons.add(Lesson(subjects[spinner.selectedItemPosition]))
            save()
            d.dismiss()
        }
    }

}
