package tech.auricvex.vexlock.feature.vault.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import tech.auricvex.vexlock.core.ui.theme.VexLockShapes

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * One field in a grouped container (Stitch 25 / 39): a small
 * uppercase label above a filled input box — not a floating-label
 * outlined box with an in-field placeholder. [GroupedFieldStyle.placeholder]
 * renders only as faint hint text inside the box.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun GroupedField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    style: GroupedFieldStyle = GroupedFieldStyle(),
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = style.singleLine,
            minLines = style.minLines,
            visualTransformation = style.visualTransformation,
            keyboardOptions = style.keyboardOptions,
            trailingIcon = style.trailingIcon,
            placeholder =
                if (style.placeholder != null) {
                    { Text(style.placeholder) }
                } else {
                    null
                },
            textStyle =
                if (style.mono) {
                    VexLockMonoTypography.medium
                } else {
                    MaterialTheme.typography.bodyLarge
                },
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
        )
    }
}

/**
 * One grouped container for a set of [GroupedField]s (Stitch 25 / 39
 * card form): a single surface-container-low card with an
 * outline-variant border and 16dp padding.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun GroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = VexLockShapes.card,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

/**
 * Visual options for one [GroupedField]: hint text, mono text,
 * multi-line sizing, transformation, keyboard, and an optional
 * trailing icon. Bundled so [GroupedField] stays a short parameter
 * list.
 */
data class GroupedFieldStyle(
    val placeholder: String? = null,
    val mono: Boolean = false,
    val singleLine: Boolean = true,
    val minLines: Int = 1,
    val visualTransformation: VisualTransformation = VisualTransformation.None,
    val keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    val trailingIcon: (@Composable () -> Unit)? = null,
)
