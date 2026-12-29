package org.recitelabs.dadalink.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import org.recitelabs.dadalink.core.designsystem.component.CallButton
import org.recitelabs.dadalink.core.designsystem.component.CircleIconButton
import org.recitelabs.dadalink.core.designsystem.component.ContactAvatar
import org.recitelabs.dadalink.core.designsystem.component.DadaAvatar
import org.recitelabs.dadalink.core.designsystem.component.DadaButton
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonStyle
import org.recitelabs.dadalink.core.designsystem.component.DadaCard
import org.recitelabs.dadalink.core.designsystem.component.DadaConversationRow
import org.recitelabs.dadalink.core.designsystem.component.DadaShortcut
import org.recitelabs.dadalink.core.designsystem.component.IconBadge
import org.recitelabs.dadalink.core.designsystem.component.RowIcon
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.model.HelpContact
import org.recitelabs.dadalink.core.model.HelpDirectory
import org.recitelabs.dadalink.core.model.TrustedContact
import org.recitelabs.dadalink.core.ui.HideButton
import org.recitelabs.dadalink.core.ui.PhonePreviews
import org.recitelabs.dadalink.core.ui.R as CoreUiR
import org.recitelabs.dadalink.core.ui.composeSms
import org.recitelabs.dadalink.core.ui.dial
import org.recitelabs.dadalink.core.ui.shareText

/** Where Home can take the user; the app module maps these to routes. */
enum class HomeTarget { HELP, LOG, ADD_WAGE, ADD_HOURS, HEALTH, RIGHTS, SETTINGS }

@Composable
internal fun HomeDestination(
    onAsk: (question: String?, voice: Boolean) -> Unit,
    onOpen: (HomeTarget) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val checkInTemplate = stringResource(R.string.home_check_in_message, state.contact?.name.orEmpty())
    val shareTitle = stringResource(CoreUiR.string.core_ui_share_with)
    HomeScreen(
        state = state,
        onAsk = onAsk,
        onOpen = onOpen,
        onCall = { context.dial(it) },
        onCheckIn = {
            val contact = state.contact ?: return@HomeScreen onOpen(HomeTarget.SETTINGS)
            val phone = contact.phone
            val opened = if (phone != null) context.composeSms(phone, checkInTemplate) else context.shareText(checkInTemplate, shareTitle)
            if (opened) viewModel.onCheckedIn()
        },
    )
}

/**
 * 01 Home (abroad). Laid out like a messenger: the trusted contact first, then the people and
 * numbers she can reach. Nothing here previews private content (no messages, no log entries).
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onAsk: (question: String?, voice: Boolean) -> Unit,
    onOpen: (HomeTarget) -> Unit,
    onCall: (String) -> Unit,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier,
    now: Instant = Instant.now(),
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DadaTheme.colors.ground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 12.dp),
    ) {
        Header(state.nickname)
        CheckInCard(state.contact, state.lastCheckIn, now, onCheckIn, onAddContact = { onOpen(HomeTarget.SETTINGS) })
        Shortcuts(onOpen)
        PeopleAndNumbers(state.directory, onAsk, onOpen, onCall)
    }
}

@Composable
private fun Header(nickname: String?) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = nickname?.let { stringResource(R.string.home_greeting_named, it) } ?: stringResource(R.string.home_greeting),
            style = DadaTheme.typography.title,
            color = DadaTheme.colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        HideButton()
    }
}

@Composable
private fun CheckInCard(contact: TrustedContact?, lastCheckIn: Instant?, now: Instant, onCheckIn: () -> Unit, onAddContact: () -> Unit) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    val days = lastCheckIn?.let { daysSince(it, now) }
    // Done for today: the card turns green and the button steps back.
    val done = contact != null && days != null && days <= 0
    val container by animateColorAsState(if (done) colors.safeTint else colors.tint, tween(350), label = "checkIn")
    DadaCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        containerColor = container,
        shape = DadaTheme.shapes.cardLarge,
        contentPadding = 20.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // One announcement: "Last check-in with Almaz, 2 days ago".
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                when {
                    contact == null -> {
                        Text(stringResource(R.string.home_add_contact), style = type.title, color = colors.ink)
                        Text(stringResource(R.string.home_add_contact_body), style = type.bodySmall, color = colors.muted)
                    }
                    days == null -> Text(stringResource(R.string.home_contact_never, contact.name), style = type.title, color = colors.ink)
                    else -> {
                        Text(stringResource(R.string.home_contact_last, contact.name), style = type.bodySmall, color = colors.muted)
                        Text(checkInDay(days), style = type.headline, color = if (done) colors.safeDeep else colors.ink)
                    }
                }
            }
            if (contact != null) {
                Box {
                    ContactAvatar(contact.name, size = 60.dp)
                    DoneBadge(done, Modifier.align(Alignment.BottomEnd))
                }
            } else {
                IconBadge(DadaIcons.Person, containerColor = colors.ground, size = 60.dp)
            }
        }
        DadaButton(
            text = stringResource(
                when {
                    contact == null -> R.string.home_add_contact_action
                    done -> R.string.home_check_in_again
                    else -> R.string.home_check_in
                },
            ),
            onClick = if (contact == null) onAddContact else onCheckIn,
            style = if (done) DadaButtonStyle.Plain else DadaButtonStyle.Primary,
            leadingIcon = when {
                contact == null -> DadaIcons.Add
                done -> null
                else -> DadaIcons.Check
            },
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
        )
    }
}

/** The tick on the contact's picture. It pops in when she comes back from the message app. */
@Composable
private fun DoneBadge(visible: Boolean, modifier: Modifier = Modifier) {
    val colors = DadaTheme.colors
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
        exit = scaleOut() + fadeOut(),
    ) {
        Box(Modifier.size(26.dp).background(colors.safeTint, CircleShape).padding(3.dp).background(colors.safe, CircleShape), contentAlignment = Alignment.Center) {
            Icon(DadaIcons.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(14.dp))
        }
    }
}

private fun daysSince(time: Instant, now: Instant): Int {
    val zone = ZoneId.systemDefault()
    return ChronoUnit.DAYS.between(time.atZone(zone).toLocalDate(), now.atZone(zone).toLocalDate()).toInt()
}

/** Our own words, because Android has no Afaan Oromo relative dates and would show English. */
@Composable
private fun checkInDay(days: Int): String = when {
    days <= 0 -> stringResource(R.string.home_today)
    days == 1 -> stringResource(R.string.home_yesterday)
    else -> stringResource(R.string.home_days_ago, days)
}

@Composable
private fun Shortcuts(onOpen: (HomeTarget) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        DadaShortcut(stringResource(R.string.home_shortcut_wages), DadaIcons.WageOutline, { onOpen(HomeTarget.ADD_WAGE) }, Modifier.weight(1f))
        DadaShortcut(stringResource(R.string.home_shortcut_hours), DadaIcons.HoursOutline, { onOpen(HomeTarget.ADD_HOURS) }, Modifier.weight(1f))
        DadaShortcut(stringResource(R.string.home_shortcut_rights), DadaIcons.RightsOutline, { onOpen(HomeTarget.RIGHTS) }, Modifier.weight(1f))
        DadaShortcut(stringResource(R.string.home_shortcut_health), DadaIcons.HealthOutline, { onOpen(HomeTarget.HEALTH) }, Modifier.weight(1f))
    }
}

@Composable
private fun PeopleAndNumbers(
    directory: HelpDirectory?,
    onAsk: (String?, Boolean) -> Unit,
    onOpen: (HomeTarget) -> Unit,
    onCall: (String) -> Unit,
) {
    val colors = DadaTheme.colors
    val openHelp = { onOpen(HomeTarget.HELP) }
    DadaConversationRow(
        title = stringResource(R.string.home_ask_title),
        subtitle = stringResource(R.string.home_ask_body),
        onClick = { onAsk(null, false) },
        leading = { DadaAvatar() },
        trailing = {
            CircleIconButton(
                icon = DadaIcons.Mic,
                contentDescription = stringResource(R.string.home_ask_voice),
                onClick = { onAsk(null, true) },
                containerColor = Color.Transparent,
                contentColor = colors.primary,
            )
        },
    )
    if (directory == null) {
        DadaConversationRow(
            title = stringResource(R.string.home_help),
            subtitle = stringResource(R.string.home_help_body),
            onClick = openHelp,
            leading = { RowIcon(DadaIcons.CallOutline) },
        )
    } else {
        NumberRow(stringResource(R.string.home_emergency), directory.emergency, DadaIcons.Emergency, openHelp, onCall, urgent = true)
        directory.embassy?.let { NumberRow(stringResource(R.string.home_embassy), it, DadaIcons.Embassy, openHelp, onCall) }
        directory.labour?.let { NumberRow(stringResource(R.string.home_labour), it, DadaIcons.Work, openHelp, onCall) }
    }
    DadaConversationRow(
        title = stringResource(R.string.home_log),
        subtitle = stringResource(R.string.home_log_body),
        onClick = { onOpen(HomeTarget.LOG) },
        leading = { RowIcon(DadaIcons.LogBook) },
    )
}

/** The row opens Help (all numbers, notes, hours); the green button goes straight to the dialler. */
@Composable
private fun NumberRow(
    title: String,
    contact: HelpContact,
    icon: ImageVector,
    onOpenHelp: () -> Unit,
    onCall: (String) -> Unit,
    urgent: Boolean = false,
) {
    val phone = contact.phone
    val subtitle = when {
        phone == null -> stringResource(CoreUiR.string.core_ui_number_pending)
        urgent && contact.verified -> listOfNotNull(phone, contact.hours?.takeIf { it == ALWAYS_OPEN }).joinToString(" · ")
        else -> phone
    }
    DadaConversationRow(
        title = title,
        subtitle = subtitle,
        onClick = onOpenHelp,
        leading = { RowIcon(icon, urgent) },
        below = {
            if (phone != null && !contact.verified) {
                Text(stringResource(CoreUiR.string.core_ui_unverified), style = DadaTheme.typography.caption, color = DadaTheme.colors.onAvatar)
            }
        },
        trailing = phone?.let {
            {
                CallButton(stringResource(R.string.home_call, it), onClick = { onCall(it) })
            }
        },
    )
}

private const val ALWAYS_OPEN = "24/7"

@PhonePreviews
@Composable
private fun HomePreview() = DadaTheme {
    HomeScreen(
        state = HomeUiState(
            nickname = "Meron",
            contact = TrustedContact("Almaz", "Sister", "+251911000000", null),
            lastCheckIn = Instant.parse("2026-10-29T10:00:00Z"),
        ),
        onAsk = { _, _ -> }, onOpen = {}, onCall = {}, onCheckIn = {},
        now = Instant.parse("2026-10-31T10:00:00Z"),
    )
}
