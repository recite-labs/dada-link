package org.recitelabs.dadalink.core.designsystem.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Support
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Single source of icons so the visual language stays consistent (rounded set; outlines for quiet navigation). */
object DadaIcons {
    val Add: ImageVector = Icons.Rounded.Add
    val Agency: ImageVector = Icons.Rounded.VerifiedUser
    val Ask: ImageVector = Icons.AutoMirrored.Rounded.Chat
    val AskOutline: ImageVector = Icons.Outlined.ChatBubbleOutline
    val Back: ImageVector = Icons.AutoMirrored.Rounded.ArrowBack
    val Backspace: ImageVector = Icons.Rounded.Backspace
    val Call: ImageVector = Icons.Rounded.Call
    val CallOutline: ImageVector = Icons.Outlined.Call
    val Check: ImageVector = Icons.Rounded.Check
    val CheckCircle: ImageVector = Icons.Rounded.CheckCircle
    val Checklist: ImageVector = Icons.Outlined.Checklist
    val Chevron: ImageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight
    val Close: ImageVector = Icons.Rounded.Close
    val Copy: ImageVector = Icons.Rounded.ContentCopy
    val Embassy: ImageVector = Icons.Outlined.AccountBalance
    val Emergency: ImageVector = siren()
    val Forward: ImageVector = Icons.AutoMirrored.Rounded.ArrowForward
    val Health: ImageVector = Icons.Rounded.Favorite
    val HealthOutline: ImageVector = Icons.Outlined.FavoriteBorder
    val Help: ImageVector = Icons.Rounded.Support
    val Hide: ImageVector = Icons.Rounded.VisibilityOff
    val Home: ImageVector = Icons.Rounded.Home
    val HomeOutline: ImageVector = Icons.Outlined.Home
    val Hours: ImageVector = Icons.Rounded.Schedule
    val HoursOutline: ImageVector = Icons.Outlined.Schedule
    val Info: ImageVector = Icons.Rounded.Info
    val Language: ImageVector = Icons.Rounded.Language
    val Location: ImageVector = Icons.Rounded.LocationOn
    val Lock: ImageVector = Icons.Rounded.Lock
    val LockOutline: ImageVector = Icons.Outlined.Lock
    val Log: ImageVector = Icons.Rounded.Description
    val LogBook: ImageVector = Icons.Outlined.Book
    val Menu: ImageVector = Icons.Rounded.Menu
    val Mic: ImageVector = Icons.Rounded.Mic
    val More: ImageVector = Icons.Rounded.MoreHoriz
    val Person: ImageVector = Icons.Rounded.Person
    val Photo: ImageVector = Icons.Rounded.Photo
    val Return: ImageVector = Icons.Rounded.FlightLand
    val Rights: ImageVector = Icons.Rounded.Gavel
    val RightsOutline: ImageVector = Icons.Outlined.VerifiedUser
    val Search: ImageVector = Icons.Rounded.Search
    val Send: ImageVector = Icons.AutoMirrored.Rounded.Send
    val Share: ImageVector = Icons.Rounded.Share
    val Shield: ImageVector = Icons.Rounded.Shield
    val Sms: ImageVector = Icons.Rounded.Sms
    val Wage: ImageVector = Icons.Rounded.Payments
    val WageOutline: ImageVector = Icons.Outlined.Payments
    val Warning: ImageVector = Icons.Rounded.WarningAmber
    val Work: ImageVector = Icons.Outlined.WorkOutline
}

/** Emergency siren: the Material set has no outlined one. Same 24dp grid and 2dp stroke. */
private fun siren(): ImageVector = ImageVector.Builder("Siren", 24.dp, 24.dp, 24f, 24f).addPath(
    pathData = addPathNodes("M7,17v-4a5,5 0,0 1,10 0v4M5,17h14v4H5zM12,2v2M4.2,5.2l1.4,1.4M19.8,5.2l-1.4,1.4M2,12h1.5M20.5,12H22"),
    fill = null,
    stroke = SolidColor(Color.Black),
    strokeLineWidth = 1.9f,
    strokeLineCap = StrokeCap.Round,
    strokeLineJoin = StrokeJoin.Round,
).build()
