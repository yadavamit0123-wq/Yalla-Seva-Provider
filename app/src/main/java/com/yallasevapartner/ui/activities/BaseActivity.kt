package com.yallasevapartner.ui.activities

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.StateListDrawable
import android.graphics.drawable.shapes.RoundRectShape
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import com.bumptech.glide.Glide
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.yallasevapartner.R
import com.yallasevapartner.databinding.LayoutCustomImageViewerDialogBinding
import com.yallasevapartner.utils.AmazonS3Uploader
import com.yallasevapartner.utils.SharedPreferencesHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

open class BaseActivity: AppCompatActivity() {

    private val CAMERA_PERMISSION_REQUEST = 100
    private val GALLERY_PERMISSION_REQUEST = 101
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private val locationSettingsRequestCode = 123


    private val permissionId = 2
    private lateinit var mFusedLocationClient: FusedLocationProviderClient
    fun focusOnView(editText: EditText,scrollView: ScrollView) {
        scrollView.post {
            scrollView.scrollTo(0, editText.top)
            editText.requestFocus()
        }
    }
    fun setTextChangeListener(vararg editTexts: EditText) {
        editTexts.forEach { editText ->
            editText.doOnTextChanged { text, start, before, count ->
                editText.isSelected = false
            }
        }
    }

    fun checkNotificationPermission(){

        if (Build.VERSION.SDK_INT >= 33) {
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotificationPermissionGranted = true
        }

    }
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            hasNotificationPermissionGranted = isGranted
            if (!isGranted) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (Build.VERSION.SDK_INT >= 33) {
                        if (shouldShowRequestPermissionRationale(android.Manifest.permission.POST_NOTIFICATIONS)) {
                            showNotificationPermissionRationale()
                        } else {
                            showSettingDialog()
                        }
                    }
                }
            } else {
                Log.d("MyTAG", "Notification permission granted")

            }
        }

    private fun showSettingDialog() {
        MaterialAlertDialogBuilder(this, com.google.android.material.R.style.MaterialAlertDialog_Material3)
            .setTitle("Notification Permission")
            .setMessage("Notification permission is required, Please allow notification permission from setting")
            .setPositiveButton("Ok") { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showNotificationPermissionRationale() {

        MaterialAlertDialogBuilder(this, com.google.android.material.R.style.MaterialAlertDialog_Material3)
            .setTitle("Alert")
            .setMessage("Notification permission is required, to show notification")
            .setPositiveButton("Ok") { _, _ ->
                if (Build.VERSION.SDK_INT >= 33) {
                    notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    var hasNotificationPermissionGranted = false

    fun showLoaderWithTextOnButton(cl:ConstraintLayout,tv:TextView,msg:String,code:Int){
        if(code==0){
            cl.visibility = View.VISIBLE
            tv.text = msg
        }
        else{
            cl.visibility=View.GONE
            tv.text=""
        }


    }

    fun animFadeInOut(con: Context): Animation {
        val animFadeInOut: Animation =
            AnimationUtils.loadAnimation(con, R.anim.fade_in_out)
        return animFadeInOut
    }

    ///
    fun createRippleDrawable(context: Context, imageView: ImageView, contentDrawable: Drawable?): RippleDrawable {
        imageView.isClickable = true
        imageView.isFocusable = true

        // Set the tint mode to src_in
        imageView.setColorFilter(
            ContextCompat.getColor(context, R.color.transparent_color),
            PorterDuff.Mode.SRC_IN
        )
        val rippleColor=ContextCompat
            .getColor(context, R.color.color_dark_highlight)
        val rippleDrawable = RippleDrawable(
            ColorStateList.valueOf(rippleColor),
            contentDrawable,
            null
        )
        return rippleDrawable
    }
    fun createRippleDrawable(context: Context, button: Button, contentDrawable: Drawable?): RippleDrawable {
        button.isClickable = true
        button.isFocusable = true

        val rippleColor=ContextCompat
            .getColor(context, R.color.color_dark_highlight)
        val rippleDrawable = RippleDrawable(
            ColorStateList.valueOf(rippleColor),
            contentDrawable,
            null
        )
        return rippleDrawable
    }


    fun createRippleDrawable(context: Context, textView: TextView, contentDrawable: Drawable?): RippleDrawable {
        textView.isClickable = true
        textView.isFocusable = true

        val rippleColor=ContextCompat
            .getColor(context, R.color.color_dark_highlight)
        val rippleDrawable = RippleDrawable(
            ColorStateList.valueOf(rippleColor),
            contentDrawable,
            null
        )
        return rippleDrawable
    }

    fun createRippleRadiusDrawable(context: Context, textView: TextView, contentDrawable: Drawable?,radius:Int): RippleDrawable {
        // Make the TextView clickable and focusable
        textView.isClickable = true
        textView.isFocusable = true

        val rippleColor = ContextCompat.getColor(context, R.color.color_dark_highlight)
        val radius = context.resources.displayMetrics.density * radius // 10dp in pixels

        // Create a ShapeDrawable with rounded corners as the mask
        val maskDrawable = ShapeDrawable().apply {
            shape = RoundRectShape(floatArrayOf(radius, radius, radius, radius, radius, radius, radius, radius), null, null)
            paint.color = rippleColor
        }

        // Create the RippleDrawable with ColorStateList, contentDrawable, and null for maskDrawable
        val rippleDrawable = RippleDrawable(
            ColorStateList.valueOf(rippleColor),
            contentDrawable,
            maskDrawable
        )

        return rippleDrawable
    }


    fun createRippleRadiusDrawable(context: Context, imageView: ImageView, contentDrawable: Drawable?,radius:Int): RippleDrawable {
        // Make the TextView clickable and focusable
        imageView.isClickable = true
        imageView.isFocusable = true

        val rippleColor = ContextCompat.getColor(context, R.color.color_dark_highlight)
        val radius = context.resources.displayMetrics.density * radius // 10dp in pixels

        // Create a ShapeDrawable with rounded corners as the mask
        val maskDrawable = ShapeDrawable().apply {
            shape = RoundRectShape(floatArrayOf(radius, radius, radius, radius, radius, radius, radius, radius), null, null)
            paint.color = rippleColor
        }

        // Create the RippleDrawable with ColorStateList, contentDrawable, and null for maskDrawable
        val rippleDrawable = RippleDrawable(
            ColorStateList.valueOf(rippleColor),
            contentDrawable,
            maskDrawable
        )

        return rippleDrawable
    }
    ///


    // Assuming you have an EditText instance named editText

    fun genderDrawable(drawableSelected: Drawable,drawableUnselected: Drawable): StateListDrawable {
        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),  // Focused state
            intArrayOf(-android.R.attr.state_checked)  // Unfocused state
        )

        val arrDrawable=ArrayList<Drawable>()
        arrDrawable.clear()
        arrDrawable.add(drawableSelected)
        arrDrawable.add(drawableUnselected)

        val selector = StateListDrawable()

        for (i in arrDrawable.indices) {
            val drawable = arrDrawable[i]
            val stateSet = states[i]
            selector.addState(stateSet, drawable)
        }

//        editText.background = selector

        return selector
    }

    fun fullScreenOnly() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            )
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES

            window.decorView.setOnApplyWindowInsetsListener { view, windowInsets ->
                view.onApplyWindowInsets(windowInsets)
            }
        } else {
            // For API levels below 28, only apply FLAG_LAYOUT_NO_LIMITS without cutout settings
            window.setFlags(
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            )
        }
    }
    /*fun fullScreen() {
        *//*window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        )*//*
        window.attributes.layoutInDisplayCutoutMode =
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        *//*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        }*//*


        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
//        windowInsetsController.systemBarsBehavior =
//            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        window.decorView.setOnApplyWindowInsetsListener { view, windowInsets ->
//            windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())
//            windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
            view.onApplyWindowInsets(windowInsets)
        }
    }*/
    fun hideNavButton(){
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR)
    }
    fun lightStatusBar(){

        window.statusBarColor= ContextCompat.getColor(this, R.color.white)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR)
    }
    fun setNavBarColorWhite(){
        window.navigationBarColor = ContextCompat.getColor(this, R.color.white)
    }
    fun setStatusBarColor(color: Int) {
        window.statusBarColor= ContextCompat.getColor(this,color)
    }


    fun getLocation() {

        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        Log.d("TAG4545", "getLocation: 02")
        if (checkPermissions()) {
            Log.d("TAG4545", "getLocation: if1")
            if (isLocationEnabled()) {

                Log.d("TAG4545", "getLocation: if2")
                if(ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED
                ) {

                    return
                }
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


                            sharedPreferencesHelper= SharedPreferencesHelper.getInstance(this)

                            sharedPreferencesHelper.putString("KeyCurrentLat",list0?.latitude.toString())
                            sharedPreferencesHelper.putString("KeyCurrentLong",list0?.longitude.toString())

                            sharedPreferencesHelper.putString("KeyCurrentLocation",listAddress0.toString())

                            sharedPreferencesHelper.putString("KeyCurrentCity",list0?.locality.toString())
                            sharedPreferencesHelper.putString("KeyCurrentCountry",country)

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

    fun showProfilePicDialog(context: Context, ivPic:ImageView, imageUrl:String,gender:String) {
        ivPic.isEnabled=false
        val builder = AlertDialog.Builder(context)
        //builder.setTitle("Alert!")

        R.layout.layout_custom_image_viewer_dialog
        val picViewerBinding= LayoutCustomImageViewerDialogBinding
            .inflate(layoutInflater)
        builder.setView(picViewerBinding.root)

        picViewerBinding.ivImage.setImageResource(R.drawable.img_gray)

        if(imageUrl.isNotEmpty()){
            Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.loading_gif)
                .error(if (gender == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                .into(picViewerBinding.ivImage)
        }
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        dialog.setOnDismissListener {
            ivPic.isEnabled=true
        }

    }


    fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_REQUEST
        )
    }

    fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }



    fun uploadPdf(uri: Uri,
//                  llLoader: LinearLayout, editText: EditText,
                  callback: (resUrl: String) -> Unit) {
        // Show loader
//        llLoader.visibility = View.VISIBLE
        Log.d("TAG4784","Selected URI: $uri")

        var getUrl = ""

        val pdfFile = getFileFromUri(uri) // Convert URI to File

        val pdfName = pdfFile.name

        // Rename the file before uploading (e.g., document_<current_time>.pdf)
        val renamedPdfFile = renamePdfFile(pdfFile)

        // Coroutine to upload the renamed file
        CoroutineScope(Dispatchers.Main).launch {
            val defUrl = async { AmazonS3Uploader.uploadFile(renamedPdfFile, 2, this@BaseActivity) }
            defUrl.join()
            val pdfUrl = defUrl.await().toString()

            // Replace the name in the URL with "document_<current_time>.pdf"
            val finalUrl = pdfUrl.replace(pdfFile.name, renamedPdfFile.name)

            // Use the modified URL as needed (for example, saving or displaying)
            getUrl = finalUrl
            getUrl?.let { callback(it) }

            // Set the original PDF name in etUploadDoc (without uploading yet)
//            editText.setText(""+pdfName)
//            // Hide loader
//            llLoader.visibility = View.GONE
        }
    }

    private fun getFileFromUri(uri: Uri): File {
        val returnCursor = this.contentResolver.query(uri, null, null, null, null)
        returnCursor?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            cursor.moveToFirst()

            val fileName = cursor.getString(nameIndex)
            val inputStream = this.contentResolver.openInputStream(uri)
            val tempFile = File(this.cacheDir, fileName)
            inputStream?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            return tempFile
        }
        return File("")
    }
    private fun renamePdfFile(pdfFile: File): File {
        // Define a new name using "document_<current_time>.pdf"
        val newFileName = "document_${System.currentTimeMillis()}.pdf"
        val renamedFile = File(this.cacheDir, newFileName)

        // Copy the original PDF content to the renamed file
        pdfFile.copyTo(renamedFile, overwrite = true)

        return renamedFile
    }

}