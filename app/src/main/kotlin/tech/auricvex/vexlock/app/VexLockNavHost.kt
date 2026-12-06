package tech.auricvex.vexlock.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import tech.auricvex.vexlock.feature.auth.AuthDestinations
import tech.auricvex.vexlock.feature.auth.BiometricChangedScreen
import tech.auricvex.vexlock.feature.auth.CreateMasterPasswordScreen
import tech.auricvex.vexlock.feature.auth.EnterRecoveryCodeScreen
import tech.auricvex.vexlock.feature.auth.FirstLaunchScreen
import tech.auricvex.vexlock.feature.auth.OldPhoneLostScreen
import tech.auricvex.vexlock.feature.auth.PairingApprovalScreen
import tech.auricvex.vexlock.feature.auth.QrPairingScreen
import tech.auricvex.vexlock.feature.auth.RevokedDeviceScreen
import tech.auricvex.vexlock.feature.auth.SetNewPasswordScreen
import tech.auricvex.vexlock.feature.auth.SetupRecoveryCodeScreen
import tech.auricvex.vexlock.feature.auth.SignOutOldDeviceScreen
import tech.auricvex.vexlock.feature.auth.UnlockScreen
import tech.auricvex.vexlock.feature.generator.GeneratorDestinations
import tech.auricvex.vexlock.feature.generator.GeneratorScreen
import tech.auricvex.vexlock.feature.settings.AppearanceScreen
import tech.auricvex.vexlock.feature.settings.AutofillSetupScreen
import tech.auricvex.vexlock.feature.settings.ChangePasswordScreen
import tech.auricvex.vexlock.feature.settings.CsvImportScreen
import tech.auricvex.vexlock.feature.settings.DevicesScreen
import tech.auricvex.vexlock.feature.settings.EncryptedQrScreen
import tech.auricvex.vexlock.feature.settings.ExportImportScreen
import tech.auricvex.vexlock.feature.settings.ImportExportFileScreen
import tech.auricvex.vexlock.feature.settings.RenameDeviceScreen
import tech.auricvex.vexlock.feature.settings.RotateRecoveryCodeScreen
import tech.auricvex.vexlock.feature.settings.RotateVaultKeyCodeChoiceScreen
import tech.auricvex.vexlock.feature.settings.RotateVaultKeyDoneScreen
import tech.auricvex.vexlock.feature.settings.RotateVaultKeyScreen
import tech.auricvex.vexlock.feature.settings.SecurityChecklistScreen
import tech.auricvex.vexlock.feature.settings.SettingsDestinations
import tech.auricvex.vexlock.feature.settings.SettingsHubScreen
import tech.auricvex.vexlock.feature.settings.ShowRecoveryCodeScreen
import tech.auricvex.vexlock.feature.settings.SyncConflictMergeScreen
import tech.auricvex.vexlock.feature.settings.SyncConflictScreen
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.add.AddCardScreen
import tech.auricvex.vexlock.feature.vault.add.AddLoginScreen
import tech.auricvex.vexlock.feature.vault.add.AddNoteScreen
import tech.auricvex.vexlock.feature.vault.detail.ItemDetailScreen
import tech.auricvex.vexlock.feature.vault.edit.EditCardScreen
import tech.auricvex.vexlock.feature.vault.edit.EditLoginScreen
import tech.auricvex.vexlock.feature.vault.edit.EditNoteScreen
import tech.auricvex.vexlock.feature.vault.home.VaultHomeScreen
import tech.auricvex.vexlock.feature.vault.passkey.SavePasskeyScreen
import tech.auricvex.vexlock.feature.vault.password.SavePasswordScreen

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * The VexLock navigation graph (spec §6.4): all 42 screens on 41
 * destinations — screen 06 (Empty Vault) is the empty state of
 * `home`, not a destination. Route strings come from the modules'
 * `*Destinations` objects, never re-typed here; where each screen
 * can go is declared in [NavEdges], and every screen's `onNavigate`
 * runs through [NavEdges.validated], so an unknown route fails fast
 * instead of drifting from the reachability test.
 *
 * Route arguments: `item/{id}`, `edit/login/{id}`, `edit/card/{id}`
 * and `edit/note/{id}` take the item id (read by the screens'
 * ViewModels from SavedStateHandle); `settings/devices/rename`
 * takes an optional `?deviceId=` query parameter naming the device
 * being renamed (the spec route has no device id — the base route
 * string stays `settings/devices/rename`).
 *
 * Screen 42 (`restore/sign-out-old-device`) is wired only from
 * screen 12 (`restore/set-password`); no other screen links to it.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexLockNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        vexLockNavGraph(navController)
    }
}

private fun NavGraphBuilder.vexLockNavGraph(navController: NavHostController) {
    val navigate: (String) -> Unit = { route ->
        navController.navigate(NavEdges.validated(route))
    }
    val navigateUp: () -> Unit = { navController.navigateUp() }
    authNavGraph(navigate, navigateUp)
    vaultNavGraph(navigate, navigateUp)
    generatorNavGraph(navigateUp)
    settingsNavGraph(navigate, navigateUp)
}

/** One destination without arguments. Keeps the graph functions short. */
private fun NavGraphBuilder.vexScreen(
    route: String,
    content: @Composable () -> Unit,
) {
    composable(route) { content() }
}

/** Auth screens: 01, 04, 05, 10, 11, 12, 13, 20, 24, 34, 41, 42. */
private fun NavGraphBuilder.authNavGraph(
    navigate: (String) -> Unit,
    navigateUp: () -> Unit,
) {
    vexScreen(AuthDestinations.FIRST_LAUNCH) { FirstLaunchScreen(onNavigate = navigate) }
    vexScreen(AuthDestinations.UNLOCK) { UnlockScreen(onNavigate = navigate) }
    vexScreen(AuthDestinations.SETUP_MASTER_PASSWORD) { CreateMasterPasswordScreen(onNavigate = navigate) }
    vexScreen(AuthDestinations.SETUP_RECOVERY_CODE) { SetupRecoveryCodeScreen(onNavigate = navigate) }
    vexScreen(AuthDestinations.RESTORE_RECOVERY_CODE) { EnterRecoveryCodeScreen(onNavigate = navigate) }
    vexScreen(AuthDestinations.PAIRING_QR) { QrPairingScreen(onNavigate = navigate) }
    vexScreen(AuthDestinations.RESTORE_LOST_PHONE) { OldPhoneLostScreen(onNavigate = navigate) }
    vexScreen(AuthDestinations.RESTORE_SET_PASSWORD) { SetNewPasswordScreen(onNavigate = navigate) }
    vexScreen(AuthDestinations.RESTORE_SIGN_OUT_OLD_DEVICE) { SignOutOldDeviceScreen(onNavigate = navigate) }
    vexScreen(AuthDestinations.REVOKED) { RevokedDeviceScreen(onNavigate = navigate) }
    vexScreen(AuthDestinations.PAIRING_APPROVE) {
        PairingApprovalScreen(onNavigate = navigate, onNavigateUp = navigateUp)
    }
    vexScreen(AuthDestinations.BIOMETRIC_CHANGED) { BiometricChangedScreen(onNavigate = navigate) }
}

/** Vault screens: 02/06, 03, 07, 25, 26, 27, 36, 38, 39, 40. */
private fun NavGraphBuilder.vaultNavGraph(
    navigate: (String) -> Unit,
    navigateUp: () -> Unit,
) {
    vexScreen(VaultDestinations.HOME) { VaultHomeScreen(onNavigate = navigate) }
    composable(
        route = VaultDestinations.ITEM_DETAIL,
        arguments = listOf(navArgument(VaultDestinations.ITEM_ID_ARG) { type = NavType.StringType }),
    ) {
        ItemDetailScreen(onNavigate = navigate, onNavigateUp = navigateUp)
    }
    vexScreen(VaultDestinations.ADD_LOGIN) { AddLoginScreen(onNavigate = navigate, onNavigateUp = navigateUp) }
    vexScreen(VaultDestinations.ADD_CARD) { AddCardScreen(onNavigateUp = navigateUp) }
    vexScreen(VaultDestinations.ADD_NOTE) { AddNoteScreen(onNavigateUp = navigateUp) }
    vexScreen(VaultDestinations.SAVE_PASSKEY) { SavePasskeyScreen(onNavigateUp = navigateUp) }
    vexScreen(VaultDestinations.SAVE_PASSWORD) { SavePasswordScreen(onNavigateUp = navigateUp) }
    composable(
        route = VaultDestinations.EDIT_LOGIN,
        arguments = listOf(navArgument(VaultDestinations.ITEM_ID_ARG) { type = NavType.StringType }),
    ) {
        EditLoginScreen(onNavigate = navigate, onNavigateUp = navigateUp)
    }
    composable(
        route = VaultDestinations.EDIT_CARD,
        arguments = listOf(navArgument(VaultDestinations.ITEM_ID_ARG) { type = NavType.StringType }),
    ) {
        EditCardScreen(onNavigateUp = navigateUp)
    }
    composable(
        route = VaultDestinations.EDIT_NOTE,
        arguments = listOf(navArgument(VaultDestinations.ITEM_ID_ARG) { type = NavType.StringType }),
    ) {
        EditNoteScreen(onNavigateUp = navigateUp)
    }
}

/** Generator screen: 30. */
private fun NavGraphBuilder.generatorNavGraph(navigateUp: () -> Unit) {
    vexScreen(GeneratorDestinations.GENERATOR) { GeneratorScreen(onNavigateUp = navigateUp) }
}

/** Settings screens: 08, 09, 14, 15, 16, 17, 18, 19, 21, 22, 23, 28, 29, 31, 32, 33, 35, 37. */
private fun NavGraphBuilder.settingsNavGraph(
    navigate: (String) -> Unit,
    navigateUp: () -> Unit,
) {
    vexScreen(SettingsDestinations.SETTINGS) {
        SettingsHubScreen(
            onNavigate = navigate,
            onNavigateToVault = { navigate(VaultDestinations.HOME) },
        )
    }
    vexScreen(SettingsDestinations.AUTOFILL) { AutofillSetupScreen(onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.SECURITY_CHECKLIST) { SecurityChecklistScreen(onNavigate = navigate, onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.CHANGE_PASSWORD) { ChangePasswordScreen(onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.ROTATE_RECOVERY_CODE) { RotateRecoveryCodeScreen(onNavigate = navigate, onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.SHOW_RECOVERY_CODE) { ShowRecoveryCodeScreen(onNavigate = navigate, onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.ENCRYPTED_QR) { EncryptedQrScreen(onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.DEVICES) { DevicesScreen(onNavigate = navigate, onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.ROTATE_VAULT_KEY) { RotateVaultKeyScreen(onNavigate = navigate, onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.ROTATE_VAULT_KEY_CODE_CHOICE) {
        RotateVaultKeyCodeChoiceScreen(onNavigate = navigate, onNavigateUp = navigateUp)
    }
    vexScreen(SettingsDestinations.ROTATE_VAULT_KEY_DONE) { RotateVaultKeyDoneScreen(onNavigate = navigate) }
    vexScreen(SettingsDestinations.EXPORT_IMPORT) { ExportImportScreen(onNavigate = navigate, onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.CSV_IMPORT) { CsvImportScreen(onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.SYNC_CONFLICT) { SyncConflictScreen(onNavigate = navigate, onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.APPEARANCE) { AppearanceScreen(onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.SYNC_CONFLICT_MERGE) { SyncConflictMergeScreen(onNavigateUp = navigateUp) }
    vexScreen(SettingsDestinations.IMPORT_EXPORT_FILE) { ImportExportFileScreen(onNavigateUp = navigateUp) }
    composable(
        route = "${SettingsDestinations.RENAME_DEVICE}?deviceId={${SettingsDestinations.DEVICE_ID_ARG}}",
        arguments =
            listOf(
                navArgument(SettingsDestinations.DEVICE_ID_ARG) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) {
        RenameDeviceScreen(onNavigateUp = navigateUp)
    }
}
