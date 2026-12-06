package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.SettingsStore
import ir.ac.nmk.tarbiatbadani.data.backup.BackupManager
import ir.ac.nmk.tarbiatbadani.data.export.ReportExporter
import ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus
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

data class SettingsState(
    val coachName: String = "",
    val schoolName: String = "",
    val themeMode: String = "system",
    val lockEnabled: Boolean = false,
    val pin: String = "",
    val studentCount: Int = 0,
    val classCount: Int = 0,
    val sessionCount: Int = 0,
    val resultCount: Int = 0,
    val pendingRestore: Boolean = false,
    val busy: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsStore,
    private val repository: FitnessRepository,
    private val backup: BackupManager,
    private val exporter: ReportExporter,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _state = MutableStateFlow(
        SettingsState(
            coachName = settings.coachName,
            schoolName = settings.schoolName,
            themeMode = settings.themeMode,
            lockEnabled = settings.appLockEnabled,
            pin = settings.pin,
            pendingRestore = BackupManager.hasPendingRestore(context),
        ),
    )
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        loadCounts()
    }

    private fun loadCounts() {
        viewModelScope.launch {
            val profiles = runCatching { repository.profiles().first() }.getOrDefault(emptyList())
            val groups = repository.groupsOnce()
            val sessions = runCatching { repository.allAttendanceOnce() }.getOrDefault(emptyList())
            val results = repository.allResultsOnce()
            _state.update {
                it.copy(
                    studentCount = profiles.size,
                    classCount = groups.size,
                    sessionCount = sessions.map { row -> row.groupId to row.dateJalali }.distinct().size,
                    resultCount = results.size,
                )
            }
        }
    }

    fun saveProfile(name: String, school: String) {
        if (name.trim().length < 3) {
            _state.update { it.copy(message = "نام مربی را کامل وارد کنید.") }
            return
        }
        settings.coachName = name.trim()
        settings.schoolName = school.trim()
        _state.update {
            it.copy(coachName = name.trim(), schoolName = school.trim(), message = "مشخصات ذخیره شد.")
        }
    }

    fun setLock(enabled: Boolean, pin: String) {
        if (enabled && pin.length != 4) {
            _state.update { it.copy(message = "رمز باید ۴ رقم باشد.") }
            return
        }
        settings.appLockEnabled = enabled
        settings.pin = if (enabled) pin else ""
        _state.update {
            it.copy(
                lockEnabled = enabled,
                pin = if (enabled) pin else "",
                message = if (enabled) "قفل فعال شد." else "قفل غیرفعال شد.",
            )
        }
    }

    fun refreshTheme(mode: String) = _state.update { it.copy(themeMode = mode) }

    fun exportBackup(target: Uri) {
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) { backup.writeTo(context, target) }
            _state.update {
                it.copy(
                    busy = false,
                    message = if (ok) "پشتیبان ساخته شد." else "ساخت پشتیبان ناموفق بود.",
                )
            }
        }
    }

    fun restoreBackup(source: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) { BackupManager.stageRestore(context, source) }
            _state.update {
                it.copy(
                    pendingRestore = ok,
                    message = if (ok) {
                        "فایل پشتیبان آماده است؛ اپ را ببندید و دوباره باز کنید."
                    } else {
                        "فایل پشتیبان معتبر نیست."
                    },
                )
            }
        }
    }

    fun exportCsv(target: Uri) {
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val profiles = runCatching { repository.profiles().first() }.getOrDefault(emptyList())
                    val attendance = repository.allAttendanceOnce()
                    val results = repository.allResultsOnce()
                    val rows = attendance.map { row ->
                        val profile = profiles.firstOrNull { it.id == row.profileId }
                        listOf(
                            profile?.fullName ?: "", row.dateJalali, "حضور", row.status.label, row.reason,
                        )
                    } + results.map { row ->
                        val profile = profiles.firstOrNull { it.id == row.profileId }
                        val type = TestType.fromCode(row.testCode)
                        listOf(
                            profile?.fullName ?: "", row.dateJalali,
                            type?.title ?: row.testCode, row.value.toString(), type?.unit ?: "",
                        )
                    }
                    val csv = exporter.profilesCsv("name,date,item,value,note", rows)
                    context.contentResolver.openOutputStream(target)?.use {
                        it.write(csv.toByteArray(Charsets.UTF_8))
                    } != null
                }.getOrDefault(false)
            }
            _state.update {
                it.copy(
                    busy = false,
                    message = if (ok) "فایل CSV ذخیره شد." else "ذخیره‌ی CSV ناموفق بود.",
                )
            }
        }
    }

    fun statusLabel(status: AttendanceStatus): String = status.label

    fun clearMessage() = _state.update { it.copy(message = null) }
}
