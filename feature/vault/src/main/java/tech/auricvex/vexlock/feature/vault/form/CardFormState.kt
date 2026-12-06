package tech.auricvex.vexlock.feature.vault.form

import tech.auricvex.vexlock.core.model.CardItem

/** Form fields shared by Add Card (screen 25) and Edit Card (screen 39). */
data class CardFormState(
    val title: String = "",
    val cardholderName: String = "",
    val cardNumber: String = "",
    val expiry: String = "",
    val cvv: String = "",
    val notes: String = "",
    val favourite: Boolean = false,
    val cvvVisible: Boolean = false,
)

/** One field of the card form, for the single onFieldChange event. */
enum class CardField {
    TITLE,
    CARDHOLDER_NAME,
    CARD_NUMBER,
    EXPIRY,
    CVV,
    NOTES,
}

/** Events the card form raises; implemented by the add and edit ViewModels. */
interface CardFormEvents {
    fun onFieldChange(
        field: CardField,
        value: String,
    )

    fun onToggleFavourite()

    fun onToggleCvvVisibility()
}

/** Returns a copy of this form state with one field replaced. */
fun CardFormState.copyField(
    field: CardField,
    value: String,
): CardFormState =
    when (field) {
        CardField.TITLE -> copy(title = value)
        CardField.CARDHOLDER_NAME -> copy(cardholderName = value)
        CardField.CARD_NUMBER -> copy(cardNumber = value)
        CardField.EXPIRY -> copy(expiry = value)
        CardField.CVV -> copy(cvv = value)
        CardField.NOTES -> copy(notes = value)
    }

/** Prefills the card form from a stored card item. */
fun CardItem.toCardFormState(): CardFormState =
    CardFormState(
        title = title,
        cardholderName = cardholderName,
        cardNumber = cardNumber,
        expiry = expiry,
        cvv = cvv,
        notes = notes,
        favourite = favourite,
    )
