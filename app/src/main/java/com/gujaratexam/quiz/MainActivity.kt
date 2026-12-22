package com.gujaratexam.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gujaratexam.quiz.ui.AppViewModel
import com.gujaratexam.quiz.ui.navigation.QuizNavHost
import com.gujaratexam.quiz.ui.theme.GujaratQuizTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as QuizApp
        setContent {
            val vm: AppViewModel = viewModel(
                factory = AppViewModel.factory(app.applicationContext, app.repository, app.preferences)
            )
            val settings by vm.settings.collectAsStateWithLifecycle()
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

            GujaratQuizTheme(
                themeMode = settings.themeMode,
                largeText = settings.largeText
            ) {
                QuizNavHost(viewModel = vm)
            }
        }
    }
}
