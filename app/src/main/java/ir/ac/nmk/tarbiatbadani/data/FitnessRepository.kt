package ir.ac.nmk.tarbiatbadani.data

import ir.ac.nmk.tarbiatbadani.data.local.AppDatabase
import ir.ac.nmk.tarbiatbadani.data.local.entity.AttendanceEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.CustomTestEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ExerciseEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.HealthNoteEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.InjuryEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProgramItemEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ReportEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.StandardEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.TestResultEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.UserEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.WorkoutProgramEntity
import ir.ac.nmk.tarbiatbadani.data.model.AttendanceStats
import ir.ac.nmk.tarbiatbadani.data.model.DraftItem
import ir.ac.nmk.tarbiatbadani.data.model.GroupPerformance
import ir.ac.nmk.tarbiatbadani.data.model.RankEntry
import ir.ac.nmk.tarbiatbadani.data.model.TestEvaluation
import ir.ac.nmk.tarbiatbadani.domain.model.AttendanceStatus
import ir.ac.nmk.tarbiatbadani.domain.model.FitnessMath
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import ir.ac.nmk.tarbiatbadani.domain.model.Rating
import ir.ac.nmk.tarbiatbadani.domain.model.Role
import ir.ac.nmk.tarbiatbadani.domain.model.StandardThresholds
import ir.ac.nmk.tarbiatbadani.domain.model.TestType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * لایه‌ی Repository: تنها مسیر دسترسی لایه‌ی نمایش به داده‌ها.
 * تمام محاسبات دامنه (امتیاز، رتبه‌بندی، آمار) در همین لایه انجام می‌شود.
 */
@Singleton
class FitnessRepository @Inject constructor(
    private val db: AppDatabase,
    private val settings: SettingsStore,
    private val widgetStore: WidgetStore,
) {
    private val userDao = db.userDao()
    private val profileDao = db.profileDao()
    private val groupDao = db.groupDao()
    private val guardianDao = db.guardianDao()
    private val athleteGroupDao = db.athleteGroupDao()
    private val testDao = db.testDao()
    private val exerciseDao = db.exerciseDao()
    private val programDao = db.programDao()
    private val attendanceDao = db.attendanceDao()
    private val healthDao = db.healthDao()
    private val reportDao = db.reportDao()

    // ---------------- نشست و ورود ----------------

    suspend fun loginWithPhone(phone: String, name: String, role: Role): UserEntity {
        val existing = userDao.findByPhone(phone)
        val user = if (existing != null) {
            existing
        } else {
            val id = userDao.insert(
                UserEntity(fullName = name.ifBlank { "کاربر ${phone.takeLast(4)}" }, phone = phone, role = role),
            )
            userDao.getById(id)!!
        }
        val profile = profileDao.findByUserId(user.id) ?: profileDao.findByPhone(user.phone)
        settings.userId = user.id
        settings.userName = user.fullName
        settings.userPhone = user.phone
        settings.role = user.role
        settings.linkedProfileId = profile?.id ?: 0L
        return user
    }

    suspend fun loginWithEmail(email: String, name: String, role: Role): UserEntity {
        val existing = userDao.findByEmail(email)
        if (existing != null) {
            settings.userId = existing.id
            settings.userName = existing.fullName
            settings.userPhone = existing.phone
            settings.role = existing.role
            settings.linkedProfileId = profileDao.findByUserId(existing.id)?.id ?: 0L
            return existing
        }
        val phone = "email:$email"
        val id = userDao.insert(
            UserEntity(
                fullName = name.ifBlank { email.substringBefore("@") }, phone = phone,
                email = email, role = role,
            ),
        )
        val user = userDao.getById(id)!!
        settings.userId = user.id
        settings.userName = user.fullName
        settings.userPhone = user.phone
        settings.role = user.role
        settings.linkedProfileId = 0L
        return user
    }

    fun logout() = settings.clearSession()

    fun currentRole(): Role = settings.role
    fun currentName(): String = settings.userName
    fun linkedProfileId(): Long = settings.linkedProfileId
    fun isLoggedIn(): Boolean = settings.userId > 0

    suspend fun currentProfile(): ProfileEntity? {
        val id = settings.linkedProfileId
        return if (id > 0) profileDao.getById(id) else null
    }

    // ---------------- پروفایل‌ها ----------------

    fun profiles(): Flow<List<ProfileEntity>> = profileDao.observeAll()
    fun profile(id: Long): Flow<ProfileEntity?> = profileDao.observeById(id)
    suspend fun profileOnce(id: Long): ProfileEntity? = profileDao.getById(id)
    suspend fun profileCount(): Int = profileDao.count()

    /** پروفایل فرزند برای نقش «والد» بر اساس شماره تماس سرپرست */
    suspend fun profileForGuardian(phone: String): ProfileEntity? =
        profileDao.findByGuardianPhone(phone)

    suspend fun saveProfile(profile: ProfileEntity): Long {
        return if (profile.id == 0L) {
            val id = profileDao.insert(profile)
            profile.groupId?.let { groupId ->
                athleteGroupDao.insert(
                    ir.ac.nmk.tarbiatbadani.data.local.entity.AthleteGroupEntity(id, groupId),
                )
            }
            if (profile.guardianName.isNotBlank()) {
                guardianDao.insert(
                    ir.ac.nmk.tarbiatbadani.data.local.entity.GuardianEntity(
                        profileId = id, name = profile.guardianName, phone = profile.guardianPhone,
                    ),
                )
            }
            id
        } else {
            profileDao.update(profile)
            profile.groupId?.let { groupId ->
                athleteGroupDao.insert(
                    ir.ac.nmk.tarbiatbadani.data.local.entity.AthleteGroupEntity(profile.id, groupId),
                )
            }
            profile.id
        }
    }

    /** حذف پروفایل همراه با همه‌ی داده‌های وابسته (محرمانگی و یکپارچگی داده) */
    suspend fun deleteProfile(id: Long) {
        athleteGroupDao.removeAllForProfile(id)
        guardianDao.deleteForProfile(id)
        attendanceDao.forProfile(id).forEach { attendanceDao.deleteById(it.id) }
        healthDao.injuriesFor(id).forEach { healthDao.deleteInjury(it.id) }
        programDao.all().filter { it.profileId == id }.forEach { programDao.deleteProgram(it.id) }
        testDao.resultsFor(id).forEach { testDao.deleteResult(it.id) }
        profileDao.deleteById(id)
    }

    // ---------------- گروه‌ها ----------------

    fun groups(): Flow<List<GroupEntity>> = groupDao.observeAll()
    suspend fun groupsOnce(): List<GroupEntity> = groupDao.getAll()
    suspend fun group(id: Long): GroupEntity? = groupDao.getById(id)
    suspend fun saveGroup(group: GroupEntity): Long =
        if (group.id == 0L) groupDao.insert(group) else {
            groupDao.update(group); group.id
        }

    suspend fun deleteGroup(id: Long) {
        profileDao.getByGroup(id).forEach { profile ->
            profileDao.update(profile.copy(groupId = null))
        }
        groupDao.deleteById(id)
    }

    suspend fun membersOf(groupId: Long): List<ProfileEntity> = profileDao.getByGroup(groupId)
    suspend fun groupCapacityLeft(group: GroupEntity): Int =
        group.capacity - athleteGroupDao.countInGroup(group.id)

    // ---------------- تست‌ها و ارزیابی ----------------

    suspend fun addResult(profileId: Long, type: TestType, value: Double, date: String, note: String = "") {
        testDao.insertResult(
            TestResultEntity(
                profileId = profileId, testCode = type.code, value = value,
                dateJalali = date, note = note,
            ),
        )
    }

    suspend fun deleteResult(id: Long) = testDao.deleteResult(id)

    // ---------------- آزمون‌های سفارشی مربی ----------------

    fun customTests(): Flow<List<CustomTestEntity>> = testDao.observeCustomTests()

    suspend fun customTestsOnce(): List<CustomTestEntity> = testDao.customTests()

    suspend fun customTest(id: Long): CustomTestEntity? = testDao.customTest(id)

    suspend fun saveCustomTest(test: CustomTestEntity): Long =
        if (test.id == 0L) testDao.insertCustomTest(test) else {
            testDao.updateCustomTest(test)
            test.id
        }

    suspend fun deleteCustomTest(id: Long) = testDao.deleteCustomTest(id)

    /** ثبت نتیجه‌ی یک آزمون سفارشی؛ با کد custom:<id> در تاریخچه‌ی آزمون‌ها می‌ماند. */
    suspend fun addCustomResult(
        profileId: Long,
        test: CustomTestEntity,
        value: Double,
        date: String,
        note: String = "",
    ) {
        testDao.insertResult(
            TestResultEntity(
                profileId = profileId,
                testCode = customTestCode(test.id),
                value = value,
                dateJalali = date,
                note = note.ifBlank { "آزمون سفارشی — ${test.title}" },
            ),
        )
    }

    fun customTestCode(id: Long): String = "custom:$id"

    fun results(profileId: Long): Flow<List<TestResultEntity>> = testDao.observeResults(profileId)

    suspend fun history(profileId: Long, code: String): List<TestResultEntity> =
        testDao.history(profileId, code)

    suspend fun threshold(profile: ProfileEntity, type: TestType): StandardThresholds {
        val age = JalaliDate.age(profile.birthDateJalali)
        val standard = testDao.standardFor(type.code, profile.gender.name, age)
        return if (standard != null) {
            StandardThresholds(
                standard.poor, standard.fair, standard.good, standard.excellent,
            )
        } else {
            FitnessMath.defaultThresholds(type, profile.gender, age)
        }
    }

    suspend fun evaluations(profileId: Long): List<TestEvaluation> {
        val profile = profileDao.getById(profileId) ?: return emptyList()
        val all = testDao.resultsFor(profileId)
        return TestType.ordered().map { type ->
            val history = all.filter { it.testCode == type.code }
                .sortedWith(compareBy({ it.dateJalali }, { it.id }))
            val latest = history.lastOrNull()
            val previous = history.getOrNull(history.size - 2)
            val threshold = threshold(profile, type)
            val score = latest?.let { FitnessMath.score(type, it.value, threshold) } ?: 0
            TestEvaluation(
                type = type,
                value = latest?.value,
                previous = previous?.value,
                date = latest?.dateJalali ?: "",
                score = score,
                rating = if (latest != null) {
                    FitnessMath.rating(type, latest.value, threshold)
                } else {
                    Rating.POOR
                },
                improvement = if (latest != null && previous != null) {
                    FitnessMath.improvementPercent(type, previous.value, latest.value)
                } else {
                    null
                },
                threshold = threshold,
            )
        }
    }

    suspend fun overallScore(profileId: Long): Int {
        val measured = evaluations(profileId).filter { it.hasResult }
        return FitnessMath.overallScore(measured.map { it.score })
    }

    suspend fun ranking(groupId: Long): List<RankEntry> {
        val members = profileDao.getByGroup(groupId)
        return members.map { profile ->
            RankEntry(
                profile = profile,
                overall = overallScore(profile.id),
                attendancePercent = attendanceStats(profile.id).percent,
            )
        }.sortedByDescending { it.overall }
    }

    suspend fun groupPerformance(groupId: Long): GroupPerformance? {
        val group = groupDao.getById(groupId) ?: return null
        val ranking = ranking(groupId)
        val attendanceRows = attendanceDao.since(groupId, JalaliDate.monthsAgo(1))
        val attendancePercent = if (attendanceRows.isEmpty()) 0 else {
            attendanceRows.count {
                it.status == AttendanceStatus.PRESENT || it.status == AttendanceStatus.LATE
            } * 100 / attendanceRows.size
        }
        return GroupPerformance(
            group = group,
            memberCount = ranking.size,
            averageOverall = if (ranking.isEmpty()) 0 else ranking.map { it.overall }.average().toInt(),
            attendancePercent = attendancePercent,
            ranking = ranking,
        )
    }

    fun standards(): Flow<List<StandardEntity>> = testDao.observeStandards()
    suspend fun updateStandard(standard: StandardEntity) = testDao.updateStandard(standard)

    // ---------------- بانک حرکات ----------------

    fun exercises(): Flow<List<ExerciseEntity>> = exerciseDao.observeAll()
    fun exercisesByCategory(category: String): Flow<List<ExerciseEntity>> =
        exerciseDao.observeByCategory(category)
    fun searchExercises(query: String): Flow<List<ExerciseEntity>> = exerciseDao.search(query)
    suspend fun exercise(id: Long): ExerciseEntity? = exerciseDao.getById(id)
    suspend fun saveExercise(exercise: ExerciseEntity): Long =
        if (exercise.id == 0L) exerciseDao.insert(exercise) else {
            exerciseDao.update(exercise); exercise.id
        }

    suspend fun deleteExercise(id: Long) = exerciseDao.deleteById(id)
    suspend fun allExercises(): List<ExerciseEntity> = exerciseDao.all()

    // ---------------- برنامه‌های تمرینی ----------------

    fun programs(): Flow<List<WorkoutProgramEntity>> = programDao.observeAll()
    fun programsFor(profileId: Long): Flow<List<WorkoutProgramEntity>> =
        programDao.observeForProfile(profileId)
    fun programItems(programId: Long): Flow<List<ProgramItemEntity>> =
        programDao.observeItems(programId)

    suspend fun program(id: Long): WorkoutProgramEntity? = programDao.getProgram(id)
    suspend fun programItemsOnce(programId: Long): List<ProgramItemEntity> = programDao.items(programId)

    suspend fun createProgram(
        title: String,
        profileId: Long?,
        groupId: Long?,
        startDate: String,
        weeks: Int,
        level: String,
        notes: String,
        createdByAi: Boolean,
        items: List<DraftItem>,
    ): Long {
        val id = programDao.insertProgram(
            WorkoutProgramEntity(
                title = title, profileId = profileId, groupId = groupId,
                startDateJalali = startDate, weeks = weeks, level = level,
                notes = notes, createdByAi = createdByAi,
            ),
        )
        programDao.insertItems(
            items.map {
                ProgramItemEntity(
                    programId = id, dayIndex = it.dayIndex, exerciseName = it.exerciseName,
                    category = it.category, sets = it.sets, reps = it.reps,
                    restSeconds = it.restSeconds, intensity = it.intensity,
                    difficulty = it.difficulty, note = it.note,
                )
            },
        )
        return id
    }

    /** کپی برنامه‌ی قبلی برای فرد دیگر */
    suspend fun copyProgram(programId: Long, targetProfileId: Long?, targetGroupId: Long?): Long {
        val source = programDao.getProgram(programId) ?: return 0
        val items = programDao.items(programId)
        val newId = programDao.insertProgram(
            source.copy(
                id = 0, profileId = targetProfileId, groupId = targetGroupId,
                title = "${source.title} (کپی)", createdAt = System.currentTimeMillis(),
            ),
        )
        programDao.insertItems(items.map { it.copy(id = 0, programId = newId) })
        return newId
    }

    suspend fun addProgramItem(programId: Long, item: DraftItem): Long =
        programDao.insertItem(
            ProgramItemEntity(
                programId = programId, dayIndex = item.dayIndex,
                exerciseName = item.exerciseName, category = item.category,
                sets = item.sets, reps = item.reps, restSeconds = item.restSeconds,
                intensity = item.intensity, difficulty = item.difficulty, note = item.note,
            ),
        )

    suspend fun updateProgramItem(item: ProgramItemEntity) = programDao.updateItem(item)
    suspend fun deleteProgramItem(id: Long) = programDao.deleteItem(id)

    suspend fun deleteProgram(id: Long) {
        programDao.deleteItemsOf(id)
        programDao.deleteProgram(id)
    }

    // ---------------- حضور و غیاب ----------------

    fun attendanceFor(groupId: Long, date: String): Flow<List<AttendanceEntity>> =
        attendanceDao.observeForDate(groupId, date)

    fun attendanceOfProfile(profileId: Long): Flow<List<AttendanceEntity>> =
        attendanceDao.observeForProfile(profileId)

    suspend fun mark(
        groupId: Long,
        profileId: Long,
        date: String,
        status: AttendanceStatus,
        reason: String = "",
    ) {
        val existing = attendanceDao.forDate(groupId, date).firstOrNull { it.profileId == profileId }
        if (existing == null) {
            attendanceDao.insert(
                AttendanceEntity(
                    groupId = groupId, profileId = profileId, dateJalali = date,
                    status = status, reason = reason,
                ),
            )
        } else {
            attendanceDao.update(existing.copy(status = status, reason = reason))
        }
    }

    /** ذخیره‌ی گروهی یک جلسه‌ی حضور و غیاب (کل کلاس با یک دکمه) */
    suspend fun saveSession(
        groupId: Long,
        date: String,
        statuses: Map<Long, Pair<AttendanceStatus, String>>,
    ) {
        attendanceDao.deleteForDate(groupId, date)
        statuses.forEach { (profileId, item) ->
            attendanceDao.insert(
                AttendanceEntity(
                    groupId = groupId, profileId = profileId, dateJalali = date,
                    status = item.first, reason = item.second,
                ),
            )
        }
        settings.lastGroupId = groupId
        val group = groupDao.getById(groupId)
        val present = statuses.values.count {
            it.first == AttendanceStatus.PRESENT || it.first == AttendanceStatus.LATE
        }
        widgetStore.update(
            className = group?.name ?: "کلاس",
            date = date,
            present = present,
            total = statuses.size,
        )
    }

    suspend fun sessionDates(groupId: Long): List<String> = attendanceDao.dates(groupId)

    suspend fun sessionRecords(groupId: Long, date: String): List<AttendanceEntity> =
        attendanceDao.forDate(groupId, date)

    suspend fun sessionCount(groupId: Long): Int = attendanceDao.sessionCount(groupId)

    suspend fun deleteSession(groupId: Long, date: String) {
        attendanceDao.deleteForDate(groupId, date)
        widgetStore.update("", "", 0, 0)
    }

    suspend fun lastSessionDate(groupId: Long): String? = attendanceDao.dates(groupId).firstOrNull()

    /** زنجیره‌ی حضور پیاپی دانش‌آموز (تعداد جلسه‌های حاضر/تأخیر پشت سر هم) */
    suspend fun streak(profileId: Long): Int {
        val rows = attendanceDao.forProfile(profileId).sortedByDescending { it.dateJalali }
        var streak = 0
        for (row in rows) {
            when (row.status) {
                AttendanceStatus.PRESENT, AttendanceStatus.LATE -> streak++
                AttendanceStatus.EXCUSED -> Unit
                AttendanceStatus.ABSENT -> break
            }
        }
        return streak
    }

    suspend fun savePerformance(attendanceId: Long, score: Int, note: String) {
        val existing = attendanceDao.getById(attendanceId) ?: return
        attendanceDao.update(existing.copy(performanceScore = score, performanceNote = note))
    }

    suspend fun attendanceStats(profileId: Long): AttendanceStats {
        val rows = attendanceDao.forProfile(profileId)
        return AttendanceStats(
            present = rows.count { it.status == AttendanceStatus.PRESENT },
            late = rows.count { it.status == AttendanceStatus.LATE },
            excused = rows.count { it.status == AttendanceStatus.EXCUSED },
            absent = rows.count { it.status == AttendanceStatus.ABSENT },
        )
    }

    suspend fun monthlyAttendance(groupId: Long, fromDate: String): List<AttendanceEntity> =
        attendanceDao.since(groupId, fromDate)

    // ---------------- سلامت و آسیب ----------------

    fun injuries(profileId: Long): Flow<List<InjuryEntity>> = healthDao.observeInjuries(profileId)
    suspend fun injuriesOnce(profileId: Long): List<InjuryEntity> = healthDao.injuriesFor(profileId)
    suspend fun activeInjuries(profileId: Long): List<InjuryEntity> =
        healthDao.activeInjuries(profileId)

    suspend fun saveInjury(injury: InjuryEntity): Long =
        if (injury.id == 0L) healthDao.insertInjury(injury) else {
            healthDao.updateInjury(injury); injury.id
        }

    suspend fun deleteInjury(id: Long) = healthDao.deleteInjury(id)

    fun healthNotes(profileId: Long): Flow<List<HealthNoteEntity>> =
        healthDao.observeNotes(profileId)

    suspend fun addHealthNote(note: HealthNoteEntity): Long = healthDao.insertNote(note)

    // ---------------- گزارش‌ها ----------------

    fun reports(): Flow<List<ReportEntity>> = reportDao.observeAll()

    suspend fun saveReport(title: String, profileId: Long?, groupId: Long?, content: String): Long =
        reportDao.insert(
            ReportEntity(
                title = title, profileId = profileId, groupId = groupId,
                dateJalali = JalaliDate.today(), content = content,
            ),
        )

    suspend fun deleteReport(id: Long) = reportDao.deleteById(id)

    suspend fun allResultsOnce(): List<TestResultEntity> = testDao.allResults()

    suspend fun allAttendanceOnce(): List<AttendanceEntity> = attendanceDao.all()
}
