package tech.auricvex.vexlock.core.model

/**
 * Fake vault data for Phase 2 screens and ViewModel tests.
 * Test fixtures only — nothing in this file is a production code
 * path, and no fake value here is ever a real secret.
 *
 * The demo vault is the spec §Phase 2 demo vault (7 items), and the
 * demo recovery words are the spec §4.8 demo list (for tests only,
 * never a real key).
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
            ),
            LoginItem(
                itemId = "00000000-0000-0000-0000-000000000002",
                updatedAtMs = 1_730_000_100_000L,
                title = "Proton Mail",
                username = "ade@proton.me",
                password = "fake-password-proton",
                url = "https://mail.proton.me",
                totpSecret = "FAKE-TOTP-SECRET-PROTON",
            ),
            LoginItem(
                itemId = "00000000-0000-0000-0000-000000000003",
                updatedAtMs = 1_730_000_200_000L,
                title = "PayPal",
                username = "ade@example.com",
                password = "fake-password-paypal",
                url = "https://www.paypal.com",
            ),
            LoginItem(
                itemId = "00000000-0000-0000-0000-000000000004",
                updatedAtMs = 1_730_000_300_000L,
                title = "Linear",
                username = "auricvex",
                password = "fake-password-linear",
                url = "https://linear.app",
            ),
            LoginItem(
                itemId = "00000000-0000-0000-0000-000000000005",
                updatedAtMs = 1_730_000_400_000L,
                title = "Cloudflare",
                username = "auricvex@gmail.com",
                password = "fake-password-cloudflare",
                url = "https://dash.cloudflare.com",
                favourite = true,
            ),
        )

    val fakeCards: List<CardItem> =
        listOf(
            CardItem(
                itemId = "00000000-0000-0000-0000-000000000006",
                updatedAtMs = 1_730_000_500_000L,
                title = "Sapphire Visa",
                cardholderName = "Ade M Ramdani",
                cardNumber = "4111 1111 1111 1111",
                expiry = "12/29",
                cvv = "123",
                favourite = true,
            ),
        )

    val fakeNotes: List<SecureNoteItem> =
        listOf(
            SecureNoteItem(
                itemId = "00000000-0000-0000-0000-000000000007",
                updatedAtMs = 1_730_000_600_000L,
                title = "Home Wi-Fi & Router",
                body = "Network: HomeWiFi-5G\nRouter admin: http://192.168.1.1",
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
