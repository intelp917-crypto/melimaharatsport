package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.export.ReportExporter
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.Rating
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class ReportRow(
    val profile: ProfileEntity,
    val present: Int = 0,
    val late: Int = 0,
    val excused: Int = 0,
    val absent: Int = 0,
    val percent: Int = 0,
    val streak: Int = 0,
    val overall: Int = 0,
    val lastExamTitle: String = "",
    val lastExamValue: Double? = null,
    val lastExamRating: Rating? = null,
)

data class ReportsState(
    val loading: Boolean = true,
    val groups: List<GroupEntity> = emptyList(),
    val selectedGroupId: Long = 0L,
    val fromDate: String = JalaliDate.monthsAgo(1),
    val toDate: String = JalaliDate.today(),
    val rows: List<ReportRow> = emptyList(),
    val sessionCount: Int = 0,
    val message: String? = null,
) {
    val className: String
        get() = groups.firstOrNull { it.id == selectedGroupId }?.name ?: "کلاس"
    val averageAttendance: Int
        get() = if (rows.isEmpty()) 0 else rows.map { it.percent }.average().toInt()
    val averageExam: Int
        get() = if (rows.isEmpty()) 0 else rows.map { it.overall }.average().toInt()
}

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val repository: FitnessRepository,
    private val exporter: ReportExporter,
) : ViewModel() {

    private val _state = MutableStateFlow(ReportsState())
    val state: StateFlow<ReportsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val groups = repository.groupsOnce()
            _state.update {
                it.copy(groups = groups, selectedGroupId = groups.firstOrNull()?.id ?: 0L)
            }
            build()
        }
    }

    fun selectGroup(groupId: Long) {
        _state.update { it.copy(selectedGroupId = groupId) }
        build()
    }

    fun setFrom(date: String) {
        _state.update { it.copy(fromDate = date) }
        build()
    }

    fun setMonths(months: Int) {
        _state.update { it.copy(fromDate = JalaliDate.monthsAgo(months), toDate = JalaliDate.today()) }
        build()
    }

    private fun build() {
        val groupId = _state.value.selectedGroupId
        if (groupId == 0L) {
            _state.update { it.copy(loading = false, rows = emptyList()) }
            return
        }
        viewModelScope.launch {
            val from = _state.value.fromDate
            val to = _state.value.toDate
            val members = repository.membersOf(groupId)
            val allRows = repository.monthlyAttendance(groupId, from)
            val sessions = repository.sessionCount(groupId)
            val rows = members.map { profile ->
                val mine = allRows.filter {
                    it.profileId == profile.id && JalaliDate.inRange(it.dateJalali, from, to)
                }
                val present = mine.count { it.status == ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus.PRESENT }
                val late = mine.count { it.status == ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus.LATE }
                val excused = mine.count { it.status == ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus.EXCUSED }
                val absent = mine.count { it.status == ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus.ABSENT }
                val total = mine.size
                val evaluations = repository.evaluations(profile.id).filter { it.hasResult }
                val latest = evaluations.maxByOrNull { it.date } ?: evaluations.firstOrNull()
                ReportRow(
                    profile = profile,
                    present = present,
                    late = late,
                    excused = excused,
                    absent = absent,
                    percent = if (total == 0) 0 else (present + late) * 100 / total,
                    streak = repository.streak(profile.id),
                    overall = repository.overallScore(profile.id),
                    lastExamTitle = latest?.type?.title ?: "",
                    lastExamValue = latest?.value,
                    lastExamRating = latest?.rating,
                )
            }.sortedByDescending { it.overall }
            _state.update {
                it.copy(loading = false, rows = rows, sessionCount = sessions)
            }
        }
    }

    fun refresh() = build()

    fun exportPdf() {
        val current = _state.value
        viewModelScope.launch {
            val sections = buildList {
                add(
                    "خلاصه" to
                        "کلاس: ${current.className}\nتعداد دانش‌آموز: ${current.rows.size}\n" +
                        "جلسه‌های ثبت‌شده: ${current.sessionCount}\n" +
                        "میانگین مشارکت: ${current.averageAttendance}٪\n" +
                        "میانگین امتیاز آمادگی: ${current.averageExam} از ۱۰۰\n" +
                        "بازه: ${JalaliDate.pretty(current.fromDate)} تا ${JalaliDate.pretty(current.toDate)}",
                )
                add(
                    "حضور و غیاب و امتیاز" to current.rows.joinToString("\n") { row ->
                        "• ${row.profile.fullName}: حاضر ${row.present}، تأخیر ${row.late}، " +
                            "موجه ${row.excused}، غایب ${row.absent} — مشارکت ${row.percent}٪" +
                            (if (row.streak > 0) " — زنجیره ${row.streak} جلسه" else "") +
                            " — امتیاز ${row.overall}"
                    },
                )
                add(
                    "آخرین آزمون‌ها" to current.rows.joinToString("\n") { row ->
                        "• ${row.profile.fullName}: " + if (row.lastExamValue != null) {
                            "${row.lastExamTitle} = ${row.lastExamValue} (${row.lastExamRating?.label})"
                        } else {
                            "ثبت نشده"
                        }
                    },
                )
            }
            val file = exporter.summaryPdf("گزارش کلاس ${current.className}", sections)
            _state.update { it.copy(message = "PDF ساخته شد: ${file.name}") }
            exporter.share(file, "application/pdf")
        }
    }

    fun exportCsv() {
        val current = _state.value
        viewModelScope.launch {
            val rows = current.rows.map { row ->
                listOf(
                    row.profile.lastName, row.profile.firstName,
                    row.present.toString(), row.late.toString(),
                    row.excused.toString(), row.absent.toString(),
                    "${row.percent}%", row.streak.toString(), row.overall.toString(),
                    row.lastExamTitle, row.lastExamValue?.toString() ?: "",
                    row.lastExamRating?.label ?: "",
                )
            }
            val csv = exporter.profilesCsv(
                "last_name,first_name,present,late,excused,absent,percent,streak,overall," +
                    "last_exam,value,rating",
                rows,
            )
            val file = File(exporter.shareDir(), "attendance-${System.currentTimeMillis()}.csv")
            file.writeText(csv)
            _state.update { it.copy(message = "فایل CSV ساخته شد.") }
            exporter.share(file, "text/csv")
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
