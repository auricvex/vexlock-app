package tech.auricvex.vexlock.core.model

/** Whole-vault sync state shown in the UI (offline banner, conflict screens). */
enum class SyncState {
    SYNCED,
    OFFLINE,
    CONFLICT,
    SYNCING,
}
