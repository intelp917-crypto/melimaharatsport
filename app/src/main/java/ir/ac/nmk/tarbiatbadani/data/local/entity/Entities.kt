package ir.ac.nmk.tarbiatbadani.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus
import ir.ac.nmk.tarbiatbadani.domain.model.Difficulty
import ir.ac.nmk.tarbiatbadani.domain.model.ExerciseCategory
import ir.ac.nmk.tarbiatbadani.domain.model.Gender
import ir.ac.nmk.tarbiatbadani.domain.model.InjurySeverity
import ir.ac.nmk.tarbiatbadani.domain.model.Intensity
import ir.ac.nmk.tarbiatbadani.domain.model.Role

/** کاربران سیستم (مربی، ورزشکار، والد) */
@Entity(tableName = "users", indices = [Index(value = ["phone"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phone: String,
    val email: String = "",
    val role: Role = Role.COACH,
    val createdAt: Long = System.currentTimeMillis(),
)

/** پروفایل فردی ورزشکار / دانش‌آموز */
@Entity(tableName = "profiles", indices = [Index("groupId"), Index("userId")])
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long? = null,
    val firstName: String,
    val lastName: String,
    val birthDateJalali: String,
    val gender: Gender = Gender.MALE,
    val heightCm: Int = 160,
    val weightKg: Double = 50.0,
    val phone: String = "",
    val photoPath: String? = null,
    val sport: String = "عمومی",
    val fitnessLevel: String = "متوسط",
    val sportsHistory: String = "",
    val goals: String = "",
    val guardianName: String = "",
    val guardianPhone: String = "",
    val groupId: Long? = null,
    val personalRecords: String = "",
    val createdAt: Long = System.currentTimeMillis(),
) {
    val fullName: String get() = "$firstName $lastName".trim()
}

/** والدین / سرپرست قانونی */
@Entity(tableName = "guardians", indices = [Index("profileId")])
data class GuardianEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val name: String,
    val phone: String,
    val relation: String = "پدر",
)

/** کلاس / گروه / تیم ورزشی */
@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sport: String = "عمومی",
    val capacity: Int = 20,
    val coachName: String = "",
    val schedule: String = "",
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

/** ارتباط چندبه‌چند ورزشکار و گروه */
@Entity(tableName = "athletes_group", primaryKeys = ["profileId", "groupId"])
data class AthleteGroupEntity(
    val profileId: Long,
    val groupId: Long,
)

/** تعریف تست‌های استاندارد */
@Entity(tableName = "tests")
data class TestEntity(
    @PrimaryKey val code: String,
    val title: String,
    val unit: String,
    val description: String,
)

/** نتیجه‌ی ثبت‌شده‌ی هر تست */
@Entity(tableName = "test_results", indices = [Index("profileId"), Index("testCode")])
data class TestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val testCode: String,
    val value: Double,
    val dateJalali: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

/** جداول نرم مرجع (قابل ویرایش توسط مربی) */
@Entity(tableName = "standards", indices = [Index("testCode")])
data class StandardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val testCode: String,
    val gender: Gender,
    val minAge: Int,
    val maxAge: Int,
    val poor: Double,
    val fair: Double,
    val good: Double,
    val excellent: Double,
)

/** بانک حرکات تمرینی */
@Entity(tableName = "exercises", indices = [Index("category")])
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: ExerciseCategory,
    val description: String,
    val muscles: String,
    val difficulty: Difficulty,
    val imagePath: String? = null,
    val videoUrl: String? = null,
    val safetyNotes: String = "",
    val isCustom: Boolean = false,
    /** دسته‌بندی دلخواه مربی؛ اگر خالی باشد از دسته‌ی استاندارد بالا استفاده می‌شود */
    val customCategory: String? = null,
    /** ابزار لازم، مثلاً «دمبل ۲ کیلویی» یا «طناب» */
    val equipment: String? = null,
    /** پیش‌فرض مربی برای ساخت سریع برنامه */
    val defaultSets: Int? = null,
    val defaultReps: String? = null,
    val defaultRestSeconds: Int? = null,
    @ColumnInfo(defaultValue = "0") val isFavorite: Boolean = false,
)

/** آزمون سفارشی که مربی خودش می‌سازد (هر عنوان، واحد و جهت امتیازدهی) */
@Entity(tableName = "custom_tests")
data class CustomTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val unit: String,
    /** true یعنی عدد بزرگ‌تر بهتر است (مثل تعداد)، false یعنی کمتر بهتر است (مثل زمان) */
    val higherIsBetter: Boolean = true,
    val methodology: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

/** برنامه‌ی تمرینی (فردی یا گروهی) */
@Entity(tableName = "workout_programs", indices = [Index("profileId"), Index("groupId")])
data class WorkoutProgramEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val profileId: Long? = null,
    val groupId: Long? = null,
    val startDateJalali: String,
    val weeks: Int = 4,
    val level: String = "متوسط",
    val notes: String = "",
    val createdByAi: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

/** آیتم‌های برنامه: هر حرکت در یک روز مشخص */
@Entity(tableName = "program_items", indices = [Index("programId")])
data class ProgramItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long,
    val dayIndex: Int,
    val exerciseName: String,
    val category: ExerciseCategory,
    val sets: Int = 3,
    val reps: String = "۱۰",
    val restSeconds: Int = 60,
    val intensity: Intensity = Intensity.MEDIUM,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val note: String = "",
)

/** حضور و غیاب هر جلسه */
@Entity(tableName = "attendance", indices = [Index("groupId"), Index("profileId")])
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val profileId: Long,
    val dateJalali: String,
    val status: AttendanceStatus,
    val reason: String = "",
    val performanceScore: Int = 0,
    val performanceNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

/** آسیب‌های ورزشی (اطلاعات حساس) */
@Entity(tableName = "injuries", indices = [Index("profileId")])
data class InjuryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val type: String,
    val bodyPart: String,
    val dateJalali: String,
    val severity: InjurySeverity,
    val movementLimitation: String = "",
    val active: Boolean = true,
    val restUntilJalali: String = "",
    val doctorReferral: Boolean = false,
    val doctorNote: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

/** یادداشت‌های سلامت: چک‌لیست پیش از تمرین، درد پس از تمرین، حساسیت‌ها */
@Entity(tableName = "health_notes", indices = [Index("profileId")])
data class HealthNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val dateJalali: String,
    val readyForTraining: Boolean = true,
    val painLevel: Int = 0,
    val allergies: String = "",
    val restrictedMovements: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

/** گزارش‌های تولیدشده/ذخیره‌شده */
@Entity(tableName = "reports", indices = [Index("profileId"), Index("groupId")])
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val profileId: Long? = null,
    val groupId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val dateJalali: String,
    val content: String,
)
