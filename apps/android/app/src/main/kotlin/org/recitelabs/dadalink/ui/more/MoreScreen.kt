package org.recitelabs.dadalink.ui.more

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.serialization.Serializable
import org.recitelabs.dadalink.BuildConfig
import org.recitelabs.dadalink.R
import org.recitelabs.dadalink.core.designsystem.component.DadaIconRow
import org.recitelabs.dadalink.core.designsystem.component.SectionHeader
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.ui.DadaScreen
import org.recitelabs.dadalink.core.ui.PhonePreviews

@Serializable data object MoreRoute

enum class MoreTarget { BEFORE, AGENCY, RIGHTS, HEALTH, RETURN, LOG, SETTINGS }

@Composable
fun MoreDestination(onOpen: (MoreTarget) -> Unit) = MoreScreen(onOpen, BuildConfig.VERSION_NAME)

/** The whole journey, thin: before, abroad, return — plus private tools and settings. */
@Composable
fun MoreScreen(onOpen: (MoreTarget) -> Unit, version: String, modifier: Modifier = Modifier) {
    data class Row(val target: MoreTarget, val title: Int, val body: Int, val icon: ImageVector)
    val journey = listOf(
        Row(MoreTarget.BEFORE, R.string.more_before, R.string.more_before_body, DadaIcons.Checklist),
        Row(MoreTarget.AGENCY, R.string.more_agency, R.string.more_agency_body, DadaIcons.Search),
        Row(MoreTarget.RIGHTS, R.string.more_rights, R.string.more_rights_body, DadaIcons.RightsOutline),
        Row(MoreTarget.HEALTH, R.string.more_health, R.string.more_health_body, DadaIcons.HealthOutline),
        Row(MoreTarget.RETURN, R.string.more_return, R.string.more_return_body, DadaIcons.Return),
    )
    val private = listOf(
        Row(MoreTarget.LOG, R.string.more_log, R.string.more_log_body, DadaIcons.LogBook),
        Row(MoreTarget.SETTINGS, R.string.more_settings, R.string.more_settings_body, DadaIcons.LockOutline),
    )
    DadaScreen(title = stringResource(R.string.more_title), onBack = null, modifier = modifier) {
        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            listOf(R.string.more_journey to journey, R.string.more_private to private).forEach { (title, rows) ->
                item { SectionHeader(stringResource(title), top = if (rows === journey) 4.dp else 20.dp) }
                items(rows, key = { it.target.name }) { row ->
                    DadaIconRow(stringResource(row.title), stringResource(row.body), row.icon, onClick = { onOpen(row.target) })
                }
            }
            item {
                Text(
                    stringResource(R.string.more_about, version),
                    style = DadaTheme.typography.caption,
                    color = DadaTheme.colors.muted,
                    modifier = Modifier.padding(horizontal = DadaTheme.spacing.screen, vertical = 16.dp),
                )
            }
        }
    }
}

@PhonePreviews
@Composable
private fun MorePreview() = DadaTheme { MoreScreen({}, "6.0.0") }
