package tech.auricvex.vexlock.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import tech.auricvex.vexlock.core.ui.theme.VexLockTheme

/**
 * The single activity. Phase 2: hosts the [VexLockNavHost] over all
 * 42 spec screens; every screen is fake data, no vault is opened.
 *
 * Start destination: First Launch, unless the launch intent carries
 * the optional `"vexlock.destination"` extra — the notification-tap
 * stub (see [NavEdges.startDestinationFor]): a pairing / conflict /
 * revoke notification starts at Unlock, and Phase 4 navigates on to
 * the notification's target after unlock. No notification handling
 * is built in Phase 2.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Spec §6.3: block screenshots and recent-apps previews.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE,
        )
        val startDestination =
            NavEdges.startDestinationFor(intent.getStringExtra(EXTRA_DESTINATION))
        setContent {
            VexLockTheme {
                val navController = rememberNavController()
                VexLockNavHost(
                    navController = navController,
                    startDestination = startDestination,
                )
            }
        }
    }

    companion object {
        /** Optional launch-intent extra: "pairing" | "conflict" | "revoke". */
        const val EXTRA_DESTINATION: String = "vexlock.destination"
    }
}
