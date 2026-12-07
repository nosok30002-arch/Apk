package com.cookie.schedule

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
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

    private val white = 0xFFF9F4FF.toInt()
    private val muted = 0xFFD4C7E9.toInt()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun rounded(colors: IntArray, radius: Int = 18, stroke: Int = 0x556E45A8): GradientDrawable {
        return GradientDrawable(GradientDrawable.Orientation.TL_BR, colors).apply {
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke)
        }
    }

    private fun label(s: String, size: Float = 14f, bold: Boolean = false): TextView {
        return TextView(this).apply {
            text = s
            textSize = size
            setTextColor(white)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
    }

    private fun section(title: String, content: View): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(intArrayOf(0xCC482779.toInt(), 0xCC241343.toInt()), 21, 0x665D3A91)
            setPadding(dp(14), dp(12), dp(14), dp(14))
            addView(label(title, 14f, true).apply {
                setTextColor(0xFFEAD8FF.toInt())
                setPadding(dp(2), 0, dp(2), dp(10))
            })
            addView(content)
        }
    }

    private fun chips(names: List<String>, sel: Int, onSel: (Int) -> Unit): LinearLayout {
        val row = LinearLayout(this)
        val views = ArrayList<TextView>()
        fun mark(cur: Int) {
            views.forEachIndexed { i, v ->
                v.background = if (i == cur) {
                    rounded(intArrayOf(0xFFE0B6FF.toInt(), 0xFF9850E4.toInt()), 17, 0xFFCDA0FF.toInt())
                } else {
                    rounded(intArrayOf(0x664A2D77, 0x55301B57), 17, 0x445C3C96)
                }
                v.setTextColor(if (i == cur) 0xFF291044.toInt() else white)
            }
        }
        names.forEachIndexed { i, n ->
            val v = TextView(this).apply {
                text = n
                textSize = 12f
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(10), dp(4), dp(10))
                background = rounded(intArrayOf(0x664A2D77, 0x55301B57))
                setOnClickListener { mark(i); onSel(i) }
            }
            views.add(v)
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            lp.setMargins(dp(2), 0, dp(2), 0)
            row.addView(v, lp)
        }
        mark(sel.coerceIn(0, names.lastIndex))
        return row
    }

    private fun seek(maxV: Int, value: Int, on: (Int) -> Unit): SeekBar {
        return SeekBar(this).apply {
            max = maxV
            progress = value.coerceIn(0, maxV)
            if (Build.VERSION.SDK_INT >= 21) {
                progressTintList = ColorStateList.valueOf(0xFFB36BFF.toInt())
                thumbTintList = ColorStateList.valueOf(0xFFE7C7FF.toInt())
                progressBackgroundTintList = ColorStateList.valueOf(0x665D467C)
            }
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) { if (fromUser) on(p) }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
    }

    private fun check(text: String, key: String): CheckBox {
        return CheckBox(this).apply {
            this.text = text
            textSize = 13f
            setTextColor(white)
            isChecked = Store.getInt(this@SettingsActivity, key, 1) == 1
            if (Build.VERSION.SDK_INT >= 21) buttonTintList = ColorStateList.valueOf(0xFFC084FC.toInt())
            setOnCheckedChangeListener { _, checked ->
                Store.putInt(this@SettingsActivity, key, if (checked) 1 else 0)
                refresh()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF190B35.toInt()
        window.navigationBarColor = 0xFF08051B.toInt()
        window.decorView.systemUiVisibility = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }

        val mp = ViewGroup.LayoutParams.MATCH_PARENT
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF301454.toInt(), 0xFF17102F.toInt(), 0xFF080718.toInt())
            )
            setPadding(dp(15), dp(14), dp(15), dp(12))
        }

        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val back = label("‹", 34f, true).apply {
            gravity = Gravity.CENTER
            background = rounded(intArrayOf(0x774E2A83, 0x552B174F), 16)
            setOnClickListener { finish() }
        }
        top.addView(back, LinearLayout.LayoutParams(dp(42), dp(42)))
        val topText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        topText.addView(label("Виджет", 20f, true))
        topText.addView(label("Настрой внешний вид карточки", 11f).apply { setTextColor(muted) })
        val topLp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        topLp.leftMargin = dp(11)
        top.addView(topText, topLp)
        root.addView(top)

        // Предпросмотр
        val preview = FrameLayout(this).apply {
            background = rounded(intArrayOf(0xCC56318B.toInt(), 0xCC241343.toInt()), 23, 0x886E49B0.toInt())
            setPadding(dp(3), dp(3), dp(3), dp(3))
        }
        bgView = ImageView(this).apply { scaleType = ImageView.ScaleType.FIT_XY }
        txt = TextView(this).apply {
            text = "2 урок\nМатематика\nдо 09:15"
            textSize = 16f
            setTypeface(typeface, Typeface.BOLD)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setShadowLayer(dp(3).toFloat(), 0f, dp(1).toFloat(), 0x99000000.toInt())
        }
        catView = ImageView(this).apply {
            setImageResource(R.drawable.cookie_cat)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        preview.addView(bgView, FrameLayout.LayoutParams(mp, mp))
        preview.addView(txt)
        preview.addView(catView, FrameLayout.LayoutParams(dp(82), dp(82), Gravity.BOTTOM or Gravity.END))
        val previewLp = LinearLayout.LayoutParams(mp, dp(160))
        previewLp.topMargin = dp(13)
        root.addView(preview, previewLp)

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(13), 0, dp(26))
        }

        val sw = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        for (t in 0..3) {
            val iv = ImageView(this).apply {
                setImageBitmap(Bg.make(200, 120, t, 22f, 2f))
                scaleType = ImageView.ScaleType.FIT_XY
                setPadding(dp(2), dp(2), dp(2), dp(2))
                setOnClickListener { Store.putInt(this@SettingsActivity, "theme", t); refresh() }
            }
            swatches.add(iv)
            val lp = LinearLayout.LayoutParams(0, dp(62), 1f)
            lp.setMargins(dp(3), 0, dp(3), 0)
            sw.addView(iv, lp)
        }
        col.addView(section("ФОН ВИДЖЕТА", sw), spacing())

        col.addView(section("ШРИФТ", chips(Store.FONT_NAMES, Store.getInt(this, "font", 0)) {
            Store.putInt(this, "font", it); refresh()
        }), spacing())
        col.addView(section("ЦВЕТ ТЕКСТА", chips(Store.TCOL_NAMES, Store.getInt(this, "tcol", 0)) {
            Store.putInt(this, "tcol", it); refresh()
        }), spacing())

        val alphaCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        alphaCol.addView(label("Прозрачность виджета", 12f).apply { setTextColor(muted) })
        alphaCol.addView(seek(100, Store.getInt(this, "alpha", 100)) {
            Store.putInt(this@SettingsActivity, "alpha", it); refresh()
        })
        col.addView(section("ПРОЗРАЧНОСТЬ", alphaCol), spacing())

        val sizeCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        sizeCol.addView(label("Размер названия урока", 12f).apply { setTextColor(muted) })
        sizeCol.addView(seek(10, Store.getInt(this, "size", 18) - 14) {
            Store.putInt(this@SettingsActivity, "size", 14 + it); refresh()
        })
        col.addView(section("РАЗМЕР ТЕКСТА", sizeCol), spacing())

        val shapeCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        shapeCol.addView(label("Скругление углов", 12f).apply { setTextColor(muted) })
        shapeCol.addView(seek(40, Store.getInt(this, "radius", 20)) {
            Store.putInt(this@SettingsActivity, "radius", it); refresh()
        })
        shapeCol.addView(label("Толщина рамки", 12f).apply { setTextColor(muted); setPadding(0, dp(8), 0, 0) })
        shapeCol.addView(seek(6, Store.getInt(this, "border", 1)) {
            Store.putInt(this@SettingsActivity, "border", it); refresh()
        })
        col.addView(section("ФОРМА КАРТОЧКИ", shapeCol), spacing())

        val toggles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        toggles.addView(check("Куки-кот на виджете", "cat"))
        toggles.addView(check("Список следующих уроков", "rest"))
        col.addView(section("ЭЛЕМЕНТЫ ВИДЖЕТА", toggles), spacing())

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            clipToPadding = false
            addView(col)
        }
        root.addView(scroll, LinearLayout.LayoutParams(mp, 0, 1f))
        setContentView(root)
        refresh()
    }

    private fun spacing() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
        bottomMargin = dp(10)
    }

    private fun refresh() {
        val t = Store.getInt(this, "theme", 0).coerceIn(0, 3)
        val a = Store.getInt(this, "alpha", 100).coerceIn(0, 100)
        val s = Store.getInt(this, "size", 18).coerceIn(14, 24)
        val font = Store.getInt(this, "font", 0).coerceIn(0, 3)
        val tc = Store.getInt(this, "tcol", 0).coerceIn(0, 3)
        val r = Store.getInt(this, "radius", 20).coerceIn(0, 40)
        val b = Store.getInt(this, "border", 1).coerceIn(0, 6)
        bgView.setImageBitmap(Bg.make(700, 360, t, r * 1.9f, b * 1.9f))
        bgView.imageAlpha = a * 255 / 100
        txt.typeface = Typeface.create(Store.FONTS[font], Typeface.NORMAL)
        txt.setTextColor(Store.TCOL[tc])
        txt.textSize = s * 0.9f
        catView.visibility = if (Store.getInt(this, "cat", 1) == 1) View.VISIBLE else View.GONE
        swatches.forEachIndexed { i, v ->
            v.imageAlpha = if (i == t) 255 else 105
            v.background = rounded(
                if (i == t) intArrayOf(0xFFE5C8FF.toInt(), 0xFF9748E3.toInt()) else intArrayOf(0x55452A70, 0x44301A55),
                14,
                if (i == t) 0xFFE6C9FF.toInt() else 0x44664A91
            )
        }
        CookieWidget.refreshAll(this)
    }
}
