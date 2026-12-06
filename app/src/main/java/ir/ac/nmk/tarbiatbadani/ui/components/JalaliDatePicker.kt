package ir.ac.nmk.tarbiatbadani.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import java.util.Calendar

/** روزهای ماه شمسی؛ اسفند در سال کبیسه ۳۰ روز است. */
private fun daysInMonth(year: Int, month: Int): Int =
    (jalaliDayNumber(if (month == 12) year + 1 else year, if (month == 12) 1 else month + 1, 1) -
        jalaliDayNumber(year, month, 1)).toInt().coerceIn(29, 31)

private fun gregorianDayNumber(gy: Int, gm: Int, gd: Int): Long {
    var y = gy
    var m = gm
    if (m <= 2) {
        y -= 1
        m += 12
    }
    val a = y / 100
    val b = 2 - a + a / 4
    return (365.25 * (y + 4716)).toLong() + (30.6001 * (m + 1)).toLong() + gd + b - 1524
}

private fun jalaliDayNumber(jy: Int, jm: Int, jd: Int): Long {
    val g = JalaliDate.jalaliToGregorian(jy, jm, jd)
    return gregorianDayNumber(g.first, g.second, g.third)
}

/** ۰ = شنبه … ۶ = جمعه */
private fun weekdayOfFirstDay(year: Int, month: Int): Int {
    val g = JalaliDate.jalaliToGregorian(year, month, 1)
    val calendar = Calendar.getInstance()
    calendar.set(g.first, g.second - 1, g.third)
    return calendar.get(Calendar.DAY_OF_WEEK) % 7
}

/**
 * فیلد تاریخ شمسی: مقدار به‌صورت ۱۴۰۳/۰۵/۱۲ نمایش داده می‌شود
 * و با لمس، تقویم کامل جلالی باز می‌شود.
 */
@Composable
fun JalaliDateField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }

    Column(modifier.fillMaxWidth()) {
        Box {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                label = { Text(label) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                trailingIcon = {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = "انتخاب از تقویم",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                isError = error != null,
                modifier = Modifier.fillMaxWidth(),
            )
            // لایهٔ لمس روی فیلد تا هر جای آن تقویم را باز کند
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled) { open = true },
            )
        }
        if (error != null) {
            Text(
                error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp),
            )
        }
    }

    if (open) {
        JalaliDatePickerDialog(
            initial = value,
            onDismiss = { open = false },
            onConfirm = {
                onValueChange(it)
                open = false
            },
        )
    }
}

@Composable
fun JalaliDatePickerDialog(
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val today = JalaliDate.parse(JalaliDate.today())
    val parsed = JalaliDate.parse(initial) ?: today
    var year by remember { mutableIntStateOf(parsed?.first ?: 1403) }
    var month by remember { mutableIntStateOf(parsed?.second ?: 1) }
    var day by remember { mutableIntStateOf(parsed?.third ?: 1) }
    var yearText by remember { mutableStateOf(year.toString()) }

    fun setYear(value: Int) {
        year = value.coerceIn(1300, 1450)
        yearText = year.toString()
        day = day.coerceAtMost(daysInMonth(year, month))
    }

    fun stepMonth(offset: Int) {
        var m = month + offset
        var y = year
        if (m < 1) {
            m = 12
            y -= 1
        } else if (m > 12) {
            m = 1
            y += 1
        }
        year = y.coerceIn(1300, 1450)
        yearText = year.toString()
        month = m
        day = day.coerceAtMost(daysInMonth(year, month))
    }

    val days = daysInMonth(year, month)
    val offset = weekdayOfFirstDay(year, month)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب تاریخ شمسی") },
        text = {
            Column(
                Modifier
                    .heightIn(max = 520.dp)
                    .fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { stepMonth(-1) }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "ماه قبل")
                    }
                    Text(
                        "${JalaliDate.monthName(month)} $year",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { stepMonth(1) }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "ماه بعد")
                    }
                }
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((1..12).toList()) { m ->
                        val selected = m == month
                        Text(
                            JalaliDate.monthName(m),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(20.dp),
                                )
                                .clickable {
                                    month = m
                                    day = day.coerceAtMost(daysInMonth(year, month))
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth()) {
                    listOf("ش", "ی", "د", "س", "چ", "پ", "ج").forEach { label ->
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(232.dp),
                ) {
                    items(offset) { Spacer(Modifier.size(36.dp)) }
                    items((1..days).toList()) { d ->
                        val selected = d == day
                        val isToday = today != null && today.first == year &&
                            today.second == month && today.third == d
                        Box(
                            Modifier
                                .padding(2.dp)
                                .size(36.dp)
                                .then(
                                    if (isToday && !selected) {
                                        Modifier.border(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                            CircleShape,
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary else
                                        MaterialTheme.colorScheme.surface,
                                    CircleShape,
                                )
                                .clickable { day = d },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                d.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { input ->
                            val digits = input.filter(Char::isDigit).take(4)
                            yearText = digits
                            // فقط سال کامل و معتبر را اعمال کن تا تایپ رقم‌به‌رقم ممکن بماند
                            digits.toIntOrNull()
                                ?.takeIf { it in 1300..1450 }
                                ?.let { setYear(it) }
                        },
                        label = { Text("سال") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.width(110.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            JalaliDate.pretty(JalaliDate.format(year, month, day)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "میلادی: ${JalaliDate.prettyGregorian(JalaliDate.format(year, month, day))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(JalaliDate.format(year, month, day)) }) {
                Text("ثبت تاریخ")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    val now = JalaliDate.parse(JalaliDate.today())
                    if (now != null) {
                        setYear(now.first)
                        month = now.second
                        day = now.third
                    }
                }) { Text("امروز") }
                TextButton(onClick = onDismiss) { Text("انصراف") }
            }
        },
    )
}
