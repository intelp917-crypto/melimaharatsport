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
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.data.local.entity.InjuryEntity
import ir.ac.nmk.tarbiatbadani.domain.model.InjurySeverity
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.JalaliDateField
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.PrimaryButton
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.theme.SportRed
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.HealthViewModel

@Composable
fun HealthScreen(
    profileId: Long,
    onBack: () -> Unit,
    viewModel: HealthViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var adding by remember { mutableStateOf(false) }

    var ready by remember { mutableStateOf(true) }
    var pain by remember { mutableStateOf("0") }
    var allergies by remember { mutableStateOf("") }
    var restrictions by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    LaunchedEffect(profileId) { viewModel.load(profileId) }
    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }
    LaunchedEffect(state.profile?.id) {
        state.notes.firstOrNull()?.let {
            allergies = it.allergies
            restrictions = it.restrictedMovements
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("سلامت، آسیب و محرمانگی", onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("ثبت آسیب")
            }
        },
    ) { padding ->
        if (state.loading) {
            LoadingBox()
            return@Scaffold
        }
        val profile = state.profile
        if (profile == null) {
            EmptyState(
                Icons.Default.HealthAndSafety, "پروفایلی انتخاب نشده",
                "برای ثبت اطلاعات سلامت ابتدا ورزشکار را انتخاب کنید.",
            )
            return@Scaffold
        }
        val active = state.injuries.filter { it.active }

        LazyColumn(
            Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.profiles.size > 1) {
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

            if (active.isNotEmpty()) {
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(SportRed.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = SportRed)
                        Spacer(Modifier.size(8.dp))
                        Column {
                            Text(
                                "محدودیت فعال — تخصیص تمرین نیازمند تأیید مربی",
                                style = MaterialTheme.typography.labelMedium,
                                color = SportRed,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                active.joinToString("؛ ") {
                                    "${it.bodyPart}: ${it.movementLimitation.ifBlank { it.type }}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SportRed,
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "آسیب‌های ورزشی ${profile.fullName}") {
                    if (state.injuries.isEmpty()) {
                        Text(
                            "آسیبی ثبت نشده است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        state.injuries.forEach { injury ->
                            InjuryRow(
                                injury = injury,
                                onToggle = { viewModel.toggleActive(injury) },
                                onDelete = { viewModel.deleteInjury(injury.id) },
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "چک‌لیست آمادگی پیش از تمرین") {
                    Text("آمادگی جسمانی امروز", style = MaterialTheme.typography.labelMedium)
                    ChoiceChips(
                        options = listOf("آماده‌ی تمرین", "آماده نیست"),
                        selected = if (ready) "آماده‌ی تمرین" else "آماده نیست",
                        onSelect = { ready = it == "آماده‌ی تمرین" },
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pain,
                        onValueChange = { pain = it.filter(Char::isDigit) },
                        label = { Text("شدت درد پس از تمرین (۰ تا ۱۰)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = allergies, onValueChange = { allergies = it },
                        label = { Text("حساسیت‌ها و هشدارهای ضروری") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = restrictions, onValueChange = { restrictions = it },
                        label = { Text("محدودیت‌های حرکتی امروز") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = note, onValueChange = { note = it },
                        label = { Text("یادداشت مربی") }, modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("ذخیره‌ی چک‌لیست سلامت", {
                        viewModel.saveChecklist(
                            ready, (pain.toIntOrNull() ?: 0).coerceIn(0, 10),
                            allergies, restrictions, note,
                        )
                    })
                }
            }

            item {
                SectionCard(title = "سابقه‌ی چک‌لیست‌ها") {
                    if (state.notes.isEmpty()) {
                        Text(
                            "سابقه‌ای ثبت نشده است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        state.notes.take(8).forEach { item ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "${JalaliDate.pretty(item.dateJalali)} • " +
                                            if (item.readyForTraining) "آماده" else "آماده نبود",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        "درد: ${item.painLevel}/۱۰" +
                                            (if (item.note.isNotBlank()) " — ${item.note}" else ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (!item.readyForTraining) {
                                    Text(
                                        "هشدار",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SportRed,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "اطلاعات سلامت فقط برای مربی همین گروه قابل مشاهده است و به صورت رمزنگاری‌شده " +
                        "در دستگاه ذخیره می‌شود.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (adding) {
        AddInjuryDialog(
            onDismiss = { adding = false },
            onSave = { type, bodyPart, severity, limitation, restUntil, referral, doctorNote, notes ->
                viewModel.saveInjury(
                    type, bodyPart, severity, limitation, restUntil, referral, doctorNote, notes,
                )
                adding = false
            },
        )
    }
}

@Composable
private fun InjuryRow(
    injury: InjuryEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "${injury.type} — ${injury.bodyPart}",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    "${injury.severity.label} • ${JalaliDate.pretty(injury.dateJalali)}" +
                        if (injury.restUntilJalali.isNotBlank()) {
                            " • استراحت تا ${JalaliDate.pretty(injury.restUntilJalali)}"
                        } else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = injury.active, onCheckedChange = { onToggle() })
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete, contentDescription = "حذف",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
        if (injury.movementLimitation.isNotBlank()) {
            Text(
                "محدودیت: ${injury.movementLimitation}",
                style = MaterialTheme.typography.labelSmall,
                color = SportRed,
            )
        }
        if (injury.doctorReferral) {
            Text(
                "ارجاع به پزشک: ${injury.doctorNote.ifBlank { "بله" }}",
                style = MaterialTheme.typography.labelSmall,
                color = SportGreen,
            )
        }
    }
}

@Composable
private fun AddInjuryDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, InjurySeverity, String, String, Boolean, String, String) -> Unit,
) {
    var type by remember { mutableStateOf("") }
    var bodyPart by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf(InjurySeverity.MILD) }
    var limitation by remember { mutableStateOf("") }
    var restUntil by remember { mutableStateOf(JalaliDate.today()) }
    var referral by remember { mutableStateOf(false) }
    var doctorNote by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت آسیب ورزشی") },
        text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = type, onValueChange = { type = it },
                    label = { Text("نوع آسیب") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = bodyPart, onValueChange = { bodyPart = it },
                    label = { Text("ناحیه‌ی بدن") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text("شدت", style = MaterialTheme.typography.labelMedium)
                ChoiceChips(
                    options = InjurySeverity.entries.map { it.label },
                    selected = severity.label,
                    onSelect = { label ->
                        severity = InjurySeverity.entries.first { it.label == label }
                    },
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = limitation, onValueChange = { limitation = it },
                    label = { Text("محدودیت حرکتی (مثلاً پرهیز از پرش)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                JalaliDateField(
                    label = "استراحت تا تاریخ",
                    value = restUntil,
                    onValueChange = { restUntil = it },
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = referral, onCheckedChange = { referral = it })
                    Spacer(Modifier.size(8.dp))
                    Text("ارجاع به پزشک", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedTextField(
                    value = doctorNote, onValueChange = { doctorNote = it },
                    label = { Text("یادداشت پزشک") }, modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text("یادداشت مربی") }, modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    type, bodyPart, severity, limitation, restUntil, referral, doctorNote, notes,
                )
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}
