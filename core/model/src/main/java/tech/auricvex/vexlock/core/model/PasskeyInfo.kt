package tech.auricvex.vexlock.core.model

/**
 * Passkey attached to a login item (spec §3.3/§4.4). Only the public
 * identifiers live here; the wrapped P-256 private key is crypto
 * material owned by vexlock-core and never stored in this model.
 */
data class PasskeyInfo(
    val rpId: String,
    val credentialId: String,
)
