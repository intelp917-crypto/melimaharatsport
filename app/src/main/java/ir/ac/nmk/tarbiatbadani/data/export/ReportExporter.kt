package ir.ac.nmk.tarbiatbadani.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.ac.nmk.tarbiatbadani.R
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.model.TestEvaluation
import ir.ac.nmk.tarbiatbadani.domain.model.FitnessMath
import ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/** ساخت کارنامه‌ی PDF/تصویر و خروجی CSV برای اشتراک‌گذاری */
@Singleton
class ReportExporter @Inject constructor(@ApplicationContext private val context: Context) {

    private val regular: android.graphics.Typeface by lazy {
        runCatching { ResourcesCompat.getFont(context, R.font.vazirmatn_regular) }
            .getOrNull() ?: android.graphics.Typeface.DEFAULT
    }
    private val bold: android.graphics.Typeface by lazy {
        runCatching { ResourcesCompat.getFont(context, R.font.vazirmatn_bold) }
            .getOrNull() ?: android.graphics.Typeface.DEFAULT_BOLD
    }

    private val exportsDir: File
        get() = File(context.filesDir, "exports").apply { mkdirs() }

    fun fitnessCardPdf(
        profile: ProfileEntity,
        evaluations: List<TestEvaluation>,
        observations: String,
    ): File {
        val file = File(exportsDir, "fitness-card-${profile.id}-${System.currentTimeMillis()}.pdf")
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG)
        val overall = FitnessMath.overallScore(
            evaluations.filter { it.hasResult }.map { it.score },
        )
        drawCardLayout(canvas, 595, 842, profile, evaluations, overall, observations, paint)
        document.finishPage(page)
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }

    fun fitnessCardImage(
        profile: ProfileEntity,
        evaluations: List<TestEvaluation>,
        observations: String,
    ): File {
        val width = 900
        val height = 1280
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG)
        val overall = FitnessMath.overallScore(
            evaluations.filter { it.hasResult }.map { it.score },
        )
        drawCardLayout(canvas, width, height, profile, evaluations, overall, observations, paint)
        val file = File(exportsDir, "fitness-card-${profile.id}-${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        return file
    }

    private fun drawCardLayout(
        canvas: Canvas,
        width: Int,
        height: Int,
        profile: ProfileEntity,
        evaluations: List<TestEvaluation>,
        overall: Int,
        observations: String,
        paint: TextPaint,
    ) {
        canvas.drawColor(Color.WHITE)
        val pad = (width * 0.06f).toInt()
        val headerHeight = (height * 0.16f).toInt()
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0E3B2E") }
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight.toFloat(), headerPaint)
        val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F6B93B") }
        canvas.drawRect(0f, headerHeight.toFloat(), width.toFloat(), headerHeight + 8f, accent)

        var y = (headerHeight * 0.30f).toInt()
        y = paragraph(
            canvas, "کارنامه‌ی آمادگی جسمانی", pad, y, width - pad * 2, paint,
            (width * 0.045f), Color.WHITE, true,
        )
        paragraph(
            canvas, "تربیت بدنی ملی مهارت — دانشگاه ملی مهارت کرج", pad, y, width - pad * 2,
            paint, (width * 0.024f), Color.parseColor("#CDEFE2"), false,
        )

        y = headerHeight + 40
        y = paragraph(
            canvas,
            "${profile.fullName} • ${profile.gender.label} • ${JalaliDate.age(profile.birthDateJalali)} سال",
            pad, y, width - pad * 2, paint, (width * 0.032f), Color.parseColor("#123C2F"), true,
        )
        val bmi = FitnessMath.bmi(profile.heightCm, profile.weightKg)
        y = paragraph(
            canvas,
            "قد ${profile.heightCm} سانتی‌متر | وزن ${profile.weightKg} کیلوگرم | " +
                "BMI ${String.format(java.util.Locale.US, "%.1f", bmi)} (${FitnessMath.bmiLabel(bmi)}) | " +
                "رشته ${profile.sport}",
            pad, y, width - pad * 2, paint, (width * 0.024f), Color.DKGRAY, false,
        )
        y += 12
        val scoreBox = RectF(
            pad.toFloat(), y.toFloat(), (width - pad).toFloat(), (y + height * 0.10f).toFloat(),
        )
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E8F5EF") }
        canvas.drawRoundRect(scoreBox, 18f, 18f, boxPaint)
        paragraph(
            canvas, "امتیاز کلی آمادگی جسمانی: $overall از ۱۰۰", pad + 16, y + 14,
            width - pad * 2 - 32, paint, (width * 0.030f), Color.parseColor("#0E3B2E"), true,
        )
        paragraph(
            canvas, "تاریخ صدور: ${JalaliDate.pretty(JalaliDate.today())}", pad + 16,
            y + (height * 0.045f).toInt(), width - pad * 2 - 32, paint,
            (width * 0.022f), Color.GRAY, false,
        )
        y += (height * 0.11f).toInt()

        // سرستون جدول
        val rowHeight = (height * 0.045f).toInt()
        val tablePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0E3B2E") }
        canvas.drawRect(
            pad.toFloat(), y.toFloat(), (width - pad).toFloat(), (y + rowHeight).toFloat(), tablePaint,
        )
        val col = width - pad * 2
        paragraph(canvas, "آزمون", pad + 8, y + rowHeight / 5, (col * 0.42f).toInt(), paint,
            (width * 0.022f), Color.WHITE, true)
        paragraph(canvas, "نتیجه", pad + 8 + (col * 0.42f).toInt(), y + rowHeight / 5,
            (col * 0.22f).toInt(), paint, (width * 0.022f), Color.WHITE, true)
        paragraph(canvas, "امتیاز", pad + 8 + (col * 0.64f).toInt(), y + rowHeight / 5,
            (col * 0.16f).toInt(), paint, (width * 0.022f), Color.WHITE, true)
        paragraph(canvas, "ارزیابی", pad + 8 + (col * 0.80f).toInt(), y + rowHeight / 5,
            (col * 0.19f).toInt(), paint, (width * 0.022f), Color.WHITE, true)
        y += rowHeight

        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        evaluations.forEachIndexed { index, evaluation ->
            rowPaint.color = if (index % 2 == 0) Color.parseColor("#F7FAF8") else Color.WHITE
            canvas.drawRect(
                pad.toFloat(), y.toFloat(), (width - pad).toFloat(), (y + rowHeight).toFloat(), rowPaint,
            )
            paragraph(canvas, evaluation.type.title, pad + 8, y + rowHeight / 5,
                (col * 0.42f).toInt(), paint, (width * 0.021f), Color.BLACK, false)
            val value = evaluation.value?.let {
                "${formatNumber(it)} ${evaluation.type.unit}"
            } ?: "ثبت نشده"
            paragraph(canvas, value, pad + 8 + (col * 0.42f).toInt(), y + rowHeight / 5,
                (col * 0.22f).toInt(), paint, (width * 0.021f), Color.DKGRAY, false)
            paragraph(canvas, if (evaluation.hasResult) "${evaluation.score}" else "-",
                pad + 8 + (col * 0.64f).toInt(), y + rowHeight / 5, (col * 0.16f).toInt(),
                paint, (width * 0.021f), Color.DKGRAY, false)
            paragraph(canvas, if (evaluation.hasResult) evaluation.rating.label else "-",
                pad + 8 + (col * 0.80f).toInt(), y + rowHeight / 5, (col * 0.19f).toInt(),
                paint, (width * 0.021f), Color.DKGRAY, false)
            y += rowHeight
        }

        y += 18
        y = paragraph(canvas, "تحلیل و توصیه‌ی مربی", pad, y, width - pad * 2, paint,
            (width * 0.026f), Color.parseColor("#0E3B2E"), true)
        y = paragraph(canvas, observations.take(900), pad, y + 6, width - pad * 2, paint,
            (width * 0.021f), Color.DKGRAY, false)

        val footerY = height - (height * 0.06f)
        paragraph(
            canvas, "مربی: حسین امیری | برنامه‌نویس: سیامک رویتوند غیاثوند",
            pad, footerY.toInt(), width - pad * 2, paint, (width * 0.019f), Color.GRAY, false,
        )
        paragraph(
            canvas, "دانشگاه ملی مهارت کرج (شهید بهشتی)",
            pad, footerY.toInt() + (height * 0.025f).toInt(), width - pad * 2, paint,
            (width * 0.018f), Color.GRAY, false,
        )
    }

    private fun formatNumber(value: Double): String =
        if (value == value.toInt().toDouble()) value.toInt().toString()
        else String.format(java.util.Locale.US, "%.1f", value)

    /** رسم پاراگراف راست‌به‌چپ و برگرداندن مختصات پایان متن */
    private fun paragraph(
        canvas: Canvas,
        text: String,
        x: Int,
        y: Int,
        width: Int,
        paint: TextPaint,
        sizePx: Float,
        color: Int,
        isBold: Boolean,
    ): Int {
        if (width <= 0) return y
        paint.textSize = sizePx
        paint.color = color
        paint.typeface = if (isBold) bold else regular
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(0f, 1.3f)
            .build()
        canvas.save()
        canvas.translate(x.toFloat(), y.toFloat())
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }

    /** پوشه‌ی خروجی‌های قابل اشتراک‌گذاری */
    fun shareDir(): File = exportsDir

    fun summaryPdf(title: String, sections: List<Pair<String, String>>): File {
        val file = File(exportsDir, "report-${System.currentTimeMillis()}.pdf")
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawColor(Color.WHITE)
        val header = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0E3B2E") }
        canvas.drawRect(0f, 0f, 595f, 90f, header)
        var y = 28
        y = paragraph(canvas, title, 36, y, 523, paint, 20f, Color.WHITE, true)
        paragraph(canvas, "تربیت بدنی ملی مهارت — ${JalaliDate.pretty(JalaliDate.today())}",
            36, y, 523, paint, 11f, Color.parseColor("#CDEFE2"), false)
        y = 120
        sections.forEach { (heading, body) ->
            y = paragraph(canvas, heading, 36, y, 523, paint, 13f,
                Color.parseColor("#0E3B2E"), true)
            y = paragraph(canvas, body, 36, y + 4, 523, paint, 11f, Color.DKGRAY, false)
            y += 14
        }
        paragraph(canvas, "برنامه‌نویسی پیشرفته ۲ | برنامه‌نویس: سیامک رویتوند غیاثوند — دانشگاه ملی مهارت کرج",
            36, 790, 523, paint, 8f, Color.GRAY, false)
        document.finishPage(page)
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }

    /** خروجی CSV از پروفایل‌ها و نتایج تست‌ها */
    fun profilesCsv(header: String, rows: List<List<String>>): String = buildString {
        append('\uFEFF')
        appendLine(header)
        rows.forEach { row ->
            appendLine(row.joinToString(",") { cell -> "\"${cell.replace("\"", "\"\"")}\"" })
        }
    }

    fun share(file: File, mimeType: String) {
        val uri: Uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, "اشتراک‌گذاری با").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    }
}
