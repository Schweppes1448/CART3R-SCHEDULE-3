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
        ids.forEach { id ->
            updateOne(context, manager, id)
        }
    }

    companion object {

        fun updateAll(context: Context) {
            try {
                val manager = AppWidgetManager.getInstance(context)

                val ids = manager.getAppWidgetIds(
                    ComponentName(
                        context,
                        ScheduleWidgetReceiver::class.java
                    )
                )

                ids.forEach { id ->
                    updateOne(context, manager, id)
                }
            } catch (_: Exception) {
                // Защита от ошибки обновления виджета
            }
        }

        private fun updateOne(
            context: Context,
            manager: AppWidgetManager,
            id: Int
        ) {
            try {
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
                    "ПН", "ВТ", "СР", "ЧТ",
                    "ПТ", "СБ", "ВС"
                )

                val weekday = dayNames[date.dayOfWeek.value - 1]

                val scheduleDates = listOf(
                    3, 4, 5, 7, 8, 9, 10
                )

                val isScheduleDate =
                    date.year == 2026 &&
                    date.monthValue == 12 &&
                    date.dayOfMonth in scheduleDates

                val lessons = if (isScheduleDate) {
                    ScheduleStore.load(context)
                        .filter { it.day == date.dayOfMonth }
                        .sortedBy {
                            it.startMinutes() ?: 9999
                        }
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
                        "Расписание на сегодня отсутствует"

                    current != null ->
                        "СЕЙЧАС: ИДЁТ ПАРА\n${current.name}"

                    next != null ->
                        "СЕЙЧАС: ПЕРЕРЫВ"

                    lessons.isEmpty() ->
                        "Сегодня занятий нет"

                    else ->
                        "Все занятия на сегодня закончились"
                }

                val nextText = when {
                    !isScheduleDate ->
                        "Расписание на эту дату отсутствует"

                    next != null ->
                        "${next.name}\n\n" +
                        "ВРЕМЯ\n${next.start} — ${next.end}\n\n" +
                        "АУДИТОРИЯ\n${next.room}\n\n" +
                        "ПРЕПОДАВАТЕЛЬ\n${next.teacher}"

                    else ->
                        "Следующих пар нет"
                }

                views.setTextViewText(
                    R.id.widget_date,
                    "$dateLabel • $weekday"
                )

                views.setTextViewText(
                    R.id.widget_current,
                    currentText
                )

                views.setTextViewText(
                    R.id.widget_next,
                    nextText
                )

                manager.updateAppWidget(id, views)

            } catch (e: Exception) {

                try {
                    val errorViews = RemoteViews(
                        context.packageName,
                        R.layout.widget_schedule
                    )

                    errorViews.setTextViewText(
                        R.id.widget_current,
                        "НЕ УДАЛОСЬ ОБНОВИТЬ РАСПИСАНИЕ"
                    )

                    errorViews.setTextViewText(
                        R.id.widget_next,
                        "Открой приложение CART3R SCHEDULE"
                    )

                    manager.updateAppWidget(id, errorViews)

                } catch (_: Exception) {
                    // Не допускаем повторного падения виджета
                }
            }
        }
    }
}