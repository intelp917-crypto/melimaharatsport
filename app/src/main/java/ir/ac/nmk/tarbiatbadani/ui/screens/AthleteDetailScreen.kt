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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.local.entity.InjuryEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.model.AttendanceStats
import ir.ac.nmk.tarbiatbadani.data.model.TestEvaluation
import ir.ac.nmk.tarbiatbadani.domain.model.FitnessMath
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.EvaluationList
import ir.ac.nmk.tarbiatbadani.ui.components.InfoRow
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.PrimaryButton
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.components.StatCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class AthleteDetailState(
    val loading: Boolean = true,
    val profile: ProfileEntity? = null,
    val groupName: String = "",
    val evaluations: List<TestEvaluation> = emptyList(),
    val overall: Int = 0,
    val attendance: AttendanceStats = AttendanceStats(),
    val injuries: List<InjuryEntity> = emptyList(),
)

@HiltViewModel
class AthleteDetailViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AthleteDetailState())
    val state: StateFlow<AthleteDetailState> = _state.asStateFlow()

    fun load(profileId: Long) {
        viewModelScope.launch {
            val profile = repository.profileOnce(profileId)
            val group = profile?.groupId?.let { repository.group(it) }
            _state.update {
                it.copy(
                    loading = false,
                    profile = profile,
                    groupName = group?.name ?: "",
                    evaluations = repository.evaluations(profileId),
                    overall = repository.overallScore(profileId),
                    attendance = repository.attendanceStats(profileId),
                    injuries = repository.injuriesOnce(profileId).filter { injury -> injury.active },
                )
            }
        }
    }
}

@Composable
fun AthleteDetailScreen(
    profileId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAssessment: () -> Unit,
    onHealth: () -> Unit,
    onPrograms: () -> Unit,
    onAttendance: (Long) -> Unit,
    viewModel: AthleteDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(profileId) { viewModel.load(profileId) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("پروفایل ورزشکار", onBack) },
    ) { padding ->
        if (state.loading) {
            LoadingBox()
            return@Scaffold
        }
        val profile = state.profile
        if (profile == null) {
            Text("پروفایل یافت نشد.", Modifier.padding(padding).padding(16.dp))
            return@Scaffold
        }
        val bmi = FitnessMath.bmi(profile.heightCm, profile.weightKg)
        LazyColumn(
            Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(72.dp)
                                .background(SportMint, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (profile.photoPath != null && File(profile.photoPath).exists()) {
                                AsyncImage(
                                    model = File(profile.photoPath),
                                    contentDescription = null,
                                    modifier = Modifier.size(72.dp),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                )
                            } else {
                                Text(
                                    profile.firstName.take(1),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = SportGreen,
                                )
                            }
                        }
                        Spacer(Modifier.size(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                profile.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                state.groupName.ifBlank { "بدون گروه" } + " • " + profile.sport,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.size(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("امتیاز کلی", "${state.overall}", "از ۱۰۰", Modifier.weight(1f))
                        StatCard(
                            "حضور", "${state.attendance.percent}", "٪",
                            Modifier.weight(1f), accent = SportOrange,
                        )
                        StatCard(
                            "BMI",
                            String.format(java.util.Locale.US, "%.1f", bmi),
                            FitnessMath.bmiLabel(bmi),
                            Modifier.weight(1f), accent = SportGreenMid,
                        )
                    }
                }
            }

            item {
                SectionCard(title = "مشخصات") {
                    InfoRow("سن", "${JalaliDate.age(profile.birthDateJalali)} سال")
                    InfoRow("تاریخ تولد", JalaliDate.pretty(profile.birthDateJalali))
                    InfoRow("قد / وزن", "${profile.heightCm} سانتی‌متر / ${profile.weightKg} کیلوگرم")
                    InfoRow("سطح آمادگی", profile.fitnessLevel)
                    InfoRow("شماره تماس", profile.phone.ifBlank { "—" })
                    InfoRow("والد", profile.guardianName.ifBlank { "—" })
                    InfoRow("شماره والد", profile.guardianPhone.ifBlank { "—" })
                    if (profile.goals.isNotBlank()) InfoRow("اهداف", profile.goals)
                    if (profile.sportsHistory.isNotBlank()) {
                        InfoRow("سابقه‌ی ورزشی", profile.sportsHistory)
                    }
                    if (profile.personalRecords.isNotBlank()) {
                        InfoRow("رکوردهای شخصی", profile.personalRecords)
                    }
                }
            }

            if (state.injuries.isNotEmpty()) {
                item {
                    SectionCard(title = "هشدار سلامت") {
                        state.injuries.forEach {
                            Text(
                                "• ${it.type} — ${it.bodyPart}: " +
                                    it.movementLimitation.ifBlank { it.severity.label },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }

            item { EvaluationList(state.evaluations) }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton("ویرایش پروفایل", onEdit, icon = Icons.Default.Edit,
                        color = SportGreenMid)
                    PrimaryButton("کارنامه و ارزیابی تست‌ها", onAssessment,
                        icon = Icons.Default.Insights)
                    PrimaryButton("برنامه‌های تمرینی", onPrograms,
                        icon = Icons.Default.FitnessCenter, color = SportOrange)
                    PrimaryButton("سلامت و آسیب‌ها", onHealth,
                        icon = Icons.Default.HealthAndSafety, color = SportGreen)
                    if (profile.groupId != null) {
                        PrimaryButton(
                            "حضور و غیاب گروه", { onAttendance(profile.groupId!!) },
                            icon = Icons.Default.CalendarMonth, color = SportGreenMid,
                        )
                    }
                }
            }
        }
    }
}
