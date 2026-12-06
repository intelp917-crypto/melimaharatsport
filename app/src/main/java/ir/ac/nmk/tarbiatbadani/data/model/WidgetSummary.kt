package ir.ac.nmk.tarbiatbadani.data.model

/** خلاصه‌ی آخرین جلسه‌ی حضور برای نمایش در ویجت صفحه‌ی اصلی */
data class WidgetSummary(
    val className: String = "",
    val date: String = "",
    val present: Int = 0,
    val total: Int = 0,
) {
    val hasData: Boolean get() = total > 0 && className.isNotBlank()
}
