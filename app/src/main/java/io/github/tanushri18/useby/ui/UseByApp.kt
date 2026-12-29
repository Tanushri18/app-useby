package io.github.tanushri18.useby.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.tanushri18.useby.R
import io.github.tanushri18.useby.data.ItemStatus
import io.github.tanushri18.useby.ui.details.ItemScreen
import io.github.tanushri18.useby.ui.details.ProductScreen
import io.github.tanushri18.useby.ui.edit.EditItemScreen
import io.github.tanushri18.useby.ui.insights.InsightsScreen
import io.github.tanushri18.useby.ui.pantry.PantryScreen
import io.github.tanushri18.useby.ui.pantry.PantryViewModel
import io.github.tanushri18.useby.ui.scan.ScanScreen
import io.github.tanushri18.useby.ui.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable data object PantryRoute
@Serializable data object InsightsRoute
@Serializable data object SettingsRoute
@Serializable data object ScanRoute
@Serializable data class ProductRoute(val barcode: String)
@Serializable data class ItemRoute(val id: Long)

/** [itemId] is 0 for a new item. */
@Serializable data class EditRoute(val itemId: Long = 0, val barcode: String? = null)

private enum class Tab(val route: Any, val icon: Int, val label: Int) {
    PANTRY(PantryRoute, R.drawable.ic_pantry, R.string.pantry_title),
    INSIGHTS(InsightsRoute, R.drawable.ic_insights, R.string.insights_title),
    SETTINGS(SettingsRoute, R.drawable.ic_settings, R.string.settings_title),
}

// Handed back from the item screen so the pantry can offer Undo.
private const val FINISHED_ID = "finishedId"
private const val FINISHED_NAME = "finishedName"
private const val FINISHED_USED = "finishedUsed"

@Composable
fun UseByApp() {
    val navController = rememberNavController()
    val current by navController.currentBackStackEntryAsState()
    val currentTab = Tab.entries.firstOrNull { current?.destination?.hasRoute(it.route::class) == true }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = { if (currentTab != null) TabBar(currentTab, navController) },
    ) { innerPadding ->
        Box {
            NavHost(
                navController = navController,
                startDestination = PantryRoute,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            ) {
                composable<PantryRoute> { entry ->
                    Pantry(
                        savedState = entry.savedStateHandle,
                        onOpenItem = { entry.ifCurrent(navController) { navController.navigate(ItemRoute(it)) } },
                        onScan = { entry.ifCurrent(navController) { navController.navigate(ScanRoute) } },
                    )
                }
                composable<InsightsRoute> { InsightsScreen() }
                composable<SettingsRoute> { SettingsScreen() }
                composable<ScanRoute> { entry ->
                    ScanScreen(
                        onClose = { entry.ifCurrent(navController) { navController.popBackStack() } },
                        onBarcode = { entry.ifCurrent(navController) { navController.navigate(ProductRoute(it)) } },
                        onAddByHand = { entry.ifCurrent(navController) { navController.navigate(EditRoute()) } },
                    )
                }
                composable<ProductRoute> { entry ->
                    ProductScreen(
                        onBack = { entry.ifCurrent(navController) { navController.popBackStack() } },
                        onAdd = { entry.ifCurrent(navController) { navController.navigate(EditRoute(barcode = it)) } },
                    )
                }
                composable<ItemRoute> { entry ->
                    val id = entry.toRoute<ItemRoute>().id
                    ItemScreen(
                        onBack = { entry.ifCurrent(navController) { navController.popBackStack() } },
                        onEdit = { entry.ifCurrent(navController) { navController.navigate(EditRoute(itemId = id)) } },
                        onFinished = { status, name ->
                            navController.previousBackStackEntry?.savedStateHandle?.apply {
                                set(FINISHED_NAME, name)
                                set(FINISHED_USED, status == ItemStatus.USED)
                                set(FINISHED_ID, id)
                            }
                            navController.popBackStack(PantryRoute, inclusive = false)
                        },
                    )
                }
                composable<EditRoute> { entry ->
                    val isNew = entry.toRoute<EditRoute>().itemId == 0L
                    fun toPantry() = navController.popBackStack(PantryRoute, inclusive = false)
                    EditItemScreen(
                        onBack = { entry.ifCurrent(navController) { navController.popBackStack() } },
                        onSaved = { if (isNew) toPantry() else navController.popBackStack() },
                        onDeleted = { toPantry() },
                    )
                }
            }
            // Keeps the clock readable when a page scrolls underneath it.
            if (current?.destination?.hasRoute<ScanRoute>() == false) {
                Spacer(
                    Modifier
                        .fillMaxWidth()
                        .windowInsetsTopHeight(WindowInsets.statusBars)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                )
            }
        }
    }
}

/** Ignores a second tap that lands while the first one is already changing screens. */
private fun NavBackStackEntry.ifCurrent(navController: NavHostController, action: () -> Unit) {
    if (navController.currentBackStackEntry?.id == id) action()
}

@Composable
private fun TabBar(currentTab: Tab, navController: NavHostController) {
    NavigationBar {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == currentTab,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
                // The default is the secondary colour, which is the pale ticket yellow here.
                colors = NavigationBarItemDefaults.colors(selectedTextColor = MaterialTheme.colorScheme.onSurface),
            )
        }
    }
}

@Composable
private fun Pantry(
    savedState: SavedStateHandle,
    onOpenItem: (Long) -> Unit,
    onScan: () -> Unit,
    viewModel: PantryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val finishedId by savedState.getStateFlow(FINISHED_ID, 0L).collectAsStateWithLifecycle()
    if (finishedId != 0L) {
        val message = stringResource(
            if (savedState.get<Boolean>(FINISHED_USED) == true) R.string.marked_used else R.string.marked_wasted,
            savedState.get<String>(FINISHED_NAME).orEmpty(),
        )
        val undo = stringResource(R.string.undo)
        LaunchedEffect(finishedId) {
            try {
                val result = snackbar.showSnackbar(message, undo, duration = SnackbarDuration.Long)
                if (result == SnackbarResult.ActionPerformed) viewModel.putBack(finishedId)
            } finally {
                // Also when leaving the screen, so the message doesn't come back later.
                savedState[FINISHED_ID] = 0L
            }
        }
    }
    PantryScreen(
        state = state,
        snackbar = snackbar,
        onSearch = viewModel::search,
        onShowLocation = viewModel::show,
        onOpenItem = onOpenItem,
        onScan = onScan,
    )
}
