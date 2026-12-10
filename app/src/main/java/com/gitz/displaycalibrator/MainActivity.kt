package com.gitz.displaycalibrator

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private var warmth = 100
    private var strength = 8
    private lateinit var status: TextView
    private lateinit var warmthLabel: TextView
    private lateinit var strengthLabel: TextView
    private lateinit var warmthBar: SeekBar
    private lateinit var strengthBar: SeekBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(245, 247, 251)
        window.navigationBarColor = Color.rgb(245, 247, 251)
        buildUi()
    }

    private fun buildUi() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 22, 22, 28)
            setBackgroundColor(Color.rgb(245, 247, 251))
        }
        scroll.addView(root)

        root.addView(TextView(this).apply {
            text = "Gitz Display Calibrator"
            textSize = 24f
            setTextColor(Color.rgb(25, 32, 45))
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "Koreksi kebiruan layar dengan sentuhan ringan untuk menjaga tampilan tetap jernih."
            textSize = 14f
            setTextColor(Color.rgb(90, 100, 115))
            setPadding(0, 8, 0, 18)
        })

        status = section("Status: Filter mati")
        root.addView(status)

        root.addView(section("Pilih preset"))
        root.addView(actionButton("Putih netral") { setPreset(100, 8) })
        root.addView(actionButton("Koreksi sangat ringan") { setPreset(70, 5) })
        root.addView(actionButton("Koreksi biru lebih kuat") { setPreset(100, 12) })

        warmthLabel = section("Koreksi warna biru: $warmth%")
        root.addView(warmthLabel)
        warmthBar = SeekBar(this).apply {
            max = 100
            progress = warmth
            setOnSeekBarChangeListener(slider { p ->
                warmth = p
                warmthLabel.text = "Koreksi warna biru: $warmth%"
                updateOverlayIfRunning()
            })
        }
        root.addView(warmthBar)

        strengthLabel = section("Intensitas koreksi: $strength%")
        root.addView(strengthLabel)
        strengthBar = SeekBar(this).apply {
            max = 12
            progress = strength
            setOnSeekBarChangeListener(slider { p ->
                strength = p
                strengthLabel.text = "Intensitas koreksi: $strength%"
                updateOverlayIfRunning()
            })
        }
        root.addView(strengthBar)

        root.addView(actionButton("Aktifkan filter layar") { enableFilter() })
        root.addView(actionButton("Matikan filter") {
            stopService(Intent(this, TintOverlayService::class.java))
            status.text = "Status: Filter mati"
        })
        root.addView(actionButton("Reset pengaturan") {
            warmth = 0
            strength = 0
            warmthBar.progress = warmth
            strengthBar.progress = strength
            stopService(Intent(this, TintOverlayService::class.java))
            status.text = "Status: Filter mati"
            updateLabels()
        })

        root.addView(TextView(this).apply {
            text = "Cara pakai: izinkan Tampil di atas aplikasi lain, kembali ke sini, lalu tekan Aktifkan filter layar. Pilih Putih netral terlebih dahulu. Koreksi ini dibuat ringan agar perubahan kontras tidak terlalu terasa. Karena memakai overlay, hasilnya tetap bergantung pada karakter panel LCD dan tidak sama dengan kalibrasi hardware."
            textSize = 12f
            setTextColor(Color.rgb(100, 105, 115))
            setPadding(0, 18, 0, 0)
        })
        setContentView(scroll)
    }

    private fun setPreset(newWarmth: Int, newStrength: Int) {
        warmth = newWarmth
        strength = newStrength
        warmthBar.progress = warmth
        strengthBar.progress = strength
        updateLabels()
        updateOverlayIfRunning()
    }

    private fun updateLabels() {
        warmthLabel.text = "Koreksi warna biru: $warmth%"
        strengthLabel.text = "Intensitas koreksi: $strength%"
    }

    private fun section(textValue: String) = TextView(this).apply {
        text = textValue
        textSize = 16f
        setTextColor(Color.rgb(35, 45, 60))
        setTypeface(null, android.graphics.Typeface.BOLD)
        setPadding(0, 18, 0, 6)
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun slider(onChange: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
            onChange(progress)
        }
        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    }

    private fun enableFilter() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            Toast.makeText(this, "Izinkan 'Tampil di atas aplikasi lain', lalu kembali dan tekan Aktifkan.", Toast.LENGTH_LONG).show()
            return
        }
        TintOverlayService.warmth = warmth
        TintOverlayService.strength = strength
        startService(Intent(this, TintOverlayService::class.java))
        status.text = "Status: Filter aktif"
    }

    private fun updateOverlayIfRunning() {
        TintOverlayService.warmth = warmth
        TintOverlayService.strength = strength
        sendBroadcast(Intent(TintOverlayService.ACTION_UPDATE).setPackage(packageName))
    }
}
