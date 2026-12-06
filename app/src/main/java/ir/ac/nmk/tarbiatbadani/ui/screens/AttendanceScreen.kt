package ir.ac.nmk.tarbiatbadani.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.AttendanceSessionViewModel

@Composable
fun AttendanceScreen(
    onBack: () -> Unit,
    viewModel: AttendanceSessionViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var confirmDelete by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("تاریخچه‌ی حضور و غیاب", onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.loading) {
            LoadingBox()
            return@Scaffold
        }
        Column(Modifier.padding(padding).fillMaxSize()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                ChoiceChips(
                    options = state.groups.map { it.name },
                    selected = state.groups.firstOrNull { it.id == state.selectedGroupId }?.name,
                    onSelect = { name ->
                        state.groups.firstOrNull { it.name == name }?.let { viewModel.selectGroup(it.id) }
                    },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "جلسه‌های ثبت‌شده‌ی این کلاس: ${state.sessions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (state.sessions.isEmpty()) {
                EmptyState(
                    Icons.Default.History, "جلسه‌ای ثبت نشده",
                    "از تب حضور و غیاب، جلسه‌ی امروز را ثبت کنید.",
                )
                return@Scaffold
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.sessions, key = { it.date }) { session ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                            .clickable { viewModel.showDetail(session.date) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            Modifier
                                .size(52.dp)
                                .background(SportMint, RoundedCornerShape(14.dp)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                session.date.takeLast(2),
                                style = MaterialTheme.typography.titleMedium,
                                color = SportGreen,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                JalaliDate.pretty(session.date).split(" ").getOrNull(1) ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = SportGreen,
                            )
                        }
                        Spacer(Modifier.size(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                JalaliDate.pretty(session.date),
                                style = MaterialTheme.typography.titleSmall,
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
                                Icons.Default.Delete, contentDescription = "حذف",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }

    val detailDate = state.detailDate
    if (detailDate != null) {
        AlertDialog(
            onDismissRequest = viewModel::closeDetail,
            title = { Text("جلسه‌ی ${JalaliDate.pretty(detailDate)}") },
            text = {
                Column {
                    state.detailRecords.forEach { record ->
                        val profile = state.members.firstOrNull { it.profile.id == record.profileId }
                        val name = profile?.profile?.fullName
                            ?: state.members.firstOrNull {
                                it.profile.id == record.profileId
                            }?.profile?.fullName
                            ?: "دانش‌آموز ${record.profileId}"
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                name,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                record.status.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = when (record.status) {
                                    AttendanceStatus.PRESENT -> SportGreenMid
                                    AttendanceStatus.ABSENT -> MaterialTheme.colorScheme.error
                                    else -> SportGreen
                                },
                            )
                        }
                        if (record.reason.isNotBlank()) {
                            Text(
                                "علت: ${record.reason}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::closeDetail) { Text("بستن") }
            },
        )
    }

    confirmDelete?.let { date ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("حذف جلسه") },
            text = { Text("رکوردهای حضور ${JalaliDate.pretty(date)} حذف شود؟") },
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
