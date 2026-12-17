package com.yallasevapartner.ui.activities.about_app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.LocationSettingsResponse
import com.google.android.gms.location.LocationSettingsStatusCodes
import com.google.android.gms.location.SettingsClient
import com.google.android.gms.tasks.Task
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityEnableLocationBinding
import com.yallasevapartner.ui.activities.BaseActivity
import com.yallasevapartner.ui.activities.HomeActivity
import com.yallasevapartner.ui.activities.LoginActivity
import com.yallasevapartner.utils.SharedPreferencesHelper
import java.util.Locale

class EnableLocationActivity : BaseActivity() {
    lateinit var binding: ActivityEnableLocationBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    private val locationSettingsRequestCode = 123


    private val permissionId = 2
    private lateinit var mFusedLocationClient: FusedLocationProviderClient

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityEnableLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)


        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(this)

        lightStatusBar()
        checkNotificationPermission()

        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        )

        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@EnableLocationActivity,this, ContextCompat.getDrawable(
                this@EnableLocationActivity,R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }

        binding.btnEnable.setOnClickListener {
            if (binding.btnEnable.text=="Done")
            {
                getCurrentLocation()

                sharedPreferencesHelper.putString("KeyIsLocationEnabled","true")
                val isAlreadyLoggedIn=sharedPreferencesHelper.getString("KeyIsAlreadyLoggedIn","false")
                if(isAlreadyLoggedIn=="true"){
                    val intent =Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                else{
                    val intent =Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
            else{
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Enabling...",0)
                binding.btnEnable.text = ""

                checkLocationSettings()
            }
        }

    }




    private fun isLocationEnabled(): Boolean {
        val locationManager: LocationManager =
            getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
            LocationManager.NETWORK_PROVIDER
        )
    }

    private fun checkPermissions(): Boolean {

        Log.d("TAG4545", "getLocation: 03")
        return ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }
    private fun requestPermissions() {

        Log.d("TAG4545", "getLocation: 04")
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            ),
            permissionId
        )
    }


    @SuppressLint("MissingPermission", "SetTextI18n")
    fun getCurrentLocation() {
        Log.d("TAG4545", "getLocation: 02")
        if (checkPermissions()) {
            Log.d("TAG4545", "getLocation: if1")
            if (isLocationEnabled()) {

                Log.d("TAG4545", "getLocation: if2")
                mFusedLocationClient.lastLocation.addOnCompleteListener(this) { task ->
                    val location: Location? = task.result
                    if (location != null) {
                        Log.d("TAG4545", "getLocation: is not null")

                        try {
                            val geocoder = Geocoder(this, Locale.getDefault())
                            val list: MutableList<Address>? =
                                geocoder.getFromLocation(location.latitude, location.longitude, 1)

                            val list0=list?.get(0)
                            val listAddress0=list0?.getAddressLine(0)
                            val country=list0?.countryName.toString()
                            Log.d("TAG4545", "getLocation: " +
                                    "\n\"Latitude\\n${list0?.latitude}\"" +
                                    "\nLongitude\\n${list0?.longitude}" +
                                    "\nCountry Name\\n${country}" +
                                    "\nLocality\\n${list0?.locality}" +
                                    "\nPostalCode\\n${list0?.postalCode}" +
                                    "\nAddress\\n${listAddress0}")



                            sharedPreferencesHelper.putString("KeyCurrentLat",list0?.latitude.toString())
                            sharedPreferencesHelper.putString("KeyCurrentLong",list0?.longitude.toString())

                            sharedPreferencesHelper.putString("KeyCurrentLocation",listAddress0.toString())

                            sharedPreferencesHelper.putString("KeyCurrentCity",list0?.locality.toString())
                            sharedPreferencesHelper.putString("KeyCurrentCountry",country)


//                            var arr= listAddress0?.split(", ")
//                            var size=arr?.size
//                            if(size != null) {
//                                val city=arr?.get(size-3)
//                                Log.d("TAG", "getCityCountry: $city")
//                            }

                            sharedPreferencesHelper.putBoolean("KeyIsLocationSaved",true)

                            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                            binding.btnEnable.text="Done"
                        }
                        catch (e:Exception){
                            Log.d("MyTAG", "getLocation Error:$e")
//                            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
//                            binding.btnEnable.text="Enable"
                        }
                    }
                    else{
                        Log.d("TAG4545", "getLocation: is null")
//                        showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
//                        binding.btnEnable.text="Enable"
                    }
                }
            } else {
                Log.d("TAG4545", "getLocation: else2")
                Toast.makeText(this, "Please turn on location", Toast.LENGTH_LONG).show()
                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                startActivity(intent)
            }
        } else {

            Log.d("TAG4545", "getLocation: else1")
            requestPermissions()
        }
    }

    @SuppressLint("MissingSuperCall")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        if (requestCode == permissionId) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                Log.d("TAG4545", "Location access is granted.")
                getCurrentLocation()
            }
            else{
                Log.d("TAG4545", "Location access is denied!")
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                binding.btnEnable.text="Enable"
            }
        }
    }


    private fun checkLocationSettings() {
        val locationRequest = LocationRequest.create()
            .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)

        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)

        val client: SettingsClient = LocationServices.getSettingsClient(this)
        val task: Task<LocationSettingsResponse> = client.checkLocationSettings(builder.build())

        task.addOnCompleteListener { task ->
            try {
                val response = task.getResult(ApiException::class.java)
                // All location settings are satisfied. The client can initialize location requests here.
                Log.d("TAG4545", "Location settings are satisfied")
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                binding.btnEnable.text="Done"
                getCurrentLocation() // User has turned on the location, proceed to get the location
            } catch (exception: ApiException) {
                when (exception.statusCode) {
                    LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> {
                        // Location settings are not satisfied, but this can be fixed by showing the user a dialog.
                        try {
                            // Show the dialog by calling startResolutionForResult(),
                            // and check the result in onActivityResult().
                            val resolvableApiException = exception as ResolvableApiException
                            resolvableApiException.startResolutionForResult(
                                this,
                                locationSettingsRequestCode
                            )
                        } catch (e: IntentSender.SendIntentException) {
                            // Ignore the error.
                        }
                    }
                    LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE -> {
                        // Location settings are not satisfied, and no way to fix the settings. Show a toast.
                        Toast.makeText(
                            this,
                            "Location settings are not satisfied. Please enable location manually.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == locationSettingsRequestCode) {
            if (resultCode == Activity.RESULT_OK) {
                // User has turned on the location, proceed to get the location
                Log.d("TAG4545", "User turned on location")
                Toast.makeText(
                    this,
                    "Location is turned on.",
                    Toast.LENGTH_SHORT
                ).show()
                getCurrentLocation()
            } else {
                // User did not turn on the location, show a toast or take appropriate action
                Log.d("TAG4545", "User did not turn on location")
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                binding.btnEnable.text="Enable"
                Toast.makeText(
                    this,
                    "Location is still off!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


}