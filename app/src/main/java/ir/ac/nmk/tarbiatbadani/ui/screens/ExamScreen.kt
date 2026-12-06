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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.TestType
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.RatingBadge
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.components.TestTimerDialog
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.ExamViewModel

@Composable
fun ExamScreen(viewModel: ExamViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var showTimer by remember { mutableStateOf(false) }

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
                ChoiceChips(
                    options = TestType.ordered().map { it.title },
                    selected = state.type.title,
                    onSelect = { title ->
                        TestType.ordered().firstOrNull { it.title == title }?.let(viewModel::selectType)
                    },
                )
            }
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = state.date,
                            onValueChange = viewModel::setDate,
                            label = { Text("تاریخ آزمون (شمسی)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.size(8.dp))
                        OutlinedTextField(
                            value = state.type.unit,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("واحد") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.width(120.dp),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        state.type.methodology,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "ثبت‌شده: ${state.filledCount} از ${state.rows.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SportGreen,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.filledCount > 0) {
                            Text(
                                "میانگین امتیاز: ${state.averageScore}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SportOrange,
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
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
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
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(56.dp)) {
                        Text(
                            if (row.isValid) "${row.score}" else "—",
                            style = MaterialTheme.typography.titleSmall,
                            color = SportGreenMid,
                            fontWeight = FontWeight.Bold,
                        )
                        if (row.rating != null) RatingBadge(row.rating)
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
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        if (state.saving) "در حال ثبت…" else "ثبت نتایج آزمون (${state.filledCount} نفر)",
                    )
                }
            }

            if (state.ranking.isNotEmpty()) {
                item {
                    SectionCard(title = "رتبه‌بندی کلاس") {
                        state.ranking.forEachIndexed { index, entry ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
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
        TestTimerDialog(type = state.type, onDismiss = { showTimer = false })
    }
}
