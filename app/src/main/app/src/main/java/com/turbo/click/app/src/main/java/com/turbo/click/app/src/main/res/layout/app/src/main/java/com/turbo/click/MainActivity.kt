package com.turbo.click

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("turbo_click_prefs", Context.MODE_PRIVATE)

        val etMinAmount = findViewById<EditText>(R.id.etMinAmount)
        val swPickupKm = findViewById<Switch>(R.id.swPickupKm)
        val etMaxPickupKm = findViewById<EditText>(R.id.etMaxPickupKm)
        val swDropKm = findViewById<Switch>(R.id.swDropKm)
        val etMaxDropKm = findViewById<EditText>(R.id.etMaxDropKm)
        val swWorkZone = findViewById<Switch>(R.id.swWorkZone)
        val etWorkZone = findViewById<EditText>(R.id.etWorkZone)
        val swFixPrice = findViewById<Switch>(R.id.swFixPrice)
        val etTargetText = findViewById<EditText>(R.id.etTargetText)
        val etScanInterval = findViewById<EditText>(R.id.etScanInterval)
        val btnSaveRules = findViewById<Button>(R.id.btnSaveRules)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        // Load saved values
        etMinAmount.setText(prefs.getFloat("min_amount", 100f).toString())
        swPickupKm.isChecked = prefs.getBoolean("use_pickup", false)
        etMaxPickupKm.setText(prefs.getFloat("max_pickup_km", 5f).toString())
        swDropKm.isChecked = prefs.getBoolean("use_drop", false)
        etMaxDropKm.setText(prefs.getFloat("max_drop_km", 50f).toString())
        swWorkZone.isChecked = prefs.getBoolean("use_zone", false)
        etWorkZone.setText(prefs.getString("zones", "") ?: "")
        swFixPrice.isChecked = prefs.getBoolean("use_fix_price", false)
        etTargetText.setText(prefs.getString("target_text", "Accept") ?: "Accept")
        etScanInterval.setText(prefs.getLong("scan_interval", 400L).toString())

        btnSaveRules.setOnClickListener {
            val minAmt = etMinAmount.text.toString().toFloatOrNull() ?: 100f
            val maxPick = etMaxPickupKm.text.toString().toFloatOrNull() ?: 5f
            val maxDrop = etMaxDropKm.text.toString().toFloatOrNull() ?: 50f
            val zones = etWorkZone.text.toString().trim()
            val targetText = etTargetText.text.toString().trim().ifEmpty { "Accept" }
            val scanMs = etScanInterval.text.toString().toLongOrNull() ?: 400L

            prefs.edit()
                .putFloat("min_amount", minAmt)
                .putBoolean("use_pickup", swPickupKm.isChecked)
                .putFloat("max_pickup_km", maxPick)
                .putBoolean("use_drop", swDropKm.isChecked)
                .putFloat("max_drop_km", maxDrop)
                .putBoolean("use_zone", swWorkZone.isChecked)
                .putString("zones", zones)
                .putBoolean("use_fix_price", swFixPrice.isChecked)
                .putString("target_text", targetText)
                .putLong("scan_interval", scanMs)
                .apply()

            tvStatus.text = "Rules saved! Min Amount: ₹$minAmt | Target: \"$targetText\""
        }
    }
}
