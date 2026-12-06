package tech.auricvex.vexlock.feature.vault

import tech.auricvex.vexlock.core.model.CardItem
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.core.model.PasskeyInfo
import tech.auricvex.vexlock.core.model.SecureNoteItem
import tech.auricvex.vexlock.core.model.VaultItem

/**
 * Hardcoded fake vault data for Phase 2 screens.
 *
 * This mirrors the demo vault in `:core:model`'s `FakeVaultData` test
 * fixture value for value (same ids, titles, usernames, URLs). It is
 * duplicated here because test fixtures in another module's `src/test`
 * are not visible to `:feature:vault` main source; the duplication is
 * deliberate and temporary — Phase 4 replaces it with real data, and a
 * later wave may promote the fixture to `testFixtures` instead.
 *
 * Nothing in this file is a real secret: every password is a
 * `fake-password-*` placeholder and the TOTP codes are Stitch demo
 * values. No fake value here is ever sent anywhere.
 *
 * The values follow Stitch 02 (Vault Home) literally: favourites
 * are GitHub + Proton Mail; GitHub, Proton Mail and Cloudflare show
 * the "2FA" badge; PayPal has a passkey; the card ends in 4821 and
 * expires 09/29. The TOTP secret lives on Proton Mail only --
 * GitHub has 2FA enabled but this vault does not hold its TOTP
 * secret, so the detail screen's TOTP card appears for the Proton
 * item, not the GitHub item.
 *
 * Notes follow the edit screens (Stitch 38/39/40): the GitHub login
 * notes, the card notes, and the secure note's three-line body
 * (including the "Passphrase: river-stone-cloud-92" line). Known
 * Stitch inconsistency, kept as-is: screens 25/33/39 show the card
 * ending in 8824 under "Samira Patel", while screen 02 shows 4821
 * under "Ade M Ramdani" — the vault keeps the screen 02 values.
 */
object VaultFakeData {
    val fakeLogins: List<LoginItem> =
        listOf(
            LoginItem(
                itemId = "00000000-0000-0000-0000-000000000001",
                updatedAtMs = 1_730_000_000_000L,
                title = "GitHub",
                username = "auricvex",
                password = "fake-password-github",
                url = "https://github.com",
                favourite = true,
                passkey = PasskeyInfo(rpId = "github.com", credentialId = "fake-credential-github"),
                twoFactorEnabled = true,
                notes = "Work & open-source repos · passkey + 2FA enabled",
            ),
            LoginItem(
                itemId = "00000000-0000-0000-0000-000000000002",
                updatedAtMs = 1_730_000_100_000L,
                title = "Proton Mail",
                username = "sam@auricvex.dev",
                password = "fake-password-proton",
                url = "https://mail.proton.me",
                favourite = true,
                totpSecret = "FAKE-TOTP-SECRET-PROTON",
                twoFactorEnabled = true,
            ),
            LoginItem(
                itemId = "00000000-0000-0000-0000-000000000003",
                updatedAtMs = 1_730_000_200_000L,
                title = "PayPal",
                username = "payments@auricvex.dev",
                password = "fake-password-paypal",
                url = "https://www.paypal.com",
                passkey = PasskeyInfo(rpId = "paypal.com", credentialId = "fake-credential-paypal"),
            ),
            LoginItem(
                itemId = "00000000-0000-0000-0000-000000000004",
                updatedAtMs = 1_730_000_300_000L,
                title = "Linear",
                username = "sam@auricvex.dev",
                password = "fake-password-linear",
                url = "https://linear.app",
            ),
            LoginItem(
                itemId = "00000000-0000-0000-0000-000000000005",
                updatedAtMs = 1_730_000_400_000L,
                title = "Cloudflare",
                username = "ops@auricvex.dev",
                password = "fake-password-cloudflare",
                url = "https://dash.cloudflare.com",
                twoFactorEnabled = true,
            ),
        )

    val fakeCards: List<CardItem> =
        listOf(
            CardItem(
                itemId = "00000000-0000-0000-0000-000000000006",
                updatedAtMs = 1_730_000_500_000L,
                title = "Sapphire Visa",
                cardholderName = "Ade M Ramdani",
                cardNumber = "4111 1111 1111 4821",
                expiry = "09/29",
                cvv = "123",
                notes = "Primary travel card · billing ZIP 94107",
            ),
        )

    val fakeNotes: List<SecureNoteItem> =
        listOf(
            SecureNoteItem(
                itemId = "00000000-0000-0000-0000-000000000007",
                updatedAtMs = 1_730_000_600_000L,
                title = "Home Wi-Fi & Router",
                body = "Network: VexHome-5G\nPassphrase: river-stone-cloud-92\nRouter admin: 192.168.1.1",
            ),
        )

    /** All 7 demo items: 5 logins, 1 card, 1 secure note. */
    val fakeVaultItems: List<VaultItem> = fakeLogins + fakeCards + fakeNotes

    /** Fake TOTP code shown on the item detail screen (Stitch 03). */
    const val FAKE_TOTP_CODE: String = "482 910"

    /** Fake next TOTP code shown on the item detail screen (Stitch 03). */
    const val FAKE_NEXT_TOTP_CODE: String = "117 204"

    /** Fake generated password (Stitch 36). */
    const val FAKE_GENERATED_PASSWORD: String = "Xk9!mQ2\$vL8#pR4wT6&z"

    /** Fake base32 key filled in when the QR scan button is tapped. */
    const val FAKE_SCANNED_TOTP_KEY: String = "JBSWY3DPEHPK3PXP"

    /** Fake added/changed line from Stitch 03; Phase 4 computes real dates. */
    const val FAKE_ADDED_CHANGED_TEXT: String = "Added 12 Oct 2026 · Last changed 28 Nov 2026"
}
