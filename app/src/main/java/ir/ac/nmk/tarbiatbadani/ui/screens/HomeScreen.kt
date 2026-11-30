package ir.ac.nmk.tarbiatbadani.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.Role
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.InfoRow
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.ProgressPill
import ir.ac.nmk.tarbiatbadani.ui.components.RatingBadge
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.components.StatCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onOpenAthlete: (Long) -> Unit,
    onAddAthlete: () -> Unit,
    onOpenAssessment: (Long) -> Unit,
    onOpenGroups: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenTraining: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHealth: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    if (state.loading) {
        LoadingBox()
        return
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(SportGreen, SportGreenMid, Color(0xFF1F8A63)),
                            ),
                            RoundedCornerShape(24.dp),
                        )
                        .padding(18.dp),
                ) {
                    Column {
                        Text(
                            "${greeting()}، ${state.name.ifBlank { "کاربر" }}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${state.role.label} • ${JalaliDate.pretty(JalaliDate.today())}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SportMint,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MiniStat(
                                "${state.profiles.size}", "ورزشکار", Modifier.weight(1f),
                            )
                            MiniStat(
                                "${state.averageOverall}", "میانگین امتیاز", Modifier.weight(1f),
                            )
                            MiniStat(
                                "${state.resultCount}", "نتیجه‌ی ثبت‌شده", Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            if (state.role == Role.COACH) {
                item {
                    SectionCard(title = "دسترسی سریع") {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuickAction("ورزشکار جدید", Icons.Default.Add, onAddAthlete, Modifier.weight(1f))
                            QuickAction("حضور و غیاب", Icons.Default.CalendarMonth, onOpenGroups, Modifier.weight(1f))
                            QuickAction("گزارش‌ها", Icons.Default.Assessment, onOpenReports, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuickAction("بانک حرکات", Icons.Default.FitnessCenter, onOpenTraining, Modifier.weight(1f))
                            QuickAction("گروه‌ها", Icons.Default.Groups, onOpenGroups, Modifier.weight(1f))
                            QuickAction("تنظیمات", Icons.Default.Settings, onOpenSettings, Modifier.weight(1f))
                        }
                    }
                }

                item {
                    SectionCard(title = "ورزشکاران اخیر") {
                        if (state.profiles.isEmpty()) {
                            EmptyState(
                                Icons.Default.Person, "هنوز ورزشکاری ثبت نشده",
                                "با دکمه‌ی «ورزشکار جدید» اولین پروفایل را ایجاد کنید.",
                            )
                        } else {
                            state.profiles.take(5).forEach { profile ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenAthlete(profile.id) }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AvatarCircle(profile.firstName.take(1))
                                    Spacer(Modifier.size(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            profile.fullName,
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                        Text(
                                            "${profile.sport} • ${JalaliDate.age(profile.birthDateJalali)} سال" +
                                                " • ${profile.fitnessLevel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.outline,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // ورزشکار یا والد: کارت اختصاصی
                val profile = state.myProfile
                if (profile == null) {
                    item {
                        EmptyState(
                            Icons.Default.Person, "پروفایلی به حساب شما متصل نیست",
                            "برای اتصال پروفایل با مربی هماهنگ کنید.",
                        )
                    }
                } else {
                    item {
                        SectionCard(title = "کارت آمادگی جسمانی") {
                            InfoRow("نام", profile.fullName)
                            InfoRow("رشته ورزشی", profile.sport)
                            InfoRow("گروه", state.groups.firstOrNull { it.id == profile.groupId }?.name ?: "—")
                            InfoRow("امتیاز کلی", "${state.myOverall} از ۱۰۰")
                            InfoRow(
                                "BMI",
                                String.format(
                                    java.util.Locale.US, "%.1f",
                                    ir.ac.nmk.tarbiatbadani.domain.model.FitnessMath.bmi(
                                        profile.heightCm, profile.weightKg,
                                    ),
                                ),
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatCard(
                                    "حضور در تمرین", "${state.attendance.percent}", "٪",
                                    Modifier.weight(1f),
                                )
                                StatCard(
                                    "جلسات", "${state.attendance.total}", "جلسه",
                                    Modifier.weight(1f), accent = SportOrange,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            androidx.compose.material3.Button(
                                onClick = { onOpenAssessment(profile.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text("مشاهده‌ی کارنامه و نمودار پیشرفت")
                            }
                        }
                    }
                    item {
                        SectionCard(title = "آخرین نتایج تست‌ها") {
                            state.myEvaluations.filter { it.hasResult }.take(5).forEach { evaluation ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            evaluation.type.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                        Text(
                                            "${evaluation.value} ${evaluation.type.unit} • " +
                                                JalaliDate.pretty(evaluation.date),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    RatingBadge(evaluation.rating)
                                }
                            }
                            if (state.myEvaluations.none { it.hasResult }) {
                                Text(
                                    "نتیجه‌ای ثبت نشده است.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    item {
                        SectionCard(title = "سلامت و تمرین") {
                            InfoRow("محدودیت فعال", "برای مشاهده با مربی تماس بگیرید")
                            Spacer(Modifier.height(8.dp))
                            androidx.compose.material3.Button(
                                onClick = { onOpenTraining() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                            ) { Text("مشاهده برنامه‌های تمرینی من") }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "درباره‌ی اپ") {
                    Text(
                        "مربی: حسین امیری",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        "برنامه‌نویس: سیامک رویتوند غیاثوند",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        "دانشگاه ملی مهارت کرج (شهید بهشتی)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = SportMint)
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = SportGreenMid, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun AvatarCircle(letter: String) {
    Box(
        Modifier
            .size(40.dp)
            .background(SportMint, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(letter, style = MaterialTheme.typography.titleMedium, color = SportGreen)
    }
}

private fun greeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "صبح بخیر"
        hour < 17 -> "وقت بخیر"
        else -> "شب بخیر"
    }
}
