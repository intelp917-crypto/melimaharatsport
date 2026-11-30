package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.ai.AiService
import ir.ac.nmk.tarbiatbadani.data.ai.OfflineCoach
import ir.ac.nmk.tarbiatbadani.data.export.ReportExporter
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.TestResultEntity
import ir.ac.nmk.tarbiatbadani.data.model.RankEntry
import ir.ac.nmk.tarbiatbadani.data.model.TestEvaluation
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

data class AssessmentState(
    val loading: Boolean = true,
    val profiles: List<ProfileEntity> = emptyList(),
    val profile: ProfileEntity? = null,
    val evaluations: List<TestEvaluation> = emptyList(),
    val overall: Int = 0,
    val ranking: List<RankEntry> = emptyList(),
    val history: Map<String, List<TestResultEntity>> = emptyMap(),
    val analysis: String = "",
    val analysisSource: String = "",
    val analyzing: Boolean = false,
    val busy: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class AssessmentViewModel @Inject constructor(
    private val repository: FitnessRepository,
    private val aiService: AiService,
    private val exporter: ReportExporter,
) : ViewModel() {

    private val _state = MutableStateFlow(AssessmentState())
    val state: StateFlow<AssessmentState> = _state.asStateFlow()

    private var loadedFor: Long = -1

    fun load(profileId: Long) {
        viewModelScope.launch {
            val profiles = repository.profiles().first()
            val targetId = if (profileId > 0) profileId else profiles.firstOrNull()?.id ?: 0
            val profile = if (targetId > 0) repository.profileOnce(targetId) else null
            if (profile == null) {
                _state.update {
                    it.copy(loading = false, profiles = profiles, profile = null)
                }
                return@launch
            }
            val evaluations = repository.evaluations(profile.id)
            val history = TestType.entries.associate { type ->
                type.code to repository.history(profile.id, type.code)
            }
            val ranking = profile.groupId?.let { repository.ranking(it) } ?: emptyList()
            loadedFor = profile.id
            _state.update {
                it.copy(
                    loading = false,
                    profiles = profiles,
                    profile = profile,
                    evaluations = evaluations,
                    overall = evaluations.filter { item -> item.hasResult }
                        .map { item -> item.score }
                        .let { scores ->
                            if (scores.isEmpty()) 0 else scores.average().toInt()
                        },
                    ranking = ranking,
                    history = history,
                )
            }
        }
    }

    fun refresh() {
        if (loadedFor > 0) load(loadedFor)
    }

    fun addResult(type: TestType, valueText: String, date: String, note: String) {
        val profile = _state.value.profile ?: return
        val value = valueText.replace("٫", ".").replace(",", ".").toDoubleOrNull()
        if (value == null || value <= 0.0) {
            _state.update { it.copy(message = "مقدار واردشده معتبر نیست.") }
            return
        }
        if (!JalaliDate.isValid(date)) {
            _state.update { it.copy(message = "تاریخ آزمون معتبر نیست.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null) }
            repository.addResult(profile.id, type, value, date, note)
            _state.update { it.copy(busy = false, message = "نتیجه ثبت شد.") }
            load(profile.id)
        }
    }

    fun deleteResult(id: Long) {
        val profile = _state.value.profile ?: return
        viewModelScope.launch {
            repository.deleteResult(id)
            load(profile.id)
        }
    }

    fun analyze() {
        val profile = _state.value.profile ?: return
        val evaluations = _state.value.evaluations
        viewModelScope.launch {
            _state.update { it.copy(analyzing = true) }
            val (text, source) = aiService.analyzeProgress(profile, evaluations)
            _state.update { it.copy(analyzing = false, analysis = text, analysisSource = source) }
        }
    }

    fun shareCard(asImage: Boolean) {
        val state = _state.value
        val profile = state.profile ?: return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            val observations = state.analysis.ifBlank {
                OfflineCoach.analyze(profile, state.evaluations)
            }
            withContext(Dispatchers.IO) {
                val file = if (asImage) {
                    exporter.fitnessCardImage(profile, state.evaluations, observations)
                } else {
                    exporter.fitnessCardPdf(profile, state.evaluations, observations)
                }
                exporter.share(file, if (asImage) "image/png" else "application/pdf")
            }
            _state.update { it.copy(busy = false) }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
