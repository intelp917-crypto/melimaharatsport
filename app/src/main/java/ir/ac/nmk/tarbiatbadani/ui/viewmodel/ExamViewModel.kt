package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.local.entity.CustomTestEntity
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

/**
 * یک «آزمون» در صفحه‌ی آزمون: یا یکی از هشت تست استاندارد، یا آزمونی که خود مربی ساخته است.
 */
data class ExamSpec(
    val code: String,
    val title: String,
    val unit: String,
    val higherIsBetter: Boolean,
    val methodology: String,
    val builtin: TestType? = null,
    val custom: CustomTestEntity? = null,
) {
    val isCustom: Boolean get() = custom != null
    val directionLabel: String get() = if (higherIsBetter) "بیشتر بهتر" else "کمتر بهتر"
}

fun builtinSpec(type: TestType) = ExamSpec(
    code = type.code,
    title = type.title,
    unit = type.unit,
    higherIsBetter = type.higherIsBetter,
    methodology = type.methodology,
    builtin = type,
)

fun customSpec(test: CustomTestEntity) = ExamSpec(
    code = "custom:${test.id}",
    title = test.title,
    unit = test.unit,
    higherIsBetter = test.higherIsBetter,
    methodology = test.methodology,
    custom = test,
)

data class ExamRow(
    val profile: ProfileEntity,
    val input: String = "",
    val value: Double? = null,
    val score: Int? = null,
    val rating: Rating? = null,
    val threshold: StandardThresholds? = null,
) {
    val isValid: Boolean get() = value != null
}

data class ExamState(
    val loading: Boolean = true,
    val groups: List<GroupEntity> = emptyList(),
    val selectedGroupId: Long = 0L,
    val specs: List<ExamSpec> = TestType.ordered().map(::builtinSpec),
    val selectedCode: String = TestType.SPEED_40M.code,
    val date: String = JalaliDate.today(),
    val rows: List<ExamRow> = emptyList(),
    val saving: Boolean = false,
    val savedCount: Int = 0,
    val ranking: List<RankEntry> = emptyList(),
    val message: String? = null,
) {
    val spec: ExamSpec get() = specs.firstOrNull { it.code == selectedCode } ?: specs.first()
    val filledCount: Int get() = rows.count { it.isValid }
    val averageScore: Int get() = FitnessMath.overallScore(rows.mapNotNull { it.score })

    /** رتبه‌بندی زنده‌ی همین آزمون (برای آزمون سفارشی که جدول نرم ندارد) */
    fun standings(): List<ExamRow> {
        val valid = rows.filter { it.isValid }
        return if (spec.higherIsBetter) {
            valid.sortedByDescending { it.value }
        } else {
            valid.sortedBy { it.value }
        }
    }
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
            loadSpecs()
            loadRows()
        }
    }

    private suspend fun loadSpecs() {
        val custom = runCatching { repository.customTestsOnce() }.getOrDefault(emptyList())
        _state.update { current ->
            val specs = TestType.ordered().map(::builtinSpec) + custom.map(::customSpec)
            val stillThere = specs.any { it.code == current.selectedCode }
            current.copy(
                specs = specs,
                selectedCode = if (stillThere) current.selectedCode else specs.first().code,
            )
        }
    }

    fun selectGroup(groupId: Long) {
        _state.update { it.copy(selectedGroupId = groupId, savedCount = 0, ranking = emptyList()) }
        loadRows()
    }

    fun selectSpec(code: String) {
        _state.update { current ->
            val spec = current.specs.firstOrNull { it.code == code } ?: return@update current
            current.copy(
                selectedCode = code,
                savedCount = 0,
                ranking = emptyList(),
                rows = current.rows.map { it.copy(score = null, rating = null, threshold = null) },
            )
        }
        loadRows()
    }

    fun setDate(date: String) = _state.update { it.copy(date = date) }

    fun setInput(profileId: Long, value: String) {
        _state.update { current ->
            val spec = current.spec
            val rows = current.rows.map { row ->
                if (row.profile.id != profileId) row
                else {
                    val parsed = parseValue(value)
                    if (parsed == null) {
                        row.copy(input = value, value = null, score = null, rating = null)
                    } else {
                        val type = spec.builtin
                        val threshold = row.threshold
                        if (type != null && threshold != null) {
                            row.copy(
                                input = value,
                                value = parsed,
                                score = FitnessMath.score(type, parsed, threshold),
                                rating = FitnessMath.rating(type, parsed, threshold),
                            )
                        } else {
                            row.copy(input = value, value = parsed, score = null, rating = null)
                        }
                    }
                }
            }
            current.copy(rows = rows)
        }
    }

    private fun parseValue(raw: String): Double? =
        raw.trim().replace('٫', '.').replace(',', '.').toDoubleOrNull()

    private fun loadRows() {
        val groupId = _state.value.selectedGroupId
        if (groupId == 0L) {
            _state.update { it.copy(loading = false, rows = emptyList()) }
            return
        }
        viewModelScope.launch {
            val spec = _state.value.spec
            val profiles = repository.membersOf(groupId)
            val rows = profiles.map { profile ->
                val threshold = spec.builtin?.let { repository.threshold(profile, it) }
                ExamRow(profile = profile, threshold = threshold)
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
        val spec = current.spec
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            valid.forEach { row ->
                val value = row.value ?: return@forEach
                val custom = spec.custom
                if (custom != null) {
                    repository.addCustomResult(
                        profileId = row.profile.id,
                        test = custom,
                        value = value,
                        date = current.date,
                    )
                } else {
                    val type = spec.builtin ?: return@forEach
                    repository.addResult(
                        profileId = row.profile.id,
                        type = type,
                        value = value,
                        date = current.date,
                        note = "آزمون کلاسی — ${type.title}",
                    )
                }
            }
            val ranking = if (spec.isCustom) emptyList() else repository.ranking(current.selectedGroupId)
            _state.update {
                it.copy(
                    saving = false,
                    savedCount = valid.size,
                    ranking = ranking,
                    message = "نتایج ${valid.size} نفر در «${spec.title}» ثبت شد.",
                )
            }
        }
    }

    // ---------------- ساخت و ویرایش آزمون سفارشی ----------------

    fun saveCustomTest(
        existingId: Long,
        title: String,
        unit: String,
        higherIsBetter: Boolean,
        methodology: String,
    ) {
        if (title.isBlank()) {
            _state.update { it.copy(message = "عنوان آزمون را وارد کنید.") }
            return
        }
        viewModelScope.launch {
            val id = repository.saveCustomTest(
                CustomTestEntity(
                    id = existingId,
                    title = title.trim(),
                    unit = unit.trim().ifBlank { "عدد" },
                    higherIsBetter = higherIsBetter,
                    methodology = methodology.trim(),
                ),
            )
            loadSpecs()
            _state.update {
                it.copy(
                    selectedCode = "custom:$id",
                    message = if (existingId == 0L) "آزمون «${title.trim()}» ساخته شد." else "آزمون ویرایش شد.",
                )
            }
            loadRows()
        }
    }

    fun deleteCustomTest(test: CustomTestEntity) {
        viewModelScope.launch {
            repository.deleteCustomTest(test.id)
            loadSpecs()
            _state.update { it.copy(message = "آزمون «${test.title}» حذف شد.") }
            loadRows()
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
