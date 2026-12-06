package ir.ac.nmk.tarbiatbadani.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.PrimaryButton
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onThemeChange: (String) -> Unit,
    onProfileChange: (String, String) -> Unit,
    onOpenAbout: () -> Unit,
    onOpenStandards: () -> Unit,
    onOpenGroups: () -> Unit,
    onOpenTools: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    var name by remember(state.coachName) { mutableStateOf(state.coachName) }
    var school by remember(state.schoolName) { mutableStateOf(state.schoolName) }
    var pin by remember(state.pin) { mutableStateOf(state.pin) }

    val zipSaver = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri: Uri? -> uri?.let(viewModel::exportBackup) }
    val zipPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? -> uri?.let(viewModel::restoreBackup) }
    val csvSaver = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri: Uri? -> uri?.let(viewModel::exportCsv) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("تنظیمات", onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SectionCard(title = "مشخصات مربی") {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("نام مربی") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = school,
                        onValueChange = { school = it },
                        label = { Text("آموزشگاه / مدرسه") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton(
                        "ذخیره‌ی مشخصات",
                        {
                            viewModel.saveProfile(name, school)
                            onProfileChange(name.trim(), school.trim())
                        },
                        icon = Icons.Default.Save,
                    )
                }
            }

            item {
                SectionCard(title = "ظاهر برنامه") {
                    ChoiceChips(
                        options = listOf("سیستم", "روشن", "تاریک"),
                        selected = when (state.themeMode) {
                            "light" -> "روشن"
                            "dark" -> "تاریک"
                            else -> "سیستم"
                        },
                        onSelect = { label ->
                            val mode = when (label) {
                                "روشن" -> "light"
                                "تاریک" -> "dark"
                                else -> "system"
                            }
                            viewModel.refreshTheme(mode)
                            onThemeChange(mode)
                        },
                    )
                }
            }

            item {
                SectionCard(title = "قفل برنامه") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = SportGreenMid)
                        Spacer(Modifier.size(8.dp))
                        Text(
                            "قفل با رمز و اثر انگشت",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = state.lockEnabled,
                            onCheckedChange = { enabled -> viewModel.setLock(enabled, pin) },
                        )
                    }
                    if (state.lockEnabled) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = pin,
                            onValueChange = { pin = it.filter(Char::isDigit).take(6) },
                            label = { Text("رمز ۴ رقمی") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        TextButton(onClick = { viewModel.setLock(true, pin) }) {
                            Text("ذخیره‌ی رمز")
                        }
                    }
                }
            }

            item {
                SectionCard(title = "داده‌ها و پشتیبان") {
                    Text(
                        "${state.studentCount} دانش‌آموز • ${state.classCount} کلاس • " +
                            "${state.sessionCount} جلسه • ${state.resultCount} نتیجه‌ی آزمون",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryButton(
                            "پشتیبان کامل", { zipSaver.launch("tarbiat-badani-backup.zip") },
                            Modifier.weight(1f), icon = Icons.Default.Backup,
                        )
                        PrimaryButton(
                            "بازگردانی", { zipPicker.launch(arrayOf("application/zip", "application/octet-stream")) },
                            Modifier.weight(1f), icon = Icons.Default.Restore,
                            color = SportGreenMid,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryButton(
                            "خروجی CSV", { csvSaver.launch("tarbiat-badani-data.csv") },
                            Modifier.weight(1f), icon = Icons.Default.Upload,
                            color = SportOrange,
                        )
                        PrimaryButton(
                            "کلاس‌ها", onOpenGroups,
                            Modifier.weight(1f), icon = Icons.Default.Groups,
                            color = SportGreen,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "پشتیبان شامل دیتابیس و عکس‌های دانش‌آموزان است. برای بازگردانی، پس از " +
                            "انتخاب فایل، اپ را ببندید و دوباره باز کنید.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (state.pendingRestore) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "بازگردانی در انتظار بازکردن دوباره‌ی اپ است.",
                            style = MaterialTheme.typography.labelSmall,
                            color = SportOrange,
                        )
                    }
                }
            }

            item {
                SectionCard(title = "ابزارها") {
                    LinkRow("جداول نرم مرجع (قابل ویرایش)", Icons.Default.Rule, onOpenStandards)
                    Spacer(Modifier.height(6.dp))
                    LinkRow("ابزارهای بیشتر (برنامه تمرین و بانک حرکات)", Icons.Default.SettingsSuggest, onOpenTools)
                    Spacer(Modifier.height(6.dp))
                    LinkRow("درباره‌ی اپ", Icons.Default.Info, onOpenAbout)
                }
            }

            item {
                Text(
                    "تربیت بدنی ملی مهارت — دستیار آفلاین مربی • نسخه ۱.۰.۱",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun LinkRow(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = SportGreenMid)
        Spacer(Modifier.size(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("درباره‌ی اپ", onBack) },
    ) { padding ->
        LazyColumn(
            Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary,
                                ),
                            ),
                            RoundedCornerShape(24.dp),
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "دستیار آفلاین مربی",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "حضور و غیاب و آزمون آمادگی جسمانی",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "نسخه ۱.۱.۱ • بدون اینترنت",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                    )
                }
            }
            item {
                SectionCard(title = "دو کار اصلی این اپ") {
                    Text(
                        "۱) حضور و غیاب سریع کل کلاس؛ همه از پیش «حاضر» هستند و فقط " +
                            "استثناها را لمس می‌کنید.\n" +
                            "۲) آزمون کلاسی؛ نتیجه‌ی هر دانش‌آموز را یک‌جا وارد می‌کنید و " +
                            "کارنامه و رتبه‌بندی می‌گیرید.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            item {
                SectionCard(title = "شناسنامه") {
                    Text(
                        "برنامه‌نویسی پیشرفته ۲",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "برنامه‌نویس: سیامک رویتوند غیاثوند",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "دانشگاه ملی مهارت کرج (شهید بهشتی)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SportGreenMid,
                    )
                }
            }
            item {
                SectionCard(title = "حریم خصوصی") {
                    Text(
                        "این اپ هیچ مجوز اینترنتی ندارد؛ همه‌ی داده‌های دانش‌آموزان روی همین " +
                            "گوشی می‌ماند. برای جابه‌جایی یا نگه‌داری، از پشتیبان ZIP استفاده کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                Text(
                    "ایده‌های تجربه‌ی کاربری از پروژه‌ی متن‌باز GymMane الهام گرفته شده است " +
                        "(بدون استفاده از کد یا تصاویر آن).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun LockScreen(pin: String, onUnlock: () -> Unit) {
    val context = LocalContext.current
    var entered by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val activity = context as? FragmentActivity

    fun tryBiometric() {
        val manager = BiometricManager.from(context)
        if (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) !=
            BiometricManager.BIOMETRIC_SUCCESS || activity == null
        ) {
            error = "اثر انگشت روی این دستگاه فعال نیست."
            return
        }
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(context),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onUnlock()
                }
            },
        )
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle("ورود به تربیت بدنی ملی مهارت")
                .setNegativeButtonText("انصراف")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .build(),
        )
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                Icons.Default.Lock, contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(52.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "برنامه قفل است",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "برای ورود رمز را وارد کنید یا از اثر انگشت استفاده کنید.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = entered,
                onValueChange = {
                    entered = it.filter(Char::isDigit).take(6)
                    error = null
                },
                label = { Text("رمز عبور") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            if (error != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    error!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.errorContainer,
                            RoundedCornerShape(10.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                "ورود", {
                    if (entered == pin && pin.isNotBlank()) onUnlock()
                    else error = "رمز نادرست است."
                },
                color = SportOrange,
            )
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = { tryBiometric() }) {
                Icon(
                    Icons.Default.Fingerprint, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    "ورود با اثر انگشت",
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}
