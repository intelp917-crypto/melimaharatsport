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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.JalaliDateField
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.components.StatCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import ir.ac.nmk.tarbiatbadani.ui.theme.SportRed
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.AttendanceSessionViewModel
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.SessionState

@Composable
fun HomeScreen(
    coachName: String,
    onOpenSettings: () -> Unit,
    onOpenGroups: () -> Unit,
    onOpenExam: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenHistory: () -> Unit,
    viewModel: AttendanceSessionViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var reasonTarget by remember { mutableStateOf<Long?>(null) }
    var confirmDelete by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar("حضور و غیاب") {
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "تنظیمات")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.loading) {
            LoadingBox()
            return@Scaffold
        }
        if (state.groups.isEmpty()) {
            Column(Modifier.padding(padding).fillMaxSize()) {
                EmptyState(
                    Icons.Default.Groups, "هنوز کلاسی نساخته‌اید",
                    "ابتدا یک کلاس بسازید و دانش‌آموزان را به آن اضافه کنید.",
                )
                TextButton(
                    onClick = onOpenGroups,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("ساخت کلاس") }
            }
            return@Scaffold
        }

        LazyColumn(
            Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary,
                                ),
                            ),
                            RoundedCornerShape(24.dp),
                        )
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                ) {
                    Text(
                        "سلام ${coachName.ifBlank { "مربی" }}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        JalaliDate.pretty(JalaliDate.today()) +
                            if (state.className.isNotBlank()) " • ${state.className}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "همه از پیش حاضرند؛ فقط استثناها را لمس کن",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
                                RoundedCornerShape(20.dp),
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            item {
                ChoiceChips(
                    options = state.groups.map { it.name },
                    selected = state.groups.firstOrNull { it.id == state.selectedGroupId }?.name,
                    onSelect = { name ->
                        state.groups.firstOrNull { it.name == name }?.let { viewModel.selectGroup(it.id) }
                    },
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("حاضر", "${state.presentCount}", "نفر", Modifier.weight(1f), SportGreen)
                    StatCard("غایب", "${state.absentCount}", "نفر", Modifier.weight(1f), SportRed)
                    StatCard("مشارکت ماه", "${state.monthPercent}", "٪", Modifier.weight(1f), SportOrange)
                }
            }

            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        JalaliDateField(
                            label = "تاریخ جلسه (شمسی)",
                            value = state.date,
                            onValueChange = viewModel::setDate,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.size(8.dp))
                        TextButton(onClick = { viewModel.setDate(JalaliDate.today()) }) {
                            Text("امروز")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = {
                            if (state.total == 0) 0f
                            else (state.presentCount + state.lateCount).toFloat() / state.total
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = SportGreenMid,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (state.savedForDate) {
                            "این جلسه قبلاً ثبت شده است؛ با ذخیره‌ی دوباره به‌روزرسانی می‌شود."
                        } else {
                            "همه‌ی دانش‌آموزان از پیش «حاضر» هستند. کافی است استثناها را لمس کنید."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(onClick = viewModel::refresh, modifier = Modifier.weight(1f)) {
                        Text("بازخوانی")
                    }
                    TextButton(onClick = onOpenHistory) { Text("تاریخچه") }
                    TextButton(onClick = onOpenExam) { Text("آزمون") }
                }
            }

            items(state.members, key = { it.profile.id }) { member ->
                MemberRow(
                    name = member.profile.fullName,
                    status = member.status,
                    reason = member.reason,
                    onClick = { viewModel.cycle(member.profile.id) },
                    onReason = { reasonTarget = member.profile.id },
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                SaveBar(
                    state = state,
                    onSave = viewModel::save,
                )
            }

            if (state.sessions.isNotEmpty()) {
                item {
                    SectionCard(title = "جلسات قبلی این کلاس") {
                        state.sessions.forEach { session ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Default.History, contentDescription = null,
                                    tint = SportGreenMid, modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.size(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        JalaliDate.pretty(session.date),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        "حاضر ${session.present} • تأخیر ${session.late} • " +
                                            "موجه ${session.excused} • غایب ${session.absent}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { confirmDelete = session.date }) {
                                    Icon(
                                        Icons.Default.Delete, contentDescription = "حذف جلسه",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                TextButton(onClick = onOpenReports, modifier = Modifier.fillMaxWidth()) {
                    Text("گزارش ماهانه و کارنامه‌ی کلاس", color = SportGreen)
                }
            }
        }
    }

    reasonTarget?.let { profileId ->
        val member = state.members.firstOrNull { it.profile.id == profileId }
        var reason by remember(profileId) { mutableStateOf(member?.reason ?: "") }
        AlertDialog(
            onDismissRequest = { reasonTarget = null },
            title = { Text("علت غیبت") },
            text = {
                Column {
                    Text(
                        member?.profile?.fullName ?: "",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("توضیح / علت") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setReason(profileId, reason)
                    reasonTarget = null
                }) { Text("ثبت") }
            },
            dismissButton = {
                TextButton(onClick = { reasonTarget = null }) { Text("انصراف") }
            },
        )
    }

    confirmDelete?.let { date ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("حذف جلسه") },
            text = { Text("همه‌ی رکوردهای حضور تاریخ ${JalaliDate.pretty(date)} حذف شود؟") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteSession(date)
                    confirmDelete = null
                }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) { Text("انصراف") }
            },
        )
    }
}

@Composable
private fun SaveBar(state: SessionState, onSave: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.TaskAlt, contentDescription = null,
                tint = if (state.savedForDate) SportGreen else SportOrange,
            )
            Spacer(Modifier.size(8.dp))
            Text(
                if (state.savedForDate) "ثبت‌شده — قابل ویرایش" else "ثبت جلسه‌ی امروز",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            Text(
                "${state.presentCount + state.lateCount}/${state.total}",
                style = MaterialTheme.typography.titleSmall,
                color = SportGreen,
            )
        }
        Spacer(Modifier.height(10.dp))
        androidx.compose.material3.Button(
            onClick = onSave,
            enabled = !state.saving && state.members.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text(if (state.saving) "در حال ذخیره…" else "ثبت جلسه")
        }
    }
}

@Composable
private fun MemberRow(
    name: String,
    status: AttendanceStatus,
    reason: String,
    onClick: () -> Unit,
    onReason: () -> Unit,
) {
    val (bg, fg) = when (status) {
        AttendanceStatus.PRESENT ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        AttendanceStatus.LATE ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        AttendanceStatus.EXCUSED ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        AttendanceStatus.ABSENT ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(42.dp)
                .background(SportMint, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                name.take(1),
                style = MaterialTheme.typography.titleSmall,
                color = SportGreen,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleSmall)
            if (reason.isNotBlank()) {
                Text(
                    "علت: $reason",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Box(
            Modifier
                .background(bg, RoundedCornerShape(20.dp))
                .clickable {
                    if (status == AttendanceStatus.EXCUSED || status == AttendanceStatus.ABSENT) {
                        onReason()
                    } else {
                        onClick()
                    }
                }
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                status.label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
