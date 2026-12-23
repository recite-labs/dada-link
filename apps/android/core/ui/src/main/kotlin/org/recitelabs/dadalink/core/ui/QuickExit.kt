package org.recitelabs.dadalink.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.recitelabs.dadalink.core.designsystem.component.CircleIconButton
import org.recitelabs.dadalink.core.designsystem.component.HidePill
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme

/**
 * Quick exit action provided by the host activity: locks the session, removes the task from Recents
 * and leaves the app. Features call it via [HideButton]; they never touch the Activity directly.
 */
val LocalQuickExit = staticCompositionLocalOf<() -> Unit> { {} }

/** Icon-only Hide for headers with little room (Ask Dada). Same action as [HideButton]. */
@Composable
fun HideIconButton(modifier: Modifier = Modifier) {
    CircleIconButton(
        icon = DadaIcons.Hide,
        contentDescription = stringResource(R.string.core_ui_hide),
        onClick = LocalQuickExit.current,
        modifier = modifier,
        containerColor = DadaTheme.colors.ink,
        contentColor = DadaTheme.colors.ground,
        size = 40.dp,
    )
}

/** Black "Hide" pill. One tap and the app is gone from screen and Recents. */
@Composable
fun HideButton(modifier: Modifier = Modifier) {
    val quickExit = LocalQuickExit.current
    HidePill(text = stringResource(R.string.core_ui_hide), onClick = quickExit, modifier = modifier)
}
