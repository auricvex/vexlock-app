package tech.auricvex.vexlock.feature.auth

import tech.auricvex.vexlock.core.model.Device
import tech.auricvex.vexlock.core.model.RecoveryWords

/**
 * Hardcoded fake data for the Phase 2 auth screens. Nothing here is
 * a real secret: the recovery words are the spec §4.8 demo list, the
 * pairing codes and fingerprint are the values from Stitch screens
 * 11 and 34, and the demo unlock password only exists so the Unlock
 * screen can show its wrong-password state.
 *
 * The demo recovery words are duplicated from
 * FakeVaultData.demoRecoveryWords on purpose: that fixture lives in
 * :core:model's test source set, which main source sets cannot depend
 * on, and this module may not add a fake-data API to :core:model.
 * Keep the two lists in sync; the auth unit tests assert the first
 * and last words.
 */
object AuthDemoData {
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

    // Phase 4: remove (see the Phase 4 removal checklist in
    // ~/workspace/dev-vm/projects/vexlock-app.md).

    /** Demo unlock password for the Unlock screen (fake, Phase 2 only). */
    const val DEMO_UNLOCK_PASSWORD: String = "demo-unlock-password"

    /** Pairing code from Stitch screens 11 and 34. */
    const val DEMO_PAIRING_CODE: String = "PAIR-7492-VEX"

    /** Second pending pairing request, from Stitch screen 34. */
    const val DEMO_SECOND_PAIRING_CODE: String = "PAIR-3108-VEX"

    /** Device fingerprint from Stitch screen 34. */
    const val DEMO_DEVICE_FINGERPRINT: String = "8f3a 9c12 4b7e d051 e2a4 71c8"

    /** Fake pending pairing requests for screen 34. */
    val pendingPairingRequests: List<PendingPairingRequest> =
        listOf(
            PendingPairingRequest(
                deviceName = "Samsung Galaxy S24",
                deviceModel = "Model SM-S921B",
                pairingCode = DEMO_PAIRING_CODE,
                requestedDescription = "Requested just now",
            ),
            PendingPairingRequest(
                deviceName = "iPad Air · M2",
                deviceModel = null,
                pairingCode = DEMO_SECOND_PAIRING_CODE,
                requestedDescription = "4 min ago",
            ),
        )

    /** The old phone being signed out on screen 42 (Stitch screen 42). */
    val oldDevice: Device =
        Device(
            deviceId = "00000000-0000-0000-0000-000000000103",
            name = "Pixel 9 Pro",
        )

    /** Last-active line for the old device on screen 42. */
    const val OLD_DEVICE_LAST_ACTIVE: String = "Last active 3 days ago"
}

/** One pending pairing request (screen 34). */
data class PendingPairingRequest(
    val deviceName: String,
    val deviceModel: String?,
    val pairingCode: String,
    val requestedDescription: String,
)
