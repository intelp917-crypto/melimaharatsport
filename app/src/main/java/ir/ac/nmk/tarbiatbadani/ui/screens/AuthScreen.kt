package ir.ac.nmk.tarbiatbadani.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.PrimaryButton
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.AuthViewModel
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMintSoft
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange

@Composable
fun AuthScreen(onLoggedIn: () -> Unit, viewModel: AuthViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.loggedIn) {
        if (state.loggedIn) onLoggedIn()
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            Box(
                Modifier
                    .size(84.dp)
                    .background(SportMintSoft, RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Default.FitnessCenter, contentDescription = null,
                    tint = SportGreen, modifier = Modifier.size(42.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "تربیت بدنی ملی مهارت",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "ورود مربی، ورزشکار و والد",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))

            if (state.step == 0) {
                ChoiceChips(
                    options = listOf("ورود با موبایل", "ورود با ایمیل"),
                    selected = if (state.useEmail) "ورود با ایمیل" else "ورود با موبایل",
                    onSelect = { viewModel.setUseEmail(it.contains("ایمیل")) },
                )
                Spacer(Modifier.height(16.dp))
                if (state.useEmail) {
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = viewModel::setEmail,
                        label = { Text("ایمیل") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    OutlinedTextField(
                        value = state.phone,
                        onValueChange = viewModel::setPhone,
                        label = { Text("شماره موبایل") },
                        placeholder = { Text("۰۹۱۲۱۲۳۴۵۶۷") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.name,
                    onValueChange = viewModel::setName,
                    label = { Text("نام و نام خانوادگی") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "نقش کاربری",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                ChoiceChips(
                    options = ir.ac.nmk.tarbiatbadani.domain.model.Role.entries.map { it.label },
                    selected = state.role.label,
                    onSelect = { label ->
                        viewModel.setRole(
                            ir.ac.nmk.tarbiatbadani.domain.model.Role.entries
                                .first { it.label == label },
                        )
                    },
                )
                if (state.error != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        state.error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(20.dp))
                PrimaryButton(
                    text = "دریافت کد تأیید",
                    onClick = viewModel::requestCode,
                    enabled = !state.busy,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "ورود مهمان غیرفعال است. حساب‌های نمونه: مربی ۰۹۱۲۱۲۳۴۵۶۷ — " +
                        "ورزشکار ۰۹۳۵۱۲۳۴۵۶۷ — والد ۰۹۱۲۱۱۱۲۲۳۳",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            } else {
                Text(
                    "کد تأیید ارسال‌شده به " +
                        (if (state.useEmail) state.email else state.phone),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(SportMintSoft, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Lock, contentDescription = null,
                            tint = SportGreen, modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            "کد تأیید آزمایشی: ${state.code}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SportGreen,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = state.otp,
                    onValueChange = viewModel::setOtp,
                    label = { Text("کد ۶ رقمی") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        state.error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Spacer(Modifier.height(18.dp))
                PrimaryButton(
                    text = if (state.busy) "در حال ورود…" else "تأیید و ورود",
                    onClick = viewModel::verify,
                    enabled = !state.busy,
                    color = SportGreen,
                )
                TextButton(onClick = viewModel::back) {
                    Text("ویرایش اطلاعات ورود", color = SportOrange)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
