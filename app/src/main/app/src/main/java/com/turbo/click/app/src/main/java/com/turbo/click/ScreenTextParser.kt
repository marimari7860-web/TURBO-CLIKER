package com.turbo.click

import android.graphics.Rect

data class OcrBlockItem(
    val text: String,
    val bounds: Rect
)

object ScreenTextParser {

    private val currencyRegex = Regex("""(?:₹|rs\.?|inr|\$)?\s*(\d+(?:[.,]\d{1,2})?)""", RegexOption.IGNORE_CASE)
    private val kmRegex = Regex("""(\d+(?:\.\d+)?)\s*(?:km|kms|k\.m)\b""", RegexOption.IGNORE_CASE)

    fun parse(blocks: List<OcrBlockItem>, targetButtonText: String): ScreenScanData {
        val fullText = blocks.joinToString("\n") { it.text }
        val lowerFull = fullText.lowercase()

        var detectedAmount: Double? = null
        var pickupKm: Double? = null
        var dropKm: Double? = null
        var targetCenter: Pair<Float, Float>? = null

        val targetLower = targetButtonText.trim().lowercase()

        for (block in blocks) {
            val line = block.text.trim()
            val lowerLine = line.lowercase()

            if (targetLower.isNotEmpty() && lowerLine.contains(targetLower)) {
                targetCenter = Pair(block.bounds.exactCenterX(), block.bounds.exactCenterY())
            }

            val kmMatches = kmRegex.findAll(lowerLine).mapNotNull {
                it.groupValues.getOrNull(1)?.toDoubleOrNull()
            }.toList()

            if (kmMatches.isNotEmpty()) {
                when {
                    lowerLine.contains("pickup") || lowerLine.contains("pick up") || lowerLine.contains("away") -> {
                        if (pickupKm == null) pickupKm = kmMatches.first()
                    }
                    lowerLine.contains("drop") || lowerLine.contains("trip") || lowerLine.contains("total") -> {
                        if (dropKm == null) dropKm = kmMatches.last()
                    }
                    else -> {
                        if (pickupKm == null) pickupKm = kmMatches.first()
                        else if (dropKm == null && kmMatches.size > 1) dropKm = kmMatches[1]
                        else if (dropKm == null) dropKm = kmMatches.first()
                    }
                }
            }

            val hasCurrencySymbol = line.contains("₹") ||
                lowerLine.contains("rs") ||
                lowerLine.contains("inr") ||
                lowerLine.contains("earn") ||
                lowerLine.contains("fare") ||
                lowerLine.contains("pay")

            if (hasCurrencySymbol || detectedAmount == null) {
                val match = currencyRegex.find(line)
                val rawNum = match?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
                if (rawNum != null && rawNum >= 10.0) {
                    val isPureKmLine = kmRegex.containsMatchIn(lowerLine) && !hasCurrencySymbol
                    if (!isPureKmLine) {
                        if (hasCurrencySymbol || detectedAmount == null) {
                            detectedAmount = rawNum
                        }
                    }
                }
            }
        }

        val isFixPrice = lowerFull.contains("fix") || lowerFull.contains("fixed")

        val zoneText = blocks
            .map { it.text.trim() }
            .filter { text ->
                text.length in 3..40 &&
                    !kmRegex.containsMatchIn(text.lowercase()) &&
                    !currencyRegex.containsMatchIn(text.lowercase()) &&
                    !text.lowercase().contains(targetLower)
            }
            .joinToString(" | ")

        return ScreenScanData(
            detectedAmount = detectedAmount,
            pickupKm = pickupKm,
            dropKm = dropKm,
            zoneText = zoneText,
            isFixPrice = isFixPrice,
            targetButtonCenter = targetCenter
        )
    }
}
