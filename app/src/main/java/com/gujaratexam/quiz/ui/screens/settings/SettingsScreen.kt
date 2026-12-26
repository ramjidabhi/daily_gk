package com.gujaratexam.quiz.ui.screens.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.audio.GujaratiTtsHelper
import com.gujaratexam.quiz.audio.TtsStatus
import com.gujaratexam.quiz.domain.model.AppLanguage
import com.gujaratexam.quiz.domain.model.ThemeMode
import com.gujaratexam.quiz.domain.model.UserSettings
import com.gujaratexam.quiz.notifications.ReminderScheduler
import com.gujaratexam.quiz.ui.theme.BrandBlue
import com.gujaratexam.quiz.ui.theme.LocalQuizColors
import java.util.Locale

private fun formatAmPm(hour: Int, minute: Int): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val h12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format(Locale.US, "%02d:%02d %s", h12, minute, amPm)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    totalBankCount: Int,
    ttsHelper: GujaratiTtsHelper,
    onRefreshFeed: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLargeTextChange: (Boolean) -> Unit,
    onMockModeChange: (Boolean) -> Unit,
    onNegativeMarkingChange: (Double) -> Unit,
    onTimerChange: (Boolean) -> Unit,
    onReminderToggle: (Boolean) -> Unit,
    onSlotToggle: (Int, Boolean) -> Unit,
    onSlotTimeChange: (Int, Int, Int) -> Unit,
    onSaveProfile: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showPermissionDenied by remember { mutableStateOf(false) }
    val ttsStatus by ttsHelper.status.collectAsStateWithLifecycle()
    val quizColors = LocalQuizColors.current
    var editingProfile by remember { mutableStateOf(false) }
    var nameInput by remember(settings.studentName) { mutableStateOf(settings.studentName) }
    var mobileInput by remember(settings.mobileNumber) { mutableStateOf(settings.mobileNumber) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showPermissionDenied = false
            onReminderToggle(true)
        } else {
            showPermissionDenied = true
            onReminderToggle(false)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandBlue,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Text(
                        text = stringResource(R.string.settings_profile_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onRefreshFeed) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh_questions)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // PROFILE: Optional Student Name + Mobile Number (100% local/offline)
            SectionHeader(icon = Icons.Default.AccountCircle, iconTint = BrandBlue, title = stringResource(R.string.profile_section_title))

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (editingProfile) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text(stringResource(R.string.profile_name_label)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = mobileInput,
                            onValueChange = { mobileInput = it.filter(Char::isDigit).take(10) },
                            label = { Text(stringResource(R.string.profile_mobile_label)) },
                            placeholder = { Text(stringResource(R.string.profile_mobile_hint)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = stringResource(R.string.profile_privacy_note),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    nameInput = settings.studentName
                                    mobileInput = settings.mobileNumber
                                    editingProfile = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.profile_skip_btn))
                            }
                            Button(
                                onClick = {
                                    onSaveProfile(nameInput, mobileInput)
                                    editingProfile = false
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.profile_saved_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.profile_save_btn))
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(quizColors.blueTintBg)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = quizColors.blueAccent)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = settings.studentName.ifBlank { stringResource(R.string.profile_not_set) },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (settings.mobileNumber.isNotBlank()) {
                                    Text(
                                        text = settings.mobileNumber,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.profile_privacy_note),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(onClick = { editingProfile = true }) {
                                Text(stringResource(R.string.profile_edit_btn))
                            }
                        }
                    }
                }
            }

            // 0. App Language switcher (Gujarati / English)
            SectionHeader(icon = Icons.Default.Translate, iconTint = BrandBlue, title = stringResource(R.string.settings_language_section))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThemeChoiceCard(
                    title = stringResource(R.string.lang_gujarati),
                    subtitle = stringResource(R.string.lang_gujarati_sub),
                    icon = Icons.Default.Translate,
                    selected = settings.appLanguage == AppLanguage.GUJARATI,
                    onClick = { onLanguageChange(AppLanguage.GUJARATI) },
                    modifier = Modifier.weight(1f)
                )
                ThemeChoiceCard(
                    title = stringResource(R.string.lang_english),
                    subtitle = stringResource(R.string.lang_english_sub),
                    icon = Icons.Default.Translate,
                    selected = settings.appLanguage == AppLanguage.ENGLISH,
                    onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                    modifier = Modifier.weight(1f)
                )
            }
            ThemeChoiceCard(
                title = stringResource(R.string.lang_bilingual),
                subtitle = stringResource(R.string.lang_bilingual_sub),
                icon = Icons.Default.Translate,
                selected = settings.appLanguage == AppLanguage.BILINGUAL,
                onClick = { onLanguageChange(AppLanguage.BILINGUAL) },
                modifier = Modifier.fillMaxWidth()
            )
            if (settings.appLanguage == AppLanguage.ENGLISH) {
                Text(
                    text = stringResource(R.string.live_ca_lang_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 1. Theme & Display (matches screenshot 4)
            SectionHeader(icon = Icons.Default.Palette, iconTint = Color(0xFF8B5CF6), title = stringResource(R.string.settings_theme_section))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThemeChoiceCard(
                    title = stringResource(R.string.theme_light),
                    subtitle = stringResource(R.string.settings_light_sub),
                    icon = Icons.Default.LightMode,
                    selected = settings.themeMode == ThemeMode.LIGHT,
                    onClick = { onThemeChange(ThemeMode.LIGHT) },
                    modifier = Modifier.weight(1f)
                )
                ThemeChoiceCard(
                    title = stringResource(R.string.theme_dark),
                    subtitle = stringResource(R.string.settings_dark_sub),
                    icon = Icons.Default.DarkMode,
                    selected = settings.themeMode == ThemeMode.DARK,
                    onClick = { onThemeChange(ThemeMode.DARK) },
                    modifier = Modifier.weight(1f)
                )
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = settings.themeMode == ThemeMode.SYSTEM,
                        onClick = { onThemeChange(ThemeMode.SYSTEM) },
                        label = { Text(stringResource(R.string.theme_system)) }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_large_text),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = stringResource(R.string.settings_large_text_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = settings.largeText, onCheckedChange = onLargeTextChange)
                    }
                }
            }

            // 2. Audio Reader & Gujarati TTS (matches screenshot 4)
            SectionHeader(icon = Icons.AutoMirrored.Filled.VolumeUp, iconTint = BrandBlue, title = stringResource(R.string.tts_section_title))

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = BrandBlue)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.tts_engine_name),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.tts_engine_sub),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val isReady = ttsStatus == TtsStatus.READY
                        Surface(
                            color = if (isReady) quizColors.successBg else quizColors.amberBg,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = stringResource(if (isReady) R.string.tts_ready else R.string.tts_check),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isReady) quizColors.successText else quizColors.amberText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.tts_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (ttsStatus == TtsStatus.READY) {
                                    ttsHelper.speak(context.getString(R.string.tts_sample_phrase))
                                } else {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.tts_missing_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    GujaratiTtsHelper.openVoiceSettings(context)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.tts_test_btn), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { GujaratiTtsHelper.openVoiceSettings(context) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.tts_settings_btn), maxLines = 1)
                        }
                    }
                }
            }

            // 3. Daily Study Notification Alerts — 3 slots (matches screenshots 3 & 4)
            SectionHeader(icon = Icons.Default.Notifications, iconTint = Color(0xFF0E9F6E), title = stringResource(R.string.alerts_section_title))

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDFF7EB))
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFF0E9F6E))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.alerts_master_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(
                                    if (settings.reminderEnabled) R.string.alerts_master_on
                                    else R.string.alerts_master_off
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (settings.reminderEnabled) Color(0xFF0E7A46) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.reminderEnabled,
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF0E9F6E)),
                            onCheckedChange = { enable ->
                                if (!enable) {
                                    showPermissionDenied = false
                                    onReminderToggle(false)
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        showPermissionDenied = false
                                        onReminderToggle(true)
                                    } else {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    onReminderToggle(true)
                                }
                            }
                        )
                    }

                    if (showPermissionDenied) {
                        Text(
                            text = stringResource(R.string.settings_permission_denied),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Text(
                        text = stringResource(R.string.alerts_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ReminderSlotCard(
                        title = stringResource(R.string.alert_1_title),
                        subtitle = stringResource(R.string.alert_1_sub),
                        hour = settings.morningHour,
                        minute = settings.morningMinute,
                        enabled = settings.morningReminderEnabled,
                        accentColor = quizColors.amberText,
                        pillBg = quizColors.amberBg,
                        borderColor = quizColors.amberBorder,
                        onToggle = { onSlotToggle(ReminderScheduler.SLOT_MORNING, it) },
                        onPickTime = {
                            TimePickerDialog(
                                context,
                                { _, h, m -> onSlotTimeChange(ReminderScheduler.SLOT_MORNING, h, m) },
                                settings.morningHour,
                                settings.morningMinute,
                                false
                            ).show()
                        }
                    )

                    ReminderSlotCard(
                        title = stringResource(R.string.alert_2_title),
                        subtitle = stringResource(R.string.alert_2_sub),
                        hour = settings.reminderHour,
                        minute = settings.reminderMinute,
                        enabled = settings.afternoonReminderEnabled,
                        accentColor = quizColors.blueAccent,
                        pillBg = quizColors.blueTintBg,
                        borderColor = quizColors.blueTintBorder,
                        onToggle = { onSlotToggle(ReminderScheduler.SLOT_AFTERNOON, it) },
                        onPickTime = {
                            TimePickerDialog(
                                context,
                                { _, h, m -> onSlotTimeChange(ReminderScheduler.SLOT_AFTERNOON, h, m) },
                                settings.reminderHour,
                                settings.reminderMinute,
                                false
                            ).show()
                        }
                    )

                    ReminderSlotCard(
                        title = stringResource(R.string.alert_3_title),
                        subtitle = stringResource(R.string.alert_3_sub),
                        hour = settings.nightHour,
                        minute = settings.nightMinute,
                        enabled = settings.nightReminderEnabled,
                        accentColor = quizColors.purpleAccent,
                        pillBg = quizColors.purpleBg,
                        borderColor = quizColors.purpleBorder,
                        onToggle = { onSlotToggle(ReminderScheduler.SLOT_NIGHT, it) },
                        onPickTime = {
                            TimePickerDialog(
                                context,
                                { _, h, m -> onSlotTimeChange(ReminderScheduler.SLOT_NIGHT, h, m) },
                                settings.nightHour,
                                settings.nightMinute,
                                false
                            ).show()
                        }
                    )

                    Text(
                        text = stringResource(R.string.settings_reminder_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 4. Exam Rules, Mock Mode & Info (matches screenshot 3)
            SectionHeader(icon = Icons.AutoMirrored.Filled.Rule, iconTint = Color(0xFF0E7A46), title = stringResource(R.string.rules_section_title))

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoRow(
                        icon = Icons.Default.CheckCircle,
                        iconBg = quizColors.successBg,
                        iconTint = quizColors.successText,
                        title = stringResource(R.string.rules_scoring_title),
                        subtitle = stringResource(
                            R.string.rules_scoring_desc,
                            String.format(Locale.US, "%.2f", settings.negativeMarking)
                        )
                    )
                    InfoRow(
                        icon = Icons.AutoMirrored.Filled.List,
                        iconBg = quizColors.blueTintBg,
                        iconTint = quizColors.blueAccent,
                        title = stringResource(R.string.rules_bank_title),
                        subtitle = stringResource(R.string.rules_bank_desc, totalBankCount)
                    )
                    InfoRow(
                        icon = Icons.Default.Info,
                        iconBg = MaterialTheme.colorScheme.surfaceVariant,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = stringResource(R.string.rules_version_title),
                        subtitle = stringResource(R.string.rules_version_desc)
                    )
                    Surface(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://ramjidabhi.github.io/daily_gk/privacy.html"))
                                )
                            }
                        },
                        color = Color.Transparent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        InfoRow(
                            icon = Icons.Default.Shield,
                            iconBg = quizColors.successBg,
                            iconTint = quizColors.successText,
                            title = stringResource(R.string.rules_privacy_title),
                            subtitle = stringResource(R.string.rules_privacy_desc)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.settings_mock_mode), fontWeight = FontWeight.SemiBold)
                            Text(
                                stringResource(R.string.settings_mock_mode_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = settings.mockMode, onCheckedChange = onMockModeChange)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.settings_timer), fontWeight = FontWeight.SemiBold)
                            Text(
                                stringResource(R.string.settings_timer_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = settings.timerEnabled, onCheckedChange = onTimerChange)
                    }
                    Text(
                        text = stringResource(R.string.settings_negative_marking),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = settings.negativeMarking == 0.0,
                            onClick = { onNegativeMarkingChange(0.0) },
                            label = { Text(stringResource(R.string.neg_none)) }
                        )
                        FilterChip(
                            selected = settings.negativeMarking == 0.25,
                            onClick = { onNegativeMarkingChange(0.25) },
                            label = { Text(stringResource(R.string.neg_quarter)) }
                        )
                        FilterChip(
                            selected = settings.negativeMarking == 0.33,
                            onClick = { onNegativeMarkingChange(0.33) },
                            label = { Text(stringResource(R.string.neg_third)) }
                        )
                    }
                }
            }

            // Disclaimers & official sources card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.notices_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(stringResource(R.string.disclaimer_not_gov), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.disclaimer_ai_generated), style = MaterialTheme.typography.bodySmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.pib.gov.in/"))) }
                        }) { Text(stringResource(R.string.source_pib_label)) }
                        TextButton(onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.isro.gov.in/"))) }
                        }) { Text(stringResource(R.string.source_isro_label)) }
                        TextButton(onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://tdb.gov.in/press-release/"))) }
                        }) { Text(stringResource(R.string.source_tdb_label)) }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, iconTint: Color, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ThemeChoiceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) BrandBlue else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (selected) BrandBlue else MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ReminderSlotCard(
    title: String,
    subtitle: String,
    hour: Int,
    minute: Int,
    enabled: Boolean,
    accentColor: Color,
    pillBg: Color,
    borderColor: Color,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = enabled,
                    colors = SwitchDefaults.colors(checkedTrackColor = accentColor),
                    onCheckedChange = onToggle
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onPickTime,
                    shape = RoundedCornerShape(10.dp),
                    color = pillBg,
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatAmPm(hour, minute),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }
                TextButton(onClick = onPickTime) {
                    Text(
                        text = stringResource(R.string.alert_tap_to_change),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.AccessTime, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconBg)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
