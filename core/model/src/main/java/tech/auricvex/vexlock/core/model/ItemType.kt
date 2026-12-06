package tech.auricvex.vexlock.core.model

/** Item kinds in the vault (spec §3.3: `type` is one of login, card, secure_note). */
enum class ItemType(
    val serialName: String,
) {
    LOGIN("login"),
    CARD("card"),
    SECURE_NOTE("secure_note"),
}
