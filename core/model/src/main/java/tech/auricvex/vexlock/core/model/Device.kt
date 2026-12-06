package tech.auricvex.vexlock.core.model

/** A registered device (spec §7.3). Exactly one device is current. */
data class Device(
    val deviceId: String,
    val name: String,
    val isCurrentDevice: Boolean = false,
    val lastActiveMs: Long = 0L,
)
