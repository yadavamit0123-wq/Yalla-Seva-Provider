package com.yallasevapartner.ui.activities

import android.Manifest
import android.app.AlertDialog
import android.content.Context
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
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.bumptech.glide.Glide
import com.yallasevapartner.R
import com.yallasevapartner.adapters.CustomSliderAdapter
import com.yallasevapartner.databinding.LayoutCustomImageViewerDialogBinding
import java.io.IOException
import java.util.Locale

open class BaseFragment: Fragment() {

    private val CAMERA_PERMISSION_REQUEST = 100
    private val GALLERY_PERMISSION_REQUEST = 101

    fun focusOnView(editText: EditText,scrollView: ScrollView) {
        scrollView.post {
            scrollView.scrollTo(0, editText.top)
            editText.requestFocus()
        }
    }
    fun getAddressFromPincode(pincode: String, llLoaderPincode: LinearLayout): Address? {
        llLoaderPincode.visibility=View.VISIBLE
        val geocoder = Geocoder(requireContext(), Locale.getDefault())

        return try {
            val addresses: MutableList<Address>? = geocoder.getFromLocationName(pincode, 1)
            if (addresses?.isNotEmpty() == true) {
                addresses[0]
            } else {
                null
            }
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }
    fun setTextChangeListener(vararg editTexts: EditText) {
        editTexts.forEach { editText ->
            editText.doOnTextChanged { text, start, before, count ->
                editText.isSelected = false
            }
        }
    }


    fun showLoaderWithTextOnButton(cl: ConstraintLayout, tv: TextView, msg:String, code:Int){
        if(code==0){
            cl.visibility = View.VISIBLE
            tv.text = msg
        }
        else{
            cl.visibility= View.GONE
            tv.text=""
        }


    }

    fun animFadeInOut(context: Context){
        val animFadeInOut: Animation =
            AnimationUtils.loadAnimation(context, R.anim.fade_in_out)
    }
    fun createRippleDrawable(
        context: Context,
        imageView: ImageView,
        contentDrawable: Drawable?
    ): RippleDrawable {
        // Make the ImageView clickable and focusable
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

    fun createRippleRadiusDrawable(context: Context, textView: TextView, contentDrawable: Drawable?,radius: Int): RippleDrawable {
        // Make the TextView clickable and focusable
        textView.isClickable = true
        textView.isFocusable = true

        val rippleColor = ContextCompat.getColor(context, R.color.highlight_app_blue)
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

    fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
    fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            requireActivity(),
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_REQUEST
        )
    }


    fun showBannerImageSlide(
        context: Context,
        arrSliderImages: ArrayList<String>,
        viewPager: ViewPager,
        llDots: LinearLayout,
        autoSlide: Boolean = false
    ) {
        val sliderAdapter = CustomSliderAdapter(context, arrSliderImages)
        viewPager.adapter = sliderAdapter

        // Check if there's only one image in the slider
        if (arrSliderImages.size == 1) {
            // Clear dots layout if it contains any views
            llDots.removeAllViews()

            // Disable swipe paging and return as no further setup is required for a single image
            viewPager.setOnTouchListener { _, _ -> true }
            return
        }

        // Step 1: Create dots dynamically based on the number of images
        val dots = arrayOfNulls<ImageView>(arrSliderImages.size)
        llDots.removeAllViews() // Clear any previous dots

        for (i in dots.indices) {
            dots[i] = ImageView(context).apply {
                setImageResource(R.drawable.dot_inactive) // Use your inactive dot drawable
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(8, 0, 8, 0) }
                layoutParams = params
            }
            llDots.addView(dots[i])
        }

        // Step 2: Set the first dot as active
        if (dots.isNotEmpty()) {
            dots[0]?.setImageResource(R.drawable.dot_active) // Use your active dot drawable
        }

        // Step 3: Listen for page changes to update the dots
        viewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}

            override fun onPageSelected(position: Int) {
                for (i in dots.indices) {
                    dots[i]?.setImageResource(R.drawable.dot_inactive) // Set all dots to inactive
                }
                dots[position]?.setImageResource(R.drawable.dot_active) // Highlight the current dot
            }

            override fun onPageScrollStateChanged(state: Int) {}
        })

        // Step 4: Auto-slide functionality
        if (autoSlide) {
            var currentIndex = 0
            val handler = Handler(Looper.getMainLooper())
            val runnable = object : Runnable {
                override fun run() {
                    viewPager.setCurrentItem(currentIndex, true)
                    currentIndex = (currentIndex + 1) % arrSliderImages.size
                    handler.postDelayed(this, 2000) // Set delay here as per your requirement
                }
            }
            handler.postDelayed(runnable, 2000) // Initial delay for starting auto-slide
        }
    }

}