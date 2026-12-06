package ir.ac.nmk.tarbiatbadani.ui.screens

import android.widget.MediaController
import android.widget.VideoView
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.data.local.entity.ExerciseEntity
import ir.ac.nmk.tarbiatbadani.domain.model.Difficulty
import ir.ac.nmk.tarbiatbadani.domain.model.ExerciseCategory
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.ExerciseBankViewModel

@Composable
fun ExerciseBankScreen(
    onBack: (() -> Unit)? = null,
    viewModel: ExerciseBankViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var detail by remember { mutableStateOf<ExerciseEntity?>(null) }
    var editorTarget by remember { mutableStateOf<ExerciseEntity?>(null) }
    var creating by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<ExerciseEntity?>(null) }

    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("بانک حرکات", onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { creating = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("حرکت جدید")
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("جستجوی حرکت، عضله، ابزار یا توضیح") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChoiceChips(
                        options = listOf("همه") + state.categories().distinct(),
                        selected = state.categoryFilter ?: "همه",
                        onSelect = { label ->
                            viewModel.setCategory(if (label == "همه") null else label)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.favoritesOnly,
                        onCheckedChange = viewModel::setFavoritesOnly,
                    )
                    Icon(
                        Icons.Default.Star, contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "فقط نشان‌شده‌ها (ستاره‌دار)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (state.loading) {
                LoadingBox()
            } else {
                val filtered = viewModel.filtered()
                if (filtered.isEmpty()) {
                    EmptyState(
                        Icons.Default.FitnessCenter, "حرکتی پیدا نشد",
                        "فیلتر را تغییر بده یا با دکمهٔ پایین حرکت تازه بساز.",
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filtered, key = { it.id }) { exercise ->
                            ExerciseRow(
                                exercise = exercise,
                                categoryLabel = viewModel.labelOf(exercise),
                                onOpen = { detail = exercise },
                                onFavorite = { viewModel.toggleFavorite(exercise) },
                                onEdit = { editorTarget = exercise },
                                onDuplicate = { viewModel.duplicate(exercise) },
                                onDelete = { confirmDelete = exercise },
                            )
                        }
                    }
                }
            }
        }
    }

    detail?.let { exercise ->
        AlertDialog(
            onDismissRequest = { detail = null },
            title = { Text(exercise.name) },
            text = {
                Column(
                    Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BadgeText(viewModel.labelOf(exercise))
                        BadgeText(exercise.difficulty.label)
                        if (exercise.isFavorite) BadgeText("ستاره‌دار")
                    }
                    Spacer(Modifier.height(10.dp))
                    if (exercise.description.isNotBlank()) {
                        Text(exercise.description, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                    }
                    if (exercise.muscles.isNotBlank()) {
                        Text("عضلات درگیر: ${exercise.muscles}", style = MaterialTheme.typography.labelMedium)
                    }
                    if (!exercise.equipment.isNullOrBlank()) {
                        Text("ابزار: ${exercise.equipment}", style = MaterialTheme.typography.labelMedium)
                    }
                    if (exercise.defaultSets != null || exercise.defaultReps != null) {
                        Text(
                            "پیش‌فرض: ${exercise.defaultSets ?: "—"} ست × ${exercise.defaultReps ?: "—"}" +
                                (exercise.defaultRestSeconds?.let { " • استراحت $it ثانیه" } ?: ""),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    if (exercise.safetyNotes.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "نکات ایمنی: ${exercise.safetyNotes}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    if (!exercise.videoUrl.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .background(Color.Black, RoundedCornerShape(12.dp)),
                        ) {
                            AndroidView(
                                factory = { context ->
                                    VideoView(context).apply {
                                        setMediaController(MediaController(context).also {
                                            it.setAnchorView(this)
                                        })
                                        setVideoURI(android.net.Uri.parse(exercise.videoUrl))
                                        setOnPreparedListener { it.isLooping = false }
                                        start()
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row {
                    TextButton(onClick = { detail = null; editorTarget = exercise }) { Text("ویرایش") }
                    TextButton(onClick = { detail = null }) { Text("بستن") }
                }
            },
        )
    }

    if (creating || editorTarget != null) {
        val initial = editorTarget
        ExerciseEditorDialog(
            initial = initial,
            onDismiss = { creating = false; editorTarget = null },
            onSave = { entity ->
                viewModel.save(entity)
                creating = false
                editorTarget = null
            },
        )
    }

    confirmDelete?.let { exercise ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("حذف حرکت") },
            text = { Text("«${exercise.name}» از بانک حرکات حذف شود؟") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(exercise.id)
                    confirmDelete = null
                }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("انصراف") } },
        )
    }
}

@Composable
private fun ExerciseRow(
    exercise: ExerciseEntity,
    categoryLabel: String,
    onOpen: () -> Unit,
    onFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
            .border(
                1.dp,
                if (exercise.isFavorite) {
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                },
                RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onOpen)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.FitnessCenter,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(exercise.name, style = MaterialTheme.typography.titleSmall)
            Text(
                buildString {
                    append(categoryLabel)
                    append(" • ")
                    append(exercise.difficulty.label)
                    exercise.equipment?.takeIf { it.isNotBlank() }?.let { append(" • $it") }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onFavorite) {
            Icon(
                if (exercise.isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                contentDescription = "ستاره",
                tint = if (exercise.isFavorite) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        IconButton(onClick = onEdit) {
            Icon(
                Icons.Default.Edit, contentDescription = "ویرایش",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        IconButton(onClick = onDuplicate) {
            Icon(
                Icons.Default.ContentCopy, contentDescription = "کپی",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (exercise.isCustom) {
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete, contentDescription = "حذف",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun BadgeText(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun ExerciseEditorDialog(
    initial: ExerciseEntity?,
    onDismiss: () -> Unit,
    onSave: (ExerciseEntity) -> Unit,
) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name ?: "") }
    var category by remember(initial?.id) {
        mutableStateOf(initial?.category ?: ExerciseCategory.STRENGTH)
    }
    var customCategory by remember(initial?.id) { mutableStateOf(initial?.customCategory ?: "") }
    var description by remember(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var muscles by remember(initial?.id) { mutableStateOf(initial?.muscles ?: "") }
    var equipment by remember(initial?.id) { mutableStateOf(initial?.equipment ?: "") }
    var difficulty by remember(initial?.id) {
        mutableStateOf(initial?.difficulty ?: Difficulty.MEDIUM)
    }
    var safety by remember(initial?.id) { mutableStateOf(initial?.safetyNotes ?: "") }
    var video by remember(initial?.id) { mutableStateOf(initial?.videoUrl ?: "") }
    var sets by remember(initial?.id) { mutableStateOf(initial?.defaultSets?.toString() ?: "") }
    var reps by remember(initial?.id) { mutableStateOf(initial?.defaultReps ?: "") }
    var rest by remember(initial?.id) {
        mutableStateOf(initial?.defaultRestSeconds?.toString() ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "افزودن حرکت جدید" else "ویرایش حرکت") },
        text = {
            Column(
                Modifier
                    .heightIn(max = 470.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("نام حرکت") }, singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text("دستهٔ استاندارد", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                ChoiceChips(
                    options = ExerciseCategory.entries.map { it.label },
                    selected = category.label,
                    onSelect = { label ->
                        category = ExerciseCategory.entries.first { it.label == label }
                    },
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = customCategory, onValueChange = { customCategory = it },
                    label = { Text("یا دستهٔ دلخواه خودت (اختیاری)") },
                    placeholder = { Text("مثلاً: کشش پویا، تمرین با کش") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sets, onValueChange = { sets = it.filter { c -> c.isDigit() } },
                        label = { Text("ست") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = reps, onValueChange = { reps = it },
                        label = { Text("تکرار") }, singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = rest, onValueChange = { rest = it.filter { c -> c.isDigit() } },
                        label = { Text("استراحت (ث)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.2f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                ChoiceChips(
                    options = Difficulty.entries.map { it.label },
                    selected = difficulty.label,
                    onSelect = { label ->
                        difficulty = Difficulty.entries.first { it.label == label }
                    },
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = equipment, onValueChange = { equipment = it },
                    label = { Text("ابزار لازم (اختیاری)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = muscles, onValueChange = { muscles = it },
                    label = { Text("عضلات درگیر") }, singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description, onValueChange = { description = it },
                    label = { Text("توضیح فارسی") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = safety, onValueChange = { safety = it },
                    label = { Text("نکات ایمنی") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = video, onValueChange = { video = it },
                    label = { Text("نشانی ویدئو (اختیاری)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        (initial ?: ExerciseEntity(
                            name = name,
                            category = category,
                            description = "",
                            muscles = "",
                            difficulty = difficulty,
                        )).copy(
                            name = name,
                            category = category,
                            customCategory = customCategory,
                            description = description,
                            muscles = muscles,
                            equipment = equipment,
                            difficulty = difficulty,
                            safetyNotes = safety,
                            videoUrl = video,
                            defaultSets = sets.toIntOrNull(),
                            defaultReps = reps.ifBlank { null },
                            defaultRestSeconds = rest.toIntOrNull(),
                        ),
                    )
                },
            ) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}
