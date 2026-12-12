package com.custom.carui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity(), LocationListener {

    private lateinit var txtClock: TextView
    private lateinit var txtSpeed: TextView
    private lateinit var audioManager: AudioManager
    private val clockHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveMode()
        setContentView(R.layout.activity_main)

        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        txtClock = findViewById(R.id.txtClock)
        txtSpeed = findViewById(R.id.txtSpeed)

        startClock()
        setupButtons()
        setupGpsSpeed()
    }

    private fun enableImmersiveMode() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        )
    }

    private fun startClock() {
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        clockHandler.post(object : Runnable {
            override fun run() {
                txtClock.text = formatter.format(Date())
                clockHandler.postDelayed(this, 10000)
            }
        })
    }

    private fun setupButtons() {
        // Bluetooth AVRCP Medya Komutları (Telefonda uygulama gerektirmez)
        findViewById<ImageButton>(R.id.btnPrev).setOnClickListener {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
        findViewById<ImageButton>(R.id.btnPlayPause).setOnClickListener {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        }
        findViewById<ImageButton>(R.id.btnNext).setOnClickListener {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        }

        // Navigasyon (Google Maps veya yüklü harita uygulaması)
        val openMap = View.OnClickListener {
            val mapIntent = packageManager.getLaunchIntentForPackage("com.google.android.apps.maps")
                ?: Intent(Intent.ACTION_VIEW)
            startActivity(mapIntent)
        }
        findViewById<ImageButton>(R.id.btnNav).setOnClickListener(openMap)
        findViewById<TextView>(R.id.btnLaunchMaps).setOnClickListener(openMap)

        // Telefon / Bluetooth Arama Ekranı
        findViewById<ImageButton>(R.id.btnPhone).setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL))
        }

        // Sistem Ayarları
        findViewById<ImageButton>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun sendMediaKey(keyCode: Int) {
        val downEvent = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
        val upEvent = KeyEvent(KeyEvent.ACTION_UP, keyCode)
        audioManager.dispatchMediaKeyEvent(downEvent)
        audioManager.dispatchMediaKeyEvent(upEvent)
    }

    private fun setupGpsSpeed() {
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 101)
            return
        }
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1f, this)
    }

    override fun onLocationChanged(location: Location) {
        if (location.hasSpeed()) {
            val kmh = (location.speed * 3.6).toInt()
            txtSpeed.text = "$kmh km/h"
        }
    }
}