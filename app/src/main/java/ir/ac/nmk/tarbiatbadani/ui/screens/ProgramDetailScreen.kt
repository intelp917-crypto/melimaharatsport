package ir.ac.nmk.tarbiatbadani.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.data.ai.OfflineCoach
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProgramItemEntity
import ir.ac.nmk.tarbiatbadani.domain.model.Difficulty
import ir.ac.nmk.tarbiatbadani.domain.model.ExerciseCategory
import ir.ac.nmk.tarbiatbadani.domain.model.Intensity
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.ProgramDetailViewModel

@Composable
fun ProgramDetailScreen(
    programId: Long,
    onBack: () -> Unit,
    viewModel: ProgramDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var editing by remember { mutableStateOf<ProgramItemEntity?>(null) }
    var addingDay by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(programId) { viewModel.load(programId) }
    LaunchedEffect(state.deleted) { if (state.deleted) onBack() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(state.program?.title ?: "برنامه‌ی تمرینی", onBack) {
                IconButton(onClick = { viewModel.deleteProgram(programId) }) {
                    Icon(
                        Icons.Default.Delete, contentDescription = "حذف برنامه",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { addingDay = 1 },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("افزودن حرکت")
            }
        },
    ) { padding ->
        if (state.loading) {
            LoadingBox()
            return@Scaffold
        }
        val program = state.program
        if (program == null) {
            Text("برنامه یافت نشد.", Modifier.padding(padding).padding(16.dp))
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
                SectionCard {
                    Text(program.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        buildString {
                            append(
                                state.profiles.firstOrNull { it.id == program.profileId }?.fullName
                                    ?: state.groups.firstOrNull { it.id == program.groupId }?.name
                                    ?: "برنامه‌ی گروهی",
                            )
                            append(" • ${program.weeks} هفته • سطح ${program.level}")
                            append(" • شروع ${JalaliDate.pretty(program.startDateJalali)}")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (program.notes.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(program.notes, style = MaterialTheme.typography.bodySmall)
                    }
                    if (state.restrictions.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "هشدار محدودیت فعال: ${state.restrictions.joinToString("، ")} — " +
                                "تخصیص تمرین متضاد فقط با تأیید مربی مجاز است.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            val grouped = state.items.groupBy { it.dayIndex }.toSortedMap()
            if (grouped.isEmpty()) {
                item {
                    SectionCard(title = "برنامه خالی است") {
                        Text(
                            "با دکمه‌ی «افزودن حرکت» اولین حرکت را برای روز مورد نظر اضافه کنید.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            grouped.forEach { (day, items) ->
                item {
                    SectionCard(title = OfflineCoach.weekday(day)) {
                        items.forEach { item ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        item.exerciseName,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        "${item.sets} ست × ${item.reps} • استراحت ${item.restSeconds} ثانیه" +
                                            " • ${item.intensity.label} • ${item.difficulty.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        item.category.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SportGreenMid,
                                    )
                                }
                                IconButton(onClick = { editing = item }) {
                                    Icon(Icons.Default.Edit, contentDescription = "ویرایش")
                                }
                                IconButton(onClick = {
                                    viewModel.deleteItem(programId, item.id)
                                }) {
                                    Icon(
                                        Icons.Default.Delete, contentDescription = "حذف",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                        TextButton(onClick = { addingDay = day }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("افزودن حرکت به این روز")
                        }
                    }
                }
            }
        }
    }

    if (addingDay != null) {
        ProgramItemDialog(
            title = "افزودن حرکت",
            exercises = state.exercises.map { it.name to it.category },
            initial = null,
            defaultDay = addingDay ?: 1,
            onDismiss = { addingDay = null },
            onSave = { day, name, category, sets, reps, rest, intensity, difficulty, note ->
                viewModel.saveItem(
                    programId, 0L, day, name, category, sets, reps, rest, intensity, difficulty, note,
                )
                addingDay = null
            },
        )
    }

    editing?.let { item ->
        ProgramItemDialog(
            title = "ویرایش حرکت",
            exercises = state.exercises.map { it.name to it.category },
            initial = item,
            defaultDay = item.dayIndex,
            onDismiss = { editing = null },
            onSave = { day, name, category, sets, reps, rest, intensity, difficulty, note ->
                viewModel.saveItem(
                    programId, item.id, day, name, category, sets, reps, rest,
                    intensity, difficulty, note,
                )
                editing = null
            },
        )
    }
}

@Composable
private fun ProgramItemDialog(
    title: String,
    exercises: List<Pair<String, ExerciseCategory>>,
    initial: ProgramItemEntity?,
    defaultDay: Int,
    onDismiss: () -> Unit,
    onSave: (Int, String, ExerciseCategory, Int, String, Int, Intensity, Difficulty, String) -> Unit,
) {
    var day by remember { mutableStateOf(initial?.dayIndex ?: defaultDay) }
    var name by remember { mutableStateOf(initial?.exerciseName ?: exercises.firstOrNull()?.first ?: "") }
    var category by remember {
        mutableStateOf(
            initial?.category ?: exercises.firstOrNull()?.second ?: ExerciseCategory.STRENGTH,
        )
    }
    var sets by remember { mutableStateOf((initial?.sets ?: 3).toString()) }
    var reps by remember { mutableStateOf(initial?.reps ?: "۱۲") }
    var rest by remember { mutableStateOf((initial?.restSeconds ?: 60).toString()) }
    var intensity by remember { mutableStateOf(initial?.intensity ?: Intensity.MEDIUM) }
    var difficulty by remember { mutableStateOf(initial?.difficulty ?: Difficulty.MEDIUM) }
    var note by remember { mutableStateOf(initial?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState())) {
                Text("روز هفته", style = MaterialTheme.typography.labelMedium)
                ChoiceChips(
                    options = (1..7).map { OfflineCoach.weekday(it) },
                    selected = OfflineCoach.weekday(day),
                    onSelect = { label ->
                        day = (1..7).first { OfflineCoach.weekday(it) == label }
                    },
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name, onValueChange = { value ->
                        name = value
                        exercises.firstOrNull { it.first == value }?.let { category = it.second }
                    },
                    label = { Text("نام حرکت") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "از بانک حرکات:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ChoiceChips(
                    options = exercises.take(12).map { it.first },
                    selected = null,
                    onSelect = { picked ->
                        name = picked
                        exercises.firstOrNull { it.first == picked }?.let { category = it.second }
                    },
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sets, onValueChange = { sets = it.filter(Char::isDigit) },
                        label = { Text("ست") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = reps, onValueChange = { reps = it },
                        label = { Text("تکرار") }, singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = rest, onValueChange = { rest = it.filter(Char::isDigit) },
                        label = { Text("استراحت (ث)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.2f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("شدت تمرین", style = MaterialTheme.typography.labelMedium)
                ChoiceChips(
                    options = Intensity.entries.map { it.label },
                    selected = intensity.label,
                    onSelect = { label ->
                        intensity = Intensity.entries.first { it.label == label }
                    },
                )
                Spacer(Modifier.height(8.dp))
                Text("سطح دشواری", style = MaterialTheme.typography.labelMedium)
                ChoiceChips(
                    options = Difficulty.entries.map { it.label },
                    selected = difficulty.label,
                    onSelect = { label ->
                        difficulty = Difficulty.entries.first { it.label == label }
                    },
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note, onValueChange = { note = it },
                    label = { Text("یادداشت") }, modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    day, name, category, sets.toIntOrNull() ?: 3, reps,
                    rest.toIntOrNull() ?: 60, intensity, difficulty, note,
                )
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}
