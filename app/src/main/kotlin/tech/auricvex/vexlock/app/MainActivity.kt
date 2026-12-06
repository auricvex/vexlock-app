package tech.auricvex.vexlock.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Spec §6.3: block screenshots and recent-apps previews.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE,
        )
        setContent {
            MaterialTheme {
                VexLockPlaceholder()
            }
        }
    }
}

// Temporary placeholder until the NavHost lands in a later wave.
// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so this one is suppressed, not renamed.
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexLockPlaceholder() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text("VexLock", style = MaterialTheme.typography.headlineMedium)
    }
}
