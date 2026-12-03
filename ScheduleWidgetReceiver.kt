package ru.cart3r.schedule

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class ScheduleWidgetReceiver : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ScheduleWidgetReceiver::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            val today = LocalDate.now().dayOfWeek.value - 1
            val now = LocalTime.now().hour * 60 + LocalTime.now().minute
            val lessons = ScheduleStore.load(context).filter { it.day == today }.sortedBy { it.startMinutes() ?: 9999 }
            val current = lessons.firstOrNull {
                val s = it.startMinutes(); val e = it.endMinutes()
                s != null && e != null && now in s until e
            }
            val next = lessons.firstOrNull { (it.startMinutes() ?: -1) > now }
            val currentText = when {
                current != null -> "Сейчас: ${current.name}\n${current.start}–${current.end} • ауд. ${current.room}"
                next != null -> "Сейчас перерыв"
                lessons.isEmpty() -> "На сегодня занятий нет"
                else -> "Занятия на сегодня закончились"
            }
            val nextText = if (next != null) "Далее: ${next.start} • ${next.name}" else "Следующих пар нет"
            views.setTextViewText(R.id.widget_current, currentText)
            views.setTextViewText(R.id.widget_next, nextText)
            manager.updateAppWidget(id, views)
        }
    }
}
