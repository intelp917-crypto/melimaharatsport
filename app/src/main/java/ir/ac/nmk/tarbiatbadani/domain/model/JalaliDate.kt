package ir.ac.nmk.tarbiatbadani.domain.model

import java.util.Calendar
import java.util.Locale

/**
 * تبدیل و کار با تاریخ شمسی (بدون وابستگی خارجی).
 * الگوریتم تبدیل بر اساس کتابخانه jalaali-js پیاده‌سازی شده است.
 */
object JalaliDate {

    private val monthNames = arrayOf(
        "", "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )

    fun monthName(month: Int): String = monthNames.getOrElse(month) { "" }

    fun today(): String {
        val c = Calendar.getInstance()
        val (jy, jm, jd) = gregorianToJalali(
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH) + 1,
            c.get(Calendar.DAY_OF_MONTH),
        )
        return format(jy, jm, jd)
    }

    fun format(jy: Int, jm: Int, jd: Int): String =
        String.format(Locale.US, "%04d/%02d/%02d", jy, jm, jd)

    fun pretty(date: String): String {
        val p = parse(date) ?: return date
        return "${p.third} ${monthName(p.second)} ${p.first}"
    }

    fun parse(date: String): Triple<Int, Int, Int>? {
        val parts = date.trim().replace('-', '/').split('/')
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31 || y < 1300) return null
        return Triple(y, m, d)
    }

    fun isValid(date: String): Boolean = parse(date) != null

    /** ساعت/سال تقویم شمسی جاری */
    fun currentYear(): Int = parse(today())?.first ?: 1403

    /** محاسبه سن بر اساس تاریخ تولد شمسی */
    fun age(birthJalali: String): Int {
        val birth = parse(birthJalali) ?: return 0
        val now = parse(today()) ?: return 0
        var age = now.first - birth.first
        if (now.second < birth.second || (now.second == birth.second && now.third < birth.third)) age--
        return age.coerceIn(0, 120)
    }

    fun ageInYear(birthJalali: String, year: Int, month: Int, day: Int): Int {
        val birth = parse(birthJalali) ?: return 0
        var age = year - birth.first
        if (month < birth.second || (month == birth.second && day < birth.third)) age--
        return age.coerceAtLeast(0)
    }

    fun compare(a: String, b: String): Int {
        val pa = parse(a) ?: return 0
        val pb = parse(b) ?: return 0
        val ca = pa.first * 10000 + pa.second * 100 + pa.third
        val cb = pb.first * 10000 + pb.second * 100 + pb.third
        return ca.compareTo(cb)
    }

    /** بازه‌ی شمسی چند ماه اخیر */
    fun monthsAgo(months: Int): String {
        val now = parse(today()) ?: return today()
        var y = now.first
        var m = now.second - months
        while (m <= 0) {
            m += 12
            y -= 1
        }
        return format(y, m, 1)
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gDaysInMonth[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + days / 31
            jd = 1 + days % 31
        } else {
            jm = 7 + (days - 186) / 30
            jd = 1 + (days - 186) % 30
        }
        return Triple(jy, jm, jd)
    }

    fun jalaliToGregorian(jy0: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        var jy = jy0 + 1595
        var days = -355668 + (365 * jy) + ((jy / 33) * 8) + (((jy % 33) + 3) / 4) + jd +
            (if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186)
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * ((days - 1) / 36524)
            days = (days - 1) % 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val isLeap = (gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)
        val monthDays = intArrayOf(0, 31, if (isLeap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 1
        while (gm <= 12 && gd > monthDays[gm]) {
            gd -= monthDays[gm]
            gm++
        }
        return Triple(gy, gm, gd)
    }

    /** تاریخ میلادی برای نمایش کنار تاریخ شمسی */
    fun prettyGregorian(date: String): String {
        val p = parse(date) ?: return ""
        val g = jalaliToGregorian(p.first, p.second, p.third)
        return String.format(Locale.US, "%04d/%02d/%02d", g.first, g.second, g.third)
    }

    /** آیا تاریخ در بازه‌ی داده‌شده قرار دارد (شامل دو سر بازه) */
    fun inRange(date: String, from: String, to: String): Boolean =
        compare(date, from) >= 0 && compare(date, to) <= 0
}
