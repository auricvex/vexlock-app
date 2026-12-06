package tech.auricvex.vexlock.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class. The @HiltAndroidApp annotation enables Hilt for the
 * app (Phase 0 merge: Hilt comes from android-jetpack-compose-template).
 * Feature modules (:core:data, :feature:vault, :feature:auth,
 * :feature:settings, :feature:generator) provide Hilt modules; the app
 * itself does not inject anything yet.
 */
@HiltAndroidApp
class VexLockApplication : Application()
