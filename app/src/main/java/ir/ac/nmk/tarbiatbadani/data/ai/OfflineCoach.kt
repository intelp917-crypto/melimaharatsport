package ir.ac.nmk.tarbiatbadani.data.ai

import ir.ac.nmk.tarbiatbadani.data.local.entity.ExerciseEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.model.DraftItem
import ir.ac.nmk.tarbiatbadani.data.model.ProgramDraft
import ir.ac.nmk.tarbiatbadani.data.model.TestEvaluation
import ir.ac.nmk.tarbiatbadani.domain.model.Difficulty
import ir.ac.nmk.tarbiatbadani.domain.model.ExerciseCategory
import ir.ac.nmk.tarbiatbadani.domain.model.Intensity
import ir.ac.nmk.tarbiatbadani.domain.model.TestType

/**
 * موتور هوش مصنوعی آفلاین (قواعد if-then).
 * وقتی کلید API تنظیم نشده باشد یا اینترنت نباشد، این موتور برنامه و تحلیل فارسی تولید می‌کند.
 */
object OfflineCoach {

    private val weekdayNames = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه",
    )

    fun weekday(dayIndex: Int): String =
        weekdayNames.getOrElse((dayIndex - 1).coerceIn(0, 6)) { "روز $dayIndex" }

    private fun categoriesFor(type: TestType): List<ExerciseCategory> = when (type) {
        TestType.SPEED_40M -> listOf(ExerciseCategory.SPEED, ExerciseCategory.STRENGTH)
        TestType.ENDURANCE_1600M -> listOf(ExerciseCategory.ENDURANCE, ExerciseCategory.AEROBIC)
        TestType.SIT_UP -> listOf(ExerciseCategory.STRENGTH, ExerciseCategory.CORRECTIVE)
        TestType.PUSH_UP -> listOf(ExerciseCategory.STRENGTH)
        TestType.VERTICAL_JUMP -> listOf(ExerciseCategory.SPEED, ExerciseCategory.STRENGTH)
        TestType.SIT_REACH -> listOf(ExerciseCategory.FLEXIBILITY)
        TestType.AGILITY_4X9 -> listOf(ExerciseCategory.SPEED, ExerciseCategory.BALANCE)
        TestType.BALANCE_STORK -> listOf(ExerciseCategory.BALANCE, ExerciseCategory.CORRECTIVE)
    }

    private fun repsFor(difficulty: String, category: ExerciseCategory): String = when (category) {
        ExerciseCategory.AEROBIC, ExerciseCategory.ENDURANCE -> "۱۵ دقیقه"
        ExerciseCategory.FLEXIBILITY -> "۳۰ ثانیه"
        ExerciseCategory.BALANCE -> "۳۰ ثانیه"
        ExerciseCategory.CORRECTIVE -> "۱۲"
        ExerciseCategory.WARMUP, ExerciseCategory.COOLDOWN -> "۵ دقیقه"
        ExerciseCategory.SPEED -> if (difficulty == "پیشرفته") "۶" else "۴"
        ExerciseCategory.STRENGTH -> if (difficulty == "مبتدی") "۱۰" else "۱۲"
    }

    private fun setsFor(category: ExerciseCategory, level: String): Int = when (category) {
        ExerciseCategory.STRENGTH, ExerciseCategory.SPEED -> if (level == "پیشرفته") 4 else 3
        ExerciseCategory.FLEXIBILITY, ExerciseCategory.BALANCE -> 2
        ExerciseCategory.AEROBIC, ExerciseCategory.ENDURANCE -> 1
        else -> 1
    }

    private fun intensityFor(category: ExerciseCategory, level: String): Intensity = when {
        category == ExerciseCategory.WARMUP || category == ExerciseCategory.COOLDOWN ->
            Intensity.LIGHT
        category == ExerciseCategory.SPEED && level != "مبتدی" -> Intensity.HEAVY
        category == ExerciseCategory.STRENGTH && level == "پیشرفته" -> Intensity.HEAVY
        else -> Intensity.MEDIUM
    }

    /** تولید برنامه‌ی هفتگی بر اساس ضعیف‌ترین تست‌ها */
    fun generateProgram(
        profile: ProfileEntity,
        evaluations: List<TestEvaluation>,
        bank: List<ExerciseEntity>,
        weeks: Int = 4,
        restrictions: List<String> = emptyList(),
    ): ProgramDraft {
        val measured = evaluations.filter { it.hasResult }
        val weakest = (if (measured.isEmpty()) evaluations else measured)
            .sortedBy { it.score }
            .take(3)
        val focusCategories = weakest.flatMap { categoriesFor(it.type) }.distinct()

        val blocked = restrictions.joinToString(" ").lowercase()
        fun allowed(exercise: ExerciseEntity): Boolean =
            blocked.isEmpty() || !blocked.contains(exercise.name.lowercase())

        val trainingDays = listOf(1, 2, 3, 5, 6)
        val items = mutableListOf<DraftItem>()
        var seed = 0

        trainingDays.forEachIndexed { dayOrder, day ->
            val warmup = bank.firstOrNull {
                it.category == ExerciseCategory.WARMUP && allowed(it)
            }
            if (warmup != null) {
                items += DraftItem(
                    dayIndex = day, exerciseName = warmup.name,
                    category = ExerciseCategory.WARMUP, sets = 1, reps = "۵ دقیقه",
                    restSeconds = 30, intensity = Intensity.LIGHT, difficulty = Difficulty.EASY,
                    note = "پیش از شروع تمرین الزامی است.",
                )
            }
            val mainCategories = listOf(
                focusCategories[(dayOrder + seed) % focusCategories.size.coerceAtLeast(1)],
                focusCategories[(dayOrder + seed + 1) % focusCategories.size.coerceAtLeast(1)],
            )
            mainCategories.forEach { category ->
                val candidates = bank.filter { it.category == category && allowed(it) }
                if (candidates.isNotEmpty()) {
                    val exercise = candidates[(dayOrder + seed) % candidates.size]
                    items += DraftItem(
                        dayIndex = day,
                        exerciseName = exercise.name,
                        category = category,
                        sets = setsFor(category, profile.fitnessLevel),
                        reps = repsFor(profile.fitnessLevel, category),
                        restSeconds = if (category == ExerciseCategory.SPEED) 90 else 60,
                        intensity = intensityFor(category, profile.fitnessLevel),
                        difficulty = if (profile.fitnessLevel == "مبتدی") Difficulty.EASY else exercise.difficulty,
                        note = exercise.safetyNotes,
                    )
                }
                seed++
            }
            if (dayOrder == trainingDays.lastIndex) {
                bank.firstOrNull {
                    it.category == ExerciseCategory.COOLDOWN && allowed(it)
                }?.let {
                    items += DraftItem(
                        dayIndex = day, exerciseName = it.name,
                        category = ExerciseCategory.COOLDOWN, sets = 1, reps = "۵ دقیقه",
                        restSeconds = 0, intensity = Intensity.LIGHT, difficulty = Difficulty.EASY,
                    )
                }
            }
        }

        val focusText = weakest.joinToString("، ") {
            "${it.type.title} (${it.rating.label})"
        }.ifBlank { "آمادگی جسمانی عمومی" }

        val summary = buildString {
            append("برنامه‌ی ${weeks} هفته‌ای برای ${profile.fullName} با سطح ${profile.fitnessLevel}. ")
            append("تمرکز اصلی روی: $focusText. ")
            append("۵ روز تمرین در هفته؛ هر جلسه شامل گرم‌کردن، تمرینات اصلی و سردکردن است. ")
            if (restrictions.isNotEmpty()) {
                append("محدودیت‌های حرکتی لحاظ شده: ${restrictions.joinToString("، ")}.")
            }
        }

        return ProgramDraft(
            title = "برنامه‌ی هفتگی ${profile.fullName}",
            summary = summary,
            weeks = weeks,
            items = items,
            source = "offline",
        )
    }

    /** تحلیل پیشرفت و نقاط قوت/ضعف با متن فارسی */
    fun analyze(profile: ProfileEntity, evaluations: List<TestEvaluation>): String {
        val measured = evaluations.filter { it.hasResult }
        if (measured.isEmpty()) {
            return "برای ${profile.fullName} هنوز نتیجه‌ی تستی ثبت نشده است. " +
                "پس از ثبت نتایج هشت تست، تحلیل پیشرفت و نقاط قوت و ضعف ارائه می‌شود."
        }
        val overall = measured.map { it.score }.average().toInt()
        val strong = measured.sortedByDescending { it.score }.take(2)
        val weak = measured.sortedBy { it.score }.take(2)
        val improving = measured.filter { (it.improvement ?: 0.0) > 0 }
        val declining = measured.filter { (it.improvement ?: 0.0) < 0 }

        return buildString {
            append("امتیاز کلی آمادگی جسمانی ${profile.fullName}: $overall از ۱۰۰. ")
            append("نقاط قوت: ")
            append(strong.joinToString("، ") { "${it.type.title} (${it.rating.label})" })
            append(". نقاط قابل بهبود: ")
            append(weak.joinToString("، ") { "${it.type.title} (${it.rating.label})" })
            append(". ")
            if (improving.isNotEmpty()) {
                append("روند رو به بهبود در ")
                append(improving.joinToString("، ") {
                    "${it.type.title} (${it.improvement}٪)"
                })
                append(". ")
            }
            if (declining.isNotEmpty()) {
                append("افت عملکرد در ")
                append(declining.joinToString("، ") {
                    "${it.type.title} (${it.improvement}٪)"
                })
                append("؛ کاهش شدت تمرین و بررسی خستگی توصیه می‌شود. ")
            }
            append(
                "پیشنهاد: هفته‌ای ۳ جلسه تمرین اختصاصی برای " +
                    weak.joinToString(" و ") { it.type.ability } +
                    " همراه با گرم‌کردن کامل و رعایت اصل اضافه‌بار تدریجی.",
            )
        }
    }
}
