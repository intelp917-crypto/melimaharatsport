package ir.ac.nmk.tarbiatbadani.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.components.ChoiceChips
import ir.ac.nmk.tarbiatbadani.ui.components.EmptyState
import ir.ac.nmk.tarbiatbadani.ui.components.LoadingBox
import ir.ac.nmk.tarbiatbadani.ui.components.ProgressPill
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.viewmodel.AthletesViewModel

@Composable
fun AthletesScreen(
    onOpenAthlete: (Long) -> Unit,
    onAddAthlete: () -> Unit,
    viewModel: AthletesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var confirmDelete by remember { mutableStateOf<ProfileEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("ورزشکاران و دانش‌آموزان") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddAthlete,
                containerColor = SportGreen,
                contentColor = androidx.compose.ui.graphics.Color.White,
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("ورزشکار جدید")
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("جستجوی نام، رشته یا شماره تماس") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(10.dp))
                ChoiceChips(
                    options = listOf("همه") + state.groups.map { it.name },
                    selected = state.groupFilter?.let { id ->
                        state.groups.firstOrNull { it.id == id }?.name
                    } ?: "همه",
                    onSelect = { label ->
                        viewModel.setGroupFilter(
                            if (label == "همه") null
                            else state.groups.firstOrNull { it.name == label }?.id,
                        )
                    },
                )
                Spacer(Modifier.height(8.dp))
            }

            if (state.loading) {
                LoadingBox()
            } else {
                val filtered = state.profiles.filter { profile ->
                    (state.query.isBlank() ||
                        profile.fullName.contains(state.query, ignoreCase = true) ||
                        profile.sport.contains(state.query, ignoreCase = true) ||
                        profile.phone.contains(state.query)) &&
                        (state.groupFilter == null || profile.groupId == state.groupFilter)
                }
                if (filtered.isEmpty()) {
                    EmptyState(
                        Icons.Default.Person, "ورزشکاری یافت نشد",
                        "برای افزودن ورزشکار جدید از دکمه‌ی پایین صفحه استفاده کنید.",
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(filtered, key = { it.id }) { profile ->
                            AthleteRow(
                                profile = profile,
                                overall = state.overalls[profile.id] ?: 0,
                                groupName = state.groups.firstOrNull { it.id == profile.groupId }?.name,
                                onClick = { onOpenAthlete(profile.id) },
                                onDelete = { confirmDelete = profile },
                            )
                        }
                    }
                }
            }
        }
    }

    confirmDelete?.let { profile ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("حذف پروفایل") },
            text = {
                Text(
                    "آیا از حذف «${profile.fullName}» همراه با تمام نتایج تست، حضور و غیاب و " +
                        "اطلاعات سلامت مطمئن هستید؟ این عمل قابل بازگشت نیست.",
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.delete(profile.id)
                    confirmDelete = null
                }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { confirmDelete = null }) {
                    Text("انصراف")
                }
            },
        )
    }
}

@Composable
private fun AthleteRow(
    profile: ProfileEntity,
    overall: Int,
    groupName: String?,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .background(SportMint, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                profile.firstName.take(1),
                style = MaterialTheme.typography.titleMedium,
                color = SportGreen,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(profile.fullName, style = MaterialTheme.typography.titleSmall)
            Text(
                "${profile.sport} • ${JalaliDate.age(profile.birthDateJalali)} سال" +
                    (groupName?.let { " • $it" } ?: ""),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        ProgressPill(overall)
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Default.Delete, contentDescription = "حذف",
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}
