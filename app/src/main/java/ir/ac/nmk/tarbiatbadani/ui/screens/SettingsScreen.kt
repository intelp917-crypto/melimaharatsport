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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
    onBack: (() -> Unit)? = null,
    onLogout: () -> Unit,
    onThemeChange: (String) -> Unit,
    onOpenAbout: () -> Unit,
    onOpenStandards: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var apiKey by remember(state.aiKey) { mutableStateOf(state.aiKey) }
    var baseUrl by remember(state.aiBaseUrl) { mutableStateOf(state.aiBaseUrl) }
    var model by remember(state.aiModel) { mutableStateOf(state.aiModel) }
    var keyVisible by remember { mutableStateOf(false) }
    var lockEnabled by remember(state.lockEnabled) { mutableStateOf(state.lockEnabled) }
    var pin by remember(state.pin) { mutableStateOf(state.pin) }
    var pendingCsv by remember { mutableStateOf<String?>(null) }

    val saver = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri: Uri? ->
        uri?.let { target ->
            pendingCsv?.let { csv -> writeCsv(context, target, csv) }
        }
        pendingCsv = null
    }

    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }
    LaunchedEffect(state.backupCsv) {
        state.backupCsv?.let {
            pendingCsv = it
            saver.launch("fitness-backup.csv")
            viewModel.consumeBackup()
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
                SectionCard(title = "حساب کاربری") {
                    Text(state.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        state.role.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton(
                        "خروج از حساب", onLogout,
                        icon = Icons.Default.Logout, color = MaterialTheme.colorScheme.error,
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
                            checked = lockEnabled,
                            onCheckedChange = {
                                lockEnabled = it
                                viewModel.setLock(it, pin)
                            },
                        )
                    }
                    if (lockEnabled) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = pin,
                            onValueChange = { pin = it.filter(Char::isDigit).take(6) },
                            label = { Text("رمز ۴ تا ۶ رقمی") },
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
                SectionCard(title = "هوش مصنوعی") {
                    Text(
                        "با وارد کردن کلید API (سازگار با OpenAI) برنامه‌ی هوشمند از مدل ابری " +
                            "گرفته می‌شود. بدون کلید، موتور آفلاین if-then فعال است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text("کلید API") },
                        singleLine = true,
                        visualTransformation = if (keyVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { keyVisible = !keyVisible }) {
                                Icon(
                                    if (keyVisible) Icons.Default.VisibilityOff
                                    else Icons.Default.Visibility,
                                    contentDescription = null,
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = baseUrl, onValueChange = { baseUrl = it },
                        label = { Text("نشانی سرویس (Base URL)") }, singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = model, onValueChange = { model = it },
                        label = { Text("نام مدل") }, singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton(
                        "ذخیره‌ی تنظیمات مدل",
                        { viewModel.saveAi(apiKey, baseUrl, model) },
                        color = SportGreenMid,
                    )
                }
            }

            item {
                SectionCard(title = "پشتیبان‌گیری و داده‌ها") {
                    PrimaryButton(
                        "تهیه‌ی پشتیبان CSV",
                        viewModel::prepareBackup,
                        icon = Icons.Default.Backup,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "فایل CSV شامل پروفایل‌ها و تمام نتایج تست‌ها است و در واتساپ یا ایمیل " +
                            "قابل ارسال است.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .clickable { onOpenStandards() }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Rule, contentDescription = null, tint = SportGreenMid)
                        Spacer(Modifier.size(8.dp))
                        Text(
                            "جداول نرم مرجع (قابل ویرایش)",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .clickable { onOpenAbout() }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = SportGreenMid)
                        Spacer(Modifier.size(8.dp))
                        Text(
                            "درباره‌ی اپ",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                Text(
                    "تربیت بدنی ملی مهارت — نسخه ۱.۰.۰",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))
            }
        }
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
                            Brush.linearGradient(listOf(SportGreen, SportGreenMid)),
                            RoundedCornerShape(24.dp),
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "تربیت بدنی ملی مهارت",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "آمادگی جسمانی و ارزیابی ورزشی",
                        style = MaterialTheme.typography.bodySmall,
                        color = SportMint,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "نسخه ۱.۰.۰",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                }
            }
            item {
                SectionCard(title = "شناسنامه") {
                    Text("مربی: حسین امیری", style = MaterialTheme.typography.bodyMedium)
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
                SectionCard(title = "امکانات اپ") {
                    listOf(
                        "پروفایل کامل ورزشکار با BMI و سن شمسی خودکار",
                        "هشت تست استاندارد آمادگی جسمانی با نمودار پیشرفت و کارنامه",
                        "بانک حرکات با دسته‌بندی، جستجو و ویدئو",
                        "برنامه‌ی تمرینی فردی و گروهی با ست، تکرار، استراحت و شدت",
                        "کلاس و گروه، حضور و غیاب سریع و گزارش ماهانه",
                        "سلامت، آسیب و محدودیت حرکتی با هشدار تمرین متضاد",
                        "گزارش فردی و گروهی، پروفایل راداری و خروجی PDF/CSV",
                        "تولید برنامه و تحلیل پیشرفت با هوش مصنوعی و حالت آفلاین",
                    ).forEach {
                        Text(
                            "• $it",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }
            }
            item {
                Text(
                    "اطلاعات سلامت و آسیب فقط برای مربی همان گروه قابل دسترسی است. " +
                        "داده‌ها به صورت محلی و رمزنگاری‌شده نگهداری می‌شوند.",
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
        val allowed = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (manager.canAuthenticate(allowed) != BiometricManager.BIOMETRIC_SUCCESS || activity == null) {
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
            .background(Brush.verticalGradient(listOf(SportGreen, SportGreenMid))),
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
                tint = SportOrange, modifier = Modifier.size(52.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "برنامه قفل است",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "برای ورود رمز عبور را وارد کنید یا از اثر انگشت استفاده کنید.",
                style = MaterialTheme.typography.labelMedium,
                color = SportMint,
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
                    color = Color(0xFFFFC9C9),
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
                Icon(Icons.Default.Fingerprint, contentDescription = null, tint = Color.White)
                Spacer(Modifier.size(6.dp))
                Text("ورود با اثر انگشت", color = Color.White)
            }
        }
    }
}

private fun writeCsv(context: Context, uri: Uri, csv: String) {
    runCatching {
        context.contentResolver.openOutputStream(uri)?.use {
            it.write(csv.toByteArray(Charsets.UTF_8))
        }
    }
}
