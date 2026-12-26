package com.gujaratexam.quiz

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gujaratexam.quiz.audio.GujaratiTtsHelper
import com.gujaratexam.quiz.data.sync.NetworkObserver
import com.gujaratexam.quiz.domain.model.ThemeMode
import com.gujaratexam.quiz.ui.AppViewModel
import com.gujaratexam.quiz.ui.LocaleContextWrapper
import com.gujaratexam.quiz.ui.navigation.QuizNavHost
import com.gujaratexam.quiz.ui.screens.language.LanguagePickerScreen
import com.gujaratexam.quiz.ui.theme.BrandBlue
import com.gujaratexam.quiz.ui.theme.GujaratQuizTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    private lateinit var ttsHelper: GujaratiTtsHelper
    private var networkObserver: NetworkObserver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        ttsHelper = GujaratiTtsHelper(this)

        val app = application as QuizApp
        setContent {
            val vm: AppViewModel = viewModel(
                factory = AppViewModel.factory(app.applicationContext, app.repository, app.preferences)
            )
            val settings by vm.settings.collectAsStateWithLifecycle()
            val settingsLoaded by vm.settingsLoaded.collectAsStateWithLifecycle()
            val view = LocalView.current

            val useDark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Guarantee time, battery, charging, Wi-Fi & 5G icons are ALWAYS clearly visible!
            val showLightPicker = !settingsLoaded || !settings.hasSelectedLanguage
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, view)
                // Dark icons on the light Language Picker; crisp WHITE icons on the Royal Blue top bar
                controller.isAppearanceLightStatusBars = showLightPicker
                controller.isAppearanceLightNavigationBars = !useDark
            }

            // Auto-download fresh daily questions whenever Wi-Fi / Mobile Data becomes available
            DisposableEffect(Unit) {
                val observer = NetworkObserver(this@MainActivity) {
                    runOnUiThread { vm.refreshRemoteFeed() }
                }
                networkObserver = observer
                observer.start()
                onDispose {
                    observer.stop()
                    networkObserver = null
                }
            }

            LaunchedEffect(settings.appLanguage) {
                ttsHelper.setLanguageTag(settings.appLanguage.tag)
            }

            val baseContext = LocalContext.current
            val baseConfig = LocalConfiguration.current
            val localizedConfig = remember(baseConfig, settings.appLanguage) {
                Configuration(baseConfig).apply {
                    setLocale(Locale.forLanguageTag(settings.appLanguage.tag))
                }
            }
            val localizedContext = remember(baseContext, settings.appLanguage) {
                Locale.setDefault(Locale.forLanguageTag(settings.appLanguage.tag))
                LocaleContextWrapper(baseContext, settings.appLanguage.tag)
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        vm.checkDateRollover()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedConfig
            ) {
                GujaratQuizTheme(
                    themeMode = settings.themeMode,
                    largeText = settings.largeText
                ) {
                    when {
                        !settingsLoaded -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF4F6FA)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = BrandBlue)
                            }
                        }
                        !settings.hasSelectedLanguage -> {
                            LanguagePickerScreen(
                                initialLanguage = settings.appLanguage,
                                onContinue = { chosen -> vm.setAppLanguage(chosen) }
                            )
                        }
                        else -> {
                            QuizNavHost(
                                viewModel = vm,
                                ttsHelper = ttsHelper
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        networkObserver?.stop()
        if (::ttsHelper.isInitialized) {
            ttsHelper.release()
        }
        super.onDestroy()
    }
}
