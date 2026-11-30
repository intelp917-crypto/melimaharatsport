package ir.ac.nmk.tarbiatbadani.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import ir.ac.nmk.tarbiatbadani.ui.theme.SportRed
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.AttendanceViewModel

@Composable
fun AttendanceScreen(
    groupId: Long,
    onBack: () -> Unit,
    viewModel: AttendanceViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var reasonTarget by remember { mutableStateOf<Pair<Long, AttendanceStatus>?>(null) }
    var performanceTarget by remember { mutableStateOf<ProfileEntity?>(null) }

    LaunchedEffect(groupId) { viewModel.load(groupId) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar(state.group?.name ?: "حضور و غیاب", onBack) },
    ) { padding ->
        if (state.loading) {
            LoadingBox()
            return@Scaffold
        }
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = state.date,
                            onValueChange = { viewModel.setDate(it) },
                            label = { Text("تاریخ جلسه (شمسی)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.size(8.dp))
                        TextButton(onClick = { viewModel.setDate(JalaliDate.today()) }) {
                            Text("امروز")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "مشارکت ماه اخیر: ${state.monthlyPercent}٪",
                            style = MaterialTheme.typography.labelMedium,
                            color = SportGreen,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { state.monthlyPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = SportGreenMid,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "درصد مشارکت بر اساس حضور و تأخیر در جلسات یک ماه اخیر محاسبه می‌شود.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.members.isEmpty()) {
                EmptyState(
                    Icons.Default.Star, "عضوی در این گروه نیست",
                    "ابتدا از بخش ورزشکاران، افراد را به این گروه منتسب کنید.",
                )
                return@Scaffold
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.members, key = { it.id }) { member ->
                    val record = state.records.firstOrNull { it.profileId == member.id }
                    val stats = viewModel.memberStats(member.id)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(member.fullName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "حاضر ${stats.first} • تأخیر ${stats.second} • غیبت ${stats.third}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (record?.performanceScore != null && record.performanceScore > 0) {
                                Text(
                                    "امتیاز ${record.performanceScore}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SportOrange,
                                )
                            }
                            IconButton(onClick = { performanceTarget = member }) {
                                Icon(
                                    Icons.Default.Star, contentDescription = "ثبت عملکرد",
                                    tint = SportOrange,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AttendanceStatus.entries.forEach { status ->
                                val selected = record?.status == status
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .background(
                                            if (selected) statusColor(status)
                                            else MaterialTheme.colorScheme.surfaceVariant,
                                            RoundedCornerShape(10.dp),
                                        )
                                        .clickable {
                                            if (status == AttendanceStatus.EXCUSED ||
                                                status == AttendanceStatus.ABSENT
                                            ) {
                                                reasonTarget = member.id to status
                                            } else {
                                                viewModel.mark(member.id, status)
                                            }
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        status.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) Color.White
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (selected) FontWeight.Bold
                                        else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                        if (record != null && record.reason.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "علت: ${record.reason}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }

    reasonTarget?.let { (profileId, status) ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reasonTarget = null },
            title = { Text(status.label) },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("علت غیبت / توضیح") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.mark(profileId, status, reason)
                    reasonTarget = null
                }) { Text("ثبت") }
            },
            dismissButton = {
                TextButton(onClick = { reasonTarget = null }) { Text("انصراف") }
            },
        )
    }

    performanceTarget?.let { member ->
        var score by remember { mutableStateOf("15") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { performanceTarget = null },
            title = { Text("عملکرد ${member.fullName}") },
            text = {
                Column {
                    OutlinedTextField(
                        value = score,
                        onValueChange = { score = it.filter(Char::isDigit) },
                        label = { Text("امتیاز (۰ تا ۲۰)") },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("یادداشت عملکرد") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.savePerformance(
                        member.id, (score.toIntOrNull() ?: 0).coerceIn(0, 20), note,
                    )
                    performanceTarget = null
                }) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = { performanceTarget = null }) { Text("انصراف") }
            },
        )
    }
}

private fun statusColor(status: AttendanceStatus): Color = when (status) {
    AttendanceStatus.PRESENT -> SportGreenMid
    AttendanceStatus.LATE -> SportOrange
    AttendanceStatus.EXCUSED -> Color(0xFF2C7DA0)
    AttendanceStatus.ABSENT -> SportRed
}
