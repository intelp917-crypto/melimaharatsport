package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AthletesState(
    val loading: Boolean = true,
    val profiles: List<ProfileEntity> = emptyList(),
    val groups: List<GroupEntity> = emptyList(),
    val overalls: Map<Long, Int> = emptyMap(),
    val query: String = "",
    val groupFilter: Long? = null,
)

@HiltViewModel
class AthletesViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AthletesState())
    val state: StateFlow<AthletesState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.profiles().collect { profiles ->
                val overalls = profiles.associate { profile ->
                    profile.id to repository.overallScore(profile.id)
                }
                _state.update {
                    it.copy(loading = false, profiles = profiles, overalls = overalls)
                }
            }
        }
        viewModelScope.launch {
            val groups = repository.groupsOnce()
            _state.update { it.copy(groups = groups) }
        }
    }

    fun setQuery(value: String) = _state.update { it.copy(query = value) }
    fun setGroupFilter(groupId: Long?) = _state.update { it.copy(groupFilter = groupId) }

    fun delete(profileId: Long) {
        viewModelScope.launch { repository.deleteProfile(profileId) }
    }

    fun filtered(): List<ProfileEntity> {
        val current = _state.value
        return current.profiles.filter { profile ->
            val matchesQuery = current.query.isBlank() ||
                profile.fullName.contains(current.query, ignoreCase = true) ||
                profile.sport.contains(current.query, ignoreCase = true) ||
                profile.phone.contains(current.query)
            val matchesGroup = current.groupFilter == null || profile.groupId == current.groupFilter
            matchesQuery && matchesGroup
        }
    }
}
