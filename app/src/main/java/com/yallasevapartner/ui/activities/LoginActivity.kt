package com.yallasevapartner.ui.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.Settings
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityLoginBinding
import com.yallasevapartner.models_api.auth.login.req.LoginReq
import com.yallasevapartner.ui.activities.about_app.PrivacyPolicyActivity
import com.yallasevapartner.ui.activities.about_app.TermsConditionsActivity
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper

class LoginActivity : BaseActivity() {
    lateinit var binding: ActivityLoginBinding

    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
//    lateinit var loginViewModel: LoginViewModel

    private val PERMISSION_REQ_ID_RECORD_AUDIO = 22
    private val PERMISSION_REQ_ID_CAMERA = PERMISSION_REQ_ID_RECORD_AUDIO + 1

    companion object {
        const val userType=2
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
//        fullScreenOnly()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        val myDeviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        sharedPreferencesHelper.putString("KeyMyDeviceId",""+myDeviceId)

        val isLocationSaved=sharedPreferencesHelper.getBoolean("KeyIsLocationSaved",true)
        if(!isLocationSaved){
            Log.d("MyTAG","Location not saved.")
            getLocation()
        }
        else{
            Log.d("MyTAG","Location already saved.")
        }
        // Initialize ViewModel
//        loginViewModel = ViewModelProvider(this).get(LoginViewModel::class.java)

        binding.tvCountryCode.registerCarrierNumberEditText(binding.etPhoneNumber)

        binding.ivGoogleLogin.background=createRippleDrawable(this,binding.ivGoogleLogin,
            ContextCompat.getDrawable(this,R.drawable.login_google))


//        binding.ivAppLogoName.setOnClickListener {
//            startActivity(Intent(this,BookingPinActivity::class.java))
//        }

        binding.apply {
            etPhoneNumber.doOnTextChanged { text, start, before, count ->
                tilPhoneNumber.isSelected = false
            }
        }

        binding.btnContinue.setOnClickListener {
            if(binding.etPhoneNumber.text.toString().isEmpty()){
                Toast.makeText(this, "Phone number is required!", Toast.LENGTH_SHORT).show()
                binding.tilPhoneNumber.isSelected=true
            }
            else if(binding.etPhoneNumber.text.toString().trim().length<10){
                Toast.makeText(this, "Invalid phone number!", Toast.LENGTH_SHORT).show()
                binding.tilPhoneNumber.isSelected=true
            }
            else if (!binding.cbTerms.isChecked)
            {
                Toast.makeText(this, "Please accept Terms and Conditions to continue!", Toast.LENGTH_SHORT).show()
            }
            else{
                if (!NetworkUtils.isInternetAvailable(this)) {
                    NetworkUtils.askToEnableInternet(this)
                } else {
                    // Internet connection is available, proceed with your logic
                    showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Verifying...",0)
                    binding.btnContinue.text = ""
                    loginApiCall()

                }


            }
        }

        val str = binding.tvTerms.text
        val ss = SpannableString(str)
        val clickableSpan: ClickableSpan = object : ClickableSpan() {
            var isHighlighted = false // Variable to track highlighting state
            override fun onClick(textView: View) {
                val intent = Intent(this@LoginActivity, TermsConditionsActivity::class.java)
                startActivity(intent)
                // Toggle highlight state
                isHighlighted = !isHighlighted
                // Force redraw to apply or remove highlight
                textView.invalidate()
                // Remove highlight after 0.5 second
                Handler().postDelayed({
                    isHighlighted = false // Reset highlight state after 1 second
                    textView.invalidate() // Force redraw to remove highlight
                }, 500) // 500 milliseconds = 0.5 second
            }
            override fun updateDrawState(ds: TextPaint) {
                ds.isUnderlineText = false
                if (isHighlighted) {
                    ds.bgColor = ContextCompat.getColor(this@LoginActivity, R.color.color_dark_highlight)
                } else {
                    ds.bgColor = Color.TRANSPARENT
                }
            }
        }

        val clickableSpan2: ClickableSpan = object : ClickableSpan() {
            var isHighlighted = false // Variable to track highlighting state
            override fun onClick(textView: View) {
                val intent = Intent(this@LoginActivity, PrivacyPolicyActivity::class.java)
                startActivity(intent)
                // Toggle highlight state
                isHighlighted = !isHighlighted
                // Force redraw to apply or remove highlight
                textView.invalidate()
                // Remove highlight after 0.5 second
                Handler().postDelayed({
                    isHighlighted = false // Reset highlight state after 1 second
                    textView.invalidate() // Force redraw to remove highlight
                }, 500) // 500 milliseconds = 0.5 second
            }
            override fun updateDrawState(ds: TextPaint) {
                ds.isUnderlineText = false
                if (isHighlighted) {
                    ds.bgColor = ContextCompat.getColor(this@LoginActivity, R.color.color_dark_highlight)
                } else {
                    ds.bgColor = Color.TRANSPARENT
                }
            }
        }
        ss.setSpan(clickableSpan, 15, 27, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        ss.setSpan(clickableSpan2, 30, 44, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        binding.tvTerms.text = ss
        binding.tvTerms.movementMethod = LinkMovementMethod.getInstance()
        binding.tvTerms.highlightColor = ContextCompat.getColor(this,R.color.color_dark_highlight)

        binding.etPhoneNumber.onImeAction{}

        checkSelfPermission(Manifest.permission.RECORD_AUDIO, PERMISSION_REQ_ID_RECORD_AUDIO)
    }

    private fun checkSelfPermission(permission: String, requestCode: Int): Boolean {
        if (ContextCompat.checkSelfPermission(this, permission) !=
            PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                arrayOf(permission),
                requestCode)
            return false
        }
        return true
    }

    fun EditText.onImeAction(onSearch : () -> Unit){
        this.setOnEditorActionListener { textView, actionID, keyEvent ->

            if(actionID == EditorInfo.IME_ACTION_DONE) {
                Log.d("TAG56326523",textView.text.toString())
                binding.btnContinue.performClick()
            }
            return@setOnEditorActionListener true
        }
    }

    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        val phoneNumberUtil = PhoneNumberUtil.getInstance()
        try {
            val parsedNumber = phoneNumberUtil.parse(phoneNumber, null)
            return phoneNumberUtil.isValidNumber(parsedNumber)
        } catch (e: NumberParseException) {
            return false
        }
    }
    private fun saveMyLoginData() {
        sharedPreferencesHelper.putString("KeyFormattedPhoneNumber",binding.tvCountryCode.formattedFullNumber)
        sharedPreferencesHelper.putString("KeyUnformattedPhoneNumber",binding.tvCountryCode.fullNumberWithPlus)
        sharedPreferencesHelper.putString("KeyPhoneNumber",binding.etPhoneNumber.text.toString())
    }
    /*private fun loginApiCall() {


        loginViewModel.loginLiveData.observe(this, Observer { loginRes ->
            // Handle successful response in activity
            Log.d("MyTAG", ""+loginRes?.message)

            sharedPreferencesHelper.putString("KeyToken",""+loginRes?.data?.token)
            saveMyLoginData()
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnContinue.text="Continue"

            val intent=Intent(this,OtpActivity::class.java)
            startActivity(intent)
        })

        loginViewModel.errorLiveData.observe(this, Observer { errorMessage ->
            // Handle error response in activity
            Log.d("MyTAG", "Error: "+errorMessage)
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnContinue.text="Continue"
            Toast.makeText(this@LoginActivity, errorMessage, Toast.LENGTH_SHORT).show()
        })

        // Trigger API call
        val loginReq= LoginReq(binding.tvCountryCode.selectedCountryCode
            ,binding.etPhoneNumber.text.toString()
            ,userType)
        loginViewModel.loginData(loginReq)
    }*/

    private fun loginApiCall() {
        val loginReq= LoginReq(binding.tvCountryCode.selectedCountryCode
            ,binding.etPhoneNumber.text.toString()
            ,userType)

        LoginApiHelper.loginApiCall(this,loginReq){ loginRes ->
            if(loginRes!=null){

                loginRes.data.apply {
                    Log.d("MyTAG", ""+loginRes?.message)

                    sharedPreferencesHelper.putString("KeyToken",""+loginRes?.data?.token)
                    saveMyLoginData()
                    showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                    binding.btnContinue.text="Continue"

                    val intent=Intent(this@LoginActivity,OtpActivity::class.java)
                    startActivity(intent)

                }
            }
            else{

                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                binding.btnContinue.text="Continue"
            }
        }

    }



}