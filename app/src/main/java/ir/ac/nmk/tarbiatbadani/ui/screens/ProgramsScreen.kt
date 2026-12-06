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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.fitnessLevels
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.PrimaryButton
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.ProgramsViewModel

@Composable
fun ProgramsScreen(
    onBack: () -> Unit,
    onOpenProgram: (Long) -> Unit,
    onOpenExercises: () -> Unit,
    viewModel: ProgramsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var creating by remember { mutableStateOf(false) }
    var aiProfileId by remember { mutableStateOf<Long?>(null) }
    var aiWeeks by remember { mutableStateOf("4") }

    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }
    LaunchedEffect(state.createdProgramId) {
        state.createdProgramId?.let {
            onOpenProgram(it)
            viewModel.consumedNavigation()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("برنامه‌های تمرینی", onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { creating = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("برنامه جدید")
            }
        },
    ) { padding ->
        if (state.loading) {
            LoadingBox()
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
                SectionCard(title = "تولید برنامه با هوش مصنوعی") {
                    Text(
                        "بر اساس سن، جنسیت، نتایج هشت تست، اهداف و محدودیت‌های ورزشکار، " +
                            "یک برنامه‌ی هفتگی کامل تولید می‌شود. در صورت نبود اینترنت، " +
                            "موتور آفلاین برنامه را می‌سازد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    ChoiceChips(
                        options = state.profiles.map { it.fullName },
                        selected = state.profiles.firstOrNull { it.id == aiProfileId }?.fullName,
                        onSelect = { name ->
                            aiProfileId = state.profiles.firstOrNull { it.fullName == name }?.id
                        },
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryButton(
                            if (state.generating) "در حال تولید…" else "تولید برنامه",
                            {
                                val id = aiProfileId ?: state.profiles.firstOrNull()?.id
                                if (id != null) {
                                    viewModel.generateAi(id, aiWeeks.toIntOrNull() ?: 4)
                                }
                            },
                            Modifier.weight(1f),
                            enabled = !state.generating,
                            icon = Icons.Default.AutoAwesome,
                        )
                        PrimaryButton(
                            "بانک حرکات", onOpenExercises, Modifier.weight(1f),
                            color = SportGreenMid, icon = Icons.Default.FitnessCenter,
                        )
                    }
                }
            }

            if (state.programs.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Default.FitnessCenter, "برنامه‌ای ثبت نشده",
                        "با دکمه‌ی «برنامه جدید» یک برنامه‌ی فردی یا گروهی بسازید.",
                    )
                }
            } else {
                items(state.programs, key = { it.id }) { program ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                            .clickable { onOpenProgram(program.id) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    program.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (program.createdByAi) {
                                    Spacer(Modifier.size(6.dp))
                                    Text(
                                        "AI",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SportGreen,
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                RoundedCornerShape(8.dp),
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                buildString {
                                    append(state.profiles.firstOrNull { it.id == program.profileId }
                                        ?.fullName ?: "برنامه‌ی گروهی")
                                    append(" • ${program.weeks} هفته • ${program.level}")
                                    append(" • شروع ${JalaliDate.pretty(program.startDateJalali)}")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { viewModel.copy(program.id, program.profileId) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "کپی برنامه")
                        }
                        IconButton(onClick = { viewModel.delete(program.id) }) {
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

    if (creating) {
        NewProgramDialog(
            profiles = state.profiles.map { it.fullName },
            groups = state.groups.map { it.name },
            onDismiss = { creating = false },
            onCreate = { title, targetName, weeks, level ->
                val profileId = state.profiles.firstOrNull { it.fullName == targetName }?.id
                val groupId = state.groups
                    .firstOrNull { targetName == "گروه: ${it.name}" }?.id
                viewModel.createProgram(title, profileId, groupId, weeks, level)
                creating = false
            },
        )
    }

    val draft = state.aiDraft
    if (draft != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDraft,
            title = { Text("پیش‌نمایش برنامه‌ی هوشمند") },
            text = {
                Column(
                    Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(draft.summary, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "منبع: ${if (draft.source == "cloud") "مدل ابری" else "موتور آفلاین"} • " +
                            "${draft.items.size} آیتم تمرینی",
                        style = MaterialTheme.typography.labelSmall,
                        color = SportGreenMid,
                    )
                    Spacer(Modifier.height(10.dp))
                    draft.items.groupBy { it.dayIndex }.toSortedMap().forEach { (day, items) ->
                        Text(
                            ir.ac.nmk.tarbiatbadani.data.ai.OfflineCoach.weekday(day),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        items.forEach { item ->
                            Text(
                                "• ${item.exerciseName}: ${item.sets} ست × ${item.reps}" +
                                    " • استراحت ${item.restSeconds} ثانیه • ${item.intensity.label}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveDraft(aiProfileId ?: state.profiles.firstOrNull()?.id, null)
                }) { Text("ذخیره‌ی برنامه") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDraft) { Text("انصراف") }
            },
        )
    }
}

@Composable
private fun NewProgramDialog(
    profiles: List<String>,
    groups: List<String>,
    onDismiss: () -> Unit,
    onCreate: (String, String, Int, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var target by remember { mutableStateOf(profiles.firstOrNull() ?: "بدون ورزشکار") }
    var weeks by remember { mutableStateOf("4") }
    var level by remember { mutableStateOf("متوسط") }
    val allTargets = listOf("بدون ورزشکار") + profiles + groups.map { "گروه: $it" }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("برنامه‌ی تمرینی جدید") },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("عنوان برنامه") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = weeks, onValueChange = { weeks = it.filter { c -> c.isDigit() } },
                    label = { Text("مدت (هفته)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text("سطح", style = MaterialTheme.typography.labelMedium)
                ChoiceChips(
                    options = fitnessLevels, selected = level, onSelect = { level = it },
                )
                Spacer(Modifier.height(8.dp))
                Text("انتساب به", style = MaterialTheme.typography.labelMedium)
                ChoiceChips(
                    options = allTargets, selected = target, onSelect = { target = it },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "پس از ساخت، می‌توانید حرکات، ست، تکرار، استراحت و شدت را اضافه کنید.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onCreate(title, target, weeks.toIntOrNull() ?: 4, level)
            }) { Text("ساخت برنامه") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}
