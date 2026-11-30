package ir.ac.nmk.tarbiatbadani.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.TestType
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EvaluationList
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.PrimaryButton
import ir.ac.nmk.tarbiatbadani.ui.components.RadarChart
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.components.StatCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.ReportsViewModel

@Composable
fun ReportsScreen(
    onBack: (() -> Unit)? = null,
    viewModel: ReportsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var tab by remember { mutableIntStateOf(0) }
    var from by remember(state.fromDate) { androidx.compose.runtime.mutableStateOf(state.fromDate) }
    var to by remember(state.toDate) { androidx.compose.runtime.mutableStateOf(state.toDate) }

    val csvLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        uri?.let { viewModel.shareCsv(it) }
    }

    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("گزارش‌ها و تحلیل عملکرد", onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            TabRow(
                selectedTabIndex = tab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = SportGreen,
            ) {
                listOf("گزارش فردی", "عملکرد گروهی", "گزارش‌های ذخیره‌شده")
                    .forEachIndexed { index, title ->
                        Tab(
                            selected = tab == index,
                            onClick = { tab = index },
                            text = { Text(title, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
            }

            if (state.loading) {
                LoadingBox()
                return@Scaffold
            }

            when (tab) {
                0 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        ChoiceChips(
                            options = state.profiles.map { it.fullName },
                            selected = state.profile?.fullName,
                            onSelect = { name ->
                                state.profiles.firstOrNull { it.fullName == name }
                                    ?.let { viewModel.selectProfile(it.id) }
                            },
                        )
                    }
                    item {
                        SectionCard(title = "بازه‌ی زمانی (مقایسه)") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = from, onValueChange = { from = it },
                                    label = { Text("از تاریخ") }, singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = to, onValueChange = { to = it },
                                    label = { Text("تا تاریخ") }, singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = { viewModel.setRange(from, to) }) {
                                Text("اعمال بازه")
                            }
                            Text(
                                "${JalaliDate.pretty(state.fromDate)} تا ${JalaliDate.pretty(state.toDate)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(
                                "امتیاز کلی", "${state.overall}", "از ۱۰۰", Modifier.weight(1f),
                            )
                            StatCard(
                                "حضور در تمرین", "${state.attendance.percent}", "٪",
                                Modifier.weight(1f), accent = SportOrange,
                            )
                        }
                    }
                    item {
                        SectionCard(title = "پروفایل راداری هشت تست") {
                            RadarChart(
                                labels = state.evaluations.map { shortTestLabel(it.type) },
                                values = state.evaluations.map {
                                    if (it.hasResult) it.score else 0
                                },
                            )
                        }
                    }
                    item {
                        SectionCard(title = "تغییرات این بازه") {
                            if (state.periodChanges.isEmpty()) {
                                Text(
                                    "برای این بازه حداقل دو نتیجه نیاز است.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                state.periodChanges.forEach { (code, change) ->
                                    val type = TestType.fromCode(code)
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            type?.title ?: code,
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                        Text(
                                            "${if (change >= 0) "بهبود" else "افت"} " +
                                                "${kotlin.math.abs(change)}٪",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (change >= 0) SportGreenMid
                                            else MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        EvaluationList(state.evaluations)
                    }
                    item {
                        SectionCard(
                            title = "تحلیل نقاط قوت و ضعف",
                            trailing = {
                                TextButton(onClick = viewModel::analyze) {
                                    Icon(Icons.Default.Insights, contentDescription = null)
                                    Spacer(Modifier.size(4.dp))
                                    Text(if (state.analyzing) "…" else "تحلیل")
                                }
                            },
                        ) {
                            Text(
                                state.analysis.ifBlank {
                                    "برای دریافت تحلیل فارسی نقاط قوت و ضعف، دکمه‌ی تحلیل را بزنید."
                                },
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PrimaryButton(
                                    "ذخیره گزارش", viewModel::saveReport, Modifier.weight(1f),
                                    icon = Icons.Default.Save, color = SportGreenMid,
                                )
                                PrimaryButton(
                                    "PDF", viewModel::sharePdf, Modifier.weight(1f),
                                    icon = Icons.Default.PictureAsPdf,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            PrimaryButton(
                                "خروجی Excel/CSV",
                                { csvLauncher.launch("fitness-data.csv") },
                                icon = Icons.Default.Download,
                                color = SportOrange,
                            )
                        }
                    }
                }

                1 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        ChoiceChips(
                            options = state.groups.map { it.name },
                            selected = state.group?.name,
                            onSelect = { name ->
                                state.groups.firstOrNull { it.name == name }
                                    ?.let { viewModel.selectGroup(it.id) }
                            },
                        )
                    }
                    val performance = state.groupPerformance
                    if (performance == null) {
                        item {
                            Text(
                                "گروهی برای گزارش انتخاب نشده است.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    } else {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatCard(
                                    "اعضا", "${performance.memberCount}", "نفر", Modifier.weight(1f),
                                )
                                StatCard(
                                    "میانگین امتیاز", "${performance.averageOverall}", "",
                                    Modifier.weight(1f), accent = SportGreenMid,
                                )
                                StatCard(
                                    "حضور", "${performance.attendancePercent}", "٪",
                                    Modifier.weight(1f), accent = SportOrange,
                                )
                            }
                        }
                        item {
                            SectionCard(title = "رتبه‌بندی اعضا") {
                                performance.ranking.forEachIndexed { index, entry ->
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            "${index + 1}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SportOrange,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Spacer(Modifier.size(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                entry.profile.fullName,
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
                                            Text(
                                                "حضور ${entry.attendancePercent}٪ • " +
                                                    entry.profile.sport,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Text(
                                            "${entry.overall}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SportGreen,
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            PrimaryButton(
                                "خروجی PDF عملکرد گروهی",
                                viewModel::sharePdf,
                                icon = Icons.Default.PictureAsPdf,
                            )
                        }
                    }
                }

                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (state.savedReports.isEmpty()) {
                        item {
                            Text(
                                "گزارشی ذخیره نشده است. در تب گزارش فردی، دکمه‌ی «ذخیره گزارش» " +
                                    "را بزنید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        items(state.savedReports, key = { it.id }) { report ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surface,
                                        RoundedCornerShape(16.dp),
                                    )
                                    .padding(12.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            report.title,
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                        Text(
                                            JalaliDate.pretty(report.dateJalali),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteReport(report.id) }) {
                                        Icon(
                                            Icons.Default.Delete, contentDescription = "حذف",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                                Text(
                                    report.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun shortTestLabel(type: TestType): String = when (type) {
    TestType.SPEED_40M -> "سرعت"
    TestType.ENDURANCE_1600M -> "استقامت"
    TestType.SIT_UP -> "شکم"
    TestType.PUSH_UP -> "بالاتنه"
    TestType.VERTICAL_JUMP -> "توان"
    TestType.SIT_REACH -> "انعطاف"
    TestType.AGILITY_4X9 -> "چابکی"
    TestType.BALANCE_STORK -> "تعادل"
}
