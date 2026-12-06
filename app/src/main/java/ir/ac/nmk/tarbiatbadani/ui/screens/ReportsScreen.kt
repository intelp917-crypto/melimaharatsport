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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.PrimaryButton
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.components.StatCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.ReportsViewModel

@Composable
fun ReportsScreen(viewModel: ReportsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("گزارش کلاس") },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.loading) {
            LoadingBox()
            return@Scaffold
        }
        if (state.groups.isEmpty()) {
            Column(Modifier.padding(padding).fillMaxSize()) {
                EmptyState(
                    Icons.Default.Assessment, "کلاسی وجود ندارد",
                    "پس از ساخت کلاس و ثبت جلسه، گزارش‌ها اینجا نمایش داده می‌شوند.",
                )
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
                ChoiceChips(
                    options = state.groups.map { it.name },
                    selected = state.groups.firstOrNull { it.id == state.selectedGroupId }?.name,
                    onSelect = { name ->
                        state.groups.firstOrNull { it.name == name }?.let { viewModel.selectGroup(it.id) }
                    },
                )
            }
            item {
                ChoiceChips(
                    options = listOf("یک ماه", "سه ماه", "شش ماه"),
                    selected = "یک ماه",
                    onSelect = { label ->
                        viewModel.setMonths(
                            when (label) {
                                "سه ماه" -> 3
                                "شش ماه" -> 6
                                else -> 1
                            },
                        )
                    },
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        "میانگین مشارکت", "${state.averageAttendance}", "٪",
                        Modifier.weight(1f), SportGreen,
                    )
                    StatCard(
                        "میانگین امتیاز", "${state.averageExam}", "از ۱۰۰",
                        Modifier.weight(1f), SportOrange,
                    )
                    StatCard(
                        "جلسه‌ها", "${state.sessionCount}", "جلسه",
                        Modifier.weight(1f), SportGreenMid,
                    )
                }
            }

            item {
                SectionCard(title = "خروجی گزارش") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryButton(
                            "PDF", viewModel::exportPdf,
                            Modifier.weight(1f), icon = Icons.Default.PictureAsPdf,
                        )
                        PrimaryButton(
                            "CSV", viewModel::exportCsv,
                            Modifier.weight(1f), icon = Icons.Default.Download,
                            color = SportGreenMid,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "PDF شامل خلاصه، جدول حضور، زنجیره و آخرین آزمون هر دانش‌آموز است " +
                            "و برای ارسال در واتساپ یا چاپ آماده است.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.rows.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Default.Assessment, "داده‌ای برای گزارش نیست",
                        "ابتدا دانش‌آموز اضافه کنید و جلسه‌ی حضور ثبت کنید.",
                    )
                }
            }

            items(state.rows, key = { it.profile.id }) { row ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                row.profile.fullName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "حاضر ${row.present} • تأخیر ${row.late} • موجه ${row.excused} • " +
                                    "غایب ${row.absent}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${row.percent}٪",
                                style = MaterialTheme.typography.titleSmall,
                                color = SportGreen,
                            )
                            Text(
                                "امتیاز ${row.overall}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SportOrange,
                            )
                        }
                    }
                    if (row.streak > 0 || row.lastExamValue != null) {
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (row.streak > 0) {
                                Text(
                                    "🔥 زنجیره ${row.streak} جلسه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SportGreenMid,
                                )
                                Spacer(Modifier.size(10.dp))
                            }
                            if (row.lastExamValue != null) {
                                Text(
                                    "${row.lastExamTitle}: ${row.lastExamValue} " +
                                        "(${row.lastExamRating?.label})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item {
                TextButton(onClick = viewModel::refresh, modifier = Modifier.fillMaxWidth()) {
                    Text("به‌روزرسانی گزارش", color = SportGreen)
                }
            }
        }
    }
}
