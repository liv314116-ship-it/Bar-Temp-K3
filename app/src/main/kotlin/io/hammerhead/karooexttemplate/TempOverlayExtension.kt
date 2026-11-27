package io.hammerhead.karooexttemplate

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import io.hammerhead.karooext.KarooSystemService
import io.hammerhead.karooext.extension.KarooExtension
import io.hammerhead.karooext.models.DataType
import io.hammerhead.karooext.models.OnStreamState
import io.hammerhead.karooext.models.RideState
import io.hammerhead.karooext.models.StreamState
import java.util.Locale

class TempOverlayExtension : KarooExtension("temp_overlay_ext", "1.1.0"),
    SharedPreferences.OnSharedPreferenceChangeListener {

    private lateinit var karooSystem: KarooSystemService
    private lateinit var prefs: SharedPreferences
    private var windowManager: WindowManager? = null
    private var overlayView: TextView? = null

    private var streamConsumerId: String? = null
    private var rideStateConsumerId: String? = null

    private var lastRawTemp: Double? = null
    private var isRideActive: Boolean = false

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences("temp_prefs", Context.MODE_PRIVATE)
        prefs.registerOnSharedPreferenceChangeListener(this)

        karooSystem = KarooSystemService(this)
        karooSystem.connect { connected ->
            if (connected) {
                setupOverlay()
                observeRideState()
                startTemperatureStream()
            }
        }
    }

    private fun setupOverlay() {
        if (!Settings.canDrawOverlays(this)) return

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        overlayView = TextView(this).apply {
            text = "--.-°C"
            typeface = Typeface.DEFAULT_BOLD
            setPadding(24, 8, 24, 8)
            visibility = View.GONE // Masqué par défaut hors sortie
        }

        applyVisualPreferences()

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = 12
        }

        windowManager?.addView(overlayView, params)
    }

    // Met à jour l'apparence et la valeur instantanément
    private fun applyVisualPreferences() {
        val opacity = prefs.getFloat("opacity", 0.85f)
        val textSizeSp = prefs.getFloat("text_size", 22f)
        val bgColor = prefs.getInt("bg_color", Color.BLACK)
        val textColor = prefs.getInt("text_color", Color.WHITE)
        val offset = prefs.getFloat("offset", 0.0f)

        overlayView?.post {
            overlayView?.apply {
                alpha = opacity
                textSize = textSizeSp
                setBackgroundColor(bgColor)
                setTextColor(textColor)
                lastRawTemp?.let { raw ->
                    text = String.format(Locale.getDefault(), "%.1f°C", raw + offset)
                }
            }
        }
    }

    // Écoute les changements de réglages en temps réel
    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        applyVisualPreferences()
    }

    // Masque l'overlay en dehors d'une sortie
    private fun observeRideState() {
        rideStateConsumerId = karooSystem.addConsumer { rideState: RideState ->
            isRideActive = rideState !is RideState.Idle
            overlayView?.post {
                overlayView?.visibility = if (isRideActive) View.VISIBLE else View.GONE
            }
        }
    }

    private fun startTemperatureStream() {
        streamConsumerId = karooSystem.addConsumer(
            OnStreamState.StartStreaming(DataType.Type.TEMPERATURE)
        ) { event: OnStreamState ->
            val state = event.state
            if (state is StreamState.Streaming) {
                val rawTemp = state.dataPoint.singleValue ?: return@addConsumer
                lastRawTemp = rawTemp
                val offset = prefs.getFloat("offset", 0.0f)

                overlayView?.post {
                    overlayView?.text = String.format(Locale.getDefault(), "%.1f°C", rawTemp + offset)
                }
            }
        }
    }

    override fun onDestroy() {
        prefs.unregisterOnSharedPreferenceChangeListener(this)
        streamConsumerId?.let { karooSystem.removeConsumer(it) }
        rideStateConsumerId?.let { karooSystem.removeConsumer(it) }
        overlayView?.let { windowManager?.removeView(it) }
        karooSystem.disconnect()
        super.onDestroy()
    }
}
