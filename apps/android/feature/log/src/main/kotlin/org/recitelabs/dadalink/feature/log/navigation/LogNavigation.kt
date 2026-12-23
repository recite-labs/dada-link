package org.recitelabs.dadalink.feature.log.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import org.recitelabs.dadalink.feature.log.add.AddLogEntryDestination
import org.recitelabs.dadalink.feature.log.add.EntryKind
import org.recitelabs.dadalink.feature.log.list.LogDestination

@Serializable data object LogRoute

/** [kind] is the entry type to start on; the user can still switch. */
@Serializable data class AddLogEntryRoute(val kind: EntryKind = EntryKind.WAGE)

fun NavController.navigateToLog() = navigate(LogRoute) { launchSingleTop = true }

fun NavController.navigateToAddLogEntry(kind: EntryKind) = navigate(AddLogEntryRoute(kind)) { launchSingleTop = true }

fun NavGraphBuilder.logScreens(navController: NavController) {
    composable<LogRoute> { LogDestination(onBack = navController::popBackStack, onAdd = { navController.navigate(AddLogEntryRoute()) }) }
    composable<AddLogEntryRoute> { AddLogEntryDestination(onDone = navController::popBackStack) }
}
