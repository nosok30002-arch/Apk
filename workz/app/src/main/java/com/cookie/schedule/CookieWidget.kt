package com.cookie.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews

class CookieWidget : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == TICK) refreshAll(context)
    }

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(ctx, mgr, it) }
        schedule(ctx)
    }

    override fun onAppWidgetOptionsChanged(
        ctx: Context, mgr: AppWidgetManager, id: Int, newOptions: Bundle
    ) {
        update(ctx, mgr, id)
    }

    companion object {
        const val TICK = "com.cookie.schedule.TICK"
        private val LINES = intArrayOf(R.id.l1, R.id.l2, R.id.l3, R.id.l4, R.id.l5)
        private val TEXTS = intArrayOf(R.id.head, R.id.main, R.id.sub) + LINES
        private val LAYOUTS = intArrayOf(R.layout.widget, R.layout.widget_f1, R.layout.widget_f2, R.layout.widget_f3)

        fun refreshAll(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, CookieWidget::class.java))
            ids.forEach { update(ctx, mgr, it) }
            schedule(ctx)
        }

        fun schedule(ctx: Context) {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pi = PendingIntent.getBroadcast(
                ctx, 1, Intent(ctx, CookieWidget::class.java).setAction(TICK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            am.setAndAllowWhileIdle(AlarmManager.RTC, Store.nextTick(ctx), pi)
        }

        fun update(ctx: Context, mgr: AppWidgetManager, id: Int) {
            val o = mgr.getAppWidgetOptions(id)
            val w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110)
            val h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
            val theme = Store.getInt(ctx, "theme", 0)
            val alpha = Store.getInt(ctx, "alpha", 100)
            val size = Store.getInt(ctx, "size", 18)
            val catOn = Store.getInt(ctx, "cat", 1) == 1
            val restOn = Store.getInt(ctx, "rest", 1) == 1
            val font = Store.getInt(ctx, "font", 0).coerceIn(0, 3)
            val tcol = Store.TCOL[Store.getInt(ctx, "tcol", 0).coerceIn(0, 3)]
            val radius = Store.getInt(ctx, "radius", 20)
            val border = Store.getInt(ctx, "border", 1)
            val d = ctx.resources.displayMetrics.density

            val rv = RemoteViews(ctx.packageName, LAYOUTS[font])

            var wp = (w * d).toInt().coerceAtLeast(100)
            var hp = (h * d).toInt().coerceAtLeast(100)
            var f = 1f
            val m = maxOf(wp, hp)
            if (m > 640) {
                f = 640f / m
                wp = (wp * f).toInt()
                hp = (hp * f).toInt()
            }
            rv.setImageViewBitmap(R.id.bg, Bg.make(wp, hp, theme, radius * d * f, border * d * f))
            rv.setInt(R.id.bg, "setImageAlpha", alpha * 255 / 100)

            val st = Store.state(ctx)
            val showHead = h >= 70
            val showSub = h >= 60
            rv.setTextViewText(R.id.head, st.head)
            rv.setViewVisibility(R.id.head, if (showHead) View.VISIBLE else View.GONE)
            rv.setTextViewText(R.id.main, st.main)
            rv.setTextViewTextSize(R.id.main, TypedValue.COMPLEX_UNIT_SP, size.toFloat())
            rv.setTextViewText(R.id.sub, st.sub)
            rv.setViewVisibility(R.id.sub, if (showSub) View.VISIBLE else View.GONE)
            TEXTS.forEach { rv.setTextColor(it, tcol) }

            val rem = h - 24 - (size + 8) - (if (showHead) 16 else 0) - (if (showSub) 16 else 0)
            val n = if (restOn) (rem / 18).coerceIn(0, LINES.size) else 0
            LINES.forEachIndexed { i, lid ->
                val t = if (i < n) st.rest.getOrNull(i) else null
                rv.setTextViewText(lid, t ?: "")
                rv.setViewVisibility(lid, if (t == null) View.GONE else View.VISIBLE)
            }

            val showCat = catOn && w >= 160 && h >= 110
            rv.setViewVisibility(R.id.catImg, if (showCat) View.VISIBLE else View.GONE)
            val pad = (12 * d).toInt()
            rv.setViewPadding(R.id.col, pad, pad, if (showCat) (74 * d).toInt() else pad, pad)

            val pi = PendingIntent.getActivity(
                ctx, 0, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            rv.setOnClickPendingIntent(R.id.root, pi)
            mgr.updateAppWidget(id, rv)
        }
    }
}
