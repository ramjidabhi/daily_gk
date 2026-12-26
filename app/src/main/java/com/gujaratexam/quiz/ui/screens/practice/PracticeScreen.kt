package com.gujaratexam.quiz.ui.screens.practice

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.domain.model.MathTopic
import com.gujaratexam.quiz.domain.model.RevisionOverview
import com.gujaratexam.quiz.domain.model.Subject
import com.gujaratexam.quiz.ui.components.RevisionActionCard
import com.gujaratexam.quiz.ui.components.SectionHeader
import com.gujaratexam.quiz.ui.theme.BrandBlue
import com.gujaratexam.quiz.ui.theme.BrandBlueLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    overview: RevisionOverview,
    onStartQuick: (Int) -> Unit,
    onStartMathTopic: (MathTopic) -> Unit,
    onOpenSubject: (Subject) -> Unit,
    modifier: Modifier = Modifier
) {
    var mathExpanded by remember { mutableStateOf(true) }
    var subjectsExpanded by remember { mutableStateOf(true) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandBlue,
                    titleContentColor = Color.White
                ),
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.practice_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.practice_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quick Quiz Card (10 / 25 / 50)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        icon = Icons.Default.FlashOn,
                        title = stringResource(R.string.rev_quick_title),
                        iconTint = BrandBlueLight
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onStartQuick(10) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(R.string.rev_quick_10),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 13.sp
                            )
                        }
                        Button(
                            onClick = { onStartQuick(25) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlueLight),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(R.string.rev_quick_25),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 13.sp
                            )
                        }
                        Button(
                            onClick = { onStartQuick(50) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(R.string.rev_quick_50),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Expandable Mathematics & Reasoning Topics
            ExpandableGroupHeader(
                icon = Icons.Default.Calculate,
                title = stringResource(R.string.rev_math_topics_title),
                expanded = mathExpanded,
                onToggle = { mathExpanded = !mathExpanded }
            )
            AnimatedVisibility(visible = mathExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val topicCount = stringResource(R.string.topic_count_note)
                    RevisionActionCard(
                        title = stringResource(R.string.topic_arithmetic),
                        subtitle = topicCount,
                        icon = Icons.Default.Calculate,
                        onClick = { onStartMathTopic(MathTopic.ARITHMETIC) }
                    )
                    RevisionActionCard(
                        title = stringResource(R.string.topic_percent_interest),
                        subtitle = topicCount,
                        icon = Icons.Default.Calculate,
                        onClick = { onStartMathTopic(MathTopic.PERCENTAGE_INTEREST) }
                    )
                    RevisionActionCard(
                        title = stringResource(R.string.topic_avg_ratio_work),
                        subtitle = topicCount,
                        icon = Icons.Default.Calculate,
                        onClick = { onStartMathTopic(MathTopic.AVERAGE_RATIO_WORK) }
                    )
                    RevisionActionCard(
                        title = stringResource(R.string.topic_mensuration),
                        subtitle = topicCount,
                        icon = Icons.Default.Calculate,
                        onClick = { onStartMathTopic(MathTopic.MENSURATION) }
                    )
                    RevisionActionCard(
                        title = stringResource(R.string.topic_reasoning),
                        subtitle = topicCount,
                        icon = Icons.Default.Psychology,
                        onClick = { onStartMathTopic(MathTopic.REASONING) }
                    )
                }
            }

            // Expandable Practice by Subject
            ExpandableGroupHeader(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                title = stringResource(R.string.rev_by_subject_title),
                expanded = subjectsExpanded,
                onToggle = { subjectsExpanded = !subjectsExpanded }
            )
            AnimatedVisibility(visible = subjectsExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RevisionActionCard(
                        title = stringResource(R.string.subject_math),
                        subtitle = stringResource(R.string.rev_question_count, overview.mathCount),
                        icon = Icons.Default.Calculate,
                        onClick = { onOpenSubject(Subject.MATH_REASONING) }
                    )
                    RevisionActionCard(
                        title = stringResource(R.string.subject_gk),
                        subtitle = stringResource(R.string.rev_question_count, overview.gkCount),
                        icon = Icons.Default.Public,
                        onClick = { onOpenSubject(Subject.GK) }
                    )
                    RevisionActionCard(
                        title = stringResource(R.string.subject_ca),
                        subtitle = stringResource(R.string.rev_question_count, overview.caCount),
                        icon = Icons.Default.Newspaper,
                        onClick = { onOpenSubject(Subject.CURRENT_AFFAIRS) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandableGroupHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = BrandBlueLight)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
