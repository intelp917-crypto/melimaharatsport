package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.local.entity.HealthNoteEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.InjuryEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.domain.model.InjurySeverity
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HealthState(
    val loading: Boolean = true,
    val profiles: List<ProfileEntity> = emptyList(),
    val profile: ProfileEntity? = null,
    val injuries: List<InjuryEntity> = emptyList(),
    val notes: List<HealthNoteEntity> = emptyList(),
    val message: String? = null,
)

@HiltViewModel
class HealthViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HealthState())
    val state: StateFlow<HealthState> = _state.asStateFlow()

    private var currentProfileId: Long = 0

    fun load(profileId: Long) {
        viewModelScope.launch {
            val profiles = repository.profiles().first()
            val targetId = if (profileId > 0) profileId else profiles.firstOrNull()?.id ?: 0
            val profile = if (targetId > 0) repository.profileOnce(targetId) else null
            currentProfileId = targetId
            _state.update {
                it.copy(
                    loading = false, profiles = profiles, profile = profile,
                    injuries = if (targetId > 0) repository.injuriesOnce(targetId) else emptyList(),
                    notes = if (targetId > 0) {
                        repository.healthNotes(targetId).first()
                    } else {
                        emptyList()
                    },
                )
            }
        }
    }

    fun saveInjury(
        type: String,
        bodyPart: String,
        severity: InjurySeverity,
        limitation: String,
        restUntil: String,
        doctorReferral: Boolean,
        doctorNote: String,
        notes: String,
    ) {
        if (currentProfileId == 0L) return
        if (type.isBlank()) {
            _state.update { it.copy(message = "نوع آسیب را وارد کنید.") }
            return
        }
        viewModelScope.launch {
            repository.saveInjury(
                InjuryEntity(
                    profileId = currentProfileId, type = type.trim(), bodyPart = bodyPart,
                    dateJalali = JalaliDate.today(), severity = severity,
                    movementLimitation = limitation, active = true,
                    restUntilJalali = restUntil, doctorReferral = doctorReferral,
                    doctorNote = doctorNote, notes = notes,
                ),
            )
            _state.update { it.copy(message = "آسیب ثبت شد.") }
            load(currentProfileId)
        }
    }

    fun toggleActive(injury: InjuryEntity) {
        viewModelScope.launch {
            repository.saveInjury(injury.copy(active = !injury.active))
            load(currentProfileId)
        }
    }

    fun deleteInjury(id: Long) {
        viewModelScope.launch {
            repository.deleteInjury(id)
            load(currentProfileId)
        }
    }

    fun saveChecklist(
        ready: Boolean,
        painLevel: Int,
        allergies: String,
        restrictions: String,
        note: String,
    ) {
        if (currentProfileId == 0L) return
        viewModelScope.launch {
            repository.addHealthNote(
                HealthNoteEntity(
                    profileId = currentProfileId, dateJalali = JalaliDate.today(),
                    readyForTraining = ready, painLevel = painLevel,
                    allergies = allergies, restrictedMovements = restrictions, note = note,
                ),
            )
            _state.update { it.copy(message = "چک‌لیست سلامت ذخیره شد.") }
            load(currentProfileId)
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
