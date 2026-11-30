package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.SettingsStore
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.model.AttendanceStats
import ir.ac.nmk.tarbiatbadani.data.model.TestEvaluation
import ir.ac.nmk.tarbiatbadani.domain.model.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val loading: Boolean = true,
    val name: String = "",
    val role: Role = Role.COACH,
    val profiles: List<ProfileEntity> = emptyList(),
    val groups: List<GroupEntity> = emptyList(),
    val myProfile: ProfileEntity? = null,
    val myEvaluations: List<TestEvaluation> = emptyList(),
    val myOverall: Int = 0,
    val attendance: AttendanceStats = AttendanceStats(),
    val averageOverall: Int = 0,
    val resultCount: Int = 0,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: FitnessRepository,
    private val settings: SettingsStore,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val role = settings.role
            val profiles = runCatching { repository.profiles().first() }
                .getOrDefault(emptyList())
            val groups = repository.groupsOnce()
            val linkedId = settings.linkedProfileId
            val myProfile = if (linkedId > 0) repository.profileOnce(linkedId) else null
            val myEvaluations = myProfile?.let { repository.evaluations(it.id) } ?: emptyList()
            val myOverall = myProfile?.let { repository.overallScore(it.id) } ?: 0
            val attendance = myProfile?.let { repository.attendanceStats(it.id) } ?: AttendanceStats()
            val results = repository.allResultsOnce()
            val overalls = profiles.map { repository.overallScore(it.id) }.filter { it > 0 }
            _state.update {
                it.copy(
                    loading = false,
                    name = settings.userName,
                    role = role,
                    profiles = profiles,
                    groups = groups,
                    myProfile = myProfile,
                    myEvaluations = myEvaluations,
                    myOverall = myOverall,
                    attendance = attendance,
                    averageOverall = if (overalls.isEmpty()) 0 else overalls.average().toInt(),
                    resultCount = results.size,
                )
            }
        }
    }
}
