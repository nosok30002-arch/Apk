package com.cookie.schedule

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

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(ctx, mgr, it) }
    }

    override fun onAppWidgetOptionsChanged(
        ctx: Context, mgr: AppWidgetManager, id: Int, newOptions: Bundle
    ) {
        update(ctx, mgr, id)
    }

    companion object {
        private val LINES = intArrayOf(R.id.l1, R.id.l2, R.id.l3, R.id.l4, R.id.l5, R.id.l6)

        fun refreshAll(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, CookieWidget::class.java))
            ids.forEach { update(ctx, mgr, it) }
        }

        fun update(ctx: Context, mgr: AppWidgetManager, id: Int) {
            val o = mgr.getAppWidgetOptions(id)
            val w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110)
            val h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
            val t = Store.getInt(ctx, "theme", 0).coerceIn(0, 3)
            val alpha = Store.getInt(ctx, "alpha", 100)
            val size = Store.getInt(ctx, "size", 12)
            val mode = Store.getInt(ctx, "mode", 0).coerceIn(0, 2)
            val fg = Store.FG[t]

            val rv = RemoteViews(ctx.packageName, R.layout.widget)
            rv.setInt(R.id.bg, "setColorFilter", Store.BG[t])
            rv.setInt(R.id.bg, "setImageAlpha", alpha * 255 / 100)
            rv.setTextColor(R.id.title, fg)
            rv.setTextColor(R.id.cat, fg)
            rv.setViewVisibility(R.id.cat, if (w >= 100) View.VISIBLE else View.GONE)

            val n = ((h - 52) / (size + 6)).coerceIn(0, LINES.size)
            val ev = Store.upcoming(ctx, Store.DAYS[mode])
            LINES.forEachIndexed { i, lid ->
                val e = ev.getOrNull(i)
                val txt = when {
                    i >= n -> ""
                    e != null -> {
                        val day = if (mode > 0) e.date.substring(8) + "." + e.date.substring(5, 7) + " " else ""
                        val ic = if (w >= 180) e.icon + " " else ""
                        day + e.time + " " + ic + e.title
                    }
                    i == 0 -> "Пока пусто 🍪"
                    else -> ""
                }
                rv.setTextViewText(lid, txt)
                rv.setTextColor(lid, fg)
                rv.setTextViewTextSize(lid, TypedValue.COMPLEX_UNIT_SP, size.toFloat())
                rv.setViewVisibility(lid, if (txt.isEmpty()) View.GONE else View.VISIBLE)
            }

            val pi = PendingIntent.getActivity(
                ctx, 0, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            rv.setOnClickPendingIntent(R.id.root, pi)
            mgr.updateAppWidget(id, rv)
        }
    }
}
