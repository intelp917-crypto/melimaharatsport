package ir.ac.nmk.tarbiatbadani

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint
import ir.ac.nmk.tarbiatbadani.ui.AppRoot
import ir.ac.nmk.tarbiatbadani.ui.AppViewModel
import ir.ac.nmk.tarbiatbadani.ui.theme.FitnessTheme

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: AppViewModel = hiltViewModel()
            val state by appViewModel.state.collectAsState()
            val dark = when (state.themeMode) {
                "dark" -> true
                "light" -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            // کل رابط کاربری راست‌به‌چپ است
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FitnessTheme(darkTheme = dark) {
                    AppRoot(state = state, viewModel = appViewModel)
                }
            }
        }
    }
}
