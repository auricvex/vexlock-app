package tech.auricvex.vexlock.app

import tech.auricvex.vexlock.feature.auth.AuthDestinations
import tech.auricvex.vexlock.feature.generator.GeneratorDestinations
import tech.auricvex.vexlock.feature.settings.SettingsDestinations
import tech.auricvex.vexlock.feature.vault.VaultDestinations

/**
 * The navigation source of truth (spec §6.4, Phase 2 wave 6).
 *
 * [ALL_DESTINATIONS] is the 41 destination route patterns — one per
 * spec route, built from the four feature modules' `*Destinations`
 * objects (never re-typed here). The 42 screens map onto them with
 * one sharing: screen 02 (Vault Home) and screen 06 (Empty Vault)
 * are both the `home` destination, the empty state of the home
 * screen, so [SCREEN_COUNT] is 42 while the destination count is 41.
 *
 * [EDGES] is the in-app forward-navigation map: for every
 * destination, the destinations its screen links to through
 * `onNavigate` (including the back handlers that navigate forward
 * to a route instead of popping). A destination absent from [EDGES]
 * is a leaf — every destination is a key, so a missing key is a
 * mistake, not a leaf. The NavHost wires every screen's `onNavigate`
 * through [validated], which rejects any route that is not a known
 * destination, so the app and this map cannot drift.
 *
 * [ENTRY_EDGES] are the routes entered from outside in-app
 * navigation, always via Unlock first (spec §6.4: every screen is
 * reachable from another screen or a notification tap): a pairing /
 * conflict / revoke notification opens Unlock and then its target,
 * the Credential Provider entry opens Save Password, and a changed
 * biometric set is detected at unlock. [NOTIFICATION_TARGETS] is
 * the notification-tap stub MainActivity reads; Phase 4 consumes it
 * after unlock (see [startDestinationFor]).
 *
 * This file is pure Kotlin (no Android / Compose imports) so the
 * unit test [tech.auricvex.vexlock.app.NavigationReachabilityTest]
 * can load it on the JVM.
 */
object NavEdges {
    /** The 42 spec screens (screen 06 shares the `home` destination). */
    const val SCREEN_COUNT: Int = 42

    /** All 41 destination route patterns, from the modules' own objects. */
    val ALL_DESTINATIONS: Set<String> =
        setOf(
            // Auth: screens 01, 04, 05, 10, 11, 12, 13, 20, 24, 34, 41, 42.
            AuthDestinations.UNLOCK,
            AuthDestinations.FIRST_LAUNCH,
            AuthDestinations.SETUP_RECOVERY_CODE,
            AuthDestinations.RESTORE_RECOVERY_CODE,
            AuthDestinations.PAIRING_QR,
            AuthDestinations.RESTORE_SET_PASSWORD,
            AuthDestinations.RESTORE_LOST_PHONE,
            AuthDestinations.REVOKED,
            AuthDestinations.SETUP_MASTER_PASSWORD,
            AuthDestinations.PAIRING_APPROVE,
            AuthDestinations.BIOMETRIC_CHANGED,
            AuthDestinations.RESTORE_SIGN_OUT_OLD_DEVICE,
            // Vault: screens 02/06, 03, 07, 25, 26, 27, 36, 38, 39, 40.
            VaultDestinations.HOME,
            VaultDestinations.ITEM_DETAIL,
            VaultDestinations.ADD_LOGIN,
            VaultDestinations.ADD_CARD,
            VaultDestinations.ADD_NOTE,
            VaultDestinations.SAVE_PASSKEY,
            VaultDestinations.SAVE_PASSWORD,
            VaultDestinations.EDIT_LOGIN,
            VaultDestinations.EDIT_CARD,
            VaultDestinations.EDIT_NOTE,
            // Generator: screen 30.
            GeneratorDestinations.GENERATOR,
            // Settings: screens 08, 09, 14, 15, 16, 17, 18, 19, 21, 22, 23,
            // 28, 29, 31, 32, 33, 35, 37.
            SettingsDestinations.SETTINGS,
            SettingsDestinations.AUTOFILL,
            SettingsDestinations.SECURITY_CHECKLIST,
            SettingsDestinations.CHANGE_PASSWORD,
            SettingsDestinations.ROTATE_RECOVERY_CODE,
            SettingsDestinations.SHOW_RECOVERY_CODE,
            SettingsDestinations.ENCRYPTED_QR,
            SettingsDestinations.DEVICES,
            SettingsDestinations.ROTATE_VAULT_KEY,
            SettingsDestinations.ROTATE_VAULT_KEY_CODE_CHOICE,
            SettingsDestinations.ROTATE_VAULT_KEY_DONE,
            SettingsDestinations.EXPORT_IMPORT,
            SettingsDestinations.CSV_IMPORT,
            SettingsDestinations.SYNC_CONFLICT,
            SettingsDestinations.APPEARANCE,
            SettingsDestinations.SYNC_CONFLICT_MERGE,
            SettingsDestinations.IMPORT_EXPORT_FILE,
            SettingsDestinations.RENAME_DEVICE,
        )

    /**
     * In-app forward edges, derived from each screen's `onNavigate`
     * calls. Screen 42 (`restore/sign-out-old-device`) appears only
     * under screen 12 (`restore/set-password`) — nowhere else.
     */
    val EDGES: Map<String, Set<String>> =
        mapOf(
            AuthDestinations.FIRST_LAUNCH to
                setOf(
                    AuthDestinations.SETUP_MASTER_PASSWORD,
                    AuthDestinations.RESTORE_RECOVERY_CODE,
                    AuthDestinations.PAIRING_QR,
                ),
            AuthDestinations.UNLOCK to
                setOf(
                    VaultDestinations.HOME,
                    AuthDestinations.RESTORE_RECOVERY_CODE,
                    AuthDestinations.FIRST_LAUNCH,
                ),
            AuthDestinations.SETUP_MASTER_PASSWORD to
                setOf(
                    AuthDestinations.SETUP_RECOVERY_CODE,
                    AuthDestinations.FIRST_LAUNCH,
                ),
            AuthDestinations.SETUP_RECOVERY_CODE to
                setOf(
                    VaultDestinations.HOME,
                    AuthDestinations.SETUP_MASTER_PASSWORD,
                ),
            AuthDestinations.RESTORE_RECOVERY_CODE to
                setOf(
                    AuthDestinations.RESTORE_SET_PASSWORD,
                    AuthDestinations.PAIRING_QR,
                    AuthDestinations.FIRST_LAUNCH,
                ),
            AuthDestinations.PAIRING_QR to
                setOf(
                    AuthDestinations.RESTORE_LOST_PHONE,
                    AuthDestinations.FIRST_LAUNCH,
                ),
            AuthDestinations.RESTORE_LOST_PHONE to
                setOf(
                    AuthDestinations.RESTORE_RECOVERY_CODE,
                    AuthDestinations.PAIRING_QR,
                    AuthDestinations.SETUP_MASTER_PASSWORD,
                ),
            AuthDestinations.RESTORE_SET_PASSWORD to
                setOf(
                    AuthDestinations.RESTORE_SIGN_OUT_OLD_DEVICE,
                    AuthDestinations.RESTORE_RECOVERY_CODE,
                ),
            AuthDestinations.RESTORE_SIGN_OUT_OLD_DEVICE to
                setOf(
                    VaultDestinations.HOME,
                    AuthDestinations.RESTORE_SET_PASSWORD,
                ),
            AuthDestinations.REVOKED to
                setOf(
                    AuthDestinations.RESTORE_RECOVERY_CODE,
                    AuthDestinations.SETUP_MASTER_PASSWORD,
                ),
            AuthDestinations.PAIRING_APPROVE to setOf(AuthDestinations.UNLOCK),
            AuthDestinations.BIOMETRIC_CHANGED to setOf(VaultDestinations.HOME),
            VaultDestinations.HOME to
                setOf(
                    SettingsDestinations.SETTINGS,
                    SettingsDestinations.AUTOFILL,
                    VaultDestinations.ADD_LOGIN,
                    VaultDestinations.ITEM_DETAIL,
                    VaultDestinations.ADD_CARD,
                    VaultDestinations.ADD_NOTE,
                    VaultDestinations.SAVE_PASSKEY,
                ),
            VaultDestinations.ITEM_DETAIL to
                setOf(
                    VaultDestinations.EDIT_LOGIN,
                    VaultDestinations.EDIT_CARD,
                    VaultDestinations.EDIT_NOTE,
                    // Rebuild R1: the pill nav links detail to Vault
                    // and Settings; the old gear-only top bar did not.
                    VaultDestinations.HOME,
                    SettingsDestinations.SETTINGS,
                ),
            VaultDestinations.ADD_LOGIN to setOf(GeneratorDestinations.GENERATOR),
            VaultDestinations.ADD_CARD to emptySet(),
            VaultDestinations.ADD_NOTE to emptySet(),
            VaultDestinations.SAVE_PASSKEY to emptySet(),
            VaultDestinations.SAVE_PASSWORD to emptySet(),
            VaultDestinations.EDIT_LOGIN to setOf(GeneratorDestinations.GENERATOR),
            VaultDestinations.EDIT_CARD to emptySet(),
            VaultDestinations.EDIT_NOTE to emptySet(),
            GeneratorDestinations.GENERATOR to emptySet(),
            SettingsDestinations.SETTINGS to
                setOf(
                    VaultDestinations.HOME,
                    SettingsDestinations.PAIRING_QR,
                    SettingsDestinations.EXPORT_IMPORT,
                    SettingsDestinations.APPEARANCE,
                    SettingsDestinations.AUTOFILL,
                    SettingsDestinations.SECURITY_CHECKLIST,
                    SettingsDestinations.CHANGE_PASSWORD,
                    SettingsDestinations.SHOW_RECOVERY_CODE,
                    SettingsDestinations.ROTATE_RECOVERY_CODE,
                    AuthDestinations.UNLOCK,
                    SettingsDestinations.DEVICES,
                    SettingsDestinations.ROTATE_VAULT_KEY,
                ),
            SettingsDestinations.AUTOFILL to emptySet(),
            SettingsDestinations.SECURITY_CHECKLIST to
                setOf(
                    SettingsDestinations.SHOW_RECOVERY_CODE,
                    SettingsDestinations.PAIRING_QR,
                ),
            SettingsDestinations.CHANGE_PASSWORD to emptySet(),
            SettingsDestinations.ROTATE_RECOVERY_CODE to setOf(SettingsDestinations.SHOW_RECOVERY_CODE),
            SettingsDestinations.SHOW_RECOVERY_CODE to
                setOf(
                    SettingsDestinations.ENCRYPTED_QR,
                    SettingsDestinations.ROTATE_RECOVERY_CODE,
                ),
            SettingsDestinations.ENCRYPTED_QR to emptySet(),
            SettingsDestinations.DEVICES to setOf(SettingsDestinations.RENAME_DEVICE),
            SettingsDestinations.ROTATE_VAULT_KEY to
                setOf(SettingsDestinations.ROTATE_VAULT_KEY_CODE_CHOICE),
            SettingsDestinations.ROTATE_VAULT_KEY_CODE_CHOICE to
                setOf(SettingsDestinations.ROTATE_VAULT_KEY_DONE),
            SettingsDestinations.ROTATE_VAULT_KEY_DONE to setOf(SettingsDestinations.SETTINGS),
            SettingsDestinations.EXPORT_IMPORT to
                setOf(
                    SettingsDestinations.IMPORT_EXPORT_FILE,
                    SettingsDestinations.CSV_IMPORT,
                ),
            SettingsDestinations.CSV_IMPORT to emptySet(),
            SettingsDestinations.SYNC_CONFLICT to setOf(SettingsDestinations.SYNC_CONFLICT_MERGE),
            SettingsDestinations.APPEARANCE to emptySet(),
            SettingsDestinations.SYNC_CONFLICT_MERGE to emptySet(),
            SettingsDestinations.IMPORT_EXPORT_FILE to emptySet(),
            SettingsDestinations.RENAME_DEVICE to emptySet(),
        )

    /**
     * Entry edges from outside in-app navigation, all via Unlock:
     * notification taps (pairing approval, sync conflict, revoked
     * device), the Credential Provider create-password entry, and
     * the biometric-changed check at unlock.
     */
    val ENTRY_EDGES: Map<String, Set<String>> =
        mapOf(
            AuthDestinations.UNLOCK to
                setOf(
                    AuthDestinations.PAIRING_APPROVE,
                    SettingsDestinations.SYNC_CONFLICT,
                    AuthDestinations.REVOKED,
                    VaultDestinations.SAVE_PASSWORD,
                    AuthDestinations.BIOMETRIC_CHANGED,
                ),
        )

    /**
     * Notification-tap stub: intent-extra value → the destination
     * shown after unlock. MainActivity only uses the start
     * destination ([startDestinationFor]); the post-unlock hop to
     * these targets is Phase 4 notification handling, not built yet.
     * "revoke" opens Revoked (20); Devices (19) is the alternative
     * the real handler offers when the device was not revoked.
     */
    val NOTIFICATION_TARGETS: Map<String, String> =
        mapOf(
            "pairing" to AuthDestinations.PAIRING_APPROVE,
            "conflict" to SettingsDestinations.SYNC_CONFLICT,
            "revoke" to AuthDestinations.REVOKED,
        )

    /**
     * Start destination for MainActivity's optional
     * `"vexlock.destination"` intent extra: a pairing / conflict /
     * revoke notification starts at Unlock (then its
     * [NOTIFICATION_TARGETS] destination, Phase 4); anything else —
     * including no extra — starts at First Launch.
     */
    fun startDestinationFor(extra: String?): String =
        if (extra in NOTIFICATION_TARGETS) AuthDestinations.UNLOCK else AuthDestinations.FIRST_LAUNCH

    /**
     * The route pattern a concrete route belongs to: strips the
     * optional `?deviceId=` query and matches `{id}` placeholders.
     * Returns the route unchanged when it matches no pattern.
     */
    fun normalize(route: String): String {
        val base = route.substringBefore("?")
        return ALL_DESTINATIONS.firstOrNull { matches(it, base) } ?: base
    }

    /** True when [route] (concrete or pattern) is a known destination. */
    fun isKnownDestination(route: String): Boolean = normalize(route) in ALL_DESTINATIONS

    /**
     * Returns [route] when it is a known destination, otherwise
     * throws: a screen navigating somewhere unknown is a programmer
     * error, and failing here keeps the NavHost and [EDGES] from
     * drifting apart silently.
     */
    fun validated(route: String): String {
        check(isKnownDestination(route)) { "Unknown VexLock destination: $route" }
        return route
    }

    /** Every destination reachable from [starts] via [EDGES] + [ENTRY_EDGES]. */
    fun reachableFrom(starts: Set<String>): Set<String> {
        val seen = mutableSetOf<String>()
        val queue = ArrayDeque(starts)
        while (queue.isNotEmpty()) {
            val route = queue.removeFirst()
            if (!seen.add(route)) {
                continue
            }
            val next = EDGES[route].orEmpty() + ENTRY_EDGES[route].orEmpty()
            queue.addAll(next.filter { it !in seen })
        }
        return seen
    }

    private fun matches(
        pattern: String,
        route: String,
    ): Boolean {
        val patternSegments = pattern.split("/")
        val routeSegments = route.split("/")
        if (patternSegments.size != routeSegments.size) {
            return false
        }
        return patternSegments.zip(routeSegments).all { (expected, actual) ->
            expected == actual || (expected.startsWith("{") && expected.endsWith("}"))
        }
    }
}
