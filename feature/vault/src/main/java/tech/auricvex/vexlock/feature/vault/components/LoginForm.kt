package tech.auricvex.vexlock.feature.vault.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.feature.vault.form.LoginField
import tech.auricvex.vexlock.feature.vault.form.LoginFormEvents
import tech.auricvex.vexlock.feature.vault.form.LoginFormState

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * The login form shared by Add Login (screen 07) and Edit Login
 * (screen 38). `onOpenGenerator` opens the password generator
 * (screen 30); the generator wave owns that route.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun LoginFormContent(
    formState: LoginFormState,
    events: LoginFormEvents,
    onOpenGenerator: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(text = "Login details")
        VaultTextField(
            label = "Name",
            value = formState.title,
            onValueChange = { events.onFieldChange(LoginField.TITLE, it) },
        )
        VaultTextField(
            label = "Username",
            value = formState.username,
            onValueChange = { events.onFieldChange(LoginField.USERNAME, it) },
        )
        PasswordFormRow(
            formState = formState,
            events = events,
            onOpenGenerator = onOpenGenerator,
        )
        VaultTextField(
            label = "Website",
            value = formState.website,
            onValueChange = { events.onFieldChange(LoginField.WEBSITE, it) },
        )
        SectionHeader(text = "Security & notes")
        Text(
            text = "Two-factor (2FA)",
            style = MaterialTheme.typography.titleMedium,
        )
        TotpFormSection(
            formState = formState,
            events = events,
        )
        VaultTextField(
            label = "Notes",
            value = formState.notes,
            onValueChange = { events.onFieldChange(LoginField.NOTES, it) },
            style = VaultFieldStyle.MULTI_LINE,
        )
    }
}

/** QR scan, manual base32 entry, and "Add 2FA" for the login form. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun TotpFormSection(
    formState: LoginFormState,
    events: LoginFormEvents,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = events::onScanQrCode) {
            Icon(
                imageVector = Icons.Filled.QrCodeScanner,
                contentDescription = null,
            )
            Text(text = "Scan QR code")
        }
        TextButton(onClick = events::onToggleTotpManualEntry) {
            Text(text = "Enter setup key by hand")
        }
        if (formState.showTotpManualEntry) {
            VaultTextField(
                label = "Setup key (base32)",
                value = formState.totpSetupKey,
                onValueChange = { events.onFieldChange(LoginField.TOTP_SETUP_KEY, it) },
                style = VaultFieldStyle.MONO,
            )
            VexPrimaryButton(
                text = "Add 2FA",
                onClick = events::onAddTotp,
                enabled = formState.totpSetupKey.isNotBlank(),
            )
        }
        if (formState.totpAdded) {
            Text(
                text = "2FA added",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

/** Password field with the generator icon and the "Strong" label. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun PasswordFormRow(
    formState: LoginFormState,
    events: LoginFormEvents,
    onOpenGenerator: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                PasswordField(
                    label = "Password",
                    value = formState.password,
                    onValueChange = { events.onFieldChange(LoginField.PASSWORD, it) },
                    visible = formState.passwordVisible,
                    onToggleVisibility = events::onTogglePasswordVisibility,
                )
            }
            IconButton(
                onClick = onOpenGenerator,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Casino,
                    contentDescription = "Open password generator",
                )
            }
        }
        if (formState.password.isNotBlank()) {
            Text(
                text = "Strong",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}
