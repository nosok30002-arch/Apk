package com.cookie.schedule

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView

class SettingsActivity : Activity() {
    private lateinit var bgView: ImageView
    private lateinit var txt: TextView
    private lateinit var catView: ImageView
    private val swatches = ArrayList<ImageView>()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun label(s: String): TextView {
        val tv = TextView(this)
        tv.text = s
        tv.textSize = 15f
        tv.setTextColor(Color.WHITE)
        tv.setTypeface(null, Typeface.BOLD)
        tv.setPadding(0, dp(18), 0, dp(6))
        return tv
    }

    private fun chips(names: List<String>, sel: Int, onSel: (Int) -> Unit): LinearLayout {
        val row = LinearLayout(this)
        val views = ArrayList<TextView>()
        fun mark(cur: Int) {
            views.forEachIndexed { i, v ->
                (v.background as GradientDrawable).setColor(if (i == cur) 0x99FFFFFF.toInt() else 0x33FFFFFF)
                v.setTextColor(if (i == cur) 0xFF2E1A5E.toInt() else Color.WHITE)
            }
        }
        names.forEachIndexed { i, n ->
            val v = TextView(this)
            v.text = n
            v.textSize = 13f
            v.gravity = Gravity.CENTER
            v.setPadding(dp(2), dp(10), dp(2), dp(10))
            val g = GradientDrawable()
            g.cornerRadius = dp(18).toFloat()
            v.background = g
            v.setOnClickListener { mark(i); onSel(i) }
            views.add(v)
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            lp.setMargins(dp(2), 0, dp(2), 0)
            row.addView(v, lp)
        }
        mark(sel)
        return row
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

    private fun check(text: String, key: String): CheckBox {
        val cb = CheckBox(this)
        cb.text = text
        cb.setTextColor(Color.WHITE)
        cb.isChecked = Store.getInt(this, key, 1) == 1
        cb.setOnCheckedChangeListener { _, b ->
            Store.putInt(this, key, if (b) 1 else 0)
            refresh()
        }
        return cb
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mp = ViewGroup.LayoutParams.MATCH_PARENT
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFF2E1A5E.toInt(), 0xFF0B1026.toInt())
        )
        root.setPadding(dp(16), dp(30), dp(16), 0)

        // превью всегда сверху
        val box = FrameLayout(this)
        bgView = ImageView(this)
        bgView.scaleType = ImageView.ScaleType.FIT_XY
        txt = TextView(this)
        txt.setPadding(dp(16), dp(14), dp(16), dp(14))
        txt.text = "2 урок\nМатематика\nдо 09:15"
        catView = ImageView(this)
        catView.setImageResource(R.drawable.cookie_cat)
        box.addView(bgView, FrameLayout.LayoutParams(mp, mp))
        box.addView(txt)
        box.addView(catView, FrameLayout.LayoutParams(dp(84), dp(84), Gravity.BOTTOM or Gravity.END))
        root.addView(box, LinearLayout.LayoutParams(mp, dp(170)))

        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(0, 0, 0, dp(40))

        col.addView(label("Фон"))
        val sw = LinearLayout(this)
        for (t in 0..3) {
            val iv = ImageView(this)
            iv.setImageBitmap(Bg.make(200, 120, t, 22f, 2f))
            iv.scaleType = ImageView.ScaleType.FIT_XY
            iv.setOnClickListener { Store.putInt(this, "theme", t); refresh() }
            swatches.add(iv)
            val lp = LinearLayout.LayoutParams(0, dp(64), 1f)
            lp.setMargins(dp(3), 0, dp(3), 0)
            sw.addView(iv, lp)
        }
        col.addView(sw)

        col.addView(label("Шрифт"))
        col.addView(chips(Store.FONT_NAMES, Store.getInt(this, "font", 0)) {
            Store.putInt(this, "font", it); refresh()
        })
        col.addView(label("Цвет текста"))
        col.addView(chips(Store.TCOL_NAMES, Store.getInt(this, "tcol", 0)) {
            Store.putInt(this, "tcol", it); refresh()
        })
        col.addView(label("Непрозрачность"))
        col.addView(seek(100, Store.getInt(this, "alpha", 100)) {
            Store.putInt(this, "alpha", it); refresh()
        })
        col.addView(label("Размер названия урока"))
        col.addView(seek(10, Store.getInt(this, "size", 18) - 14) {
            Store.putInt(this, "size", 14 + it); refresh()
        })
        col.addView(label("Скругление углов"))
        col.addView(seek(40, Store.getInt(this, "radius", 20)) {
            Store.putInt(this, "radius", it); refresh()
        })
        col.addView(label("Толщина рамки"))
        col.addView(seek(6, Store.getInt(this, "border", 1)) {
            Store.putInt(this, "border", it); refresh()
        })
        col.addView(label("Показывать"))
        col.addView(check("Куки-кот на виджете", "cat"))
        col.addView(check("Список следующих уроков", "rest"))

        val sv = ScrollView(this)
        sv.addView(col)
        root.addView(sv, LinearLayout.LayoutParams(mp, 0, 1f))
        setContentView(root)
        refresh()
    }

    private fun refresh() {
        val t = Store.getInt(this, "theme", 0)
        val a = Store.getInt(this, "alpha", 100)
        val s = Store.getInt(this, "size", 18)
        val font = Store.getInt(this, "font", 0).coerceIn(0, 3)
        val tc = Store.getInt(this, "tcol", 0).coerceIn(0, 3)
        val r = Store.getInt(this, "radius", 20)
        val b = Store.getInt(this, "border", 1)
        bgView.setImageBitmap(Bg.make(700, 360, t, r * 1.9f, b * 1.9f))
        bgView.imageAlpha = a * 255 / 100
        txt.typeface = Typeface.create(Store.FONTS[font], Typeface.NORMAL)
        txt.setTextColor(Store.TCOL[tc])
        txt.textSize = s * 0.9f
        catView.visibility = if (Store.getInt(this, "cat", 1) == 1) View.VISIBLE else View.GONE
        swatches.forEachIndexed { i, v -> v.imageAlpha = if (i == t) 255 else 90 }
        CookieWidget.refreshAll(this)
    }
}
