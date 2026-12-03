package ru.cart3r.schedule

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object ScheduleStore {
    private const val PREFS = "cart3r_schedule"
    private const val KEY = "lessons"

    fun load(context: Context): MutableList<Lesson> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        if (raw == null) {
            val initial = mutableListOf(
                Lesson(3, "09:00", "10:30", "Правовое и документационное обеспечение в туризме и гостеприимстве", "Лекция", "Филиппова Вера Петровна", "233"),
                Lesson(3, "10:50", "12:20", "Основы организации и создания кооперативного бизнеса", "Лекция", "Тимофеев Станислав Васильевич", "311"),
                Lesson(3, "12:40", "14:10", "Основы финансовой грамотности", "Лекция", "Чекмарева Ксения Александровна", "408"),
                Lesson(3, "Время уточняется", "Время уточняется", "Основы бережливого производства", "Практика", "Варламова Ольга Николаевна", "Не указана")
            )
            save(context, initial)
            return initial
        }
        val arr = JSONArray(raw)
        val result = mutableListOf<Lesson>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(Lesson(o.optInt("day"), o.optString("start"), o.optString("end"), o.optString("name"), o.optString("kind"), o.optString("teacher"), o.optString("room")))
        }
        return result
    }

    fun save(context: Context, lessons: List<Lesson>) {
        val arr = JSONArray()
        lessons.forEach {
            arr.put(JSONObject().put("day", it.day).put("start", it.start).put("end", it.end)
                .put("name", it.name).put("kind", it.kind).put("teacher", it.teacher).put("room", it.room))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
        ScheduleWidgetReceiver.updateAll(context)
    }
}
