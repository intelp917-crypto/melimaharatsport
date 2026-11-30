package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.domain.model.FitnessMath
import ir.ac.nmk.tarbiatbadani.domain.model.Gender
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileFormState(
    val id: Long = 0,
    val firstName: String = "",
    val lastName: String = "",
    val birthDate: String = "",
    val gender: Gender = Gender.MALE,
    val height: String = "",
    val weight: String = "",
    val phone: String = "",
    val photoPath: String? = null,
    val sport: String = "عمومی",
    val fitnessLevel: String = "متوسط",
    val history: String = "",
    val goals: String = "",
    val guardianName: String = "",
    val guardianPhone: String = "",
    val groupId: Long? = null,
    val personalRecords: String = "",
    val groups: List<GroupEntity> = emptyList(),
    val errors: Map<String, String> = emptyMap(),
    val saving: Boolean = false,
    val saved: Boolean = false,
    val loaded: Boolean = false,
) {
    val bmi: Double
        get() = FitnessMath.bmi(height.toIntOrNull() ?: 0, weight.toDoubleOrNull() ?: 0.0)
}

@HiltViewModel
class ProfileFormViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileFormState())
    val state: StateFlow<ProfileFormState> = _state.asStateFlow()

    fun load(profileId: Long) {
        if (_state.value.loaded) return
        viewModelScope.launch {
            val groups = repository.groupsOnce()
            if (profileId > 0) {
                val profile = repository.profileOnce(profileId)
                if (profile != null) {
                    _state.value = ProfileFormState(
                        id = profile.id,
                        firstName = profile.firstName,
                        lastName = profile.lastName,
                        birthDate = profile.birthDateJalali,
                        gender = profile.gender,
                        height = profile.heightCm.toString(),
                        weight = profile.weightKg.toString(),
                        phone = profile.phone,
                        photoPath = profile.photoPath,
                        sport = profile.sport,
                        fitnessLevel = profile.fitnessLevel,
                        history = profile.sportsHistory,
                        goals = profile.goals,
                        guardianName = profile.guardianName,
                        guardianPhone = profile.guardianPhone,
                        groupId = profile.groupId,
                        personalRecords = profile.personalRecords,
                        groups = groups,
                        loaded = true,
                    )
                    return@launch
                }
            }
            _state.update {
                it.copy(
                    groups = groups,
                    birthDate = JalaliDate.today(),
                    loaded = true,
                )
            }
        }
    }

    fun setFirstName(v: String) = update { it.copy(firstName = v) }
    fun setLastName(v: String) = update { it.copy(lastName = v) }
    fun setBirthDate(v: String) = update { it.copy(birthDate = v) }
    fun setGender(v: Gender) = update { it.copy(gender = v) }
    fun setHeight(v: String) = update { it.copy(height = v.filter { c -> c.isDigit() }) }
    fun setWeight(v: String) = update {
        it.copy(weight = v.filter { c -> c.isDigit() || c == '.' })
    }
    fun setPhone(v: String) = update { it.copy(phone = v.filter { c -> c.isDigit() }) }
    fun setSport(v: String) = update { it.copy(sport = v) }
    fun setFitnessLevel(v: String) = update { it.copy(fitnessLevel = v) }
    fun setHistory(v: String) = update { it.copy(history = v) }
    fun setGoals(v: String) = update { it.copy(goals = v) }
    fun setGuardianName(v: String) = update { it.copy(guardianName = v) }
    fun setGuardianPhone(v: String) = update { it.copy(guardianPhone = v.filter { c -> c.isDigit() }) }
    fun setGroup(groupId: Long?) = update { it.copy(groupId = groupId) }
    fun setPersonalRecords(v: String) = update { it.copy(personalRecords = v) }
    fun setPhoto(path: String) = update { it.copy(photoPath = path) }

    private fun update(block: (ProfileFormState) -> ProfileFormState) =
        _state.update { block(it).copy(errors = emptyMap()) }

    fun save() {
        val current = _state.value
        val errors = mutableMapOf<String, String>()
        if (current.firstName.trim().length < 2) errors["firstName"] = "نام را کامل وارد کنید."
        if (current.lastName.trim().length < 2) {
            errors["lastName"] = "نام خانوادگی را کامل وارد کنید."
        }
        if (!JalaliDate.isValid(current.birthDate)) {
            errors["birthDate"] = "تاریخ تولد را به شکل ۱۳۹۰/۰۵/۱۲ وارد کنید."
        } else {
            val age = JalaliDate.age(current.birthDate)
            if (age !in 4..80) errors["birthDate"] = "سن باید بین ۴ تا ۸۰ سال باشد."
        }
        val height = current.height.toIntOrNull()
        if (height == null || height !in 80..230) {
            errors["height"] = "قد باید بین ۸۰ تا ۲۳۰ سانتی‌متر باشد."
        }
        val weight = current.weight.toDoubleOrNull()
        if (weight == null || weight !in 20.0..250.0) {
            errors["weight"] = "وزن باید بین ۲۰ تا ۲۵۰ کیلوگرم باشد."
        }
        if (current.phone.isNotEmpty() && !Regex("09\\d{9}").matches(current.phone)) {
            errors["phone"] = "شماره تماس معتبر نیست."
        }
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val profile = ProfileEntity(
                id = current.id,
                firstName = current.firstName.trim(),
                lastName = current.lastName.trim(),
                birthDateJalali = current.birthDate.trim(),
                gender = current.gender,
                heightCm = height ?: 160,
                weightKg = weight ?: 50.0,
                phone = current.phone,
                photoPath = current.photoPath,
                sport = current.sport,
                fitnessLevel = current.fitnessLevel,
                sportsHistory = current.history,
                goals = current.goals,
                guardianName = current.guardianName,
                guardianPhone = current.guardianPhone,
                groupId = current.groupId,
                personalRecords = current.personalRecords,
            )
            runCatching { repository.saveProfile(profile) }
                .onSuccess { _state.update { s -> s.copy(saving = false, saved = true) } }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            saving = false,
                            errors = mapOf("general" to "ذخیره ناموفق بود: ${error.message}"),
                        )
                    }
                }
        }
    }
}
