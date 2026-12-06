package tech.auricvex.vexlock.feature.generator

/**
 * Route strings for the password generator (screen 30, spec §6.4).
 * The navigation wave wires these into the NavHost; the generator
 * screen never hard-codes a route inline. The route string is the
 * same one [tech.auricvex.vexlock.feature.vault.VaultDestinations.GENERATOR]
 * already exposes for the vault screens that open the generator; both
 * constants intentionally spell the same spec route.
 */
object GeneratorDestinations {
    const val GENERATOR: String = "generator"
}
