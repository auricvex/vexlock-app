package tech.auricvex.vexlock.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.feature.auth.AuthDestinations
import tech.auricvex.vexlock.feature.generator.GeneratorDestinations
import tech.auricvex.vexlock.feature.settings.SettingsDestinations
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import java.lang.reflect.Modifier

/**
 * Proves the navigation graph covers spec §6.4: every one of the
 * 42 screens is reachable from the start destinations
 * (`first-launch` and `unlock`), with no orphaned screens and no
 * route-string drift between the feature modules' `*Destinations`
 * objects, [NavEdges] and the NavHost (which wires every screen's
 * `onNavigate` through [NavEdges.validated]).
 *
 * The 42 screens sit on 41 destinations: screen 02 (Vault Home) and
 * screen 06 (Empty Vault) share `home`, the empty state of the home
 * screen.
 */
class NavigationReachabilityTest {
    @Test
    fun allSpecScreens_reachableFromStartDestinations() {
        val expected = collectRoutes()
        assertEquals("spec §6.4 has 41 destination routes", 41, expected.size)

        val reachable =
            NavEdges.reachableFrom(
                setOf(AuthDestinations.FIRST_LAUNCH, AuthDestinations.UNLOCK),
            )

        assertEquals(expected, reachable)
    }

    @Test
    fun homeDestination_coversScreens02And06() {
        assertEquals(NavEdges.SCREEN_COUNT, 42)
        assertEquals(41, NavEdges.ALL_DESTINATIONS.size)
        assertTrue(VaultDestinations.HOME in NavEdges.ALL_DESTINATIONS)
    }

    @Test
    fun edgeMap_onlyReferencesKnownDestinations() {
        val referenced =
            NavEdges.EDGES.keys +
                NavEdges.EDGES.values.flatten() +
                NavEdges.ENTRY_EDGES.keys +
                NavEdges.ENTRY_EDGES.values.flatten()
        assertTrue(
            "every route in the edge map must be a destination",
            referenced.all { it in NavEdges.ALL_DESTINATIONS },
        )
    }

    @Test
    fun edgeMap_declaresOutgoingEdgesForEveryDestination() {
        assertEquals(
            "a destination missing from EDGES is a mistake, not a leaf (leaves map to emptySet())",
            NavEdges.ALL_DESTINATIONS,
            NavEdges.EDGES.keys,
        )
    }

    @Test
    fun destinationsObjects_matchNavEdges() {
        assertEquals(collectRoutes(), NavEdges.ALL_DESTINATIONS)
    }

    @Test
    fun noUnexpectedDuplicateRouteStrings() {
        val all = collectRoutesWithOwners()
        val duplicates = all.groupBy { it.second }.filter { it.value.size > 1 }
        assertEquals(
            "only the documented cross-module aliases may repeat a route string",
            setOf(
                VaultDestinations.HOME,
                AuthDestinations.UNLOCK,
                AuthDestinations.PAIRING_QR,
                GeneratorDestinations.GENERATOR,
            ),
            duplicates.keys,
        )
        duplicates.values.forEach { owners ->
            assertEquals("each alias is spelled in exactly two objects", 2, owners.size)
        }
    }

    @Test
    fun notificationTargets_areReachableEntryPoints() {
        val reachable =
            NavEdges.reachableFrom(
                setOf(AuthDestinations.FIRST_LAUNCH, AuthDestinations.UNLOCK),
            )
        NavEdges.NOTIFICATION_TARGETS.values.forEach { target ->
            assertTrue("$target must be reachable from unlock", target in reachable)
            assertTrue(
                "$target must be an entry edge from unlock",
                target in NavEdges.ENTRY_EDGES[AuthDestinations.UNLOCK].orEmpty(),
            )
        }
    }

    @Test
    fun signOutOldDevice_reachableOnlyFromSetNewPassword() {
        val incoming =
            NavEdges.EDGES
                .filter { (_, targets) ->
                    AuthDestinations.RESTORE_SIGN_OUT_OLD_DEVICE in targets
                }.keys
        assertEquals(
            setOf(AuthDestinations.RESTORE_SET_PASSWORD),
            incoming,
        )
    }

    @Test
    fun startDestinationFor_notificationExtrasStartAtUnlock() {
        assertEquals(AuthDestinations.UNLOCK, NavEdges.startDestinationFor("pairing"))
        assertEquals(AuthDestinations.UNLOCK, NavEdges.startDestinationFor("conflict"))
        assertEquals(AuthDestinations.UNLOCK, NavEdges.startDestinationFor("revoke"))
        assertEquals(AuthDestinations.FIRST_LAUNCH, NavEdges.startDestinationFor(null))
        assertEquals(AuthDestinations.FIRST_LAUNCH, NavEdges.startDestinationFor("bogus"))
    }

    @Test
    fun normalize_stripsQueryAndMatchesIdPlaceholders() {
        assertEquals(
            VaultDestinations.ITEM_DETAIL,
            NavEdges.normalize("item/abc-123"),
        )
        assertEquals(
            VaultDestinations.EDIT_LOGIN,
            NavEdges.normalize("edit/login/abc-123"),
        )
        assertEquals(
            SettingsDestinations.RENAME_DEVICE,
            NavEdges.normalize("settings/devices/rename?deviceId=abc-123"),
        )
        assertEquals(SettingsDestinations.SETTINGS, NavEdges.normalize("settings"))
    }

    /**
     * All route strings declared in the four `*Destinations`
     * objects, via reflection over their `const val` String fields
     * (argument-name constants such as `ITEM_ID_ARG` are not routes
     * and are excluded by their `_ARG` suffix).
     */
    private fun collectRoutesWithOwners(): List<Pair<String, String>> {
        val owners =
            listOf(
                AuthDestinations,
                VaultDestinations,
                SettingsDestinations,
                GeneratorDestinations,
            )
        return owners.flatMap { destinations ->
            destinations::class.java.declaredFields
                .filter { field ->
                    Modifier.isStatic(field.modifiers) &&
                        field.type == String::class.java &&
                        !field.name.endsWith("_ARG")
                }.map { field ->
                    field.isAccessible = true
                    destinations::class.simpleName.orEmpty() to (field.get(null) as String)
                }
        }
    }

    private fun collectRoutes(): Set<String> = collectRoutesWithOwners().map { it.second }.toSet()
}
