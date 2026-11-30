package com.turbo.click

data class RuleConfig(
    // Compulsory rule
    val minAmount: Double = 100.0,

    // Optional rules (ON/OFF toggles)
    val usePickupDistance: Boolean = false,
    val maxPickupKm: Double = 5.0,

    val useDropDistance: Boolean = false,
    val minDropKm: Double = 0.0,
    val maxDropKm: Double = 50.0,

    val useWorkZone: Boolean = false,
    val allowedZones: List<String> = emptyList(),

    val useFixPrice: Boolean = false,
    val acceptFixPrice: Boolean = true,

    // Target text & timing
    val targetButtonText: String = "Accept",
    val scanIntervalMs: Long = 400L,
    val postClickCooldownMs: Long = 1500L
)

data class ScreenScanData(
    val detectedAmount: Double? = null,
    val pickupKm: Double? = null,
    val dropKm: Double? = null,
    val zoneText: String = "",
    val isFixPrice: Boolean = false,
    val targetButtonCenter: Pair<Float, Float>? = null
)

object RuleEngine {
    fun shouldAccept(data: ScreenScanData, config: RuleConfig): Boolean {
        val amount = data.detectedAmount ?: return false
        if (amount < config.minAmount) return false

        if (config.usePickupDistance) {
            val pickup = data.pickupKm ?: return false
            if (pickup > config.maxPickupKm) return false
        }

        if (config.useDropDistance) {
            val drop = data.dropKm ?: return false
            if (drop < config.minDropKm || drop > config.maxDropKm) return false
        }

        if (config.useWorkZone && config.allowedZones.isNotEmpty()) {
            val zoneLower = data.zoneText.lowercase()
            val zoneMatched = config.allowedZones.any { zone ->
                zone.isNotBlank() && zoneLower.contains(zone.trim().lowercase())
            }
            if (!zoneMatched) return false
        }

        if (config.useFixPrice) {
            if (config.acceptFixPrice && !data.isFixPrice) return false
            if (!config.acceptFixPrice && data.isFixPrice) return false
        }

        return data.targetButtonCenter != null
    }
}
