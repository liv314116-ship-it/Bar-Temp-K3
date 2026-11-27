package com.example.tempoverlay

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("temp_prefs", Context.MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        // 1. Bouton Permission Overlay
        val permButton = Button(this).apply {
            text = "1. Autoriser l'affichage Overlay"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    Toast.makeText(this@MainActivity, "Permission déjà active", Toast.LENGTH_SHORT).show()
                }
            }
        }
        layout.addView(permButton)

        // 2. Réglage Offset (-10.0°C à +10.0°C)
        var currentOffset = prefs.getFloat("offset", 0.0f)
        val offsetLabel = TextView(this).apply {
            text = String.format(Locale.getDefault(), "Offset : %+.1f °C", currentOffset)
            textSize = 18f
        }
        val offsetSeek = SeekBar(this).apply {
            max = 200 // Pas de 0.1°C de -10.0 à +10.0
            progress = ((currentOffset + 10.0f) * 10).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    currentOffset = (progress - 100) / 10.0f
                    offsetLabel.text = String.format(Locale.getDefault(), "Offset : %+.1f °C", currentOffset)
                    prefs.edit().putFloat("offset", currentOffset).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        layout.addView(offsetLabel)
        layout.addView(offsetSeek)

        // 3. Réglage Opacité (20% à 100%)
        val currentOpacity = prefs.getFloat("opacity", 0.85f)
        val opacityLabel = TextView(this).apply {
            text = "Opacité : ${(currentOpacity * 100).toInt()} %"
            textSize = 18f
        }
        val opacitySeek = SeekBar(this).apply {
            max = 80 // De 20% à 100%
            progress = ((currentOpacity - 0.2f) * 100).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    val op = (progress + 20) / 100.0f
                    opacityLabel.text = "Opacité : ${progress + 20} %"
                    prefs.edit().putFloat("opacity", op).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        layout.addView(opacityLabel)
        layout.addView(opacitySeek)

        // 4. Réglage Taille du texte (14sp à 40sp)
        val currentSize = prefs.getFloat("text_size", 22f)
        val sizeLabel = TextView(this).apply {
            text = "Taille : ${currentSize.toInt()} sp"
            textSize = 18f
        }
        val sizeSeek = SeekBar(this).apply {
            max = 26 // De 14 à 40
            progress = (currentSize - 14f).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    val sz = (progress + 14).toFloat()
                    sizeLabel.text = "Taille : ${sz.toInt()} sp"
                    prefs.edit().putFloat("text_size", sz).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        layout.addView(sizeLabel)
        layout.addView(sizeSeek)

        setContentView(layout)
    }
}
