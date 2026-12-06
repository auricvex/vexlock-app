package tech.auricvex.vexlock.feature.settings

import tech.auricvex.vexlock.core.model.Device
import tech.auricvex.vexlock.core.model.RecoveryWords

/**
 * Fake data for the Phase 2 settings screens. DEMO ONLY — nothing here
 * is a real secret and no value here is ever used outside the UI.
 *
 * The demo recovery words are the spec §4.8 demo list, and the demo
 * devices mirror `FakeVaultData` in `:core:model` (which lives in that
 * module's test sources, so Phase 2 main code cannot consume it
 * directly; the values are duplicated here on purpose and must stay
 * in step with it until the coordinator moves the fixtures somewhere
 * main code can see them).
 */
internal object SettingsFakeData {
    /** Spec §4.8 demo list. DEMO ONLY — never a real recovery key. */
    val demoRecoveryWords: RecoveryWords =
        RecoveryWords(
            listOf(
                "cedar",
                "orbit",
                "velvet",
                "harbor",
                "prism",
                "signal",
                "linen",
                "quartz",
                "maple",
                "beacon",
                "frost",
                "drift",
                "ability",
                "above",
                "absent",
                "access",
                "accident",
                "account",
                "accuse",
                "achieve",
                "acid",
                "acoustic",
                "acquire",
                "across",
            ),
        )

    /** Demo devices (spec Phase 2 demo vault). */
    val demoDevices: List<Device> =
        listOf(
            Device(
                deviceId = "00000000-0000-0000-0000-000000000101",
                name = "Pixel 9 Pro",
                isCurrentDevice = true,
                lastActiveMs = 1_730_000_700_000L,
            ),
            Device(
                deviceId = "00000000-0000-0000-0000-000000000102",
                name = "Galaxy Tab S9",
                lastActiveMs = 1_729_999_000_000L,
            ),
        )

    /** Number of items in the demo vault (spec Phase 2: 7 items). */
    const val DEMO_ITEM_COUNT: Int = 7

    /** The device the rename screen edits in the demo. */
    val demoRenameDevice: Device = demoDevices[1]
}
