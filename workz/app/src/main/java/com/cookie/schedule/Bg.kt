package com.cookie.schedule

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import java.util.Random

object Bg {
    private val C = arrayOf(
        intArrayOf(0xFFFF512F.toInt(), 0xFFDD2476.toInt(), 0xFF6A1B9A.toInt()),
        intArrayOf(0xFF0B1026.toInt(), 0xFF2E1A5E.toInt(), 0xFF7B3FA0.toInt()),
        intArrayOf(0xFF0F9B8E.toInt(), 0xFF1B6CA8.toInt(), 0xFF2A2F7F.toInt()),
        intArrayOf(0xFFFF6FD8.toInt(), 0xFFB04CE0.toInt(), 0xFF3813C2.toInt())
    )

    fun make(w: Int, h: Int, theme: Int, radius: Float, border: Float): Bitmap {
        val wf = w.toFloat()
        val hf = h.toFloat()
        val art = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(art)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(
            0f, 0f, wf, hf, C[theme.coerceIn(0, 3)],
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, wf, hf, p)
        val m = maxOf(wf, hf)
        glow(c, wf * 0.85f, hf * 0.15f, m * 0.55f, 0x55FFFFFF)
        glow(c, wf * 0.10f, hf * 0.95f, m * 0.50f, 0x33FFFFFF)
        val r = Random(theme * 31L + 7L)
        val sp = Paint(Paint.ANTI_ALIAS_FLAG)
        sp.color = Color.WHITE
        repeat(if (theme == 1) 40 else 16) {
            sp.alpha = 80 + r.nextInt(150)
            c.drawCircle(r.nextFloat() * wf, r.nextFloat() * hf, 1f + r.nextFloat() * m * 0.006f, sp)
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val oc = Canvas(out)
        val bp = Paint(Paint.ANTI_ALIAS_FLAG)
        bp.shader = BitmapShader(art, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        oc.drawRoundRect(RectF(0f, 0f, wf, hf), radius, radius, bp)
        if (border > 0f) {
            val st = Paint(Paint.ANTI_ALIAS_FLAG)
            st.style = Paint.Style.STROKE
            st.strokeWidth = border
            st.color = 0x66FFFFFF
            val b = border / 2f
            oc.drawRoundRect(RectF(b, b, wf - b, hf - b), radius, radius, st)
        }
        return out
    }

    private fun glow(c: Canvas, x: Float, y: Float, r: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = RadialGradient(x, y, r, color, color and 0x00FFFFFF, Shader.TileMode.CLAMP)
        c.drawCircle(x, y, r, p)
    }
}
