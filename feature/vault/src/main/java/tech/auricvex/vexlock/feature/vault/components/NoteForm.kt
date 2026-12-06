package tech.auricvex.vexlock.feature.vault.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.feature.vault.form.NoteField
import tech.auricvex.vexlock.feature.vault.form.NoteFormEvents
import tech.auricvex.vexlock.feature.vault.form.NoteFormState

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** The secure note form shared by Add Secure Note (26) and Edit Secure Note (40). */
@Suppress("ktlint:standard:function-naming")
@Composable
fun NoteFormContent(
    formState: NoteFormState,
    events: NoteFormEvents,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        VaultTextField(
            label = "Title",
            value = formState.title,
            onValueChange = { events.onFieldChange(NoteField.TITLE, it) },
        )
        VaultTextField(
            label = "Note body",
            value = formState.body,
            onValueChange = { events.onFieldChange(NoteField.BODY, it) },
            modifier = Modifier.heightIn(min = 160.dp),
            style = VaultFieldStyle.MULTI_LINE,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Encrypted in your vault and synced across your trusted devices.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
