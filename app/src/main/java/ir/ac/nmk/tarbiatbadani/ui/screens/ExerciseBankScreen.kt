package ir.ac.nmk.tarbiatbadani.ui.screens

import android.widget.MediaController
import android.widget.VideoView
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.data.local.entity.ExerciseEntity
import ir.ac.nmk.tarbiatbadani.domain.model.Difficulty
import ir.ac.nmk.tarbiatbadani.domain.model.ExerciseCategory
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.ExerciseBankViewModel

@Composable
fun ExerciseBankScreen(
    onBack: () -> Unit,
    viewModel: ExerciseBankViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var detail by remember { mutableStateOf<ExerciseEntity?>(null) }
    var adding by remember { mutableStateOf(false) }

    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("بانک حرکات تمرینی", onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                containerColor = SportGreen,
                contentColor = androidx.compose.ui.graphics.Color.White,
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
                    placeholder = { Text("جستجوی حرکت، عضله یا توضیح") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(10.dp))
                ChoiceChips(
                    options = listOf("همه") + ExerciseCategory.entries.map { it.label },
                    selected = state.category?.label ?: "همه",
                    onSelect = { label ->
                        viewModel.setCategory(
                            ExerciseCategory.entries.firstOrNull { it.label == label },
                        )
                    },
                )
                Spacer(Modifier.height(8.dp))
            }
            if (state.loading) {
                LoadingBox()
            } else {
                val filtered = viewModel.filtered()
                if (filtered.isEmpty()) {
                    EmptyState(
                        Icons.Default.FitnessCenter, "حرکتی پیدا نشد",
                        "فیلتر را تغییر دهید یا حرکت جدیدی اضافه کنید.",
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filtered, key = { it.id }) { exercise ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surface,
                                        RoundedCornerShape(16.dp),
                                    )
                                    .clickable { detail = exercise }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier
                                        .size(42.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            RoundedCornerShape(14.dp),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = SportGreenMid,
                                    )
                                }
                                Spacer(Modifier.size(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        exercise.name,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        "${exercise.category.label} • ${exercise.difficulty.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (exercise.isCustom) {
                                    IconButton(onClick = { viewModel.delete(exercise.id) }) {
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
                        BadgeText(exercise.category.label)
                        BadgeText(exercise.difficulty.label)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(exercise.description, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "عضلات درگیر: ${exercise.muscles}",
                        style = MaterialTheme.typography.labelMedium,
                    )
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
                                .background(
                                    androidx.compose.ui.graphics.Color.Black,
                                    RoundedCornerShape(12.dp),
                                ),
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
                    } else {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "برای این حرکت ویدئو ثبت نشده است؛ می‌توانید هنگام ویرایش، " +
                                "نشانی ویدئو را اضافه کنید.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { detail = null }) { Text("بستن") } },
        )
    }

    if (adding) {
        AddExerciseDialog(
            onDismiss = { adding = false },
            onSave = { name, category, description, muscles, difficulty, safety, video ->
                viewModel.save(name, category, description, muscles, difficulty, safety, video, null)
                adding = false
            },
        )
    }
}

@Composable
private fun BadgeText(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = SportGreen,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun AddExerciseDialog(
    onDismiss: () -> Unit,
    onSave: (String, ExerciseCategory, String, String, Difficulty, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExerciseCategory.STRENGTH) }
    var description by remember { mutableStateOf("") }
    var muscles by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf(Difficulty.MEDIUM) }
    var safety by remember { mutableStateOf("") }
    var video by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("افزودن حرکت جدید") },
        text = {
            Column(
                Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("نام حرکت") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                ChoiceChips(
                    options = ExerciseCategory.entries.map { it.label },
                    selected = category.label,
                    onSelect = { label ->
                        category = ExerciseCategory.entries.first { it.label == label }
                    },
                )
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
                    value = description, onValueChange = { description = it },
                    label = { Text("توضیح فارسی") }, modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = muscles, onValueChange = { muscles = it },
                    label = { Text("عضلات درگیر") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = safety, onValueChange = { safety = it },
                    label = { Text("نکات ایمنی") }, modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = video, onValueChange = { video = it },
                    label = { Text("نشانی ویدئو (اختیاری)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(name, category, description, muscles, difficulty, safety, video)
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}
