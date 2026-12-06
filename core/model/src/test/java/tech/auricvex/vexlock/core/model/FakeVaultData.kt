package tech.auricvex.vexlock.core.model

/**
 * Fake vault data for Phase 2 screens and ViewModel tests.
 * Test fixtures only — nothing in this file is a production code
 * path, and no fake value here is ever a real secret.
 *
 * The demo vault is the spec §Phase 2 demo vault (7 items), and the
 * demo recovery words are the spec §4.8 demo list (for tests only,
 * never a real key).
 *
 * The demo vault values follow Stitch 02 literally (see
 * `:feature:vault`'s VaultFakeData, which mirrors this file):
 * favourites are GitHub + Proton Mail, the TOTP secret lives on
 * Proton Mail only, and the card ends in 4821 expiring 09/29.
 * Notes follow the edit screens (Stitch 38/39/40).
 */
object FakeVaultData {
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

    /** Demo pairing code from the spec (screen 11/34). */
    const val DEMO_PAIRING_CODE: String = "PAIR-7492-VEX"

    val fakeDevices: List<Device> =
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
}
