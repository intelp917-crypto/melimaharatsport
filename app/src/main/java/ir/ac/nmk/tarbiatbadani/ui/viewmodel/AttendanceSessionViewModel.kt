package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.SettingsStore
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SessionMember(
    val profile: ProfileEntity,
    val status: AttendanceStatus = AttendanceStatus.PRESENT,
    val reason: String = "",
)

data class SessionHistoryItem(
    val date: String,
    val present: Int,
    val absent: Int,
    val late: Int,
    val excused: Int,
)

data class SessionState(
    val loading: Boolean = true,
    val groups: List<GroupEntity> = emptyList(),
    val selectedGroupId: Long = 0L,
    val className: String = "",
    val date: String = JalaliDate.today(),
    val members: List<SessionMember> = emptyList(),
    val monthPercent: Int = 0,
    val sessions: List<SessionHistoryItem> = emptyList(),
    val savedForDate: Boolean = false,
    val saving: Boolean = false,
    val detailDate: String? = null,
    val detailRecords: List<ir.ac.nmk.tarbiatbadani.data.local.entity.AttendanceEntity> = emptyList(),
    val message: String? = null,
) {
    val presentCount: Int get() = members.count { it.status == AttendanceStatus.PRESENT }
    val lateCount: Int get() = members.count { it.status == AttendanceStatus.LATE }
    val excusedCount: Int get() = members.count { it.status == AttendanceStatus.EXCUSED }
    val absentCount: Int get() = members.count { it.status == AttendanceStatus.ABSENT }
    val total: Int get() = members.size
}

@HiltViewModel
class AttendanceSessionViewModel @Inject constructor(
    private val repository: FitnessRepository,
    private val settings: SettingsStore,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val groups = repository.groupsOnce()
            val preferred = settings.lastGroupId.takeIf { id -> groups.any { it.id == id } }
                ?: groups.firstOrNull()?.id ?: 0L
            _state.update { it.copy(groups = groups, selectedGroupId = preferred) }
            loadSession()
        }
    }

    fun selectGroup(groupId: Long) {
        _state.update { it.copy(selectedGroupId = groupId, date = JalaliDate.today()) }
        settings.lastGroupId = groupId
        loadSession()
    }

    fun setDate(date: String) {
        _state.update { it.copy(date = date) }
        loadSession()
    }

    fun cycle(profileId: Long) {
        val order = AttendanceStatus.entries
        _state.update { current ->
            val members = current.members.map { member ->
                if (member.profile.id != profileId) member
                else {
                    val next = order[(order.indexOf(member.status) + 1) % order.size]
                    member.copy(status = next, reason = if (next == AttendanceStatus.PRESENT) "" else member.reason)
                }
            }
            current.copy(members = members)
        }
    }

    fun setStatus(profileId: Long, status: AttendanceStatus) {
        _state.update { current ->
            current.copy(
                members = current.members.map {
                    if (it.profile.id == profileId) it.copy(status = status) else it
                },
            )
        }
    }

    fun setReason(profileId: Long, reason: String) {
        _state.update { current ->
            current.copy(
                members = current.members.map {
                    if (it.profile.id == profileId) it.copy(reason = reason) else it
                },
            )
        }
    }

    private fun loadSession() {
        val groupId = _state.value.selectedGroupId
        if (groupId == 0L) {
            _state.update { it.copy(loading = false, members = emptyList()) }
            return
        }
        viewModelScope.launch {
            val group = repository.group(groupId)
            val profiles = repository.membersOf(groupId)
            val date = _state.value.date
            val existing = repository.sessionRecords(groupId, date)
            val monthRows = repository.monthlyAttendance(groupId, JalaliDate.monthsAgo(1))
            val percent = if (monthRows.isEmpty()) 0 else {
                monthRows.count {
                    it.status == AttendanceStatus.PRESENT || it.status == AttendanceStatus.LATE
                } * 100 / monthRows.size
            }
            val members = profiles.map { profile ->
                val record = existing.firstOrNull { it.profileId == profile.id }
                SessionMember(
                    profile = profile,
                    status = record?.status ?: AttendanceStatus.PRESENT,
                    reason = record?.reason ?: "",
                )
            }
            val dates = repository.sessionDates(groupId).take(8)
            val sessions = dates.map { d ->
                val rows = repository.sessionRecords(groupId, d)
                SessionHistoryItem(
                    date = d,
                    present = rows.count { it.status == AttendanceStatus.PRESENT },
                    absent = rows.count { it.status == AttendanceStatus.ABSENT },
                    late = rows.count { it.status == AttendanceStatus.LATE },
                    excused = rows.count { it.status == AttendanceStatus.EXCUSED },
                )
            }
            _state.update {
                it.copy(
                    loading = false,
                    className = group?.name ?: "",
                    members = members,
                    monthPercent = percent,
                    sessions = sessions,
                    savedForDate = existing.isNotEmpty(),
                )
            }
        }
    }

    fun refresh() = loadSession()

    fun save() {
        val current = _state.value
        if (current.selectedGroupId == 0L || current.members.isEmpty()) {
            _state.update { it.copy(message = "ابتدا یک کلاس با دانش‌آموز انتخاب کنید.") }
            return
        }
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            repository.saveSession(
                groupId = current.selectedGroupId,
                date = current.date,
                statuses = current.members.associate {
                    it.profile.id to (it.status to it.reason)
                },
            )
            _state.update { it.copy(saving = false, message = "جلسه ثبت شد.") }
            loadSession()
        }
    }

    fun deleteSession(date: String) {
        val groupId = _state.value.selectedGroupId
        viewModelScope.launch {
            repository.deleteSession(groupId, date)
            _state.update { it.copy(message = "جلسه‌ی $date حذف شد.") }
            loadSession()
        }
    }

    fun showDetail(date: String) {
        val groupId = _state.value.selectedGroupId
        viewModelScope.launch {
            val rows = repository.sessionRecords(groupId, date)
            _state.update { it.copy(detailDate = date, detailRecords = rows) }
        }
    }

    fun closeDetail() = _state.update { it.copy(detailDate = null, detailRecords = emptyList()) }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
