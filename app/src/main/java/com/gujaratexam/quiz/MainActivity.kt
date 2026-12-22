package com.gujaratexam.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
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

            GujaratQuizTheme(
                themeMode = settings.themeMode,
                largeText = settings.largeText
            ) {
                QuizNavHost(viewModel = vm)
            }
        }
    }
}
