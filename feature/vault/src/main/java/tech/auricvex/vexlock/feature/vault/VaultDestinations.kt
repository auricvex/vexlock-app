package tech.auricvex.vexlock.feature.vault

/**
 * Vault routes (spec §6.4). The navigation wave wires these strings
 * into the NavHost; vault screens only ever receive them through
 * navigation callbacks and never build a NavHost themselves.
 */
object VaultDestinations {
    const val HOME: String = "home"
    const val ITEM_DETAIL: String = "item/{id}"
    const val ADD_LOGIN: String = "add/login"
    const val ADD_CARD: String = "add/card"
    const val ADD_NOTE: String = "add/note"
    const val SAVE_PASSKEY: String = "passkey/save"
    const val SAVE_PASSWORD: String = "password/save"
    const val EDIT_LOGIN: String = "edit/login/{id}"
    const val EDIT_CARD: String = "edit/card/{id}"
    const val EDIT_NOTE: String = "edit/note/{id}"

    /** Route to the password generator (screen 30, generator wave). */
    const val GENERATOR: String = "generator"

    /** Argument name for the `{id}` placeholder in the detail/edit routes. */
    const val ITEM_ID_ARG: String = "id"

    fun itemDetail(itemId: String): String = "item/$itemId"

    fun editLogin(itemId: String): String = "edit/login/$itemId"

    fun editCard(itemId: String): String = "edit/card/$itemId"

    fun editNote(itemId: String): String = "edit/note/$itemId"
}
