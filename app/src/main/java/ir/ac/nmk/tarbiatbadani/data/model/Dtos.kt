package ir.ac.nmk.tarbiatbadani.data.model

import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.domain.model.Rating
import ir.ac.nmk.tarbiatbadani.domain.model.StandardThresholds
import ir.ac.nmk.tarbiatbadani.domain.model.TestType

/** نتیجه‌ی ارزیابی یک تست برای یک ورزشکار (آخرین نتیجه + مقایسه با نتیجه قبلی) */
data class TestEvaluation(
    val type: TestType,
    val value: Double?,
    val previous: Double?,
    val date: String,
    val score: Int,
    val rating: Rating,
    val improvement: Double?,
    val threshold: StandardThresholds,
) {
    val hasResult: Boolean get() = value != null
}

/** یک ردیف از جدول رتبه‌بندی گروه */
data class RankEntry(
    val profile: ProfileEntity,
    val overall: Int,
    val attendancePercent: Int,
)

/** عملکرد کلی یک گروه */
data class GroupPerformance(
    val group: GroupEntity,
    val memberCount: Int,
    val averageOverall: Int,
    val attendancePercent: Int,
    val ranking: List<RankEntry>,
)

/** آمار حضور و غیاب */
data class AttendanceStats(
    val present: Int = 0,
    val late: Int = 0,
    val excused: Int = 0,
    val absent: Int = 0,
) {
    val total: Int get() = present + late + excused + absent
    val percent: Int get() = if (total == 0) 0 else ((present + late) * 100) / total
}

/** پیش‌نویس برنامه‌ی تمرینی (قابل ذخیره در دیتابیس) */
data class DraftItem(
    val dayIndex: Int,
    val exerciseName: String,
    val category: ir.ac.nmk.tarbiatbadani.domain.model.ExerciseCategory,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
    val intensity: ir.ac.nmk.tarbiatbadani.domain.model.Intensity,
    val difficulty: ir.ac.nmk.tarbiatbadani.domain.model.Difficulty,
    val note: String = "",
)

data class ProgramDraft(
    val title: String,
    val summary: String,
    val weeks: Int,
    val items: List<DraftItem>,
    val source: String,
)
