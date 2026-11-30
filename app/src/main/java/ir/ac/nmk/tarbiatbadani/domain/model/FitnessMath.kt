package ir.ac.nmk.tarbiatbadani.domain.model

import kotlin.math.abs
import kotlin.math.roundToInt

/** محاسبات مشترک آمادگی جسمانی: BMI، امتیاز تست، ارزیابی استاندارد و امتیاز کلی */
object FitnessMath {

    fun bmi(heightCm: Int, weightKg: Double): Double {
        if (heightCm <= 0) return 0.0
        val h = heightCm / 100.0
        return weightKg / (h * h)
    }

    fun bmiLabel(bmi: Double): String = when {
        bmi <= 0 -> "نامشخص"
        bmi < 18.5 -> "کم‌وزن"
        bmi < 25.0 -> "طبیعی"
        bmi < 30.0 -> "اضافه‌وزن"
        else -> "چاق"
    }

    /** آستانه‌های استاندارد بر اساس جنسیت/گروه سنی؛ خروجی: (ضعیف، متوسط، خوب، عالی) */
    fun defaultThresholds(test: TestType, gender: Gender, age: Int): StandardThresholds {
        val factor = if (gender == Gender.MALE) 1.0 else 0.82
        val youth = if (age < 13) 0.8 else if (age < 16) 0.9 else if (age > 30) 0.95 else 1.0
        val k = factor * youth
        return when (test) {
            TestType.SPEED_40M -> StandardThresholds(8.5, 7.6, 6.8, 6.0, higherIsBetter = false)
            TestType.ENDURANCE_1600M -> StandardThresholds(11.5, 9.5, 8.0, 6.5, higherIsBetter = false)
            TestType.SIT_UP -> StandardThresholds(
                (20 * k).roundToInt(), (30 * k).roundToInt(), (40 * k).roundToInt(), (50 * k).roundToInt(),
            )
            TestType.PUSH_UP -> StandardThresholds(
                (8 * k).roundToInt(), (15 * k).roundToInt(), (25 * k).roundToInt(), (35 * k).roundToInt(),
            )
            TestType.VERTICAL_JUMP -> StandardThresholds(
                (20 * k).roundToInt(), (30 * k).roundToInt(), (40 * k).roundToInt(), (50 * k).roundToInt(),
            )
            TestType.SIT_REACH -> StandardThresholds(5, 12, 20, 28)
            TestType.AGILITY_4X9 -> StandardThresholds(12.5, 11.5, 10.5, 9.5, higherIsBetter = false)
            TestType.BALANCE_STORK -> StandardThresholds(10, 20, 35, 55)
        }.scaledForSpeed(test)
    }

    private fun StandardThresholds.scaledForSpeed(test: TestType): StandardThresholds {
        if (test == TestType.SPEED_40M || test == TestType.ENDURANCE_1600M || test == TestType.AGILITY_4X9) {
            return this
        }
        return this
    }

    /** امتیاز ۰ تا ۱۰۰ برای یک نتیجه در مقایسه با آستانه‌ها */
    fun score(test: TestType, value: Double, t: StandardThresholds): Int {
        val points = if (test.higherIsBetter) {
            when {
                value <= t.poor -> 25.0 * (value / t.poor.coerceAtLeast(1.0))
                value <= t.fair -> 25 + 25.0 * (value - t.poor) / (t.fair - t.poor)
                value <= t.good -> 50 + 25.0 * (value - t.fair) / (t.good - t.fair)
                value <= t.excellent -> 75 + 25.0 * (value - t.good) / (t.excellent - t.good)
                else -> 95.0
            }
        } else {
            when {
                value >= t.poor -> 25.0 * (t.poor / value.coerceAtLeast(0.1))
                value >= t.fair -> 25 + 25.0 * (t.poor - value) / (t.poor - t.fair)
                value >= t.good -> 50 + 25.0 * (t.fair - value) / (t.fair - t.good)
                value >= t.excellent -> 75 + 25.0 * (t.good - value) / (t.good - t.excellent)
                else -> 95.0
            }
        }
        return points.roundToInt().coerceIn(0, 100)
    }

    fun rating(test: TestType, value: Double, t: StandardThresholds): Rating {
        val s = score(test, value, t)
        return when {
            s >= 90 -> Rating.EXCELLENT
            s >= 65 -> Rating.GOOD
            s >= 35 -> Rating.FAIR
            else -> Rating.POOR
        }
    }

    fun overallScore(scores: List<Int>): Int =
        if (scores.isEmpty()) 0 else scores.average().roundToInt()

    /** درصد تغییر نسبت به نتیجه قبلی (مثبت = بهبود) */
    fun improvementPercent(test: TestType, previous: Double, current: Double): Double {
        if (previous == 0.0) return 0.0
        val raw = (current - previous) / abs(previous) * 100.0
        val signed = if (test.higherIsBetter) raw else -raw
        return (signed * 10).roundToInt() / 10.0
    }
}

/** آستانه‌های استاندارد یک تست برای یک گروه سنی/جنسیتی */
data class StandardThresholds(
    val poor: Double,
    val fair: Double,
    val good: Double,
    val excellent: Double,
    val higherIsBetter: Boolean = true,
) {
    /** سازنده‌ی کمکی برای مقادیر صحیح (تعداد تکرار و مانند آن) */
    constructor(
        poor: Int,
        fair: Int,
        good: Int,
        excellent: Int,
        higherIsBetter: Boolean = true,
    ) : this(
        poor.toDouble(), fair.toDouble(), good.toDouble(), excellent.toDouble(), higherIsBetter,
    )

    fun label(): String =
        "ضعیف < ${fmt(poor)} | متوسط ${fmt(fair)} | خوب ${fmt(good)} | عالی ${fmt(excellent)}"

    private fun fmt(v: Double): String =
        if (v == v.toInt().toDouble()) v.toInt().toString() else String.format(java.util.Locale.US, "%.1f", v)
}
