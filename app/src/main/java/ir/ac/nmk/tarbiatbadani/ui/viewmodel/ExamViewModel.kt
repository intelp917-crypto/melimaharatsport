package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.model.RankEntry
import ir.ac.nmk.tarbiatbadani.domain.model.FitnessMath
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.Rating
import ir.ac.nmk.tarbiatbadani.domain.model.StandardThresholds
import ir.ac.nmk.tarbiatbadani.domain.model.TestType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExamRow(
    val profile: ProfileEntity,
    val input: String = "",
    val score: Int = 0,
    val rating: Rating? = null,
    val threshold: StandardThresholds? = null,
) {
    val isValid: Boolean get() = input.replace('٫', '.').toDoubleOrNull() != null
}

data class ExamState(
    val loading: Boolean = true,
    val groups: List<GroupEntity> = emptyList(),
    val selectedGroupId: Long = 0L,
    val type: TestType = TestType.SPEED_40M,
    val date: String = JalaliDate.today(),
    val rows: List<ExamRow> = emptyList(),
    val saving: Boolean = false,
    val savedCount: Int = 0,
    val ranking: List<RankEntry> = emptyList(),
    val message: String? = null,
) {
    val filledCount: Int get() = rows.count { it.isValid }
    val averageScore: Int get() = FitnessMath.overallScore(rows.filter { it.isValid }.map { it.score })
}

@HiltViewModel
class ExamViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ExamState())
    val state: StateFlow<ExamState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val groups = repository.groupsOnce()
            _state.update { it.copy(groups = groups, selectedGroupId = groups.firstOrNull()?.id ?: 0L) }
            loadRows()
        }
    }

    fun selectGroup(groupId: Long) {
        _state.update { it.copy(selectedGroupId = groupId, savedCount = 0, ranking = emptyList()) }
        loadRows()
    }

    fun selectType(type: TestType) {
        _state.update { it.copy(type = type, savedCount = 0) }
        loadRows()
    }

    fun setDate(date: String) = _state.update { it.copy(date = date) }

    fun setInput(profileId: Long, value: String) {
        val type = _state.value.type
        _state.update { current ->
            val rows = current.rows.map { row ->
                if (row.profile.id != profileId) row
                else {
                    val parsed = value.replace('٫', '.').toDoubleOrNull()
                    if (parsed == null) row.copy(input = value, score = 0, rating = null)
                    else row.copy(
                        input = value,
                        score = FitnessMath.score(type, parsed, row.threshold ?: StandardThresholds(0.0, 0.0, 0.0, 0.0)),
                        rating = FitnessMath.rating(type, parsed, row.threshold ?: StandardThresholds(0.0, 0.0, 0.0, 0.0)),
                    )
                }
            }
            current.copy(rows = rows)
        }
    }

    private fun loadRows() {
        val groupId = _state.value.selectedGroupId
        if (groupId == 0L) {
            _state.update { it.copy(loading = false, rows = emptyList()) }
            return
        }
        viewModelScope.launch {
            val type = _state.value.type
            val profiles = repository.membersOf(groupId)
            val rows = profiles.map { profile ->
                ExamRow(profile = profile, threshold = repository.threshold(profile, type))
            }
            _state.update { it.copy(loading = false, rows = rows) }
        }
    }

    fun save() {
        val current = _state.value
        val valid = current.rows.filter { it.isValid }
        if (valid.isEmpty()) {
            _state.update { it.copy(message = "حداقل یک نتیجه را وارد کنید.") }
            return
        }
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            valid.forEach { row ->
                val value = row.input.replace('٫', '.').toDoubleOrNull() ?: return@forEach
                repository.addResult(
                    profileId = row.profile.id,
                    type = current.type,
                    value = value,
                    date = current.date,
                    note = "آزمون کلاسی — ${current.type.title}",
                )
            }
            val ranking = repository.ranking(current.selectedGroupId)
            _state.update {
                it.copy(
                    saving = false,
                    savedCount = valid.size,
                    ranking = ranking,
                    message = "نتایج ${valid.size} دانش‌آموز ثبت شد.",
                )
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
