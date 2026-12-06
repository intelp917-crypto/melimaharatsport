package ir.ac.nmk.tarbiatbadani.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.SeedData
import ir.ac.nmk.tarbiatbadani.data.SettingsStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** وضعیت کلی اپ: مربی تنها کاربر است و هیچ ورودی حساب کاربری وجود ندارد. */
data class AppState(
    val loading: Boolean = true,
    val setupDone: Boolean = false,
    val coachName: String = "",
    val schoolName: String = "",
    val themeMode: String = "system",
    val locked: Boolean = false,
    val pin: String = "",
)

@HiltViewModel
class AppViewModel @Inject constructor(
    private val settings: SettingsStore,
    private val seedData: SeedData,
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // در اولین اجرا فقط دادهٔ کلاس و دانش‌آموزان نمونه درج می‌شود
            runCatching { seedData.seedIfEmpty() }
            delay(600)
            refresh()
        }
    }

    fun refresh() {
        _state.update {
            it.copy(
                loading = false,
                setupDone = settings.setupDone,
                coachName = settings.coachName,
                schoolName = settings.schoolName,
                themeMode = settings.themeMode,
                locked = settings.appLockEnabled && settings.pin.isNotBlank(),
                pin = settings.pin,
            )
        }
    }

    /** پایان راه‌اندازی اولیه: نام مربی، نام آموزشگاه و رمز اختیاری */
    fun completeSetup(name: String, school: String, pin: String) {
        settings.coachName = name.trim()
        settings.schoolName = school.trim()
        if (pin.isNotBlank()) {
            settings.pin = pin
            settings.appLockEnabled = true
        }
        settings.setupDone = true
        _state.update {
            it.copy(
                setupDone = true,
                coachName = settings.coachName,
                schoolName = settings.schoolName,
                locked = false,
                pin = settings.pin,
            )
        }
    }

    fun updateProfile(name: String, school: String) {
        settings.coachName = name.trim()
        settings.schoolName = school.trim()
        _state.update { it.copy(coachName = settings.coachName, schoolName = settings.schoolName) }
    }

    fun unlock() = _state.update { it.copy(locked = false) }

    fun setThemeMode(mode: String) {
        settings.themeMode = mode
        _state.update { it.copy(themeMode = mode) }
    }

    fun updateLock(enabled: Boolean, pin: String) {
        settings.appLockEnabled = enabled
        settings.pin = pin
        _state.update { it.copy(locked = false, pin = pin) }
    }
}
