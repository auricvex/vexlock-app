package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** One step of the security checklist (screen 14). */
data class SecurityStep(
    val number: Int,
    val title: String,
    val subtitle: String,
    val done: Boolean,
    val actionLabel: String? = null,
)

/** Fake UI state for Secure My Vault (screen 14): 2 of 4 complete. */
data class SecurityChecklistUiState(
    val steps: List<SecurityStep> =
        listOf(
            SecurityStep(
                number = 1,
                title = "Strong master password",
                subtitle = "Set and verified",
                done = true,
            ),
            SecurityStep(
                number = 2,
                title = "Biometric unlock",
                subtitle = "Fingerprint enabled",
                done = true,
            ),
            SecurityStep(
                number = 3,
                title = "Save recovery code",
                subtitle = "Save words or encrypted QR",
                done = false,
                actionLabel = "Review",
            ),
            SecurityStep(
                number = 4,
                title = "Pair a second device",
                subtitle = "Optional backup if you lose this phone",
                done = false,
                actionLabel = "Pair",
            ),
        ),
) {
    val completedCount: Int = steps.count { it.done }
}

/**
 * ViewModel for screen 14, Secure My Vault. Phase 2: hardcoded fake
 * state only — 2 of 4 steps complete in the demo.
 */
@HiltViewModel
class SecurityChecklistViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(SecurityChecklistUiState())
        val uiState: StateFlow<SecurityChecklistUiState> = _uiState.asStateFlow()
    }
