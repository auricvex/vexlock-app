package tech.auricvex.vexlock.feature.vault.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.feature.vault.form.CardField
import tech.auricvex.vexlock.feature.vault.form.CardFormEvents
import tech.auricvex.vexlock.feature.vault.form.CardFormState

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * The card form shared by Add Card (screen 25) and Edit Card (screen
 * 39): grouped containers with small uppercase labels above each
 * input (Stitch 25 / 39) — "Card details", then a separate "Notes"
 * group. Expiry and CVV sit side by side.
 */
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
        GroupedCard {
            GroupedField(
                label = "Title",
                value = formState.title,
                onValueChange = { events.onFieldChange(CardField.TITLE, it) },
            )
            GroupedField(
                label = "Cardholder name",
                value = formState.cardholderName,
                onValueChange = { events.onFieldChange(CardField.CARDHOLDER_NAME, it) },
            )
            GroupedField(
                label = "Card number",
                value = formState.cardNumber,
                onValueChange = { events.onFieldChange(CardField.CARD_NUMBER, it) },
                mono = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupedField(
                    label = "Expiry",
                    value = formState.expiry,
                    onValueChange = { events.onFieldChange(CardField.EXPIRY, it) },
                    mono = true,
                    modifier = Modifier.weight(1f),
                )
                GroupedField(
                    label = "CVV",
                    value = formState.cvv,
                    onValueChange = { events.onFieldChange(CardField.CVV, it) },
                    mono = true,
                    visualTransformation =
                        if (formState.cvvVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    trailingIcon = {
                        IconButton(onClick = events::onToggleCvvVisibility) {
                            Icon(
                                imageVector =
                                    if (formState.cvvVisible) {
                                        Icons.Filled.Visibility
                                    } else {
                                        Icons.Filled.VisibilityOff
                                    },
                                contentDescription =
                                    if (formState.cvvVisible) {
                                        "Hide CVV"
                                    } else {
                                        "Show CVV"
                                    },
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        SectionHeader(text = "Notes")
        GroupedCard {
            GroupedField(
                label = "Notes",
                value = formState.notes,
                onValueChange = { events.onFieldChange(CardField.NOTES, it) },
                placeholder = "Billing ZIP, travel notice, or card nickname…",
                singleLine = false,
                minLines = 3,
            )
        }
    }
}
