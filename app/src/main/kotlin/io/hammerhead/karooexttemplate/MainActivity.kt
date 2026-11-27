package io.hammerhead.karooexttemplate

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("temp_prefs", Context.MODE_PRIVATE)

        val scrollView = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.BLACK)
        }

        // 1. Permission Overlay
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
                    Toast.makeText(this@MainActivity, "Permission active", Toast.LENGTH_SHORT).show()
                }
            }
        }
        layout.addView(permButton)

        // 2. Offset (-10.0°C à +10.0°C)
        var currentOffset = prefs.getFloat("offset", 0.0f)
        val offsetLabel = TextView(this).apply {
            text = String.format(Locale.getDefault(), "Offset : %+.1f °C", currentOffset)
            textSize = 18f
            setTextColor(Color.WHITE)
        }
        val offsetSeek = SeekBar(this).apply {
            max = 200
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

        // 3. Opacité (20% à 100%)
        val currentOpacity = prefs.getFloat("opacity", 0.85f)
        val opacityLabel = TextView(this).apply {
            text = "Opacité : ${(currentOpacity * 100).toInt()} %"
            textSize = 18f
            setTextColor(Color.WHITE)
        }
        val opacitySeek = SeekBar(this).apply {
            max = 80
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

        // 4. Taille du texte (14sp à 40sp)
        val currentSize = prefs.getFloat("text_size", 22f)
        val sizeLabel = TextView(this).apply {
            text = "Taille : ${currentSize.toInt()} sp"
            textSize = 18f
            setTextColor(Color.WHITE)
        }
        val sizeSeek = SeekBar(this).apply {
            max = 26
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

        // 5. Couleurs du texte et du fond
        val colors = mapOf(
            "Noir" to Color.BLACK,
            "Blanc" to Color.WHITE,
            "Jaune" to Color.YELLOW,
            "Cyan" to Color.CYAN,
            "Rouge" to Color.RED,
            "Gris" to Color.DKGRAY
        )

        layout.addView(TextView(this).apply { text = "Couleur du texte :"; textSize = 18f; setTextColor(Color.WHITE) })
        layout.addView(createColorRow(colors) { selectedColor ->
            prefs.edit().putInt("text_color", selectedColor).apply()
        })

        layout.addView(TextView(this).apply { text = "Couleur du fond :"; textSize = 18f; setTextColor(Color.WHITE) })
        layout.addView(createColorRow(colors) { selectedColor ->
            prefs.edit().putInt("bg_color", selectedColor).apply()
        })

        scrollView.addView(layout)
        setContentView(scrollView)
    }

    private fun createColorRow(colors: Map<String, Int>, onSelect: (Int) -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            colors.forEach { (name, colorValue) ->
                val btn = Button(this@MainActivity).apply {
                    text = name.take(3)
                    setBackgroundColor(colorValue)
                    setTextColor(if (colorValue == Color.WHITE || colorValue == Color.YELLOW || colorValue == Color.CYAN) Color.BLACK else Color.WHITE)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(4, 4, 4, 4)
                    }
                    setOnClickListener { onSelect(colorValue) }
                }
                addView(btn)
            }
        }
    }
}
