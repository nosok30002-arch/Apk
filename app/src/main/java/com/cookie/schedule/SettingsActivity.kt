package com.cookie.schedule

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView

class SettingsActivity : Activity() {
    private lateinit var bgView: ImageView
    private lateinit var txt: TextView
    private lateinit var catView: ImageView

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

        val box = FrameLayout(this)
        bgView = ImageView(this)
        bgView.scaleType = ImageView.ScaleType.FIT_XY
        txt = TextView(this)
        txt.setTextColor(Color.WHITE)
        txt.setPadding(dp(16), dp(14), dp(16), dp(14))
        txt.text = "2 урок\nМатематика\nдо 09:15"
        catView = ImageView(this)
        catView.setImageResource(R.drawable.cookie_cat)
        val mp = ViewGroup.LayoutParams.MATCH_PARENT
        box.addView(bgView, FrameLayout.LayoutParams(mp, mp))
        box.addView(txt)
        box.addView(catView, FrameLayout.LayoutParams(dp(84), dp(84), Gravity.BOTTOM or Gravity.END))
        col.addView(box, LinearLayout.LayoutParams(mp, dp(180)))

        col.addView(label("Фон"))
        col.addView(radios(Store.THEMES, Store.getInt(this, "theme", 0)) {
            Store.putInt(this, "theme", it); refresh()
        })
        col.addView(label("Непрозрачность"))
        col.addView(seek(100, Store.getInt(this, "alpha", 100)) {
            Store.putInt(this, "alpha", it); refresh()
        })
        col.addView(label("Размер названия урока"))
        col.addView(seek(10, Store.getInt(this, "size", 18) - 14) {
            Store.putInt(this, "size", 14 + it); refresh()
        })
        val cb = CheckBox(this)
        cb.text = "Куки-кот на виджете"
        cb.isChecked = Store.getInt(this, "cat", 1) == 1
        cb.setOnCheckedChangeListener { _, b ->
            Store.putInt(this, "cat", if (b) 1 else 0); refresh()
        }
        col.addView(cb)

        val sv = ScrollView(this)
        sv.addView(col)
        setContentView(sv)
        refresh()
    }

    private fun refresh() {
        val t = Store.getInt(this, "theme", 0)
        val a = Store.getInt(this, "alpha", 100)
        val s = Store.getInt(this, "size", 18)
        bgView.setImageBitmap(Bg.make(700, 360, t, 44f))
        bgView.imageAlpha = a * 255 / 100
        txt.textSize = s * 0.9f
        catView.visibility = if (Store.getInt(this, "cat", 1) == 1) View.VISIBLE else View.GONE
        CookieWidget.refreshAll(this)
    }
}
