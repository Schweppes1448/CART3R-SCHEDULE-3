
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

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        ids.forEach { updateOne(context, manager, it) }
    }

    companion object {

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, ScheduleWidgetReceiver::class.java)
            )
            ids.forEach { updateOne(context, manager, it) }
        }

        private fun updateOne(
            context: Context,
            manager: AppWidgetManager,
            id: Int
        ) {
            val views = RemoteViews(
                context.packageName,
                R.layout.widget_schedule
            )

            val date = LocalDate.now()
            val time = LocalTime.now()
            val now = time.hour * 60 + time.minute

            val dateLabel = date.format(
                DateTimeFormatter.ofPattern("dd.MM")
            )

            val dayNames = listOf(
                "ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС"
            )

            val weekday = dayNames[date.dayOfWeek.value - 1]

            val isScheduleDate =
                date.year == 2026 &&
                date.monthValue == 12 &&
                date.dayOfMonth in listOf(3, 4, 5, 7, 8, 9, 10)

            val lessons = if (isScheduleDate) {
                ScheduleStore.load(context)
                    .filter { it.day == date.dayOfMonth }
                    .sortedBy { it.startMinutes() ?: 9999 }
            } else {
                emptyList()
            }

            val current = lessons.firstOrNull {
                val start = it.startMinutes()
                val end = it.endMinutes()

                start != null &&
                end != null &&
                now in start until end
            }

            val next = lessons.firstOrNull {
                (it.startMinutes() ?: -1) > now
            }

            val currentText = when {
                !isScheduleDate ->
                    "Расписание на $dateLabel отсутствует"

                current != null ->
                    "СЕЙЧАС\n${current.name}\n" +
                    "${current.start}–${current.end}\n" +
                    "Аудитория: ${current.room}\n" +
                    "Преподаватель: ${current.teacher}"

                next != null ->
                    "СЕЙЧАС: ПЕРЕРЫВ"

                lessons.isEmpty() ->
                    "На сегодня занятий нет"

                else ->
                    "Занятия на сегодня закончились"
            }

            val nextText = when {
                !isScheduleDate ->
                    "Нет занятий на эту дату"

                next != null ->
                    "СЛЕДУЮЩАЯ ПАРА\n" +
                    "${next.name}\n" +
                    "${next.start}–${next.end}\n" +
                    "Аудитория: ${next.room}\n" +
                    "Преподаватель: ${next.teacher}"

                else ->
                    "Следующих пар нет"
            }

            views.setTextViewText(
                R.id.widget_current,
                "$dateLabel • $weekday\n$currentText"
            )

            views.setTextViewText(
                R.id.widget_next,
                nextText
            )

            manager.updateAppWidget(id, views)
        }
    }
}
