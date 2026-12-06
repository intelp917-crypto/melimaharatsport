package ir.ac.nmk.tarbiatbadani.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import ir.ac.nmk.tarbiatbadani.MainActivity
import ir.ac.nmk.tarbiatbadani.data.WidgetStore
import ir.ac.nmk.tarbiatbadani.data.model.WidgetSummary

/** ویجت صفحه‌ی اصلی: خلاصه‌ی آخرین جلسه‌ی حضور + لمس برای ورود به جلسه */
class AttendanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val summary = WidgetStore.read(context)
        provideContent { WidgetContent(summary) }
    }
}

class AttendanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AttendanceWidget()
}

@Composable
private fun WidgetContent(summary: WidgetSummary) {
    val context = LocalContext.current
    val openApp = Intent(context, MainActivity::class.java)
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(20.dp)
            .background(ColorProvider(Color(0xFF0E3B2E)))
            .padding(14.dp)
            .clickable(actionStartActivity(openApp)),
        verticalAlignment = Alignment.Vertical.Top,
        horizontalAlignment = Alignment.Horizontal.Start,
    ) {
        Text(
            text = "حضور و غیاب امروز",
            style = TextStyle(
                color = ColorProvider(Color.White),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
            text = if (summary.hasData) summary.className else "برای ثبت جلسه لمس کنید",
            style = TextStyle(
                color = ColorProvider(Color(0xFFCDEFE2)),
                fontSize = 12.sp,
            ),
        )
        Spacer(GlanceModifier.height(6.dp))
        Text(
            text = if (summary.hasData) {
                "حاضر ${summary.present} از ${summary.total}"
            } else {
                "بدون جلسه‌ی ثبت‌شده"
            },
            style = TextStyle(
                color = ColorProvider(Color(0xFFFFB36B)),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}
