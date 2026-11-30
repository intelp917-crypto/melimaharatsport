package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.local.entity.AttendanceEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GroupsState(
    val loading: Boolean = true,
    val groups: List<GroupEntity> = emptyList(),
    val memberCounts: Map<Long, Int> = emptyMap(),
    val message: String? = null,
)

@HiltViewModel
class GroupsViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(GroupsState())
    val state: StateFlow<GroupsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.groups().collect { groups ->
                _state.update { it.copy(loading = false, groups = groups) }
            }
        }
        viewModelScope.launch {
            repository.profiles().collect { profiles ->
                _state.update { current ->
                    current.copy(
                        memberCounts = current.groups.associate { group ->
                            group.id to profiles.count { it.groupId == group.id }
                        },
                    )
                }
            }
        }
    }

    fun save(
        name: String,
        sport: String,
        capacity: Int,
        coachName: String,
        schedule: String,
        description: String,
    ) {
        if (name.isBlank()) {
            _state.update { it.copy(message = "نام گروه را وارد کنید.") }
            return
        }
        viewModelScope.launch {
            repository.saveGroup(
                GroupEntity(
                    name = name.trim(), sport = sport, capacity = capacity,
                    coachName = coachName, schedule = schedule, description = description,
                ),
            )
            _state.update { it.copy(message = "گروه ایجاد شد.") }
        }
    }

    fun delete(groupId: Long) {
        viewModelScope.launch { repository.deleteGroup(groupId) }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}

data class AttendanceState(
    val loading: Boolean = true,
    val group: GroupEntity? = null,
    val members: List<ProfileEntity> = emptyList(),
    val date: String = JalaliDate.today(),
    val records: List<AttendanceEntity> = emptyList(),
    val monthRecords: List<AttendanceEntity> = emptyList(),
    val monthlyPercent: Int = 0,
    val message: String? = null,
)

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AttendanceState())
    val state: StateFlow<AttendanceState> = _state.asStateFlow()

    private var groupId: Long = 0

    fun load(groupId: Long, date: String = _state.value.date) {
        this.groupId = groupId
        viewModelScope.launch {
            val group = repository.group(groupId)
            val members = repository.membersOf(groupId)
            val records = repository.attendanceFor(groupId, date).first()
            val monthRecords = repository.monthlyAttendance(groupId, JalaliDate.monthsAgo(1))
            val percent = if (monthRecords.isEmpty()) 0 else {
                monthRecords.count {
                    it.status == AttendanceStatus.PRESENT || it.status == AttendanceStatus.LATE
                } * 100 / monthRecords.size
            }
            _state.update {
                it.copy(
                    loading = false, group = group, members = members, date = date,
                    records = records, monthRecords = monthRecords, monthlyPercent = percent,
                )
            }
        }
    }

    fun setDate(date: String) {
        load(groupId, date)
    }

    fun mark(profileId: Long, status: AttendanceStatus, reason: String = "") {
        viewModelScope.launch {
            repository.mark(groupId, profileId, _state.value.date, status, reason)
            load(groupId, _state.value.date)
        }
    }

    fun recordOf(profileId: Long): AttendanceEntity? =
        _state.value.records.firstOrNull { it.profileId == profileId }

    fun savePerformance(profileId: Long, score: Int, note: String) {
        val record = recordOf(profileId)
        if (record != null) {
            viewModelScope.launch {
                repository.savePerformance(record.id, score, note)
                load(groupId, _state.value.date)
            }
        } else {
            viewModelScope.launch {
                repository.mark(
                    groupId, profileId, _state.value.date, AttendanceStatus.PRESENT, "",
                )
                val updated = recordOf(profileId)
                if (updated != null) {
                    repository.savePerformance(updated.id, score, note)
                }
                load(groupId, _state.value.date)
            }
        }
    }

    fun memberStats(profileId: Long): Triple<Int, Int, Int> {
        val rows = _state.value.monthRecords.filter { it.profileId == profileId }
        val present = rows.count { it.status == AttendanceStatus.PRESENT }
        val late = rows.count { it.status == AttendanceStatus.LATE }
        val absent = rows.count {
            it.status == AttendanceStatus.ABSENT || it.status == AttendanceStatus.EXCUSED
        }
        return Triple(present, late, absent)
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
