package tech.auricvex.vexlock.feature.vault.form

import tech.auricvex.vexlock.core.model.SecureNoteItem

/** Form fields shared by Add Secure Note (screen 26) and Edit Secure Note (screen 40). */
data class NoteFormState(
    val title: String = "",
    val body: String = "",
    val favourite: Boolean = false,
)

/** One field of the secure note form, for the single onFieldChange event. */
enum class NoteField {
    TITLE,
    BODY,
}

/** Events the secure note form raises; implemented by the add and edit ViewModels. */
interface NoteFormEvents {
    fun onFieldChange(
        field: NoteField,
        value: String,
    )

    fun onToggleFavourite()
}

/** Returns a copy of this form state with one field replaced. */
fun NoteFormState.copyField(
    field: NoteField,
    value: String,
): NoteFormState =
    when (field) {
        NoteField.TITLE -> copy(title = value)
        NoteField.BODY -> copy(body = value)
    }

/** Prefills the secure note form from a stored note item. */
fun SecureNoteItem.toNoteFormState(): NoteFormState =
    NoteFormState(
        title = title,
        body = body,
        favourite = favourite,
    )
