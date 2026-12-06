package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.ui.components.VexDestructiveButton
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Screen 34 — Pairing Approval (spec §6.4, route `pairing/approve`).
 * Approver side: short code + fingerprint, Approve/Reject, pending list.
 *
 * Notification entry path (spec §6.4): tapping a pairing notification
 * opens Unlock, then this screen. That flow is stubbed here — the
 * notification handler (Phase 4) calls [PairingApprovalViewModel
 * .onNotificationTapped], which raises [PairingApprovalUiState
 * .notificationEntryPending]; the screen then offers "Open unlock"
 * and clears the flag once the user goes there.
 */
data class PairingApprovalUiState(
    val pendingRequests: List<PendingPairingRequest> = AuthDemoData.pendingPairingRequests,
    val selectedPairingCode: String = AuthDemoData.DEMO_PAIRING_CODE,
    val approved: Boolean = false,
    val rejected: Boolean = false,
    val notificationEntryPending: Boolean = false,
) {
    val selectedRequest: PendingPairingRequest
        get() =
            pendingRequests.firstOrNull { it.pairingCode == selectedPairingCode }
                ?: pendingRequests.first()
}

@HiltViewModel
class PairingApprovalViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(PairingApprovalUiState())
        val uiState: StateFlow<PairingApprovalUiState> = _uiState.asStateFlow()

        fun onSelectRequest(pairingCode: String) {
            _uiState.update { it.copy(selectedPairingCode = pairingCode) }
        }

        fun onApproveClicked() {
            _uiState.update { it.copy(approved = true, rejected = false) }
        }

        fun onRejectClicked() {
            _uiState.update { it.copy(rejected = true, approved = false) }
        }

        /** Stub entry path for a pairing notification tap (see class doc). */
        fun onNotificationTapped() {
            _uiState.update { it.copy(notificationEntryPending = true) }
        }

        fun onNotificationEntryHandled() {
            _uiState.update { it.copy(notificationEntryPending = false) }
        }
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun PairingApprovalScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PairingApprovalViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    VexLockScaffold(
        title = "Approve device",
        modifier = modifier,
        onNavigateUp = onNavigateUp,
    ) {
        Text(
            text = "Confirm this new phone",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text =
                "Check that the pairing code matches what’s shown on " +
                    "your other device before approving.",
            style = MaterialTheme.typography.bodyLarge,
        )
        SelectedDeviceCard(request = uiState.selectedRequest)
        ApprovalActions(
            uiState = uiState,
            viewModel = viewModel,
            onNavigate = onNavigate,
        )
        PendingRequestsList(
            requests = uiState.pendingRequests,
            selectedPairingCode = uiState.selectedPairingCode,
            onSelectRequest = viewModel::onSelectRequest,
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun ApprovalActions(
    uiState: PairingApprovalUiState,
    viewModel: PairingApprovalViewModel,
    onNavigate: (String) -> Unit,
) {
    if (uiState.notificationEntryPending) {
        Text(
            text =
                "Opened from a pairing notification — unlock first, " +
                    "then approve here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        TextButton(
            onClick = {
                viewModel.onNotificationEntryHandled()
                onNavigate(AuthDestinations.UNLOCK)
            },
            modifier = Modifier.height(48.dp),
        ) {
            Text(text = "Open unlock")
        }
    }
    if (uiState.approved) {
        Text(
            text = "Device approved",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    if (uiState.rejected) {
        Text(
            text = "Device rejected",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
    VexPrimaryButton(
        text = "Approve",
        onClick = viewModel::onApproveClicked,
        modifier = Modifier.fillMaxWidth(),
        enabled = !uiState.approved,
    )
    VexDestructiveButton(
        text = "Reject",
        onClick = viewModel::onRejectClicked,
        modifier = Modifier.fillMaxWidth(),
        enabled = !uiState.rejected,
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun SelectedDeviceCard(request: PendingPairingRequest) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Smartphone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = request.deviceName, style = MaterialTheme.typography.titleMedium)
                    val detail =
                        if (request.deviceModel != null) {
                            "${request.deviceModel} · ${request.requestedDescription}"
                        } else {
                            request.requestedDescription
                        }
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Pairing code", style = MaterialTheme.typography.labelMedium)
            Text(
                text = request.pairingCode,
                style = VexLockMonoTypography.code,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Device fingerprint", style = MaterialTheme.typography.labelMedium)
            Text(
                text = AuthDemoData.DEMO_DEVICE_FINGERPRINT,
                style = VexLockMonoTypography.medium,
            )
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun PendingRequestsList(
    requests: List<PendingPairingRequest>,
    selectedPairingCode: String,
    onSelectRequest: (String) -> Unit,
) {
    Text(
        text = "Pending devices (${requests.size})",
        style = MaterialTheme.typography.titleMedium,
    )
    requests.forEach { request ->
        PendingRequestRow(
            request = request,
            selected = request.pairingCode == selectedPairingCode,
            onSelectRequest = onSelectRequest,
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun PendingRequestRow(
    request: PendingPairingRequest,
    selected: Boolean,
    onSelectRequest: (String) -> Unit,
) {
    val icon: ImageVector =
        if (request.deviceName.contains("iPad")) {
            Icons.Filled.TabletMac
        } else {
            Icons.Filled.Smartphone
        }
    val status = if (selected) "Selected" else request.requestedDescription
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onSelectRequest(request.pairingCode) },
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = request.deviceName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${request.pairingCode} · $status",
                    style = VexLockMonoTypography.medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "Pending",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
