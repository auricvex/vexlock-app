package tech.auricvex.vexlock.sample

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class. The @HiltAndroidApp annotation enables Hilt for the
 * app (Phase 0 merge: Hilt comes from android-jetpack-compose-template).
 * Feature modules (:core:data, :feature:posts) provide Hilt modules; the
 * sample screen itself does not inject anything yet.
 */
@HiltAndroidApp
class VexLockApplication : Application()
