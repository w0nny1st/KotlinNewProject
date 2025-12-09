package com.example.kotlinnewproject

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.kotlinnewproject.databinding.ActivityMainBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMainBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var googleMap: GoogleMap
    private var mapFragment: SupportMapFragment? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }

        if (allGranted) {
            enableMyLocation()
            getCurrentLocation()
            Toast.makeText(this, "Разрешение предоставлено", Toast.LENGTH_SHORT).show()
        } else {
            showDefaultLocation()
            Toast.makeText(this, "Разрешение отклонено", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupMapFragment()

        checkLocationPermission()
    }

    private fun setupMapFragment() {
        mapFragment = SupportMapFragment.newInstance()

        supportFragmentManager.beginTransaction()
            .replace(binding.container.id, mapFragment!!)
            .commit()

        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.uiSettings.isMyLocationButtonEnabled = true

        if (checkLocationPermission()) {
            enableMyLocation()
            getCurrentLocation()
        }
    }

    private fun checkLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun enableMyLocation() {
        if (checkLocationPermission()) {
            googleMap.isMyLocationEnabled = true
        }
    }

    private fun getCurrentLocation() {
        if (!checkLocationPermission()) {
            requestLocationPermissions()
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                location?.let {
                    val currentLatLng = LatLng(it.latitude, it.longitude)

                    googleMap.addMarker(
                        MarkerOptions()
                            .position(currentLatLng)
                            .title("Ваше местоположение")
                    )

                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))

                    Toast.makeText(this, "Местоположение получено", Toast.LENGTH_SHORT).show()
                } ?: run {
                    showDefaultLocation()
                }
            }
            .addOnFailureListener {
                showDefaultLocation()
            }
    }

    private fun requestLocationPermissions() {
        requestPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun showDefaultLocation() {
        val defaultLocation = LatLng(55.7558, 37.6173)
        googleMap.addMarker(
            MarkerOptions()
                .position(defaultLocation)
                .title("Москва")
        )
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10f))
        Toast.makeText(this, "Используется местоположение по умолчанию", Toast.LENGTH_LONG).show()
    }
}