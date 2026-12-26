package com.gujaratexam.quiz.ui.screens.language

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gujaratexam.quiz.domain.model.AppLanguage
import com.gujaratexam.quiz.ui.theme.BrandBlue

@Composable
fun LanguagePickerScreen(
    initialLanguage: AppLanguage = AppLanguage.GUJARATI,
    onContinue: (AppLanguage) -> Unit
) {
    var selected by remember { mutableStateOf(initialLanguage) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FA))
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(BrandBlue)
        ) {
            Icon(
                imageVector = Icons.Default.Translate,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "ભાષા પસંદ કરો",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = BrandBlue,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Choose Your Language",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF334155),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "તમે સેટિંગ્સમાંથી ગમે ત્યારે ભાષા બદલી શકો છો.\nYou can change language anytime in Settings.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        LanguageOptionCard(
            title = "ગુજરાતી",
            subtitle = "Gujarati · ગુજરાત પરીક્ષા ક્વિઝ",
            badge = "અ",
            selected = selected == AppLanguage.GUJARATI,
            onClick = { selected = AppLanguage.GUJARATI }
        )

        Spacer(modifier = Modifier.height(14.dp))

        LanguageOptionCard(
            title = "English",
            subtitle = "અંગ્રેજી · Gujarat Exam Quiz",
            badge = "A",
            selected = selected == AppLanguage.ENGLISH,
            onClick = { selected = AppLanguage.ENGLISH }
        )

        Spacer(modifier = Modifier.height(14.dp))

        LanguageOptionCard(
            title = "દ્વિભાષી / Bilingual (Both)",
            subtitle = "ગુજરાતી + English એકસાથે",
            badge = "અA",
            selected = selected == AppLanguage.BILINGUAL,
            onClick = { selected = AppLanguage.BILINGUAL }
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = { onContinue(selected) },
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandBlue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = when (selected) {
                    AppLanguage.ENGLISH -> "Continue"
                    AppLanguage.GUJARATI -> "ચાલુ રાખો"
                    AppLanguage.BILINGUAL -> "ચાલુ રાખો / Continue"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Light Mode · No Login · No Ads",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF64748B)
        )
    }
}

@Composable
private fun LanguageOptionCard(
    title: String,
    subtitle: String,
    badge: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) BrandBlue else Color(0xFFD9E0EC)
        ),
        shadowElevation = if (selected) 3.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (selected) BrandBlue else Color(0xFFEDF3FC))
            ) {
                Text(
                    text = badge,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) Color.White else BrandBlue
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
            }
            if (selected) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(BrandBlue)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
