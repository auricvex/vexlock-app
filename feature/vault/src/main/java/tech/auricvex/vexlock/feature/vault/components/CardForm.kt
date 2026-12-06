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
        CardDetailsGroup(formState = formState, events = events)
        SectionHeader(text = "Notes")
        CardNotesGroup(formState = formState, events = events)
    }
}

/** Title, cardholder, number, and the Expiry / CVV row. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun CardDetailsGroup(
    formState: CardFormState,
    events: CardFormEvents,
) {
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
            style = GroupedFieldStyle(mono = true),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GroupedField(
                label = "Expiry",
                value = formState.expiry,
                onValueChange = { events.onFieldChange(CardField.EXPIRY, it) },
                modifier = Modifier.weight(1f),
                style = GroupedFieldStyle(mono = true),
            )
            CvvGroupedField(
                formState = formState,
                events = events,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** CVV with its visibility toggle. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun CvvGroupedField(
    formState: CardFormState,
    events: CardFormEvents,
    modifier: Modifier = Modifier,
) {
    GroupedField(
        label = "CVV",
        value = formState.cvv,
        onValueChange = { events.onFieldChange(CardField.CVV, it) },
        modifier = modifier,
        style =
            GroupedFieldStyle(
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
            ),
    )
}

/** Notes group with the design placeholder. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun CardNotesGroup(
    formState: CardFormState,
    events: CardFormEvents,
) {
    GroupedCard {
        GroupedField(
            label = "Notes",
            value = formState.notes,
            onValueChange = { events.onFieldChange(CardField.NOTES, it) },
            style =
                GroupedFieldStyle(
                    placeholder = "Billing ZIP, travel notice, or card nickname…",
                    singleLine = false,
                    minLines = 3,
                ),
        )
    }
}
