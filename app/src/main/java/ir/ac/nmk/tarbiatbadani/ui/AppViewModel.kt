package ir.ac.nmk.tarbiatbadani.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.SeedData
import ir.ac.nmk.tarbiatbadani.data.SettingsStore
import ir.ac.nmk.tarbiatbadani.domain.model.Role
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppState(
    val loading: Boolean = true,
    val loggedIn: Boolean = false,
    val onboardingDone: Boolean = false,
    val role: Role = Role.COACH,
    val name: String = "",
    val linkedProfileId: Long = 0L,
    val themeMode: String = "system",
    val locked: Boolean = false,
    val pin: String = "",
)

@HiltViewModel
class AppViewModel @Inject constructor(
    private val repository: FitnessRepository,
    private val settings: SettingsStore,
    private val seedData: SeedData,
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // داده‌ی نمونه در اولین اجرا درج می‌شود
            seedData.seedIfEmpty()
            // اتصال خودکار پروفایل فرزند برای نقش والد
            if (settings.role == Role.PARENT && settings.linkedProfileId == 0L) {
                repository.profileForGuardian(settings.userPhone)?.let {
                    settings.linkedProfileId = it.id
                }
            }
            delay(900)
            refresh()
        }
    }

    fun refresh() {
        _state.update {
            it.copy(
                loading = false,
                loggedIn = repository.isLoggedIn(),
                onboardingDone = settings.onboardingDone,
                role = settings.role,
                name = settings.userName,
                linkedProfileId = settings.linkedProfileId,
                themeMode = settings.themeMode,
                locked = settings.appLockEnabled && repository.isLoggedIn(),
                pin = settings.pin,
            )
        }
    }

    fun completeOnboarding() {
        settings.onboardingDone = true
        _state.update { it.copy(onboardingDone = true) }
    }

    fun logout() {
        repository.logout()
        _state.update {
            it.copy(
                loggedIn = false, name = "", linkedProfileId = 0L, locked = false,
                role = Role.COACH,
            )
        }
    }

    fun unlock() {
        _state.update { it.copy(locked = false) }
    }

    fun setThemeMode(mode: String) {
        settings.themeMode = mode
        _state.update { it.copy(themeMode = mode) }
    }

    fun updateLock(enabled: Boolean) {
        settings.appLockEnabled = enabled
        _state.update { it.copy(locked = false) }
    }
}
