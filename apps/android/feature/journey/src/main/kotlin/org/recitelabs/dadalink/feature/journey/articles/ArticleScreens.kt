package org.recitelabs.dadalink.feature.journey.articles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.recitelabs.dadalink.core.designsystem.component.CallButton
import org.recitelabs.dadalink.core.designsystem.component.DadaArticleRow
import org.recitelabs.dadalink.core.designsystem.component.DadaBadge
import org.recitelabs.dadalink.core.designsystem.component.DadaButton
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonStyle
import org.recitelabs.dadalink.core.designsystem.component.DadaIconRow
import org.recitelabs.dadalink.core.designsystem.component.SectionHeader
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.model.Article
import org.recitelabs.dadalink.core.model.ArticleCategory
import org.recitelabs.dadalink.core.model.HelpContact
import org.recitelabs.dadalink.core.ui.DadaScreen
import org.recitelabs.dadalink.core.ui.MarkdownText
import org.recitelabs.dadalink.core.ui.PhonePreviews
import org.recitelabs.dadalink.core.ui.R as CoreUiR
import org.recitelabs.dadalink.core.ui.dial
import org.recitelabs.dadalink.core.ui.localizedName
import org.recitelabs.dadalink.feature.journey.R

@Composable
internal fun ArticlesDestination(onBack: () -> Unit, onOpen: (String) -> Unit, viewModel: ArticlesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    ArticlesScreen(state, onBack, onOpen, onCall = { context.dial(it) })
}

/** 09 Contract & rights · Before you go · 11 Coming home. */
@Composable
fun ArticlesScreen(
    state: ArticlesUiState,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    onCall: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = when (state.category) {
        ArticleCategory.RIGHTS -> R.string.journey_rights_title
        ArticleCategory.BEFORE_YOU_GO -> R.string.journey_before_title
        ArticleCategory.RETURN -> R.string.journey_return_title
        ArticleCategory.HEALTH -> R.string.journey_article
    }
    DadaScreen(title = stringResource(title), onBack = onBack, modifier = modifier) {
        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            item {
                val intro = when (state.category) {
                    ArticleCategory.RIGHTS -> stringResource(R.string.journey_rights_intro, state.country.localizedName())
                    ArticleCategory.RETURN -> stringResource(R.string.journey_return_intro)
                    else -> null
                }
                intro?.let {
                    Text(it, style = DadaTheme.typography.body, color = DadaTheme.colors.muted, modifier = Modifier.padding(horizontal = DadaTheme.spacing.screen, vertical = 8.dp))
                }
            }
            items(state.articles, key = { it.id }) { article ->
                DadaArticleRow(
                    title = article.title,
                    summary = article.summary,
                    onClick = { onOpen(article.id) },
                    note = if (article.isDraft) stringResource(CoreUiR.string.core_ui_draft_content) else null,
                )
            }
            if (state.services.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.journey_return_services)) }
                items(state.services, key = { it.id }) { ServiceRow(it, onCall) }
            }
        }
    }
}

@Composable
private fun ServiceRow(contact: HelpContact, onCall: (String) -> Unit) {
    val number = contact.phone
    DadaIconRow(
        title = contact.name,
        subtitle = when {
            number == null -> stringResource(CoreUiR.string.core_ui_number_pending)
            contact.verified -> number
            else -> number + " · " + stringResource(CoreUiR.string.core_ui_unverified)
        },
        icon = DadaIcons.CallOutline,
        onClick = null,
        trailing = number?.let { { CallButton(stringResource(CoreUiR.string.core_ui_call) + " " + it, onClick = { onCall(it) }) } },
    )
}

@Composable
internal fun ArticleDestination(onBack: () -> Unit, onAsk: (String) -> Unit, viewModel: ArticleViewModel = hiltViewModel()) {
    val article by viewModel.article.collectAsStateWithLifecycle()
    ArticleScreen(article, onBack, onAsk)
}

@Composable
fun ArticleScreen(article: Article?, onBack: () -> Unit, onAsk: (String) -> Unit, modifier: Modifier = Modifier) {
    DadaScreen(title = stringResource(R.string.journey_article), onBack = onBack, modifier = modifier) {
        if (article == null) return@DadaScreen
        val colors = DadaTheme.colors
        val type = DadaTheme.typography
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = DadaTheme.spacing.screen, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(article.title, style = type.headline, color = colors.ink, modifier = Modifier.semantics { heading() })
            Text(article.summary, style = type.body, color = colors.muted)
            if (article.isDraft) DadaBadge(stringResource(CoreUiR.string.core_ui_draft_content), containerColor = colors.accentTint, contentColor = colors.onAvatar)
            article.reviewedBy?.let { DadaBadge(stringResource(R.string.journey_reviewed_by, it), icon = DadaIcons.CheckCircle, contentColor = colors.safeDeep) }
            MarkdownText(article.body)
            Text(stringResource(CoreUiR.string.core_ui_disclaimer), style = type.caption, color = colors.muted, modifier = Modifier.padding(vertical = 12.dp))
        }
        DadaButton(
            stringResource(R.string.journey_ask_about),
            onClick = { onAsk(article.title) },
            style = DadaButtonStyle.Secondary,
            leadingIcon = DadaIcons.AskOutline,
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = DadaTheme.spacing.screen, vertical = 12.dp),
        )
    }
}

@PhonePreviews
@Composable
private fun RightsPreview() = DadaTheme {
    ArticlesScreen(
        ArticlesUiState(
            category = ArticleCategory.RIGHTS,
            articles = listOf(
                Article("a", ArticleCategory.RIGHTS, null, "Your passport is yours", "Your employer is not allowed to keep your passport.", "", null, true),
                Article("b", ArticleCategory.RIGHTS, null, "Your wages", "Wages must be paid every month, in full.", "", null, true),
            ),
            isLoading = false,
        ),
        {}, {}, {},
    )
}
