package ir.ac.nmk.tarbiatbadani.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.ac.nmk.tarbiatbadani.ui.components.PrimaryButton
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import kotlinx.coroutines.launch

@Composable
fun SplashScreen() {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(SportGreen, SportGreenMid, Color(0xFF1F8A63)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(108.dp)
                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Default.FitnessCenter, contentDescription = null,
                    tint = SportOrange, modifier = Modifier.size(56.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "تربیت بدنی ملی مهارت",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "آمادگی جسمانی و ارزیابی ورزشی",
                style = MaterialTheme.typography.bodyMedium,
                color = SportMint,
            )
            Spacer(Modifier.height(28.dp))
            CircularProgressIndicator(color = SportOrange, strokeWidth = 3.dp)
        }
        Text(
            "دانشگاه ملی مهارت کرج (شهید بهشتی)",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.75f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
        )
    }
}

private data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val description: String,
)

private val onboardingPages = listOf(
    OnboardingPage(
        Icons.Default.Assessment,
        "ارزیابی حرفه‌ای آمادگی جسمانی",
        "هشت تست استاندارد سرعت، استقامت، قدرت، توان، انعطاف، چابکی و تعادل با " +
            "مقایسه‌ی نتایج قبلی و استانداردهای سنی و جنسیتی.",
    ),
    OnboardingPage(
        Icons.Default.FitnessCenter,
        "برنامه‌ی تمرینی هوشمند",
        "بانک حرکات با تصویر و ویدئو، ساخت برنامه‌ی فردی و گروهی، ثبت ست و تکرار، " +
            "شدت و استراحت، و تولید برنامه با هوش مصنوعی.",
    ),
    OnboardingPage(
        Icons.Default.Share,
        "گزارش و کارنامه‌ی قابل اشتراک",
        "نمودار پیشرفت، پروفایل راداری هشت تست، رتبه‌بندی گروه و کارنامه‌ی " +
            "آمادگی جسمانی با خروجی PDF و تصویر برای واتساپ و تلگرام.",
    ),
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    "رد کردن",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(20.dp),
                        )
                        .clickable { onFinish() }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
            Spacer(Modifier.weight(0.4f))
            HorizontalPager(state = pagerState, modifier = Modifier.weight(3f)) { page ->
                val item = onboardingPages[page]
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        Modifier
                            .size(148.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(SportMint, MaterialTheme.colorScheme.primaryContainer),
                                ),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            item.icon, contentDescription = null,
                            tint = SportGreen, modifier = Modifier.size(70.dp),
                        )
                    }
                    Spacer(Modifier.height(28.dp))
                    Text(
                        item.title,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(
                Modifier.padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(onboardingPages.size) { index ->
                    Box(
                        Modifier
                            .size(width = if (pagerState.currentPage == index) 26.dp else 9.dp, height = 9.dp)
                            .background(
                                if (pagerState.currentPage == index) SportGreenMid
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                CircleShape,
                            ),
                    )
                }
            }
            PrimaryButton(
                text = if (pagerState.currentPage == onboardingPages.lastIndex) {
                    "شروع استفاده از اپ"
                } else {
                    "بعدی"
                },
                onClick = {
                    if (pagerState.currentPage == onboardingPages.lastIndex) {
                        onFinish()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
            )
        }
    }
}
