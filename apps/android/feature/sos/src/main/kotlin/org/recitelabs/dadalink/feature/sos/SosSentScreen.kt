package org.recitelabs.dadalink.feature.sos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.recitelabs.dadalink.core.designsystem.component.DadaButton
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonPair
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonStyle
import org.recitelabs.dadalink.core.designsystem.component.DadaIconRow
import org.recitelabs.dadalink.core.designsystem.component.SectionHeader
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.ui.DadaScreen
import org.recitelabs.dadalink.core.ui.PhonePreviews
import org.recitelabs.dadalink.core.ui.dial
import org.recitelabs.dadalink.feature.sos.navigation.ChannelStatus
import org.recitelabs.dadalink.feature.sos.navigation.SosSentRoute

@Composable
internal fun SosSentDestination(args: SosSentRoute, onSendAgain: () -> Unit, onSafe: () -> Unit) {
    val context = LocalContext.current
    SosSentScreen(args = args, onCall = { context.dial(it) }, onSendAgain = onSendAgain, onSafe = onSafe)
}

/**
 * 05 SOS sent: honest per-channel status and next steps. It only says "sent" when a channel really
 * sent it; a message app that was opened, or an alert waiting for internet, is "not sent yet".
 */
@Composable
fun SosSentScreen(args: SosSentRoute, onCall: (String) -> Unit, onSendAgain: () -> Unit, onSafe: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    val channels = listOf(args.sms, args.relay)
    val sent = ChannelStatus.SENT in channels
    val title = when {
        sent -> R.string.sos_sent_title
        channels.any { it.isPositive } -> R.string.sos_pending_title
        else -> R.string.sos_not_sent_title
    }
    val (circle, mark) = when {
        sent -> colors.safeTint to colors.safeDeep
        channels.any { it.isPositive } -> colors.accentTint to colors.onAvatar
        else -> colors.sosTint to colors.sosDeep
    }
    DadaScreen(title = stringResource(R.string.sos_title), onBack = null, modifier = modifier, secure = true) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.size(84.dp).background(circle, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(
                        if (sent) DadaIcons.Check else DadaIcons.Warning,
                        contentDescription = null,
                        tint = mark,
                        modifier = Modifier.size(42.dp),
                    )
                }
                Text(
                    stringResource(title, args.contactName),
                    style = type.headline,
                    color = colors.ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp).semantics { heading() },
                )
                Text(stringResource(R.string.sos_sent_body), style = type.body, color = colors.muted, textAlign = TextAlign.Center)
            }
            StatusRow(
                stringResource(if (args.sms == ChannelStatus.OPENED) R.string.sos_channel_share else R.string.sos_channel_sms),
                DadaIcons.Sms,
                args.sms,
            )
            StatusRow(stringResource(R.string.sos_channel_relay), DadaIcons.Send, args.relay)
            SectionHeader(stringResource(R.string.sos_next))
            Column(Modifier.padding(horizontal = DadaTheme.spacing.screen, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DadaButtonPair(
                    first = {
                        DadaButton(
                            text = stringResource(R.string.sos_call_emergency, args.emergencyNumber),
                            onClick = { onCall(args.emergencyNumber) },
                            style = DadaButtonStyle.DangerSoft,
                            leadingIcon = DadaIcons.Call,
                            modifier = it,
                        )
                    },
                    second = args.embassyNumber?.let { embassy ->
                        {
                            DadaButton(stringResource(R.string.sos_call_embassy), onClick = { onCall(embassy) }, style = DadaButtonStyle.Secondary, modifier = it)
                        }
                    },
                )
                DadaButton(
                    stringResource(R.string.sos_send_again),
                    onClick = onSendAgain,
                    // Nothing left the phone yet: trying again is the main thing to do.
                    style = if (sent) DadaButtonStyle.Secondary else DadaButtonStyle.Primary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        DadaButton(
            text = stringResource(R.string.sos_safe_now),
            onClick = onSafe,
            style = DadaButtonStyle.Safe,
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(DadaTheme.spacing.screen),
        )
    }
}

@Composable
private fun StatusRow(channel: String, icon: ImageVector, status: ChannelStatus) {
    val colors = DadaTheme.colors
    val (label, color) = when (status) {
        ChannelStatus.SENT -> R.string.sos_status_sent to colors.safeDeep
        ChannelStatus.QUEUED -> R.string.sos_status_queued to colors.onAvatar
        ChannelStatus.OPENED -> R.string.sos_status_opened to colors.onAvatar
        ChannelStatus.FAILED -> R.string.sos_status_failed to colors.sosDeep
    }
    DadaIconRow(
        title = channel,
        subtitle = null,
        icon = icon,
        onClick = null,
        below = { Text(stringResource(label), style = DadaTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = color) },
    )
}

@PhonePreviews
@Composable
private fun SosSentPreview() = DadaTheme {
    SosSentScreen(SosSentRoute("Almaz", ChannelStatus.SENT, ChannelStatus.QUEUED, "911", "0112345678"), {}, {}, {})
}
