package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import kotlin.random.Random

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Password field with a visibility toggle, mono text, 48dp+ tall. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean = false,
    onToggleVisibility: () -> Unit = {},
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        textStyle = VexLockMonoTypography.medium,
        visualTransformation =
            if (visible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector =
                        if (visible) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                    contentDescription =
                        if (visible) {
                            "Hide password"
                        } else {
                            "Show password"
                        },
                )
            }
        },
        singleLine = true,
    )
}

/** Numbered 01–24 recovery word grid, two columns, mono words. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun RecoveryWordGrid(
    words: List<Pair<Int, String>>,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            words.chunked(2).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { (number, word) ->
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "%02d".format(number),
                                style = VexLockMonoTypography.medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = word, style = VexLockMonoTypography.medium)
                        }
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/** 24 single-word inputs for entering a recovery code, two per row. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun RecoveryWordInputs(
    words: List<String>,
    onWordChange: (Int, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        words.chunked(2).forEachIndexed { rowIndex, row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEachIndexed { columnIndex, word ->
                    val index = rowIndex * 2 + columnIndex
                    OutlinedTextField(
                        value = word,
                        onValueChange = { onWordChange(index, it) },
                        label = { Text("%02d".format(index + 1)) },
                        modifier =
                            Modifier
                                .weight(1f)
                                .padding(end = if (columnIndex == 0) 6.dp else 0.dp),
                        textStyle = VexLockMonoTypography.medium,
                        singleLine = true,
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * Fake QR placeholder for screen 11. Phase 2 has no QR encoder; this
 * draws a deterministic 21x21 module grid seeded by the pairing code
 * (with QR-style finder squares in three corners) so the layout reads
 * as a QR code. A real encoder lands with the pairing flow in Phase 4.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun FakeQrCode(
    code: String,
    modifier: Modifier = Modifier,
) {
    val cells =
        remember(code) {
            val random = Random(code.hashCode())
            val grid = Array(21) { BooleanArray(21) { random.nextBoolean() } }
            listOf(0 to 0, 14 to 0, 0 to 14).forEach { (startX, startY) ->
                for (x in 0..6) {
                    for (y in 0..6) {
                        val border = x == 0 || x == 6 || y == 0 || y == 6
                        val centre = x in 2..4 && y in 2..4
                        grid[startY + y][startX + x] = border || centre
                    }
                }
            }
            grid
        }
    Box(
        modifier =
            modifier
                .background(Color.White, RoundedCornerShape(16.dp))
                .padding(16.dp)
                .semantics { contentDescription = "Pairing QR code" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(192.dp)) {
            val cell = size.width / 21f
            for (y in 0..20) {
                for (x in 0..20) {
                    if (cells[y][x]) {
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(x * cell, y * cell),
                            size = Size(cell, cell),
                        )
                    }
                }
            }
        }
    }
}

/** Tappable option card with an icon, title, subtitle and chevron. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun AuthOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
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
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
