package co.japl.android.myapplication.finanzas.navigation

import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavOptions
import androidx.navigation.ui.R as NavigationUiR

object TopLevelNavigation {

    private const val TAG = "TopLevelNavigation"

    fun navigate(navController: NavController, item: MenuItem): Boolean {
        if (item.itemId == 0) return false

        val builder = NavOptions.Builder()
            .setLaunchSingleTop(true)
            .setEnterAnim(NavigationUiR.anim.nav_default_enter_anim)
            .setExitAnim(NavigationUiR.anim.nav_default_exit_anim)
            .setPopEnterAnim(NavigationUiR.anim.nav_default_pop_enter_anim)
            .setPopExitAnim(NavigationUiR.anim.nav_default_pop_exit_anim)
            .setRestoreState(false)

        if (shouldPopUpToStart(item.order)) {
            builder.setPopUpTo(
                navController.graph.findStartDestination().id,
                inclusive = false,
                saveState = false
            )
        }

        return try {
            navController.navigate(item.itemId, null, builder.build())
            true
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "No se pudo navegar al destino ${item.itemId}: ${e.message}", e)
            false
        } catch (e: Exception) {
            Log.e(TAG, "Error navegando al destino ${item.itemId}", e)
            false
        }
    }

    fun shouldPopUpToStart(order: Int): Boolean =
        (order and Menu.CATEGORY_SECONDARY) == 0
}
