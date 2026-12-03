package ru.cart3r.schedule

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Cart3rApp() }
    }
}

private val bg = Color(0xFF0B0D18)
private val panel = Color(0xFF191C30)
private val violet = Color(0xFF9B8CFF)
private val muted = Color(0xFFB5B7CC)

@Composable
fun Cart3rApp() {
    val context = LocalContext.current
    var lessons by remember { mutableStateOf(ScheduleStore.load(context).toList()) }
    var selectedDay by remember { mutableIntStateOf(LocalDate.now().dayOfWeek.value - 1) }
    var showAdd by remember { mutableStateOf(false) }
    var showWidgetHelp by remember { mutableStateOf(false) }
    val todayLessons = lessons.filter { it.day == selectedDay }.sortedBy { it.startMinutes() ?: 9999 }
    val now = LocalTime.now().hour * 60 + LocalTime.now().minute
    val current = todayLessons.firstOrNull { l -> val s=l.startMinutes(); val e=l.endMinutes(); s != null && e != null && now in s until e }
    val next = todayLessons.firstOrNull { (it.startMinutes() ?: -1) > now }

    MaterialTheme(colorScheme = darkColorScheme(
        background = bg, surface = panel, primary = violet, onBackground = Color.White,
        onSurface = Color.White, secondary = muted
    )) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF20223A), bg, Color(0xFF080910))))) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("CART3R", color = violet, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                        Text("РАСПИСАНИЕ", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("3.0", color = muted, fontSize = 14.sp)
                }
                Spacer(Modifier.height(18.dp))
                GlassCard {
                    Text("СЕГОДНЯ • ${LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))}", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        when {
                            selectedDay != LocalDate.now().dayOfWeek.value - 1 -> dayNames[selectedDay]
                            current != null -> "Сейчас идёт пара"
                            next != null -> "Следующая пара скоро"
                            todayLessons.isEmpty() -> "Свободный день"
                            else -> "Занятия закончились"
                        },
                        color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        when {
                            current != null -> "${current.start}–${current.end}  •  ${current.name}"
                            next != null -> "Далее в ${next.start}: ${next.name}"
                            todayLessons.isEmpty() -> "Добавь занятия через кнопку ниже"
                            else -> "На выбранный день больше пар нет"
                        }, color = muted, fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("ДНИ НЕДЕЛИ", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Пн","Вт","Ср","Чт","Пт","Сб","Вс").forEachIndexed { index, label ->
                        val chosen = selectedDay == index
                        Surface(
                            onClick = { selectedDay = index },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(13.dp),
                            color = if (chosen) violet.copy(alpha = .28f) else Color.White.copy(alpha = .06f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (chosen) violet else Color.White.copy(alpha = .08f))
                        ) {
                            Box(Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                Text(label, color = if (chosen) Color.White else muted, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Все пары", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${todayLessons.size} занятий", color = muted, fontSize = 12.sp)
                }
                Spacer(Modifier.height(9.dp))
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                    items(todayLessons) { lesson ->
                        val active = lesson == current
                        GlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.width(82.dp)) {
                                    Text(lesson.start, color = if (active) violet else Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text(lesson.end, color = muted, fontSize = 12.sp)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(lesson.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Spacer(Modifier.height(5.dp))
                                    Text("${lesson.kind}  •  ауд. ${lesson.room}", color = muted, fontSize = 11.sp)
                                    Text(lesson.teacher, color = Color(0xFFAAA2E8), fontSize = 11.sp)
                                }
                                if (active) Text("●", color = Color(0xFF8EE6C0), fontSize = 14.sp)
                            }
                        }
                    }
                    if (todayLessons.isEmpty()) {
                        item {
                            GlassCard {
                                Text("На этот день расписание пока не добавлено.", color = muted, fontSize = 14.sp)
                                Text("Нажми «Добавить пару», чтобы заполнить его.", color = muted, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Button(onClick = { showAdd = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = violet), shape = RoundedCornerShape(15.dp)) {
                        Text("＋ Добавить пару", color = Color(0xFF101020), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { showWidgetHelp = true }, shape = RoundedCornerShape(15.dp)) {
                        Text("Виджет")
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddLessonDialog(
            day = selectedDay,
            onDismiss = { showAdd = false },
            onSave = { lesson ->
                val updated = lessons.toMutableList().apply { add(lesson) }
                lessons = updated
                ScheduleStore.save(context, updated)
                showAdd = false
            }
        )
    }
    if (showWidgetHelp) {
        AlertDialog(
            onDismissRequest = { showWidgetHelp = false },
            title = { Text("Как добавить виджет") },
            text = { Text("Зажми пустое место на главном экране телефона → Виджеты → CART3R — Расписание → удерживай виджет и перетащи на экран. Обновление выполняется автоматически; Android может ограничивать частоту обновления.") },
            confirmButton = { TextButton(onClick = { showWidgetHelp = false }) { Text("Понятно") } }
        )
    }
}

@Composable
private fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(Brush.linearGradient(listOf(Color(0xCC282B48), Color(0xAA171A2C))), RoundedCornerShape(22.dp))
            .border(1.dp, Color.White.copy(alpha = .10f), RoundedCornerShape(22.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun AddLessonDialog(day: Int, onDismiss: () -> Unit, onSave: (Lesson) -> Unit) {
    var start by remember { mutableStateOf("09:00") }
    var end by remember { mutableStateOf("10:30") }
    var name by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("Лекция") }
    var teacher by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить пару") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Название предмета") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(start, { start = it }, label = { Text("Начало ЧЧ:ММ") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(end, { end = it }, label = { Text("Конец ЧЧ:ММ") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(teacher, { teacher = it }, label = { Text("Преподаватель") }, singleLine = true)
                OutlinedTextField(room, { room = it }, label = { Text("Аудитория") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(selected = kind == "Лекция", onClick = { kind = "Лекция" }, label = { Text("Лекция") })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(selected = kind == "Практика", onClick = { kind = "Практика" }, label = { Text("Практика") })
                }
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank() || toMinutes(start) == null || toMinutes(end) == null || toMinutes(end)!! <= toMinutes(start)!!) {
                    error = "Проверь название и время в формате ЧЧ:ММ"
                } else onSave(Lesson(day, start, end, name.trim(), kind, teacher.ifBlank { "Не указан" }, room.ifBlank { "Не указана" }))
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
