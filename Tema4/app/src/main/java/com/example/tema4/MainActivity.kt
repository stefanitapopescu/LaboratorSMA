package com.example.tema4

import android.content.Context
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {
    
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    
    private lateinit var rootLayout: LinearLayout
    private lateinit var titleText: TextView
    private lateinit var xValueText: TextView
    private lateinit var yValueText: TextView
    private lateinit var zValueText: TextView
    private lateinit var magnitudeText: TextView
    private lateinit var shakeCountText: TextView
    private lateinit var statusText: TextView
    
    private var lastUpdate: Long = 0
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private var shakeCount = 0
    
    private val SHAKE_THRESHOLD = 15f
    private val TIME_THRESHOLD = 100L
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        
        createUI()
        
        if (accelerometer == null) {
            statusText.text = "Accelerometrul nu este disponibil pe acest dispozitiv!"
            statusText.setTextColor(Color.RED)
        } else {
            statusText.text = "Accelerometru detectat și activ"
            statusText.setTextColor(Color.GREEN)
        }
    }
    
    private fun createUI() {
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
            setBackgroundColor(Color.parseColor("#F5F5F5"))
        }
        
        titleText = TextView(this).apply {
            text = "Monitor Accelerometru"
            textSize = 28f
            setTextColor(Color.parseColor("#1976D2"))
            setPadding(0, 20, 0, 40)
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        }
        rootLayout.addView(titleText)
        
        statusText = TextView(this).apply {
            text = "Inițializare..."
            textSize = 16f
            setPadding(0, 0, 0, 30)
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        }
        rootLayout.addView(statusText)
        
        xValueText = TextView(this).apply {
            text = "X: 0.00 m/s²"
            textSize = 20f
            setTextColor(Color.parseColor("#D32F2F"))
            setPadding(0, 10, 0, 10)
        }
        rootLayout.addView(xValueText)
        
        yValueText = TextView(this).apply {
            text = "Y: 0.00 m/s²"
            textSize = 20f
            setTextColor(Color.parseColor("#388E3C"))
            setPadding(0, 10, 0, 10)
        }
        rootLayout.addView(yValueText)
        
        zValueText = TextView(this).apply {
            text = "Z: 0.00 m/s²"
            textSize = 20f
            setTextColor(Color.parseColor("#1976D2"))
            setPadding(0, 10, 0, 10)
        }
        rootLayout.addView(zValueText)
        
        magnitudeText = TextView(this).apply {
            text = "Magnitudine: 0.00 m/s²"
            textSize = 18f
            setTextColor(Color.parseColor("#7B1FA2"))
            setPadding(0, 30, 0, 10)
        }
        rootLayout.addView(magnitudeText)
        
        shakeCountText = TextView(this).apply {
            text = "Zguduituri detectate: 0"
            textSize = 22f
            setTextColor(Color.parseColor("#F57C00"))
            setPadding(0, 30, 0, 10)
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        }
        rootLayout.addView(shakeCountText)
        
        TextView(this).apply {
            text = "\n\nZgudui dispozitivul pentru a detecta mișcarea!"
            textSize = 14f
            setTextColor(Color.GRAY)
            setPadding(0, 20, 0, 0)
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        }.also { rootLayout.addView(it) }
        
        setContentView(rootLayout)
    }
    
    override fun onResume() {
        super.onResume()
        accelerometer?.also { acc ->
            sensorManager.registerListener(
                this,
                acc,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }
    
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }
    
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            
            xValueText.text = String.format("X: %.2f m/s²", x)
            yValueText.text = String.format("Y: %.2f m/s²", y)
            zValueText.text = String.format("Z: %.2f m/s²", z)
            
            val magnitude = sqrt(x * x + y * y + z * z)
            magnitudeText.text = String.format("Magnitudine: %.2f m/s²", magnitude)
            
            val currentTime = System.currentTimeMillis()
            
            if ((currentTime - lastUpdate) > TIME_THRESHOLD) {
                val diffTime = currentTime - lastUpdate
                lastUpdate = currentTime
                
                val deltaX = kotlin.math.abs(x - lastX)
                val deltaY = kotlin.math.abs(y - lastY)
                val deltaZ = kotlin.math.abs(z - lastZ)
                
                val speed = (deltaX + deltaY + deltaZ) / diffTime * 10000
                
                if (speed > SHAKE_THRESHOLD) {
                    shakeCount++
                    shakeCountText.text = "Zguduituri detectate: $shakeCount"
                    
                    rootLayout.setBackgroundColor(Color.parseColor("#FFEB3B"))
                    rootLayout.postDelayed({
                        rootLayout.setBackgroundColor(Color.parseColor("#F5F5F5"))
                    }, 200)
                }
                
                lastX = x
                lastY = y
                lastZ = z
            }
        }
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        when (accuracy) {
            SensorManager.SENSOR_STATUS_UNRELIABLE -> {
                statusText.text = "Acuratețe: Nesigur"
                statusText.setTextColor(Color.RED)
            }
            SensorManager.SENSOR_STATUS_ACCURACY_LOW -> {
                statusText.text = "Acuratețe: Scăzută"
                statusText.setTextColor(Color.parseColor("#FF9800"))
            }
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> {
                statusText.text = "Acuratețe: Medie"
                statusText.setTextColor(Color.parseColor("#4CAF50"))
            }
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> {
                statusText.text = "Acuratețe: Înaltă"
                statusText.setTextColor(Color.GREEN)
            }
        }
    }
}