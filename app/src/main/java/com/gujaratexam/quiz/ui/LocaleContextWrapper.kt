package com.gujaratexam.quiz.ui

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

/**
 * Wraps the Activity context so Compose `stringResource()` reads the chosen
 * app locale (GU or EN) IMMEDIATELY while still preserving Activity identity
 * for TimePickerDialog, ActivityResultLauncher, Toast, and Intents.
 */
class LocaleContextWrapper(
    base: Context,
    languageTag: String
) : ContextWrapper(base) {
    private val localizedResources: Resources

    init {
        val locale = Locale.forLanguageTag(languageTag)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        localizedResources = base.createConfigurationContext(config).resources
    }

    override fun getResources(): Resources = localizedResources
}
