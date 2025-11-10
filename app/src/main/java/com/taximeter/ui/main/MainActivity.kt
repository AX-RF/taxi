package com.taximeter.ui.main

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.material.navigation.NavigationView
import com.taximeter.app.R
import com.taximeter.app.databinding.ActivityMainDrawerBinding
import com.taximeter.fragments.HistoryFragment
import com.taximeter.fragments.MapFragment
import com.taximeter.fragments.MeterFragment
import com.taximeter.fragments.ProfileFragment
import com.taximeter.fragments.SettingsFragment
import pub.devrel.easypermissions.EasyPermissions

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener,
    EasyPermissions.PermissionCallbacks {

    private lateinit var binding: ActivityMainDrawerBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    var currentLocation: Location? = null

    private var toggle: ActionBarDrawerToggle? = null

    var isRideStarted = false
    var isPaused = false
    var totalDistance = 0.0
    var tripStartTime = 0L
    var pausedTime = 0L
    var totalPausedDuration = 0L
    var lastLocation: Location? = null

    var BASE_FARE = 2.5
    var FARE_PER_KM = 1.5
    var FARE_PER_MINUTE = 0.5

    companion object {
        private const val PERMISSION_LOCATION_REQUEST_CODE = 1
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            binding = ActivityMainDrawerBinding.inflate(layoutInflater)
            setContentView(binding.root)

            // Initialize preferences with defaults if cleared
            initializePreferences()

            loadRates()
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

            setupToolbar()
            setupNavigationDrawer()
            setupBottomNavigation()
            setupLocationCallback()
            checkLocationPermission()

            // Reset trip data when app restarts
            resetTripData()

            if (savedInstanceState == null) {
                loadFragment(MeterFragment())
                try {
                    binding.navigationView.setCheckedItem(R.id.nav_meter)
                    binding.bottomNavigation.selectedItemId = R.id.nav_meter
                } catch (e: Exception) {
                    android.util.Log.e(TAG, "Error setting checked item: ${e.message}")
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error in onCreate: ${e.message}", e)
            Toast.makeText(this, "Error initializing app", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun initializePreferences() {
        try {
            val prefs = getSharedPreferences("TaximeterPrefs", MODE_PRIVATE)

            // Check if this is first run or after storage clear
            val isInitialized = prefs.getBoolean("is_initialized", false)

            if (!isInitialized) {
                // Set default values
                prefs.edit().apply {
                    putFloat("base_fare", 2.5f)
                    putFloat("fare_per_km", 1.5f)
                    putFloat("fare_per_minute", 0.5f)
                    putBoolean("is_initialized", true)
                    apply()
                }
                android.util.Log.d(TAG, "Preferences initialized with defaults")
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error initializing preferences: ${e.message}")
        }
    }

    private fun resetTripData() {
        try {
            isRideStarted = false
            isPaused = false
            totalDistance = 0.0
            tripStartTime = 0L
            pausedTime = 0L
            totalPausedDuration = 0L
            lastLocation = null
            android.util.Log.d(TAG, "Trip data reset")
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error resetting trip data: ${e.message}")
        }
    }

    private fun setupToolbar() {
        try {
            setSupportActionBar(binding.toolbar)
            supportActionBar?.apply {
                setDisplayHomeAsUpEnabled(true)
                setHomeButtonEnabled(true)
                title = "TaxiMeter"
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error setting up toolbar: ${e.message}")
        }
    }

    private fun loadRates() {
        try {
            val prefs = getSharedPreferences("TaximeterPrefs", MODE_PRIVATE)
            BASE_FARE = prefs.getFloat("base_fare", 2.5f).toDouble()
            FARE_PER_KM = prefs.getFloat("fare_per_km", 1.5f).toDouble()
            FARE_PER_MINUTE = prefs.getFloat("fare_per_minute", 0.5f).toDouble()

            android.util.Log.d(TAG, "Rates loaded - Base: $BASE_FARE, KM: $FARE_PER_KM, Min: $FARE_PER_MINUTE")
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error loading rates: ${e.message}")
            // Use default values if loading fails
            BASE_FARE = 2.5
            FARE_PER_KM = 1.5
            FARE_PER_MINUTE = 0.5
        }
    }

    fun reloadRates() {
        loadRates()
    }

    private fun setupNavigationDrawer() {
        try {
            toggle = ActionBarDrawerToggle(
                this,
                binding.drawerLayout,
                binding.toolbar,
                R.string.app_name,
                R.string.app_name
            )

            toggle?.let {
                binding.drawerLayout.addDrawerListener(it)
                it.syncState()
            }

            binding.navigationView.setNavigationItemSelectedListener(this)

            android.util.Log.d(TAG, "Navigation drawer setup complete")
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error setting up navigation drawer: ${e.message}", e)
        }
    }

    private fun setupBottomNavigation() {
        try {
            binding.bottomNavigation.setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_meter -> {
                        loadFragment(MeterFragment())
                        binding.navigationView.setCheckedItem(R.id.nav_meter)
                        true
                    }
                    R.id.nav_map -> {
                        loadFragment(MapFragment())
                        binding.navigationView.setCheckedItem(R.id.nav_map)
                        true
                    }
                    R.id.nav_history -> {
                        loadFragment(HistoryFragment())
                        binding.navigationView.setCheckedItem(R.id.nav_history)
                        true
                    }
                    R.id.nav_settings -> {
                        loadFragment(SettingsFragment())
                        binding.navigationView.setCheckedItem(R.id.nav_settings)
                        true
                    }
                    else -> false
                }
            }
            android.util.Log.d(TAG, "Bottom navigation setup complete")
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error setting up bottom navigation: ${e.message}")
        }
    }

    private fun setupLocationCallback() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                try {
                    locationResult.lastLocation?.let { location ->
                        currentLocation = location
                        updateLocation(location)
                    }
                } catch (e: Exception) {
                    android.util.Log.e(TAG, "Error in location callback: ${e.message}")
                }
            }
        }
    }

    private fun checkLocationPermission() {
        try {
            val perms = arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )

            if (EasyPermissions.hasPermissions(this, *perms)) {
                startLocationUpdates()
            } else {
                EasyPermissions.requestPermissions(
                    this,
                    "Location permission needed",
                    PERMISSION_LOCATION_REQUEST_CODE,
                    *perms
                )
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error checking location permission: ${e.message}")
        }
    }

    fun startLocationUpdates() {
        try {
            val locationRequest = LocationRequest.create().apply {
                interval = 2000
                fastestInterval = 1000
                priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            }

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    Looper.getMainLooper()
                )
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error starting location updates: ${e.message}")
        }
    }

    private fun updateLocation(location: Location) {
        try {
            if (isRideStarted && !isPaused) {
                lastLocation?.let { last ->
                    val distance = last.distanceTo(location)
                    if (distance > 5) {
                        totalDistance += distance
                    }
                }
                lastLocation = location
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error updating location: ${e.message}")
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        try {
            when (item.itemId) {
                R.id.nav_meter -> loadFragment(MeterFragment())
                R.id.nav_map -> loadFragment(MapFragment())
                R.id.nav_history -> loadFragment(HistoryFragment())
                R.id.nav_settings -> loadFragment(SettingsFragment())
                R.id.nav_profile -> {
                    val profileFragment = ProfileFragment.newInstance(
                        name = "AYMEN",
                        age = 24,
                        license = "Permis B"
                    )
                    loadFragment(profileFragment)
                }
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error in navigation: ${e.message}", e)
            Toast.makeText(this, "Navigation error", Toast.LENGTH_SHORT).show()
        }
        return true
    }

    private fun loadFragment(fragment: Fragment) {
        try {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commitAllowingStateLoss()
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error loading fragment: ${e.message}", e)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (toggle?.onOptionsItemSelected(item) == true) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    fun getElapsedMinutes(): Double {
        return try {
            if (tripStartTime == 0L) return 0.0
            val currentTime = if (isPaused) pausedTime else System.currentTimeMillis()
            val elapsed = currentTime - tripStartTime - totalPausedDuration
            elapsed / 60000.0
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error calculating elapsed minutes: ${e.message}")
            0.0
        }
    }

    fun calculateTotalFare(): Double {
        return try {
            val distanceKm = totalDistance / 1000.0
            val minutes = getElapsedMinutes()

            // Round DOWN to complete minutes only (not fractional)
            val completeMinutes = kotlin.math.floor(minutes).toInt()

            val distanceFare = distanceKm * FARE_PER_KM
            val timeFare = completeMinutes * FARE_PER_MINUTE

            BASE_FARE + distanceFare + timeFare
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error calculating fare: ${e.message}")
            BASE_FARE
        }
    }

    override fun onBackPressed() {
        try {
            when {
                binding.drawerLayout.isDrawerOpen(GravityCompat.START) -> {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                }
                supportFragmentManager.backStackEntryCount > 0 -> {
                    supportFragmentManager.popBackStack()
                }
                else -> {
                    super.onBackPressed()
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error in onBackPressed: ${e.message}")
            super.onBackPressed()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }

    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        startLocationUpdates()
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        Toast.makeText(this, "Permission denied", Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error removing location updates: ${e.message}")
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        try {
            outState.putBoolean("isRideStarted", isRideStarted)
            outState.putBoolean("isPaused", isPaused)
            outState.putDouble("totalDistance", totalDistance)
            outState.putLong("tripStartTime", tripStartTime)
            outState.putLong("pausedTime", pausedTime)
            outState.putLong("totalPausedDuration", totalPausedDuration)
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error saving instance state: ${e.message}")
        }
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        try {
            isRideStarted = savedInstanceState.getBoolean("isRideStarted", false)
            isPaused = savedInstanceState.getBoolean("isPaused", false)
            totalDistance = savedInstanceState.getDouble("totalDistance", 0.0)
            tripStartTime = savedInstanceState.getLong("tripStartTime", 0L)
            pausedTime = savedInstanceState.getLong("pausedTime", 0L)
            totalPausedDuration = savedInstanceState.getLong("totalPausedDuration", 0L)
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error restoring instance state: ${e.message}")
        }
    }
}