package org.recitelabs.dadalink.feature.health

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.recitelabs.dadalink.core.designsystem.component.DadaArticleRow
import org.recitelabs.dadalink.core.designsystem.component.DadaAvatar
import org.recitelabs.dadalink.core.designsystem.component.DadaCard
import org.recitelabs.dadalink.core.designsystem.component.DadaIconRow
import org.recitelabs.dadalink.core.designsystem.component.SectionHeader
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.model.Article
import org.recitelabs.dadalink.core.model.ArticleCategory
import org.recitelabs.dadalink.core.ui.DadaScreen
import org.recitelabs.dadalink.core.ui.PhonePreviews
import org.recitelabs.dadalink.core.ui.R as CoreUiR

@Composable
internal fun HealthDestination(
    onBack: () -> Unit,
    onAsk: (String) -> Unit,
    onOpenArticle: (String) -> Unit,
    onHelp: () -> Unit,
    viewModel: HealthViewModel = hiltViewModel(),
) {
    val articles by viewModel.articles.collectAsStateWithLifecycle()
    HealthScreen(articles, onBack, onAsk, onOpenArticle, onHelp)
}

/** 10 Health: private questions to Dada, reviewed topics, and a way to talk to someone. */
@Composable
fun HealthScreen(
    articles: List<Article>,
    onBack: () -> Unit,
    onAsk: (String) -> Unit,
    onOpenArticle: (String) -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DadaScreen(title = stringResource(R.string.health_title), onBack = onBack, modifier = modifier) {
        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            item { AskPrivately(onAsk) }
            item {
                DadaIconRow(
                    title = stringResource(R.string.health_talk_title),
                    subtitle = stringResource(R.string.health_talk_body),
                    icon = DadaIcons.CallOutline,
                    onClick = onHelp,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            item { SectionHeader(stringResource(R.string.health_topics)) }
            items(articles, key = { it.id }) { article ->
                DadaArticleRow(
                    title = article.title,
                    summary = article.summary,
                    onClick = { onOpenArticle(article.id) },
                    note = if (article.isDraft) stringResource(CoreUiR.string.core_ui_draft_content) else null,
                )
            }
        }
    }
}

/** Dada first: three questions that are hard to ask out loud, one tap each. */
@Composable
private fun AskPrivately(onAsk: (String) -> Unit) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    DadaCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = DadaTheme.spacing.screen),
        containerColor = colors.tint,
        shape = DadaTheme.shapes.cardLarge,
        contentPadding = 20.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.health_quick_questions), style = type.title, color = colors.ink)
                Text(stringResource(R.string.health_intro), style = type.bodySmall, color = colors.muted)
            }
            DadaAvatar(size = 60.dp)
        }
        Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(R.string.health_ask_period, R.string.health_ask_pregnancy, R.string.health_ask_sleep).forEach { res ->
                val question = stringResource(res)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DadaTheme.shapes.card)
                        .background(colors.ground)
                        .clickable(role = Role.Button) { onAsk(question) }
                        .heightIn(min = 52.dp)
                        .padding(start = 16.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(question, style = type.body, fontWeight = FontWeight.Medium, color = colors.ink, modifier = Modifier.weight(1f))
                    Icon(DadaIcons.Chevron, contentDescription = null, tint = colors.muted, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@PhonePreviews
@Composable
private fun HealthPreview() = DadaTheme {
    HealthScreen(
        listOf(Article("h", ArticleCategory.HEALTH, null, "Stress and your period", "Stress can make your period late.", "", null, true)),
        {}, {}, {}, {},
    )
}
