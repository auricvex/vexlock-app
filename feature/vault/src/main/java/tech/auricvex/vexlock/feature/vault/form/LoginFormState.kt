package tech.auricvex.vexlock.feature.vault.form

import tech.auricvex.vexlock.core.model.LoginItem

/** Form fields shared by Add Login (screen 07) and Edit Login (screen 38). */
data class LoginFormState(
    val title: String = "",
    val username: String = "",
    val password: String = "",
    val website: String = "",
    val notes: String = "",
    val totpSetupKey: String = "",
    val favourite: Boolean = false,
    val passwordVisible: Boolean = false,
    val showTotpManualEntry: Boolean = false,
    val totpAdded: Boolean = false,
)

/** One field of the login form, for the single onFieldChange event. */
enum class LoginField {
    TITLE,
    USERNAME,
    PASSWORD,
    WEBSITE,
    NOTES,
    TOTP_SETUP_KEY,
}

/** Events the login form raises; implemented by the add and edit ViewModels. */
interface LoginFormEvents {
    fun onFieldChange(
        field: LoginField,
        value: String,
    )

    fun onToggleFavourite()

    fun onTogglePasswordVisibility()

    fun onToggleTotpManualEntry()

    fun onScanQrCode()

    fun onAddTotp()
}

/** Returns a copy of this form state with one field replaced. */
fun LoginFormState.copyField(
    field: LoginField,
    value: String,
): LoginFormState =
    when (field) {
        LoginField.TITLE -> copy(title = value)
        LoginField.USERNAME -> copy(username = value)
        LoginField.PASSWORD -> copy(password = value)
        LoginField.WEBSITE -> copy(website = value)
        LoginField.NOTES -> copy(notes = value)
        LoginField.TOTP_SETUP_KEY -> copy(totpSetupKey = value)
    }

/** Prefills the login form from a stored login item. */
fun LoginItem.toLoginFormState(): LoginFormState =
    LoginFormState(
        title = title,
        username = username,
        password = password,
        website = url,
        notes = notes,
        totpSetupKey = totpSecret.orEmpty(),
        favourite = favourite,
        totpAdded = totpSecret != null,
    )
