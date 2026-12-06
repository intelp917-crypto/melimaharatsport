package ir.ac.nmk.tarbiatbadani.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.ac.nmk.tarbiatbadani.domain.model.TestType
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import kotlinx.coroutines.delay

/**
 * تایمر آزمون: کرنومتر برای آزمون‌های زمان‌دار و شمارش معکوس ۶۰ ثانیه‌ای
 * برای دراز و نشست. در پایان با ویبره اطلاع می‌دهد و کاملاً آفلاین است.
 */
@Composable
fun TestTimerDialog(type: TestType?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val title = type?.title ?: "آزمون آزاد"
    val unit = type?.unit ?: "—"
    val methodology = type?.methodology ?: "تایمر آزاد برای هر آزمونی که خودت تعریف کرده‌ای."
    val defaultCountdown = when (type) {
        TestType.SIT_UP -> 60
        TestType.BALANCE_STORK -> 60
        else -> 0
    }
    var elapsed by remember { mutableLongStateOf(0L) }
    var running by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(defaultCountdown) }
    var target by remember { mutableLongStateOf(if (defaultCountdown > 0) defaultCountdown * 1000L else 0L) }

    LaunchedEffect(running) {
        while (running) {
            delay(100)
            elapsed += 100
            if (target > 0 && elapsed >= target) {
                running = false
                vibrate(context)
            }
        }
    }

    val shown = if (target > 0) {
        val remaining = (target - elapsed).coerceAtLeast(0)
        remaining / 1000.0
    } else {
        elapsed / 1000.0
    }
    val tenths = ((shown * 10).toLong() % 10)
    val seconds = shown.toInt()
    val text = "%02d:%02d.%d".format(seconds / 60, seconds % 60, tenths)

    AlertDialog(
        onDismissRequest = {
            running = false
            onDismiss()
        },
        title = { Text("تایمر — $title") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(18.dp))
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        if (target > 0) "شمارش معکوس" else "کرنومتر",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 30, 60, 90).forEach { preset ->
                        TextButton(onClick = {
                            running = false
                            elapsed = 0
                            target = preset * 1000L
                            countdown = preset
                        }) {
                            Text(
                                if (preset == 0) "کرنومتر" else "$preset ث",
                                color = if ((preset == 0 && target == 0L) ||
                                    (preset > 0 && target == preset * 1000L)
                                ) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
                Text(
                    "واحد: $unit • روش: ${methodology.take(70)}…",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = {
                    running = !running
                }) {
                    Text(if (running) "توقف" else "شروع", color = MaterialTheme.colorScheme.primary)
                }
                TextButton(onClick = {
                    running = false
                    elapsed = 0
                }) { Text("صفر", color = MaterialTheme.colorScheme.tertiary) }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                running = false
                onDismiss()
            }) { Text("بستن") }
        },
    )
}

private fun vibrate(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(700, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(700)
    }
}
