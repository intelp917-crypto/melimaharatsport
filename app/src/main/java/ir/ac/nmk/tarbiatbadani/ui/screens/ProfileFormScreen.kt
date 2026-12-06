package ir.ac.nmk.tarbiatbadani.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import ir.ac.nmk.tarbiatbadani.domain.model.Gender
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.fitnessLevels
import ir.ac.nmk.tarbiatbadani.domain.model.goalOptions
import ir.ac.nmk.tarbiatbadani.domain.model.sportOptions
import ir.ac.nmk.tarbiatbadani.ui.components.AppField
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.JalaliDateField
import ir.ac.nmk.tarbiatbadani.ui.components.PrimaryButton
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.ProfileFormViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun ProfileFormScreen(
    profileId: Long,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: ProfileFormViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var cameraFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(profileId) { viewModel.load(profileId) }
    LaunchedEffect(state.saved) { if (state.saved) onSaved() }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        uri?.let { viewModel.setPhoto(copyToInternal(context, it) ?: it.toString()) }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success) cameraFile?.let { viewModel.setPhoto(it.absolutePath) }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val file = newImageFile(context)
            cameraFile = file
            val uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", file,
            )
            cameraLauncher.launch(uri)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar(if (profileId > 0) "ویرایش پروفایل" else "ثبت ورزشکار جدید", onBack) },
    ) { padding ->
        LazyColumn(
            Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SectionCard(title = "تصویر پروفایل") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(84.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (state.photoPath != null) {
                                AsyncImage(
                                    model = File(state.photoPath!!),
                                    contentDescription = "تصویر پروفایل",
                                    modifier = Modifier.size(84.dp),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                )
                            } else {
                                Text(
                                    state.firstName.take(1).ifBlank { "؟" },
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                            }
                        }
                        Spacer(Modifier.size(14.dp))
                        Column {
                            TextButton(onClick = {
                                galleryLauncher.launch(
                                    androidx.activity.result.PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly,
                                    ),
                                )
                            }) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text("انتخاب از گالری")
                            }
                            TextButton(onClick = {
                                permissionLauncher.launch(android.Manifest.permission.CAMERA)
                            }) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text("گرفتن عکس با دوربین")
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "اطلاعات فردی") {
                    AppField(
                        "نام", state.firstName, viewModel::setFirstName,
                        error = state.errors["firstName"],
                    )
                    Spacer(Modifier.height(10.dp))
                    AppField(
                        "نام خانوادگی", state.lastName, viewModel::setLastName,
                        error = state.errors["lastName"],
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        JalaliDateField(
                            label = "تاریخ تولد (شمسی)",
                            value = state.birthDate,
                            onValueChange = viewModel::setBirthDate,
                            error = state.errors["birthDate"],
                            modifier = Modifier.weight(1f),
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                "سن: ${JalaliDate.age(state.birthDate)} سال",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                "میلادی: ${JalaliDate.prettyGregorian(state.birthDate)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("جنسیت", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    ChoiceChips(
                        options = Gender.entries.map { it.label },
                        selected = state.gender.label,
                        onSelect = { label ->
                            viewModel.setGender(Gender.entries.first { it.label == label })
                        },
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppField(
                            "قد (سانتی‌متر)", state.height, viewModel::setHeight,
                            error = state.errors["height"],
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f),
                        )
                        AppField(
                            "وزن (کیلوگرم)", state.weight, viewModel::setWeight,
                            error = state.errors["weight"],
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    val bmi = state.bmi
                    Text(
                        if (bmi > 0) {
                            "BMI: ${String.format(java.util.Locale.US, "%.1f", bmi)} " +
                                "(${ir.ac.nmk.tarbiatbadani.domain.model.FitnessMath.bmiLabel(bmi)})"
                        } else {
                            "BMI پس از وارد کردن قد و وزن محاسبه می‌شود."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(10.dp))
                    AppField(
                        "شماره تماس", state.phone, viewModel::setPhone,
                        placeholder = "۰۹۱۲۱۲۳۴۵۶۷",
                        error = state.errors["phone"],
                        keyboardType = KeyboardType.Phone,
                    )
                }
            }

            item {
                SectionCard(title = "اطلاعات ورزشی") {
                    Text("رشته‌ی ورزشی", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    ChoiceChips(
                        options = sportOptions, selected = state.sport,
                        onSelect = viewModel::setSport,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("سطح آمادگی جسمانی", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    ChoiceChips(
                        options = fitnessLevels, selected = state.fitnessLevel,
                        onSelect = viewModel::setFitnessLevel,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("اهداف ورزشی", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    ChoiceChips(
                        options = goalOptions, selected = null,
                        onSelect = { goal ->
                            val goals = state.goals.split(",").map { it.trim() }
                                .filter { it.isNotEmpty() }
                            val updated = if (goals.contains(goal)) {
                                goals - goal
                            } else {
                                goals + goal
                            }
                            viewModel.setGoals(updated.joinToString(", "))
                        },
                    )
                    if (state.goals.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "انتخاب‌شده: ${state.goals}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    AppField(
                        "سابقه‌ی ورزشی", state.history, viewModel::setHistory,
                        singleLine = false, placeholder = "سابقه‌ی تمرین و مسابقات",
                    )
                    Spacer(Modifier.height(10.dp))
                    AppField(
                        "رکوردهای شخصی", state.personalRecords, viewModel::setPersonalRecords,
                        singleLine = false, placeholder = "مثلاً دوی ۴۰ متر: ۵.۸ ثانیه",
                    )
                }
            }

            item {
                SectionCard(title = "والدین و گروه") {
                    AppField("نام والد / سرپرست", state.guardianName, viewModel::setGuardianName)
                    Spacer(Modifier.height(10.dp))
                    AppField(
                        "شماره تماس والد", state.guardianPhone, viewModel::setGuardianPhone,
                        keyboardType = KeyboardType.Phone,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "گروه / کلاس / تیم ورزشی",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(Modifier.height(6.dp))
                    ChoiceChips(
                        options = listOf("بدون گروه") + state.groups.map { it.name },
                        selected = state.groups.firstOrNull { it.id == state.groupId }?.name
                            ?: "بدون گروه",
                        onSelect = { label ->
                            viewModel.setGroup(
                                state.groups.firstOrNull { it.name == label }?.id,
                            )
                        },
                    )
                }
            }

            if (state.errors["general"] != null) {
                item {
                    Text(
                        state.errors["general"]!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            item {
                PrimaryButton(
                    text = if (state.saving) "در حال ذخیره…" else "ذخیره‌ی پروفایل",
                    onClick = viewModel::save,
                    enabled = !state.saving,
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

private fun newImageFile(context: Context): File {
    val dir = File(context.filesDir, "images").apply { mkdirs() }
    return File(dir, "profile_${System.currentTimeMillis()}.jpg")
}

/** کپی تصویر انتخاب‌شده به حافظه‌ی داخلی برنامه (فشرده‌سازی سبک) */
private fun copyToInternal(context: Context, uri: Uri): String? {
    return runCatching {
        val target = newImageFile(context)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(target).use { output -> input.copyTo(output) }
        }
        target.absolutePath
    }.getOrNull()
}
