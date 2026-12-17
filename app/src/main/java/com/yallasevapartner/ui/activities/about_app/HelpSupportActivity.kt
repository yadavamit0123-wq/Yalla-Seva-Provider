package com.yallasevapartner.ui.activities.about_app

import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.telephony.PhoneNumberUtils
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityHelpSupportBinding
import com.yallasevapartner.models_api.auth.help_support.req.HelpSupportReq
import com.yallasevapartner.ui.activities.BaseActivity
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper

class HelpSupportActivity : BaseActivity() {
    lateinit var binding: ActivityHelpSupportBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
//    lateinit var helpSupportViewModel: HelpSupportViewModel

    var token=""
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityHelpSupportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()


        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)
//        helpSupportViewModel= ViewModelProvider(this).get(HelpSupportViewModel::class.java)

        binding.apply {
            ivBackBtn.apply {
                background = createRippleDrawable(
                    this@HelpSupportActivity, this, ContextCompat.getDrawable(
                        this@HelpSupportActivity, R.drawable.login_arrow_back
                    )
                )
                setOnClickListener {
                    finish()
                }
            }
            ivWhatsApp.apply {
                background = createRippleDrawable(
                    this@HelpSupportActivity, this, ContextCompat.getDrawable(
                        this@HelpSupportActivity, R.drawable.ic_whats_app
                    )
                )
                setOnClickListener {
                    openWhatsApp("+918904020060")
                }
            }

        }

        binding.apply {
            setTextChangeListener(etConcern,etSubject)
        }

        binding.btnSubmit.setOnClickListener {

            if (binding.etSubject.text.toString().trim().isEmpty())
            {

                Toast.makeText(this, "Subject is required!", Toast.LENGTH_SHORT).show()
                binding.etSubject.isSelected=true
            }
            else if (binding.etConcern.text.toString().trim().isEmpty())
            {

                Toast.makeText(this, "Concern is required!", Toast.LENGTH_SHORT).show()
                binding.etConcern.isSelected=true
            }
            else{
                if (!NetworkUtils.isInternetAvailable(this)) {
                    NetworkUtils.askToEnableInternet(this)
                } else {
                    showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Sending...",0)
                    binding.btnSubmit.text = ""

                    helpSupportApiCall()
                }
            }
        }

    }

    private fun openWhatsApp(number: String) {
        var number = number
        try {
            number = number.replace(" ", "").replace("+", "")
            val sendIntent = Intent("android.intent.action.MAIN")
            sendIntent.setComponent(ComponentName("com.whatsapp", "com.whatsapp.Conversation"))
            sendIntent.putExtra("jid", PhoneNumberUtils.stripSeparators(number) + "@s.whatsapp.net")
            startActivity(sendIntent)
        } catch (e: Exception) {
            Log.e("MyTAG_WhatsApp", "ERROR_OPEN_MESSENGER$e")
        }
    }
    private fun helpSupportApiCall() {
        binding.clLoader.visibility=View.VISIBLE
        binding.lpbLoader.visibility=View.VISIBLE

        token=sharedPreferencesHelper.getString("KeyToken","")
        var helpSupportReq=HelpSupportReq(""+binding.etSubject.text.toString().trim(),
            ""+binding.etConcern.text.toString().trim())

        LoginApiHelper.helpSupportApiCall(this,""+token,helpSupportReq)
        { helpSupportRes->

            if(helpSupportRes!=null){

                Log.d("MyTAG", "HelpSupportApiCall: ${helpSupportRes?.message}")

                val helpSupport= helpSupportRes?.data

                Toast.makeText(this, "Your concern is submitted.", Toast.LENGTH_SHORT).show()

                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                binding.btnSubmit.text="Submit"

                binding.clLoader.visibility=View.GONE
                binding.lpbLoader.visibility=View.INVISIBLE
                finish()
            }
            else{
                Toast.makeText(this, "Try Again!", Toast.LENGTH_SHORT).show()

                binding.clLoader.visibility=View.GONE
                binding.lpbLoader.visibility=View.INVISIBLE
            }
        }

    }
}