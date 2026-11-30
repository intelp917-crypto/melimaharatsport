package ir.ac.nmk.tarbiatbadani.domain.model

/** نقش‌های کاربری با سطوح دسترسی متفاوت */
enum class Role(val label: String) {
    COACH("مربی / مدیر"),
    ATHLETE("ورزشکار / دانش‌آموز"),
    PARENT("والد");
}

enum class Gender(val label: String) {
    MALE("پسر"),
    FEMALE("دختر");
}

/** هشت تست استاندارد آمادگی جسمانی */
enum class TestType(
    val code: String,
    val title: String,
    val unit: String,
    val higherIsBetter: Boolean,
    val ability: String,
    val methodology: String,
) {
    SPEED_40M(
        "speed_40m", "دوی ۴۰ متر", "ثانیه", false, "سرعت",
        "از شروع ایستاده، مسافت ۴۰ متر با حداکثر سرعت طی شود. زمان با دهم ثانیه ثبت می‌شود.",
    ),
    ENDURANCE_1600M(
        "endurance_1600m", "دوی ۱۶۰۰ متر", "دقیقه", false, "استقامت قلبی-تنفسی",
        "مسافت ۱۶۰۰ متر پیوسته دویده شود. زمان کل به دقیقه (با اعشار) ثبت می‌شود.",
    ),
    SIT_UP(
        "sit_up", "دراز و نشست", "تعداد در دقیقه", true, "استقامت عضلانی شکم",
        "در مدت ۶۰ ثانیه، فرد با زانوهای خم و دست‌های ضربدری روی سینه، حداکثر دراز و نشست صحیح را انجام دهد.",
    ),
    PUSH_UP(
        "push_up", "شنا سوئدی", "تعداد", true, "استقامت عضلانی بالاتنه",
        "تا خستگی، شنا سوئدی صحیح (بدن صاف) انجام شود و تعداد تکرار صحیح ثبت گردد.",
    ),
    VERTICAL_JUMP(
        "vertical_jump", "پرش عمودی (سارجنت)", "سانتی‌متر", true, "توان انفجاری پا",
        "فرد کنار دیوار می‌ایستد، دست بالا کشیده و علامت زده می‌شود؛ سپس با حداکثر توان پرش کرده و اختلاف ثبت می‌شود.",
    ),
    SIT_REACH(
        "sit_reach", "نشستن و رسیدن", "سانتی‌متر", true, "انعطاف‌پذیری",
        "نشسته با پاهای صاف، دست‌ها به سمت نوک انگشتان پا کشیده و میزان رسیدن بر حسب سانتی‌متر ثبت شود.",
    ),
    AGILITY_4X9(
        "agility_4x9", "چابکی ۴×۹ متر", "ثانیه", false, "چابکی",
        "چهار بار رفت و برگشت ۹ متری با حداکثر سرعت و لمس خط انجام شود؛ زمان کل ثبت می‌شود.",
    ),
    BALANCE_STORK(
        "balance_stork", "تعادل (Stork Stand)", "ثانیه", true, "تعادل بدن",
        "ایستادن روی یک پا با چشم بسته تا از دست دادن تعادل؛ مدت زمان بر حسب ثانیه ثبت شود.",
    );

    companion object {
        fun fromCode(code: String): TestType? = entries.firstOrNull { it.code == code }
        fun ordered(): List<TestType> = entries.toList()
    }
}

enum class Rating(val label: String) {
    POOR("ضعیف"),
    FAIR("متوسط"),
    GOOD("خوب"),
    EXCELLENT("عالی");
}

enum class ExerciseCategory(val code: String, val label: String) {
    WARMUP("warmup", "گرم‌کردن"),
    COOLDOWN("cooldown", "سردکردن"),
    AEROBIC("aerobic", "هوازی"),
    STRENGTH("strength", "قدرتی"),
    SPEED("speed", "سرعتی"),
    ENDURANCE("endurance", "استقامتی"),
    FLEXIBILITY("flexibility", "انعطاف‌پذیری"),
    BALANCE("balance", "تعادلی"),
    CORRECTIVE("corrective", "اصلاحی");

    companion object {
        fun fromCode(code: String): ExerciseCategory =
            entries.firstOrNull { it.code == code } ?: STRENGTH
    }
}

enum class Difficulty(val label: String) {
    EASY("آسان"),
    MEDIUM("متوسط"),
    HARD("سخت");
}

enum class Intensity(val label: String, val percent: String) {
    LIGHT("سبک", "۵۰–۶۰٪ 1RM"),
    MEDIUM("متوسط", "۶۰–۷۵٪ 1RM"),
    HEAVY("سنگین", "۸۰–۹۰٪ 1RM");
}

enum class AttendanceStatus(val label: String) {
    PRESENT("حاضر"),
    LATE("تأخیر"),
    EXCUSED("غیبت موجه"),
    ABSENT("غیبت غیرموجه");
}

enum class InjurySeverity(val label: String) {
    MILD("خفیف"),
    MODERATE("متوسط"),
    SEVERE("شدید");
}

/** سطوح آمادگی جسمانی برای فرم پروفایل */
val fitnessLevels = listOf("مبتدی", "متوسط", "پیشرفته", "حرفه‌ای")

/** رشته‌های ورزشی پیشنهادی */
val sportOptions = listOf(
    "دو و میدانی", "والیبال", "بسکتبال", "فوتبال", "فوتسال", "هندبال",
    "کشتی", "بدمینتون", "تنیس روی میز", "ژیمناستیک", "شنا", "کاراته", "عمومی",
)

/** اهداف ورزشی پیشنهادی */
val goalOptions = listOf(
    "افزایش استقامت", "افزایش قدرت", "کاهش وزن", "افزایش سرعت",
    "بهبود انعطاف‌پذیری", "آمادگی برای مسابقه", "سلامت عمومی",
)
