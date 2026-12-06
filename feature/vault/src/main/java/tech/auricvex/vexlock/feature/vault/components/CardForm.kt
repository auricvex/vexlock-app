package tech.auricvex.vexlock.feature.vault.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.feature.vault.form.CardField
import tech.auricvex.vexlock.feature.vault.form.CardFormEvents
import tech.auricvex.vexlock.feature.vault.form.CardFormState

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** The card form shared by Add Card (screen 25) and Edit Card (screen 39). */
@Suppress("ktlint:standard:function-naming")
@Composable
fun CardFormContent(
    formState: CardFormState,
    events: CardFormEvents,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(text = "Card details")
        VaultTextField(
            label = "Title",
            value = formState.title,
            onValueChange = { events.onFieldChange(CardField.TITLE, it) },
        )
        VaultTextField(
            label = "Cardholder name",
            value = formState.cardholderName,
            onValueChange = { events.onFieldChange(CardField.CARDHOLDER_NAME, it) },
        )
        VaultTextField(
            label = "Card number",
            value = formState.cardNumber,
            onValueChange = { events.onFieldChange(CardField.CARD_NUMBER, it) },
            style = VaultFieldStyle.MONO,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VaultTextField(
                label = "Expiry",
                value = formState.expiry,
                onValueChange = { events.onFieldChange(CardField.EXPIRY, it) },
                modifier = Modifier.weight(1f),
            )
            Box(modifier = Modifier.weight(1f)) {
                PasswordField(
                    label = "CVV",
                    value = formState.cvv,
                    onValueChange = { events.onFieldChange(CardField.CVV, it) },
                    visible = formState.cvvVisible,
                    onToggleVisibility = events::onToggleCvvVisibility,
                )
            }
        }
        VaultTextField(
            label = "Notes",
            value = formState.notes,
            onValueChange = { events.onFieldChange(CardField.NOTES, it) },
            style = VaultFieldStyle.MULTI_LINE,
        )
    }
}
