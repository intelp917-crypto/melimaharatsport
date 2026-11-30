package ir.ac.nmk.tarbiatbadani.data

import ir.ac.nmk.tarbiatbadani.data.local.AppDatabase
import ir.ac.nmk.tarbiatbadani.data.local.entity.AttendanceEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.AthleteGroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ExerciseEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.HealthNoteEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.InjuryEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProgramItemEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.StandardEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.TestEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.TestResultEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.UserEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.WorkoutProgramEntity
import ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus
import ir.ac.nmk.tarbiatbadani.domain.model.Difficulty
import ir.ac.nmk.tarbiatbadani.domain.model.ExerciseCategory
import ir.ac.nmk.tarbiatbadani.domain.model.FitnessMath
import ir.ac.nmk.tarbiatbadani.domain.model.Gender
import ir.ac.nmk.tarbiatbadani.domain.model.InjurySeverity
import ir.ac.nmk.tarbiatbadani.domain.model.Intensity
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.Role
import ir.ac.nmk.tarbiatbadani.domain.model.TestType
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** داده‌ی نمونه‌ی اولیه برای تست اپ در اولین اجرا */
@Singleton
class SeedData @Inject constructor(private val db: AppDatabase) {

    private val mutex = Mutex()

    suspend fun seedIfEmpty() = mutex.withLock {
        if (db.userDao().count() > 0) return@withLock

        seedUsersAndAthletes()
        seedTestsAndStandards()
        seedExercises()
        seedResults()
        seedPrograms()
        seedAttendanceAndHealth()
    }

    private suspend fun seedUsersAndAthletes() {
        val coachId = db.userDao().insert(
            UserEntity(
                fullName = "حسین امیری", phone = "09121234567",
                email = "coach@nmk.ac.ir", role = Role.COACH,
            ),
        )
        val athleteUserId = db.userDao().insert(
            UserEntity(
                fullName = "علی رضایی", phone = "09351234567",
                email = "ali@nmk.ac.ir", role = Role.ATHLETE,
            ),
        )
        db.userDao().insert(
            UserEntity(
                fullName = "محمد رضایی", phone = "09121112233",
                email = "parent@nmk.ac.ir", role = Role.PARENT,
            ),
        )

        val football = db.groupDao().insert(
            GroupEntity(
                name = "تیم فوتبال مدرسه", sport = "فوتبال", capacity = 22,
                coachName = "حسین امیری", schedule = "شنبه و دوشنبه ۱۶:۰۰",
                description = "تیم فوتبال دانش‌آموزان پایه دهم",
            ),
        )
        val volleyball = db.groupDao().insert(
            GroupEntity(
                name = "کلاس والیبال دختران", sport = "والیبال", capacity = 16,
                coachName = "حسین امیری", schedule = "یکشنبه و سه‌شنبه ۱۵:۰۰",
                description = "گروه آمادگی جسمانی والیبال",
            ),
        )

        val year = JalaliDate.currentYear()
        val athletes = listOf(
            ProfileEntity(
                firstName = "علی", lastName = "رضایی", birthDateJalali = "${year - 16}/03/12",
                gender = Gender.MALE, heightCm = 174, weightKg = 63.5, phone = "09351234567",
                sport = "فوتبال", fitnessLevel = "متوسط",
                sportsHistory = "سه سال تمرین در تیم مدرسه", goals = "افزایش سرعت, آمادگی برای مسابقه",
                guardianName = "محمد رضایی", guardianPhone = "09121112233",
                groupId = football, userId = athleteUserId,
                personalRecords = "دوی ۴۰ متر: ۷.۱ ثانیه",
            ),
            ProfileEntity(
                firstName = "سارا", lastName = "محمدی", birthDateJalali = "${year - 15}/07/04",
                gender = Gender.FEMALE, heightCm = 165, weightKg = 54.0, phone = "09123334455",
                sport = "والیبال", fitnessLevel = "پیشرفته",
                sportsHistory = "دو سال والیبال باشگاهی", goals = "بهبود انعطاف‌پذیری",
                guardianName = "زهرا محمدی", guardianPhone = "09123334455", groupId = volleyball,
            ),
            ProfileEntity(
                firstName = "امیرحسین", lastName = "کریمی", birthDateJalali = "${year - 17}/01/20",
                gender = Gender.MALE, heightCm = 180, weightKg = 72.0, phone = "09125556677",
                sport = "فوتبال", fitnessLevel = "پیشرفته",
                sportsHistory = "چهار سال فوتبال", goals = "افزایش قدرت", groupId = football,
            ),
            ProfileEntity(
                firstName = "نگین", lastName = "احمدی", birthDateJalali = "${year - 14}/09/09",
                gender = Gender.FEMALE, heightCm = 158, weightKg = 47.5, phone = "09127778899",
                sport = "والیبال", fitnessLevel = "مبتدی",
                sportsHistory = "یک سال تمرین", goals = "سلامت عمومی", groupId = volleyball,
            ),
            ProfileEntity(
                firstName = "رضا", lastName = "نوری", birthDateJalali = "${year - 16}/02/02",
                gender = Gender.MALE, heightCm = 170, weightKg = 60.0, phone = "09129990011",
                sport = "فوتبال", fitnessLevel = "متوسط", goals = "افزایش استقامت", groupId = football,
            ),
            ProfileEntity(
                firstName = "مریم", lastName = "صادقی", birthDateJalali = "${year - 15}/11/25",
                gender = Gender.FEMALE, heightCm = 162, weightKg = 51.0, phone = "09120001122",
                sport = "والیبال", fitnessLevel = "متوسط", goals = "افزایش سرعت", groupId = volleyball,
            ),
        )
        athletes.forEach { profile ->
            val id = db.profileDao().insert(profile)
            profile.groupId?.let { db.athleteGroupDao().insert(AthleteGroupEntity(id, it)) }
        }
        db.profileDao().assignGroup(1, football)
    }

    private suspend fun seedTestsAndStandards() {
        db.testDao().insertTests(
            TestType.ordered().map {
                TestEntity(it.code, it.title, it.unit, it.methodology)
            },
        )
        val bands = listOf(6 to 11, 12 to 15, 16 to 18, 19 to 29, 30 to 99)
        val standards = mutableListOf<StandardEntity>()
        for (test in TestType.ordered()) {
            for (gender in Gender.entries) {
                for ((min, max) in bands) {
                    val t = FitnessMath.defaultThresholds(test, gender, min + 1)
                    standards += StandardEntity(
                        testCode = test.code, gender = gender, minAge = min, maxAge = max,
                        poor = t.poor, fair = t.fair, good = t.good, excellent = t.excellent,
                    )
                }
            }
        }
        db.testDao().insertStandards(standards)
    }

    private suspend fun seedExercises() {
        val list = listOf(
            Triple("دویدن آرام درجا", ExerciseCategory.WARMUP, "گرم کردن عمومی و افزایش ضربان قلب"),
            Triple("کشش پویای مچ و زانو", ExerciseCategory.WARMUP, "آماده‌سازی مفاصل پا"),
            Triple("چرخش شانه و بازو", ExerciseCategory.WARMUP, "گرم کردن کمربند شانه‌ای"),
            Triple("دوی نرم ۵ دقیقه‌ای", ExerciseCategory.COOLDOWN, "سرد کردن و بازگشت ضربان به حالت عادی"),
            Triple("کشش ایستا همسترینگ", ExerciseCategory.COOLDOWN, "کاهش تنش عضلات پشت ران"),
            Triple("دوی پیوسته ۲۰ دقیقه", ExerciseCategory.AEROBIC, "افزایش ظرفیت هوازی"),
            Triple("طناب زدن ۳ دقیقه", ExerciseCategory.AEROBIC, "هماهنگی و استقامت قلبی"),
            Triple("اسکات با وزن بدن", ExerciseCategory.STRENGTH, "تقویت چهارسر ران و سرینی"),
            Triple("شنا سوئدی", ExerciseCategory.STRENGTH, "تقویت سینه، سه‌سر و مرکز بدن"),
            Triple("لانج راه‌رفتی", ExerciseCategory.STRENGTH, "قدرت پا و تعادل"),
            Triple("پلانک ۳۰ ثانیه", ExerciseCategory.STRENGTH, "پایداری مرکز بدن"),
            Triple("دراز و نشست", ExerciseCategory.STRENGTH, "استقامت عضلات شکم"),
            Triple("بارفیکس (کشش عمودی)", ExerciseCategory.STRENGTH, "قدرت پشت و بازو"),
            Triple("دوی سرعت ۳۰ متر", ExerciseCategory.SPEED, "توسعه سرعت و شتاب"),
            Triple("پرش عمودی", ExerciseCategory.SPEED, "توان انفجاری پا"),
            Triple("تمرین نردبان چابکی", ExerciseCategory.SPEED, "چابکی و هماهنگی عصبی-عضلانی"),
            Triple("دوی تناوبی ۴۰۰ متر", ExerciseCategory.ENDURANCE, "استقامت قلبی-تنفسی"),
            Triple("دوی تپه", ExerciseCategory.ENDURANCE, "استقامت عضلانی و توان"),
            Triple("کشش نشسته به جلو", ExerciseCategory.FLEXIBILITY, "افزایش انعطاف‌پذیری همسترینگ"),
            Triple("کشش پروانه‌ای", ExerciseCategory.FLEXIBILITY, "انعطاف عضلات داخلی ران"),
            Triple("کشش کتف و سینه", ExerciseCategory.FLEXIBILITY, "باز کردن قفسه سینه"),
            Triple("ایستادن روی یک پا", ExerciseCategory.BALANCE, "بهبود تعادل ایستا"),
            Triple("راه رفتن روی خط", ExerciseCategory.BALANCE, "تعادل پویا"),
            Triple("پلانک جانبی", ExerciseCategory.CORRECTIVE, "اصلاح عدم تعادل مرکز بدن"),
            Triple("کشش و تقویت گردن", ExerciseCategory.CORRECTIVE, "اصلاح وضعیت سر به جلو"),
            Triple("تمرین اصلاحی گودی کمر", ExerciseCategory.CORRECTIVE, "کاهش فشار کمر"),
        )
        val muscles = mapOf(
            ExerciseCategory.WARMUP to "عمومی", ExerciseCategory.COOLDOWN to "عمومی",
            ExerciseCategory.AEROBIC to "قلب و ریه", ExerciseCategory.STRENGTH to "پا, شکم, سینه",
            ExerciseCategory.SPEED to "پا, مرکز بدن", ExerciseCategory.ENDURANCE to "پا, قلب",
            ExerciseCategory.FLEXIBILITY to "همسترینگ, ران", ExerciseCategory.BALANCE to "پا, مرکز بدن",
            ExerciseCategory.CORRECTIVE to "مرکز بدن, ستون فقرات",
        )
        db.exerciseDao().insertAll(
            list.map { (name, category, desc) ->
                ExerciseEntity(
                    name = name, category = category, description = desc,
                    muscles = muscles[category] ?: "عمومی",
                    difficulty = when (category) {
                        ExerciseCategory.ENDURANCE, ExerciseCategory.STRENGTH -> Difficulty.MEDIUM
                        ExerciseCategory.SPEED -> Difficulty.HARD
                        else -> Difficulty.EASY
                    },
                    safetyNotes = "گرم کردن پیش از اجرا و توقف در صورت درد ضروری است.",
                )
            },
        )
    }

    private suspend fun seedResults() {
        val today = JalaliDate.today()
        data class SeedRow(
            val profileId: Long,
            val type: TestType,
            val old: Double,
            val new: Double,
        )
        // (شناسه‌ی پروفایل، تست، نتیجه‌ی قبلی، نتیجه‌ی جدید)
        val plan = listOf(
            SeedRow(1L, TestType.SPEED_40M, 7.6, 7.1),
            SeedRow(1L, TestType.PUSH_UP, 18.0, 24.0),
            SeedRow(1L, TestType.SIT_UP, 32.0, 38.0),
            SeedRow(1L, TestType.VERTICAL_JUMP, 34.0, 39.0),
            SeedRow(1L, TestType.AGILITY_4X9, 11.4, 10.9),
            SeedRow(2L, TestType.SIT_REACH, 22.0, 26.0),
            SeedRow(2L, TestType.PUSH_UP, 12.0, 16.0),
            SeedRow(2L, TestType.BALANCE_STORK, 30.0, 42.0),
            SeedRow(3L, TestType.ENDURANCE_1600M, 9.2, 8.6),
            SeedRow(3L, TestType.PUSH_UP, 30.0, 34.0),
            SeedRow(3L, TestType.VERTICAL_JUMP, 45.0, 48.0),
            SeedRow(4L, TestType.SIT_REACH, 14.0, 17.0),
            SeedRow(4L, TestType.SIT_UP, 18.0, 22.0),
            SeedRow(5L, TestType.ENDURANCE_1600M, 10.1, 9.7),
            SeedRow(6L, TestType.SPEED_40M, 8.0, 7.7),
        )
        plan.forEach { row ->
            db.testDao().insertResult(
                TestResultEntity(
                    profileId = row.profileId, testCode = row.type.code, value = row.old,
                    dateJalali = JalaliDate.monthsAgo(3), note = "آزمون نوبت اول",
                ),
            )
            db.testDao().insertResult(
                TestResultEntity(
                    profileId = row.profileId, testCode = row.type.code, value = row.new,
                    dateJalali = today, note = "آزمون نوبت دوم",
                ),
            )
        }
    }

    private suspend fun seedPrograms() {
        val programId = db.programDao().insertProgram(
            WorkoutProgramEntity(
                title = "برنامه‌ی هفتگی آمادگی جسمانی — علی رضایی",
                profileId = 1L, startDateJalali = JalaliDate.today(), weeks = 4,
                level = "متوسط", notes = "تمرکز روی سرعت و قدرت پایین‌تنه",
            ),
        )
        val items = listOf(
            ProgramItemEntity(
                programId = programId, dayIndex = 1, exerciseName = "دویدن آرام درجا",
                category = ExerciseCategory.WARMUP, sets = 1, reps = "۵ دقیقه",
                restSeconds = 30, intensity = Intensity.LIGHT, difficulty = Difficulty.EASY,
            ),
            ProgramItemEntity(
                programId = programId, dayIndex = 1, exerciseName = "اسکات با وزن بدن",
                category = ExerciseCategory.STRENGTH, sets = 3, reps = "۱۲",
                restSeconds = 60, intensity = Intensity.MEDIUM, difficulty = Difficulty.MEDIUM,
            ),
            ProgramItemEntity(
                programId = programId, dayIndex = 1, exerciseName = "پرش عمودی",
                category = ExerciseCategory.SPEED, sets = 4, reps = "۸",
                restSeconds = 90, intensity = Intensity.HEAVY, difficulty = Difficulty.MEDIUM,
            ),
            ProgramItemEntity(
                programId = programId, dayIndex = 2, exerciseName = "دوی نرم ۵ دقیقه‌ای",
                category = ExerciseCategory.COOLDOWN, sets = 1, reps = "۵ دقیقه",
                restSeconds = 0, intensity = Intensity.LIGHT, difficulty = Difficulty.EASY,
            ),
            ProgramItemEntity(
                programId = programId, dayIndex = 3, exerciseName = "دوی سرعت ۳۰ متر",
                category = ExerciseCategory.SPEED, sets = 6, reps = "۱",
                restSeconds = 120, intensity = Intensity.HEAVY, difficulty = Difficulty.HARD,
            ),
            ProgramItemEntity(
                programId = programId, dayIndex = 3, exerciseName = "تمرین نردبان چابکی",
                category = ExerciseCategory.SPEED, sets = 3, reps = "۲ بار",
                restSeconds = 60, intensity = Intensity.MEDIUM, difficulty = Difficulty.MEDIUM,
            ),
            ProgramItemEntity(
                programId = programId, dayIndex = 5, exerciseName = "دوی پیوسته ۲۰ دقیقه",
                category = ExerciseCategory.AEROBIC, sets = 1, reps = "۲۰ دقیقه",
                restSeconds = 0, intensity = Intensity.MEDIUM, difficulty = Difficulty.MEDIUM,
            ),
        )
        db.programDao().insertItems(items)
    }

    private suspend fun seedAttendanceAndHealth() {
        val today = JalaliDate.today()
        val older = JalaliDate.monthsAgo(1)
        val statuses = listOf(
            AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.LATE,
            AttendanceStatus.EXCUSED, AttendanceStatus.ABSENT, AttendanceStatus.PRESENT,
        )
        statuses.forEachIndexed { index, status ->
            db.attendanceDao().insert(
                AttendanceEntity(
                    groupId = 1L, profileId = (index + 1).toLong(), dateJalali = older,
                    status = status,
                    reason = if (status == AttendanceStatus.EXCUSED) "بیماری" else "",
                    performanceScore = 16 + index, performanceNote = "عملکرد قابل قبول",
                ),
            )
        }
        statuses.forEachIndexed { index, status ->
            db.attendanceDao().insert(
                AttendanceEntity(
                    groupId = 1L, profileId = (index + 1).toLong(), dateJalali = today,
                    status = if (index == 3) AttendanceStatus.LATE else AttendanceStatus.PRESENT,
                    performanceScore = 18 - index,
                ),
            )
        }
        db.healthDao().insertInjury(
            InjuryEntity(
                profileId = 3L, type = "کشیدگی عضله", bodyPart = "همسترینگ پای راست",
                dateJalali = JalaliDate.monthsAgo(1), severity = InjurySeverity.MODERATE,
                movementLimitation = "پرهیز از دوی سرعت و پرش عمودی",
                active = true, restUntilJalali = today, doctorReferral = true,
                doctorNote = "استراحت نسبی و فیزیوتراپی هفته‌ای دو جلسه",
                notes = "در جلسه‌ی تمرین گروهی آسیب دید.",
            ),
        )
        db.healthDao().insertNote(
            HealthNoteEntity(
                profileId = 1L, dateJalali = today, readyForTraining = true, painLevel = 0,
                allergies = "بدون حساسیت", restrictedMovements = "",
                note = "چک‌لیست سلامت کامل است.",
            ),
        )
    }
}
