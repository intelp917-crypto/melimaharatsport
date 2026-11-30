package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.SettingsStore
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.Role
import ir.ac.nmk.tarbiatbadani.domain.model.TestType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsState(
    val themeMode: String = "system",
    val aiKey: String = "",
    val aiBaseUrl: String = "",
    val aiModel: String = "",
    val aiConfigured: Boolean = false,
    val lockEnabled: Boolean = false,
    val pin: String = "",
    val name: String = "",
    val role: Role = Role.COACH,
    val message: String? = null,
    val backupCsv: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsStore,
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        SettingsState(
            themeMode = settings.themeMode,
            aiKey = settings.aiApiKey,
            aiBaseUrl = settings.aiBaseUrl,
            aiModel = settings.aiModel,
            aiConfigured = settings.aiApiKey.isNotBlank(),
            lockEnabled = settings.appLockEnabled,
            pin = settings.pin,
            name = settings.userName,
            role = settings.role,
        ),
    )
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    fun saveAi(key: String, baseUrl: String, model: String) {
        settings.aiApiKey = key.trim()
        settings.aiBaseUrl = baseUrl.trim().ifBlank { "https://api.openai.com/v1" }
        settings.aiModel = model.trim().ifBlank { "gpt-4o-mini" }
        _state.update {
            it.copy(
                aiKey = settings.aiApiKey, aiBaseUrl = settings.aiBaseUrl,
                aiModel = settings.aiModel, aiConfigured = settings.aiApiKey.isNotBlank(),
                message = if (settings.aiApiKey.isBlank()) {
                    "کلید حذف شد؛ برنامه‌ها با موتور آفلاین تولید می‌شوند."
                } else {
                    "تنظیمات مدل ذخیره شد."
                },
            )
        }
    }

    fun setLock(enabled: Boolean, pin: String) {
        if (enabled && pin.length !in 4..6) {
            _state.update { it.copy(message = "رمز باید ۴ تا ۶ رقم باشد.") }
            return
        }
        settings.appLockEnabled = enabled
        settings.pin = pin
        _state.update {
            it.copy(
                lockEnabled = enabled, pin = pin,
                message = if (enabled) "قفل برنامه فعال شد." else "قفل برنامه غیرفعال شد.",
            )
        }
    }

    fun refreshTheme(mode: String) = _state.update { it.copy(themeMode = mode) }

    /** خروجی پشتیبان CSV از پروفایل‌ها و نتایج تست‌ها */
    fun prepareBackup() {
        viewModelScope.launch {
            val profiles = runCatching {
                repository.profiles().first()
            }.getOrDefault(emptyList())
            val results = repository.allResultsOnce()
            val builder = StringBuilder("\uFEFF")
            builder.appendLine("profile_id,name,sport,group_id,test,value,unit,date,note")
            results.forEach { result ->
                val profile = profiles.firstOrNull { it.id == result.profileId }
                val type = TestType.fromCode(result.testCode)
                builder.appendLine(
                    listOf(
                        result.profileId, profile?.fullName ?: "", profile?.sport ?: "",
                        profile?.groupId ?: "", type?.title ?: result.testCode,
                        result.value, type?.unit ?: "", result.dateJalali, result.note,
                    ).joinToString(",") { "\"${it.toString().replace("\"", "\"\"")}\"" },
                )
            }
            _state.update { it.copy(backupCsv = builder.toString()) }
        }
    }

    fun consumeBackup() = _state.update { it.copy(backupCsv = null) }
    fun clearMessage() = _state.update { it.copy(message = null) }
}
