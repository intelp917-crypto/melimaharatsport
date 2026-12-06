package ir.ac.nmk.tarbiatbadani.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.ac.nmk.tarbiatbadani.data.model.WidgetSummary
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ذخیره‌سازی ساده (غیررمزنگاری‌شده) برای اطلاعات خلاصه‌ای که ویجت صفحه‌ی اصلی
 * بدون دسترسی به دیتابیس نمایش می‌دهد. فقط نام کلاس و آمار همان روز است.
 */
@Singleton
class WidgetStore @Inject constructor(@ApplicationContext context: Context) {

    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun update(className: String, date: String, present: Int, total: Int) {
        prefs.edit()
            .putString(KEY_CLASS, className)
            .putString(KEY_DATE, date)
            .putInt(KEY_PRESENT, present)
            .putInt(KEY_TOTAL, total)
            .apply()
    }

    companion object {
        private const val FILE = "nmk_widget"
        private const val KEY_CLASS = "class_name"
        private const val KEY_DATE = "date"
        private const val KEY_PRESENT = "present"
        private const val KEY_TOTAL = "total"

        fun read(context: Context): WidgetSummary {
            val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            return WidgetSummary(
                className = prefs.getString(KEY_CLASS, "") ?: "",
                date = prefs.getString(KEY_DATE, "") ?: "",
                present = prefs.getInt(KEY_PRESENT, 0),
                total = prefs.getInt(KEY_TOTAL, 0),
            )
        }
    }
}
