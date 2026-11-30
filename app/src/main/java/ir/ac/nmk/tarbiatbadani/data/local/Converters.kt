package ir.ac.nmk.tarbiatbadani.data.local

import androidx.room.TypeConverter
import ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus
import ir.ac.nmk.tarbiatbadani.domain.model.Difficulty
import ir.ac.nmk.tarbiatbadani.domain.model.ExerciseCategory
import ir.ac.nmk.tarbiatbadani.domain.model.Gender
import ir.ac.nmk.tarbiatbadani.domain.model.InjurySeverity
import ir.ac.nmk.tarbiatbadani.domain.model.Intensity
import ir.ac.nmk.tarbiatbadani.domain.model.Role

/** تبدیل خودکار enum‌ها به متن برای ذخیره در Room */
class Converters {
    @TypeConverter fun roleToString(v: Role?): String = v?.name ?: Role.ATHLETE.name
    @TypeConverter fun stringToRole(v: String?): Role =
        runCatching { Role.valueOf(v!!) }.getOrDefault(Role.ATHLETE)

    @TypeConverter fun genderToString(v: Gender?): String = v?.name ?: Gender.MALE.name
    @TypeConverter fun stringToGender(v: String?): Gender =
        runCatching { Gender.valueOf(v!!) }.getOrDefault(Gender.MALE)

    @TypeConverter fun categoryToString(v: ExerciseCategory?): String =
        v?.name ?: ExerciseCategory.STRENGTH.name
    @TypeConverter fun stringToCategory(v: String?): ExerciseCategory =
        runCatching { ExerciseCategory.valueOf(v!!) }.getOrDefault(ExerciseCategory.STRENGTH)

    @TypeConverter fun difficultyToString(v: Difficulty?): String = v?.name ?: Difficulty.MEDIUM.name
    @TypeConverter fun stringToDifficulty(v: String?): Difficulty =
        runCatching { Difficulty.valueOf(v!!) }.getOrDefault(Difficulty.MEDIUM)

    @TypeConverter fun intensityToString(v: Intensity?): String = v?.name ?: Intensity.MEDIUM.name
    @TypeConverter fun stringToIntensity(v: String?): Intensity =
        runCatching { Intensity.valueOf(v!!) }.getOrDefault(Intensity.MEDIUM)

    @TypeConverter fun attendanceToString(v: AttendanceStatus?): String =
        v?.name ?: AttendanceStatus.PRESENT.name
    @TypeConverter fun stringToAttendance(v: String?): AttendanceStatus =
        runCatching { AttendanceStatus.valueOf(v!!) }.getOrDefault(AttendanceStatus.PRESENT)

    @TypeConverter fun severityToString(v: InjurySeverity?): String =
        v?.name ?: InjurySeverity.MILD.name
    @TypeConverter fun stringToSeverity(v: String?): InjurySeverity =
        runCatching { InjurySeverity.valueOf(v!!) }.getOrDefault(InjurySeverity.MILD)
}
