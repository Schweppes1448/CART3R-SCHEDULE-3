package ru.cart3r.schedule

data class Lesson(
    val day: Int,
    val start: String,
    val end: String,
    val name: String,
    val kind: String,
    val teacher: String,
    val room: String
) {
    fun startMinutes(): Int? = toMinutes(start)
    fun endMinutes(): Int? = toMinutes(end)
}

fun toMinutes(value: String): Int? {
    val p = value.split(":")
    if (p.size != 2) return null
    val h = p[0].toIntOrNull() ?: return null
    val m = p[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}

val dayNames = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
