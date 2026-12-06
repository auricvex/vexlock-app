package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceViewModelTest {
    @Test
    fun initialState_systemThemeAndSpecDefaults() {
        val viewModel = AppearanceViewModel()
        val state = viewModel.uiState.value

        assertEquals(ThemeChoice.SYSTEM, state.theme)
        assertEquals(60, state.autoLockSeconds)
        assertEquals(30, state.clipboardClearSeconds)
    }

    @Test
    fun onSelectTheme_dark() {
        val viewModel = AppearanceViewModel()

        viewModel.onSelectTheme(ThemeChoice.DARK)

        assertEquals(ThemeChoice.DARK, viewModel.uiState.value.theme)
    }
}
