package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.ai.AiService
import ir.ac.nmk.tarbiatbadani.data.ai.OfflineCoach
import ir.ac.nmk.tarbiatbadani.data.export.ReportExporter
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ReportEntity
import ir.ac.nmk.tarbiatbadani.data.model.AttendanceStats
import ir.ac.nmk.tarbiatbadani.data.model.GroupPerformance
import ir.ac.nmk.tarbiatbadani.data.model.TestEvaluation
import ir.ac.nmk.tarbiatbadani.domain.model.FitnessMath
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.TestType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class ReportsState(
    val loading: Boolean = true,
    val profiles: List<ProfileEntity> = emptyList(),
    val groups: List<GroupEntity> = emptyList(),
    val profile: ProfileEntity? = null,
    val group: GroupEntity? = null,
    val fromDate: String = JalaliDate.monthsAgo(3),
    val toDate: String = JalaliDate.today(),
    val evaluations: List<TestEvaluation> = emptyList(),
    val overall: Int = 0,
    val periodChanges: Map<String, Double> = emptyMap(),
    val attendance: AttendanceStats = AttendanceStats(),
    val groupPerformance: GroupPerformance? = null,
    val analysis: String = "",
    val analyzing: Boolean = false,
    val savedReports: List<ReportEntity> = emptyList(),
    val message: String? = null,
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val repository: FitnessRepository,
    private val aiService: AiService,
    private val exporter: ReportExporter,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _state = MutableStateFlow(ReportsState())
    val state: StateFlow<ReportsState> = _state.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            repository.reports().collect { reports ->
                _state.update { it.copy(savedReports = reports) }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            val profiles = repository.profiles().first()
            val groups = repository.groupsOnce()
            val profile = _state.value.profile ?: profiles.firstOrNull()
            val group = _state.value.group ?: groups.firstOrNull()
            refreshProfile(profile, groups, profiles)
            if (group != null) {
                val performance = repository.groupPerformance(group.id)
                _state.update { it.copy(groupPerformance = performance, group = group) }
            }
            _state.update {
                it.copy(loading = false, profiles = profiles, groups = groups)
            }
        }
    }

    private suspend fun refreshProfile(
        profile: ProfileEntity?,
        groups: List<GroupEntity> = _state.value.groups,
        profiles: List<ProfileEntity> = _state.value.profiles,
    ) {
        if (profile == null) {
            _state.update { it.copy(profile = null, evaluations = emptyList()) }
            return
        }
        val evaluations = repository.evaluations(profile.id)
        val changes = mutableMapOf<String, Double>()
        for (type in TestType.entries) {
            val history = repository.history(profile.id, type.code).filter {
                JalaliDate.inRange(it.dateJalali, _state.value.fromDate, _state.value.toDate)
            }
            if (history.size >= 2) {
                changes[type.code] = FitnessMath.improvementPercent(
                    type, history.first().value, history.last().value,
                )
            }
        }
        _state.update {
            it.copy(
                profile = profile,
                profiles = profiles,
                groups = groups,
                evaluations = evaluations,
                overall = evaluations.filter { item -> item.hasResult }
                    .map { item -> item.score }
                    .let { scores -> if (scores.isEmpty()) 0 else scores.average().toInt() },
                periodChanges = changes,
                attendance = repository.attendanceStats(profile.id),
            )
        }
    }

    fun selectProfile(id: Long) {
        viewModelScope.launch {
            val profile = repository.profileOnce(id)
            refreshProfile(profile)
        }
    }

    fun selectGroup(id: Long) {
        viewModelScope.launch {
            val group = repository.group(id)
            val performance = group?.let { repository.groupPerformance(it.id) }
            _state.update { it.copy(group = group, groupPerformance = performance) }
        }
    }

    fun setRange(from: String, to: String) {
        if (!JalaliDate.isValid(from) || !JalaliDate.isValid(to)) {
            _state.update { it.copy(message = "بازه‌ی زمانی معتبر نیست.") }
            return
        }
        _state.update { it.copy(fromDate = from, toDate = to) }
        viewModelScope.launch { refreshProfile(_state.value.profile) }
    }

    fun analyze() {
        val profile = _state.value.profile ?: return
        viewModelScope.launch {
            _state.update { it.copy(analyzing = true) }
            val (text, _) = aiService.analyzeProgress(profile, _state.value.evaluations)
            _state.update { it.copy(analyzing = false, analysis = text) }
        }
    }

    fun saveReport() {
        val state = _state.value
        val profile = state.profile ?: return
        val content = state.analysis.ifBlank {
            OfflineCoach.analyze(profile, state.evaluations)
        }
        viewModelScope.launch {
            repository.saveReport(
                title = "گزارش پیشرفت ${profile.fullName}",
                profileId = profile.id, groupId = profile.groupId, content = content,
            )
            _state.update { it.copy(message = "گزارش ذخیره شد.") }
        }
    }

    fun deleteReport(id: Long) {
        viewModelScope.launch { repository.deleteReport(id) }
    }

    fun sharePdf() {
        val state = _state.value
        val profile = state.profile
        viewModelScope.launch {
            val sections = mutableListOf<Pair<String, String>>()
            if (profile != null) {
                sections += "مشخصات ورزشکار" to
                    "${profile.fullName} | ${profile.gender.label} | " +
                    "${JalaliDate.age(profile.birthDateJalali)} سال | رشته ${profile.sport}"
                sections += "بازه‌ی گزارش" to
                    "${JalaliDate.pretty(state.fromDate)} تا ${JalaliDate.pretty(state.toDate)}"
                sections += "امتیاز کلی" to
                    "${state.overall} از ۱۰۰ | حضور در تمرین: ${state.attendance.percent}٪"
                sections += "نتایج تست‌ها" to state.evaluations.joinToString("؛ ") {
                    "${it.type.title}: ${it.value ?: "ثبت نشده"} ${it.type.unit}" +
                        " (امتیاز ${it.score})"
                }
                if (state.periodChanges.isNotEmpty()) {
                    sections += "تغییرات این بازه" to state.periodChanges.entries.joinToString("؛ ") {
                        val type = TestType.fromCode(it.key)
                        "${type?.title ?: it.key}: ${it.value}٪"
                    }
                }
            }
            state.groupPerformance?.let { performance ->
                sections += "عملکرد گروه" to
                    "${performance.group.name} | اعضا: ${performance.memberCount} | " +
                    "میانگین امتیاز: ${performance.averageOverall} | " +
                    "حضور: ${performance.attendancePercent}٪"
                sections += "رتبه‌بندی" to performance.ranking.mapIndexed { index, entry ->
                    "${index + 1}. ${entry.profile.fullName} (${entry.overall})"
                }.joinToString("، ")
            }
            val text = state.analysis.ifBlank {
                profile?.let { OfflineCoach.analyze(it, state.evaluations) } ?: ""
            }
            if (text.isNotBlank()) sections += "تحلیل مربی" to text
            withContext(Dispatchers.IO) {
                val file = exporter.summaryPdf(
                    "گزارش آمادگی جسمانی و عملکرد", sections,
                )
                exporter.share(file, "application/pdf")
            }
        }
    }

    fun shareCsv(uri: Uri) {
        viewModelScope.launch {
            val profiles = _state.value.profiles
            val results = repository.allResultsOnce()
            val header = "profile_id,profile_name,test,value,unit,date,note"
            val rows = results.map { result ->
                val profile = profiles.firstOrNull { it.id == result.profileId }
                listOf(
                    result.profileId.toString(),
                    profile?.fullName ?: "",
                    TestType.fromCode(result.testCode)?.title ?: result.testCode,
                    result.value.toString(),
                    TestType.fromCode(result.testCode)?.unit ?: "",
                    result.dateJalali,
                    result.note,
                )
            }
            val csv = exporter.profilesCsv(header, rows)
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(csv.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                _state.update { it.copy(message = "فایل CSV ذخیره شد.") }
            }.onFailure {
                _state.update { it.copy(message = "ذخیره‌ی فایل ناموفق بود.") }
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
