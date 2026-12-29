package org.recitelabs.dadalink.feature.sos

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.recitelabs.dadalink.core.designsystem.component.CircleIconButton
import org.recitelabs.dadalink.core.designsystem.component.ContactAvatar
import org.recitelabs.dadalink.core.designsystem.component.DadaButton
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonPair
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonStyle
import org.recitelabs.dadalink.core.designsystem.component.DadaCard
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.domain.safety.SosMessageLabels
import org.recitelabs.dadalink.core.model.SosChannel
import org.recitelabs.dadalink.core.model.SosChannelResult
import org.recitelabs.dadalink.core.model.TrustedContact
import org.recitelabs.dadalink.core.ui.HideButton
import org.recitelabs.dadalink.core.ui.PhonePreviews
import org.recitelabs.dadalink.core.ui.R as CoreUiR
import org.recitelabs.dadalink.core.ui.SecureScreen
import org.recitelabs.dadalink.core.ui.composeSms
import org.recitelabs.dadalink.core.ui.dial
import org.recitelabs.dadalink.core.ui.shareText
import org.recitelabs.dadalink.feature.sos.navigation.SosSentRoute
import org.recitelabs.dadalink.feature.sos.navigation.toArg

private val SOS_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

@Composable
internal fun SosDestination(
    onBack: () -> Unit,
    onSent: (SosSentRoute) -> Unit,
    onAddContact: () -> Unit,
    viewModel: SosViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    fun granted() = SOS_PERMISSIONS.any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
    var hasPermissions by remember { mutableStateOf(granted()) }
    var asked by rememberSaveable { mutableStateOf(false) }
    var sendAfterPermission by rememberSaveable { mutableStateOf(false) }

    val message = stringResource(R.string.sos_message, state.nickname ?: stringResource(R.string.sos_message_someone))
    val labels = SosMessageLabels(
        location = stringResource(R.string.sos_label_location),
        time = stringResource(R.string.sos_label_time),
        locationUnknown = stringResource(R.string.sos_label_unknown),
    )
    val shareTitle = stringResource(CoreUiR.string.core_ui_share_with)

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        hasPermissions = granted()
        if (sendAfterPermission) {
            sendAfterPermission = false
            viewModel.send(message, labels)
        }
    }

    LaunchedEffect(state.phase) {
        val done = state.phase as? SosPhase.Done ?: return@LaunchedEffect
        val outcome = done.outcome
        // Hand the alert to the SMS app (or the share sheet) so the user can press send.
        var openedFallback = false
        if (outcome.needsShareFallback) {
            val phone = outcome.alert.contact.phone
            openedFallback = if (phone != null) context.composeSms(phone, outcome.alert.message) else context.shareText(outcome.alert.message, shareTitle)
        }
        onSent(
            SosSentRoute(
                contactName = outcome.alert.contact.name,
                sms = outcome.results.firstOrNull { it.channel == SosChannel.SMS }.toArg(openedFallback),
                relay = outcome.results.firstOrNull { it.channel == SosChannel.RELAY }.toArg(false),
                emergencyNumber = state.emergencyNumber,
                embassyNumber = state.embassyNumber,
            ),
        )
        viewModel.consumeResult()
    }

    SosScreen(
        state = state,
        hasPermissions = hasPermissions,
        onBack = onBack,
        onRequestPermissions = { asked = true; launcher.launch(SOS_PERMISSIONS) },
        onHoldComplete = {
            if (!hasPermissions && !asked) {
                asked = true
                sendAfterPermission = true
                launcher.launch(SOS_PERMISSIONS)
            } else {
                viewModel.send(message, labels)
            }
        },
        onCall = { context.dial(it) },
        onAddContact = onAddContact,
    )
}

/** 04 SOS: press and hold for 3 s; shows exactly what will be sent and to whom. */
@Composable
fun SosScreen(
    state: SosUiState,
    hasPermissions: Boolean,
    onBack: () -> Unit,
    onRequestPermissions: () -> Unit,
    onHoldComplete: () -> Unit,
    onCall: (String) -> Unit,
    onAddContact: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DadaTheme.colors
    val sending = state.phase == SosPhase.Sending
    var hold by remember { mutableStateOf(HoldState.Idle) }
    SecureScreen()
    Column(modifier.fillMaxSize().background(colors.ground).statusBarsPadding().navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 14.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CircleIconButton(DadaIcons.Close, stringResource(R.string.sos_close), onBack)
            HideButton()
        }
        BoxWithConstraints(Modifier.weight(1f)) {
            // As large as the phone allows, so it can be found without looking.
            val buttonSize = min(maxWidth - 60.dp, maxHeight - if (hasPermissions) RoomAroundButton else RoomWithPermission).coerceIn(200.dp, 300.dp)
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
                    .heightIn(min = maxHeight)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SteadyText(
                        texts = listOf(R.string.sos_hold_title, R.string.sos_keep_holding, R.string.sos_status_failed, R.string.sos_sending),
                        shown = when {
                            sending -> R.string.sos_sending
                            hold == HoldState.Holding -> R.string.sos_keep_holding
                            hold == HoldState.Released -> R.string.sos_status_failed
                            else -> R.string.sos_hold_title
                        },
                        style = DadaTheme.typography.headline,
                        color = if (sending || hold != HoldState.Idle) colors.sosDeep else colors.ink,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                    )
                    SteadyText(
                        texts = listOf(R.string.sos_hold_body, R.string.sos_released_body),
                        shown = if (hold == HoldState.Released) R.string.sos_released_body else R.string.sos_hold_body,
                        style = DadaTheme.typography.body,
                        color = colors.muted,
                    )
                    HoldToSendButton(
                        label = if (sending) "…" else "SOS",
                        accessibilityLabel = stringResource(R.string.sos_hold_button),
                        enabled = state.contact != null && !sending,
                        onComplete = onHoldComplete,
                        modifier = Modifier.padding(vertical = 20.dp),
                        size = buttonSize,
                        onHoldState = { hold = it },
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val contact = state.contact
                    if (contact == null) {
                        NoContactCard(onAddContact)
                    } else {
                        if (!hasPermissions) PermissionCard(onRequestPermissions)
                        Recipient(contact, sendsLocation = hasPermissions)
                    }
                }
            }
        }
        val embassy = state.embassyNumber
        DadaButtonPair(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            first = {
                DadaButton(
                    text = stringResource(R.string.sos_call_emergency, state.emergencyNumber),
                    onClick = { onCall(state.emergencyNumber) },
                    style = DadaButtonStyle.DangerSoft,
                    leadingIcon = DadaIcons.Call,
                    modifier = it,
                )
            },
            second = if (embassy == null) {
                null
            } else {
                {
                    DadaButton(
                        text = stringResource(R.string.sos_call_embassy),
                        onClick = { onCall(embassy) },
                        style = DadaButtonStyle.Secondary,
                        leadingIcon = DadaIcons.Call,
                        modifier = it,
                    )
                }
            },
        )
    }
}

/** One of several [texts], in the space of the longest, so the button below never moves under her finger. */
@Composable
private fun SteadyText(texts: List<Int>, shown: Int, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.TopCenter) {
        texts.forEach {
            Text(stringResource(it), style = style, textAlign = TextAlign.Center, modifier = Modifier.alpha(0f).clearAndSetSemantics {})
        }
        Text(stringResource(shown), style = style, color = color, textAlign = TextAlign.Center, modifier = modifier)
    }
}

/** Title, hint, recipient card and gaps: what must stay visible next to the button. */
private val RoomAroundButton = 330.dp
private val RoomWithPermission = 460.dp

/** Who gets the alert, what is in it and which app sends it. */
@Composable
private fun Recipient(contact: TrustedContact, sendsLocation: Boolean) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    val bySms = contact.phone != null
    DadaCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), contentPadding = 18.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ContactAvatar(contact.name)
            Column(Modifier.weight(1f)) {
                Text(contact.name, style = type.rowTitle, color = colors.ink)
                Text(stringResource(if (sendsLocation) R.string.sos_location_and_time else R.string.sos_time), style = type.bodySmall, color = colors.muted)
            }
            Text(stringResource(if (bySms) R.string.sos_channel_sms else R.string.sos_channel_telegram), style = type.label, color = colors.primary)
        }
        Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (bySms) Text(stringResource(R.string.sos_sms_note), style = type.bodySmall, color = colors.ink)
            contact.telegram?.let { Text(stringResource(R.string.sos_by_telegram, it), style = type.bodySmall, color = colors.ink) }
        }
    }
}

@Composable
private fun PermissionCard(onAllow: () -> Unit) {
    val colors = DadaTheme.colors
    DadaCard(modifier = Modifier.fillMaxWidth(), containerColor = colors.accentTint, border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.4f))) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.sos_permission_title), style = DadaTheme.typography.titleSmall, color = colors.ink)
                Text(stringResource(R.string.sos_permission_body), style = DadaTheme.typography.caption, color = colors.muted)
            }
            DadaButton(text = stringResource(R.string.sos_permission_allow), onClick = onAllow, style = DadaButtonStyle.Dark)
        }
    }
}

@Composable
private fun NoContactCard(onAdd: () -> Unit) {
    DadaCard(modifier = Modifier.fillMaxWidth(), containerColor = DadaTheme.colors.tint) {
        Text(stringResource(R.string.sos_no_contact_title), style = DadaTheme.typography.titleSmall, color = DadaTheme.colors.ink)
        Text(stringResource(R.string.sos_no_contact_body), style = DadaTheme.typography.bodySmall, color = DadaTheme.colors.muted)
        Spacer(Modifier.height(8.dp))
        DadaButton(text = stringResource(R.string.sos_add_contact), onClick = onAdd)
    }
}

@PhonePreviews
@Composable
private fun SosPreview() = DadaTheme {
    SosScreen(
        state = SosUiState(nickname = "Meron", contact = TrustedContact("Almaz", "Sister", "+251911000000", "@almaz_t"), embassyNumber = "0112345678"),
        hasPermissions = false,
        onBack = {}, onRequestPermissions = {}, onHoldComplete = {}, onCall = {}, onAddContact = {},
    )
}

internal fun SosChannelResult?.statusRes(): Int = when (this) {
    is SosChannelResult.Sent -> R.string.sos_status_sent
    is SosChannelResult.Queued -> R.string.sos_status_queued
    else -> R.string.sos_status_failed
}
