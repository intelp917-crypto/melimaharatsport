package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.ai.AiService
import ir.ac.nmk.tarbiatbadani.data.local.entity.ExerciseEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProgramItemEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.WorkoutProgramEntity
import ir.ac.nmk.tarbiatbadani.data.model.ProgramDraft
import ir.ac.nmk.tarbiatbadani.domain.model.Difficulty
import ir.ac.nmk.tarbiatbadani.domain.model.ExerciseCategory
import ir.ac.nmk.tarbiatbadani.domain.model.Intensity
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ------------------------- بانک حرکات -------------------------

data class ExerciseBankState(
    val loading: Boolean = true,
    val exercises: List<ExerciseEntity> = emptyList(),
    val categoryFilter: String? = null,
    val favoritesOnly: Boolean = false,
    val query: String = "",
    val message: String? = null,
) {
    /** همه‌ی برچسب‌های دسته: دسته‌های استاندارد + دسته‌های دلخواه مربی */
    fun categories(): List<String> =
        ExerciseCategory.entries.map { it.label } +
            exercises.mapNotNull { it.customCategory?.trim()?.ifBlank { null } }.distinct()

    /** برچسب نمایشی هر حرکت: دسته‌ی دلخواه اگر ثبت شده باشد */
    fun labelOf(exercise: ExerciseEntity): String =
        exercise.customCategory?.trim()?.ifBlank { null } ?: exercise.category.label
}

@HiltViewModel
class ExerciseBankViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ExerciseBankState())
    val state: StateFlow<ExerciseBankState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.exercises().collect { list ->
                _state.update { it.copy(loading = false, exercises = list) }
            }
        }
    }

    fun setCategory(label: String?) = _state.update { it.copy(categoryFilter = label) }
    fun setFavoritesOnly(value: Boolean) = _state.update { it.copy(favoritesOnly = value) }
    fun setQuery(query: String) = _state.update { it.copy(query = query) }
    fun clearMessage() = _state.update { it.copy(message = null) }

    fun labelOf(exercise: ExerciseEntity): String =
        exercise.customCategory?.trim()?.ifBlank { null } ?: exercise.category.label

    /** ذخیره‌ی حرکت جدید یا ویرایش حرکت موجود (هر حرکتی، حتی حرکات پیش‌فرض) */
    fun save(exercise: ExerciseEntity) {
        if (exercise.name.isBlank()) {
            _state.update { it.copy(message = "نام حرکت را وارد کنید.") }
            return
        }
        viewModelScope.launch {
            repository.saveExercise(
                exercise.copy(
                    name = exercise.name.trim(),
                    description = exercise.description.trim(),
                    muscles = exercise.muscles.trim(),
                    safetyNotes = exercise.safetyNotes.trim(),
                    customCategory = exercise.customCategory?.trim()?.ifBlank { null },
                    equipment = exercise.equipment?.trim()?.ifBlank { null },
                    videoUrl = exercise.videoUrl?.trim()?.ifBlank { null },
                    isCustom = exercise.id == 0L || exercise.isCustom,
                ),
            )
            _state.update {
                it.copy(message = if (exercise.id == 0L) "حرکت جدید به بانک اضافه شد." else "حرکت ویرایش شد.")
            }
        }
    }

    fun toggleFavorite(exercise: ExerciseEntity) {
        viewModelScope.launch { repository.saveExercise(exercise.copy(isFavorite = !exercise.isFavorite)) }
    }

    fun duplicate(exercise: ExerciseEntity) {
        viewModelScope.launch {
            repository.saveExercise(
                exercise.copy(
                    id = 0,
                    name = "${exercise.name} (کپی)",
                    isCustom = true,
                    isFavorite = false,
                ),
            )
            _state.update { it.copy(message = "یک نسخه‌ی قابل ویرایش ساخته شد.") }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            repository.deleteExercise(id)
            _state.update { it.copy(message = "حرکت حذف شد.") }
        }
    }

    fun filtered(): List<ExerciseEntity> {
        val current = _state.value
        return current.exercises.filter { exercise ->
            (current.categoryFilter == null || labelOf(exercise) == current.categoryFilter) &&
                (!current.favoritesOnly || exercise.isFavorite) &&
                (
                    current.query.isBlank() ||
                        exercise.name.contains(current.query, ignoreCase = true) ||
                        exercise.muscles.contains(current.query, ignoreCase = true) ||
                        exercise.description.contains(current.query, ignoreCase = true) ||
                        (exercise.equipment ?: "").contains(current.query, ignoreCase = true)
                    )
        }.sortedWith(compareByDescending<ExerciseEntity> { it.isFavorite }.thenBy { it.name })
    }
}

// ------------------------- فهرست برنامه‌ها -------------------------

data class ProgramsState(
    val loading: Boolean = true,
    val programs: List<WorkoutProgramEntity> = emptyList(),
    val profiles: List<ProfileEntity> = emptyList(),
    val groups: List<GroupEntity> = emptyList(),
    val aiDraft: ProgramDraft? = null,
    val generating: Boolean = false,
    val message: String? = null,
    val createdProgramId: Long? = null,
)

@HiltViewModel
class ProgramsViewModel @Inject constructor(
    private val repository: FitnessRepository,
    private val aiService: AiService,
) : ViewModel() {

    private val _state = MutableStateFlow(ProgramsState())
    val state: StateFlow<ProgramsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.programs().collect { list ->
                _state.update { it.copy(loading = false, programs = list) }
            }
        }
        viewModelScope.launch {
            val profiles = repository.profiles().first()
            val groups = repository.groupsOnce()
            _state.update { it.copy(profiles = profiles, groups = groups) }
        }
    }

    fun createProgram(
        title: String,
        profileId: Long?,
        groupId: Long?,
        weeks: Int,
        level: String,
    ) {
        viewModelScope.launch {
            val id = repository.createProgram(
                title = title.ifBlank { "برنامه‌ی تمرینی جدید" },
                profileId = profileId, groupId = groupId,
                startDate = JalaliDate.today(), weeks = weeks, level = level,
                notes = "", createdByAi = false, items = emptyList(),
            )
            _state.update { it.copy(createdProgramId = id) }
        }
    }

    fun generateAi(profileId: Long, weeks: Int) {
        viewModelScope.launch {
            _state.update { it.copy(generating = true, message = null) }
            val profile = repository.profileOnce(profileId)
            if (profile == null) {
                _state.update { it.copy(generating = false, message = "ورزشکار یافت نشد.") }
                return@launch
            }
            val evaluations = repository.evaluations(profileId)
            val restrictions = repository.activeInjuries(profileId)
                .mapNotNull { it.movementLimitation.ifBlank { null } }
            val draft = aiService.generateProgram(profile, evaluations, weeks, restrictions)
            _state.update { it.copy(generating = false, aiDraft = draft) }
        }
    }

    fun saveDraft(profileId: Long?, groupId: Long?) {
        val draft = _state.value.aiDraft ?: return
        viewModelScope.launch {
            val id = repository.createProgram(
                title = draft.title, profileId = profileId, groupId = groupId,
                startDate = JalaliDate.today(), weeks = draft.weeks, level = "متوسط",
                notes = draft.summary, createdByAi = true, items = draft.items,
            )
            _state.update { it.copy(aiDraft = null, createdProgramId = id) }
        }
    }

    fun dismissDraft() = _state.update { it.copy(aiDraft = null) }

    fun copy(programId: Long, profileId: Long?) {
        viewModelScope.launch {
            repository.copyProgram(programId, profileId, null)
            _state.update { it.copy(message = "برنامه کپی شد.") }
        }
    }

    fun delete(programId: Long) {
        viewModelScope.launch { repository.deleteProgram(programId) }
    }

    fun consumedNavigation() = _state.update { it.copy(createdProgramId = null) }
    fun clearMessage() = _state.update { it.copy(message = null) }
}

// ------------------------- جزئیات برنامه -------------------------

data class ProgramDetailState(
    val loading: Boolean = true,
    val program: WorkoutProgramEntity? = null,
    val items: List<ProgramItemEntity> = emptyList(),
    val exercises: List<ExerciseEntity> = emptyList(),
    val profiles: List<ProfileEntity> = emptyList(),
    val groups: List<GroupEntity> = emptyList(),
    val message: String? = null,
    val deleted: Boolean = false,
    val restrictions: List<String> = emptyList(),
)

@HiltViewModel
class ProgramDetailViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ProgramDetailState())
    val state: StateFlow<ProgramDetailState> = _state.asStateFlow()

    fun load(programId: Long) {
        viewModelScope.launch {
            val program = repository.program(programId)
            val items = repository.programItemsOnce(programId)
            val exercises = repository.allExercises()
            val profiles = repository.profiles().first()
            val groups = repository.groupsOnce()
            val restrictions = program?.profileId?.let { profileId ->
                repository.activeInjuries(profileId).mapNotNull {
                    it.movementLimitation.ifBlank { it.type }
                }
            } ?: emptyList()
            _state.update {
                it.copy(
                    loading = false, program = program, items = items,
                    exercises = exercises, profiles = profiles, groups = groups,
                    restrictions = restrictions,
                )
            }
        }
    }

    fun saveItem(
        programId: Long,
        existingId: Long,
        day: Int,
        name: String,
        category: ExerciseCategory,
        sets: Int,
        reps: String,
        rest: Int,
        intensity: Intensity,
        difficulty: Difficulty,
        note: String,
    ) {
        if (name.isBlank()) {
            _state.update { it.copy(message = "نام حرکت را وارد کنید.") }
            return
        }
        viewModelScope.launch {
            if (existingId == 0L) {
                repository.addProgramItem(
                    programId,
                    ir.ac.nmk.tarbiatbadani.data.model.DraftItem(
                        dayIndex = day, exerciseName = name, category = category,
                        sets = sets, reps = reps, restSeconds = rest,
                        intensity = intensity, difficulty = difficulty, note = note,
                    ),
                )
            } else {
                repository.updateProgramItem(
                    ProgramItemEntity(
                        id = existingId, programId = programId, dayIndex = day,
                        exerciseName = name, category = category, sets = sets, reps = reps,
                        restSeconds = rest, intensity = intensity, difficulty = difficulty,
                        note = note,
                    ),
                )
            }
            load(programId)
        }
    }

    fun deleteItem(programId: Long, itemId: Long) {
        viewModelScope.launch {
            repository.deleteProgramItem(itemId)
            load(programId)
        }
    }

    fun deleteProgram(id: Long) {
        viewModelScope.launch {
            repository.deleteProgram(id)
            _state.update { it.copy(deleted = true) }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
