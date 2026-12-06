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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.data.model.TestEvaluation
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.TestType
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.JalaliDateField
import ir.ac.nmk.tarbiatbadani.ui.components.LineChart
import ir.ac.nmk.tarbiatbadani.ui.components.ChartPoint
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.PrimaryButton
import ir.ac.nmk.tarbiatbadani.ui.components.RadarChart
import ir.ac.nmk.tarbiatbadani.ui.components.RatingBadge
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.AssessmentViewModel
import kotlin.math.abs

@Composable
fun AssessmentScreen(
    profileId: Long,
    canEdit: Boolean,
    onBack: (() -> Unit)? = null,
    viewModel: AssessmentViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var detailTest by remember { mutableStateOf<TestType?>(null) }
    var addTest by remember { mutableStateOf<TestType?>(null) }

    LaunchedEffect(profileId) { viewModel.load(profileId) }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar("کارنامه و ارزیابی آمادگی جسمانی", onBack) {
                IconButton(onClick = viewModel::refresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "به‌روزرسانی")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.loading) {
            LoadingBox()
            return@Scaffold
        }
        val profile = state.profile
        if (profile == null) {
            EmptyState(
                Icons.Default.Insights, "پروفایلی انتخاب نشده",
                "ابتدا یک ورزشکار بسازید یا پروفایل خود را به حساب متصل کنید.",
            )
            return@Scaffold
        }

        LazyColumn(
            Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (canEdit && state.profiles.size > 1) {
                item {
                    ChoiceChips(
                        options = state.profiles.map { it.fullName },
                        selected = profile.fullName,
                        onSelect = { name ->
                            state.profiles.firstOrNull { it.fullName == name }
                                ?.let { viewModel.load(it.id) }
                        },
                    )
                }
            }

            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                profile.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "${profile.sport} • ${JalaliDate.age(profile.birthDateJalali)} سال" +
                                    " • ${profile.fitnessLevel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(
                            Modifier
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(20.dp),
                                )
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${state.overall}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "از ۱۰۰",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.overall / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = SportGreenMid,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }

            item {
                SectionCard(title = "پروفایل راداری هشت تست") {
                    RadarChart(
                        labels = state.evaluations.map { shortLabel(it.type) },
                        values = state.evaluations.map { if (it.hasResult) it.score else 0 },
                    )
                }
            }

            item {
                SectionCard(
                    title = "تحلیل هوشمند پیشرفت",
                    trailing = {
                        TextButton(onClick = viewModel::analyze, enabled = !state.analyzing) {
                            Icon(Icons.Default.Insights, contentDescription = null)
                            Spacer(Modifier.size(4.dp))
                            Text(if (state.analyzing) "در حال تحلیل…" else "تحلیل")
                        }
                    },
                ) {
                    Text(
                        state.analysis.ifBlank {
                            "با دکمه‌ی تحلیل، نقاط قوت و ضعف و روند پیشرفت بررسی می‌شود. " +
                                "در صورت نبود اینترنت یا کلید API، تحلیل آفلاین انجام می‌شود."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (state.analysisSource.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (state.analysisSource == "cloud") "منبع: مدل ابری"
                            else "منبع: موتور آفلاین",
                            style = MaterialTheme.typography.labelSmall,
                            color = SportGreenMid,
                        )
                    }
                }
            }

            item {
                SectionCard(title = "نتایج هشت تست") {
                    state.evaluations.forEach { evaluation ->
                        EvaluationRow(
                            evaluation = evaluation,
                            canEdit = canEdit,
                            onClick = { detailTest = evaluation.type },
                            onAdd = { addTest = evaluation.type },
                        )
                    }
                }
            }

            if (state.ranking.isNotEmpty()) {
                item {
                    SectionCard(title = "رتبه‌بندی در گروه") {
                        state.ranking.forEachIndexed { index, entry ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (entry.profile.id == profile.id)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface,
                                        RoundedCornerShape(12.dp),
                                    )
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "${index + 1}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SportOrange,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.size(10.dp))
                                Text(
                                    entry.profile.fullName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    "${entry.overall}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }

            item {
                SectionCard(title = "خروجی و اشتراک‌گذاری کارنامه") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryButton(
                            "PDF", { viewModel.shareCard(false) },
                            Modifier.weight(1f), icon = Icons.Default.PictureAsPdf,
                        )
                        PrimaryButton(
                            "تصویر", { viewModel.shareCard(true) },
                            Modifier.weight(1f), icon = Icons.Default.Image,
                            color = SportGreenMid,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "کارنامه با لوگو، امتیاز کلی و تحلیل مربی برای ارسال در واتساپ و تلگرام.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    addTest?.let { type ->
        AddResultDialog(
            type = type,
            onDismiss = { addTest = null },
            onSubmit = { value, date, note ->
                viewModel.addResult(type, value, date, note)
                addTest = null
            },
        )
    }

    detailTest?.let { type ->
        val evaluation = state.evaluations.firstOrNull { it.type == type }
        val history = state.history[type.code] ?: emptyList()
        AlertDialog(
            onDismissRequest = { detailTest = null },
            title = { Text(type.title) },
            text = {
                Column {
                    Text(type.methodology, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "واحد: ${type.unit} • قابلیت: ${type.ability}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    LineChart(
                        points = history.map {
                            ChartPoint(it.dateJalali.takeLast(5), it.value.toFloat())
                        },
                        unit = type.unit,
                    )
                    Spacer(Modifier.height(6.dp))
                    if (evaluation != null) {
                        Text(
                            "آستانه‌ی استاندارد: ${evaluation.threshold.label()}",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    history.takeLast(3).reversed().forEach { result ->
                        Text(
                            "${JalaliDate.pretty(result.dateJalali)}: ${result.value} ${type.unit}" +
                                if (result.note.isNotBlank()) " — ${result.note}" else "",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = {
                Row {
                    if (canEdit) {
                        TextButton(onClick = {
                            detailTest = null
                            addTest = type
                        }) { Text("ثبت نتیجه‌ی جدید") }
                    }
                    TextButton(onClick = { detailTest = null }) { Text("بستن") }
                }
            },
        )
    }
}

@Composable
private fun EvaluationRow(
    evaluation: TestEvaluation,
    canEdit: Boolean,
    onClick: () -> Unit,
    onAdd: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(evaluation.type.title, style = MaterialTheme.typography.bodyMedium)
            Text(
                if (evaluation.hasResult) {
                    "${evaluation.value} ${evaluation.type.unit}" +
                        (evaluation.improvement?.let { change ->
                            " • ${if (change >= 0) "بهبود" else "افت"} ${abs(change)}٪"
                        } ?: "")
                } else {
                    "ثبت نشده — ${evaluation.type.ability}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (evaluation.hasResult) {
            Text(
                "${evaluation.score}",
                style = MaterialTheme.typography.titleSmall,
                color = SportGreenMid,
            )
            Spacer(Modifier.size(8.dp))
            RatingBadge(evaluation.rating)
        }
        if (canEdit) {
            IconButton(onClick = onAdd) {
                Icon(
                    Icons.Default.Add, contentDescription = "ثبت نتیجه",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun AddResultDialog(
    type: TestType,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
) {
    var value by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(JalaliDate.today()) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت نتیجه ${type.title}") },
        text = {
            Column {
                Text(
                    type.methodology,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("مقدار (${type.unit})") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                JalaliDateField(
                    label = "تاریخ آزمون (شمسی)",
                    value = date,
                    onValueChange = { date = it },
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("یادداشت (اختیاری)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSubmit(value, date, note) }) { Text("ثبت") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

private fun shortLabel(type: TestType): String = when (type) {
    TestType.SPEED_40M -> "سرعت"
    TestType.ENDURANCE_1600M -> "استقامت"
    TestType.SIT_UP -> "شکم"
    TestType.PUSH_UP -> "بالاتنه"
    TestType.VERTICAL_JUMP -> "توان"
    TestType.SIT_REACH -> "انعطاف"
    TestType.AGILITY_4X9 -> "چابکی"
    TestType.BALANCE_STORK -> "تعادل"
}
