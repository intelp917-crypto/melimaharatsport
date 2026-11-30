package ir.ac.nmk.tarbiatbadani.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.local.entity.StandardEntity
import ir.ac.nmk.tarbiatbadani.domain.model.TestType
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.SectionCard
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StandardsState(
    val standards: List<StandardEntity> = emptyList(),
    val editing: StandardEntity? = null,
)

@HiltViewModel
class StandardsViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(StandardsState())
    val state: StateFlow<StandardsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.standards().collect { standards ->
                _state.update { it.copy(standards = standards) }
            }
        }
    }

    fun edit(standard: StandardEntity) = _state.update { it.copy(editing = standard) }
    fun cancelEdit() = _state.update { it.copy(editing = null) }

    fun save(standard: StandardEntity, poor: Double, fair: Double, good: Double, excellent: Double) {
        viewModelScope.launch {
            repository.updateStandard(
                standard.copy(poor = poor, fair = fair, good = good, excellent = excellent),
            )
            _state.update { it.copy(editing = null) }
        }
    }
}

@Composable
fun StandardsScreen(
    onBack: () -> Unit,
    viewModel: StandardsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val grouped = state.standards.groupBy { it.testCode }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("جداول نرم مرجع", onBack) },
    ) { padding ->
        LazyColumn(
            Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "آستانه‌های استاندارد برای هر تست، جنسیت و گروه سنی. مربی می‌تواند این " +
                        "مقادیر را ویرایش کند و ارزیابی‌ها بلافاصله به‌روز می‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            grouped.forEach { (code, rows) ->
                item {
                    SectionCard(title = TestType.fromCode(code)?.title ?: code) {
                        rows.forEach { standard ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clickable { viewModel.edit(standard) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "${standard.gender.label} • " +
                                            "${standard.minAge} تا ${standard.maxAge} سال",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        "ضعیف ${fmt(standard.poor, standard)} | " +
                                            "متوسط ${fmt(standard.fair, standard)} | " +
                                            "خوب ${fmt(standard.good, standard)} | " +
                                            "عالی ${fmt(standard.excellent, standard)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SportGreenMid,
                                    )
                                }
                                TextButton(onClick = { viewModel.edit(standard) }) {
                                    Text("ویرایش")
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }

    state.editing?.let { standard ->
        var poor by remember { mutableStateOf(standard.poor.toString()) }
        var fair by remember { mutableStateOf(standard.fair.toString()) }
        var good by remember { mutableStateOf(standard.good.toString()) }
        var excellent by remember { mutableStateOf(standard.excellent.toString()) }

        androidx.compose.material3.AlertDialog(
            onDismissRequest = viewModel::cancelEdit,
            title = {
                Text(
                    "${TestType.fromCode(standard.testCode)?.title ?: standard.testCode} — " +
                        "${standard.gender.label}",
                )
            },
            text = {
                Column {
                    listOf(
                        "ضعیف" to poor,
                        "متوسط" to fair,
                        "خوب" to good,
                        "عالی" to excellent,
                    ).forEachIndexed { index, (label, value) ->
                        OutlinedTextField(
                            value = value,
                            onValueChange = { input ->
                                when (index) {
                                    0 -> poor = input
                                    1 -> fair = input
                                    2 -> good = input
                                    else -> excellent = input
                                }
                            },
                            label = { Text(label) },
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.save(
                        standard,
                        poor.toDoubleOrNull() ?: standard.poor,
                        fair.toDoubleOrNull() ?: standard.fair,
                        good.toDoubleOrNull() ?: standard.good,
                        excellent.toDoubleOrNull() ?: standard.excellent,
                    )
                }) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelEdit) { Text("انصراف") }
            },
        )
    }
}

private fun fmt(value: Double, standard: StandardEntity): String =
    if (value == value.toInt().toDouble()) value.toInt().toString()
    else String.format(java.util.Locale.US, "%.1f", value)
