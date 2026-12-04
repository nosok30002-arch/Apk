package com.cookie.schedule

import android.app.Activity
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView

class SettingsActivity : Activity() {
    private lateinit var preview: TextView

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun label(s: String): TextView {
        val tv = TextView(this)
        tv.text = s
        tv.textSize = 16f
        tv.setPadding(0, dp(16), 0, dp(4))
        return tv
    }

    private fun radios(names: List<String>, sel: Int, onSel: (Int) -> Unit): RadioGroup {
        val g = RadioGroup(this)
        names.forEachIndexed { i, n ->
            val rb = RadioButton(this)
            rb.text = n
            rb.id = i + 1
            g.addView(rb)
        }
        g.check(sel + 1)
        g.setOnCheckedChangeListener { _, id -> onSel(id - 1) }
        return g
    }

    private fun seek(maxV: Int, value: Int, on: (Int) -> Unit): SeekBar {
        val s = SeekBar(this)
        s.max = maxV
        s.progress = value
        s.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) { on(p) }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        return s
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(16), dp(32), dp(16), dp(16))

        preview = TextView(this)
        preview.setPadding(dp(16), dp(16), dp(16), dp(16))
        preview.text = "🐱 Куки-Расписание\n09:00 🍪 Выпить кофе"

        col.addView(preview)
        col.addView(label("Тема"))
        col.addView(radios(Store.THEMES, Store.getInt(this, "theme", 0)) {
            Store.putInt(this, "theme", it); refresh()
        })
        col.addView(label("Что показывать"))
        col.addView(radios(Store.MODES, Store.getInt(this, "mode", 0)) {
            Store.putInt(this, "mode", it); refresh()
        })
        col.addView(label("Непрозрачность"))
        col.addView(seek(100, Store.getInt(this, "alpha", 100)) {
            Store.putInt(this, "alpha", it); refresh()
        })
        col.addView(label("Размер текста"))
        col.addView(seek(10, Store.getInt(this, "size", 12) - 10) {
            Store.putInt(this, "size", 10 + it); refresh()
        })

        val sv = ScrollView(this)
        sv.addView(col)
        setContentView(sv)
        refresh()
    }

    private fun refresh() {
        val t = Store.getInt(this, "theme", 0).coerceIn(0, 3)
        val a = Store.getInt(this, "alpha", 100)
        val s = Store.getInt(this, "size", 12)
        preview.setTextColor(Store.FG[t])
        preview.textSize = s.toFloat()
        val bg = GradientDrawable()
        bg.setColor((Store.BG[t] and 0x00FFFFFF) or ((a * 255 / 100) shl 24))
        bg.cornerRadius = dp(22).toFloat()
        preview.background = bg
        CookieWidget.refreshAll(this)
    }
}
