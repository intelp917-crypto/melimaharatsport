package ir.ac.nmk.tarbiatbadani.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.data.local.entity.CustomTestEntity
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.RatingBadge
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.components.TestTimerDialog
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.ExamViewModel

@Composable
fun ExamScreen(viewModel: ExamViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var showTimer by remember { mutableStateOf(false) }
    var creatingTest by remember { mutableStateOf(false) }
    var editingTest by remember { mutableStateOf<CustomTestEntity?>(null) }
    var confirmDelete by remember { mutableStateOf<CustomTestEntity?>(null) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar("آزمون کلاسی") {
                IconButton(onClick = { creatingTest = true }) {
                    Icon(Icons.Default.Add, contentDescription = "آزمون جدید")
                }
                IconButton(onClick = { showTimer = true }) {
                    Icon(Icons.Default.Timer, contentDescription = "تایمر آزمون")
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
                    Icons.Default.Groups, "کلاسی وجود ندارد",
                    "برای برگزاری آزمون ابتدا از تب دانش‌آموزان یک کلاس بسازید.",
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
                Column {
                    ChoiceChips(
                        options = state.specs.map { it.title },
                        selected = state.spec.title,
                        onSelect = { title ->
                            state.specs.firstOrNull { it.title == title }?.let { viewModel.selectSpec(it.code) }
                        },
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "آزمون دلخواه خودت بساز: هر عنوان، واحد و شیوهٔ امتیازدهی",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { creatingTest = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("آزمون جدید")
                        }
                    }
                }
            }
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                state.spec.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DirectionPill(state.spec.unit, state.spec.higherIsBetter)
                                if (state.spec.isCustom) {
                                    Text(
                                        "سفارشی",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                RoundedCornerShape(20.dp),
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                        if (state.spec.isCustom) {
                            IconButton(onClick = { editingTest = state.spec.custom }) {
                                Icon(
                                    Icons.Default.Edit, contentDescription = "ویرایش آزمون",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            IconButton(onClick = { confirmDelete = state.spec.custom }) {
                                Icon(
                                    Icons.Default.Delete, contentDescription = "حذف آزمون",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.date,
                        onValueChange = viewModel::setDate,
                        label = { Text("تاریخ آزمون (شمسی)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (state.spec.methodology.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            state.spec.methodology,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "ثبت‌شده: ${state.filledCount} از ${state.rows.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        if (!state.spec.isCustom && state.filledCount > 0) {
                            Text(
                                "میانگین امتیاز: ${state.averageScore}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
            }

            if (state.rows.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Default.Groups, "دانش‌آموزی در این کلاس نیست",
                        "ابتدا از تب دانش‌آموزان، افراد را به این کلاس اضافه کنید.",
                    )
                }
            }

            items(state.rows, key = { it.profile.id }) { row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            RoundedCornerShape(18.dp),
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(row.profile.fullName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${JalaliDate.age(row.profile.birthDateJalali)} سال • " +
                                row.profile.gender.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedTextField(
                        value = row.input,
                        onValueChange = { viewModel.setInput(row.profile.id, it) },
                        placeholder = { Text("—") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.width(96.dp),
                    )
                    Spacer(Modifier.size(8.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(60.dp)) {
                        if (state.spec.isCustom) {
                            Text(
                                if (row.isValid) state.spec.unit else "—",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                if (row.isValid) "${row.score}" else "—",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            row.rating?.let { RatingBadge(it) }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = viewModel::save,
                    enabled = !state.saving && state.filledCount > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        if (state.saving) "در حال ثبت…" else "ثبت نتایج آزمون (${state.filledCount} نفر)",
                    )
                }
            }

            if (state.spec.isCustom && state.filledCount > 0) {
                item {
                    SectionCard(title = "رتبه‌بندی زندهٔ این آزمون") {
                        state.standings().forEachIndexed { index, row ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RankBadge(index + 1)
                                Spacer(Modifier.size(10.dp))
                                Text(
                                    row.profile.fullName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    "${row.value} ${state.spec.unit}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "چون این آزمون جدول نرم ندارد، ترتیب بر اساس «${state.spec.directionLabel}» محاسبه می‌شود.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (state.ranking.isNotEmpty()) {
                item {
                    SectionCard(
                        title = "رتبه‌بندی کلاس",
                        trailing = {
                            Icon(
                                Icons.Default.Leaderboard, contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                        },
                    ) {
                        state.ranking.forEachIndexed { index, entry ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RankBadge(index + 1)
                                Spacer(Modifier.size(10.dp))
                                Text(
                                    entry.profile.fullName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    "امتیاز کلی ${entry.overall}",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimer) {
        TestTimerDialog(type = state.spec.builtin, onDismiss = { showTimer = false })
    }

    if (creatingTest || editingTest != null) {
        val initial = editingTest
        CustomTestDialog(
            initial = initial,
            onDismiss = { creatingTest = false; editingTest = null },
            onSave = { title, unit, higher, methodology ->
                viewModel.saveCustomTest(initial?.id ?: 0L, title, unit, higher, methodology)
                creatingTest = false
                editingTest = null
            },
        )
    }

    confirmDelete?.let { test ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("حذف آزمون") },
            text = { Text("آزمون «${test.title}» از فهرست حذف شود؟ نتایج ثبت‌شدهٔ قبلی در تاریخچه باقی می‌مانند.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCustomTest(test)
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
private fun DirectionPill(unit: String, higherIsBetter: Boolean) {
    Text(
        "$unit • ${if (higherIsBetter) "بیشتر بهتر" else "کمتر بهتر"}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun RankBadge(rank: Int) {
    Box(
        Modifier
            .size(26.dp)
            .background(
                when (rank) {
                    1 -> MaterialTheme.colorScheme.tertiaryContainer
                    2 -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                RoundedCornerShape(9.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "$rank",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun CustomTestDialog(
    initial: CustomTestEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, unit: String, higherIsBetter: Boolean, methodology: String) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var unit by remember { mutableStateOf(initial?.unit ?: "") }
    var higher by remember { mutableStateOf(initial?.higherIsBetter ?: true) }
    var methodology by remember { mutableStateOf(initial?.methodology ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "آزمون جدید" else "ویرایش آزمون") },
        text = {
            Column(
                Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان آزمون") },
                    placeholder = { Text("مثلاً: پرتاب توپ پزشکی") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("واحد اندازه‌گیری") },
                    placeholder = { Text("متر، ثانیه، تعداد، امتیاز…") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Text("جهت امتیازدهی", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                ChoiceChips(
                    options = listOf("بیشتر بهتر", "کمتر بهتر"),
                    selected = if (higher) "بیشتر بهتر" else "کمتر بهتر",
                    onSelect = { higher = it == "بیشتر بهتر" },
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = methodology,
                    onValueChange = { methodology = it },
                    label = { Text("توضیح روش اجرا (اختیاری)") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(title, unit, higher, methodology) },
                enabled = title.isNotBlank(),
            ) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}
