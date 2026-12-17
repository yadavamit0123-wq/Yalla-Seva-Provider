package com.yallasevapartner.ui.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityBookingPinBinding
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.PinViewModel

class BookingPinActivity : BaseActivity() {
    lateinit var binding: ActivityBookingPinBinding
    lateinit var otp:String

    lateinit var pinViewModel: PinViewModel
    lateinit var sharedPreferencesHelper:SharedPreferencesHelper
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityBookingPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        pinViewModel=ViewModelProvider(this).get(PinViewModel::class.java)

        // Iterate through all EditText fields
        val editTexts = listOf(binding.etOtp1, binding.etOtp2, binding.etOtp3, binding.etOtp4)
        // Add TextWatcher and OnKeyListener for each EditText
        for (i in editTexts.indices) {
            val currentEditText = editTexts[i]
            val nextEditText = if (i < editTexts.lastIndex) editTexts[i + 1] else null
            val previousEditText = if (i > 0) editTexts[i - 1] else null

            // Add TextWatcher
            currentEditText.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(editable: Editable) {
                    if (editable.length == 1 && nextEditText != null) {
                        nextEditText.requestFocus()
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            // Add OnKeyListener
            currentEditText.setOnKeyListener { v, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL && currentEditText.text.isEmpty() && previousEditText != null) {
                    previousEditText.text = null
                    previousEditText.requestFocus()
                    true
                } else {
                    false
                }
            }
        }

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@BookingPinActivity ,this, ContextCompat.getDrawable(
                this@BookingPinActivity , R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }

        binding.btnContinue.setOnClickListener {

            if (binding.etOtp1.text.toString()==""||binding.etOtp2.text.toString()==""||
                binding.etOtp3.text.toString() ==""||binding.etOtp4.text.toString()=="")
            {

                Toast.makeText(this, "Pin is required!", Toast.LENGTH_SHORT).show()
            }
            else{
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Verifying...",0)
                binding.btnContinue.text = ""
                otp=(binding.etOtp1.text.toString()+binding.etOtp2.text.toString()
                        +binding.etOtp3.text.toString()
                        +binding.etOtp4.text.toString())

                val bookingId=intent.getStringExtra("KeyBookingId").toString()
                val bookingStatus=intent.getStringExtra("KeyBookingStatus").toString()
                verifyPinApiCall(bookingId,bookingStatus)
            }
        }

    }

    private fun verifyPinApiCall(bookingId: String, bookingStatus: String) {
        pinViewModel.pinLiveData.observe(this, Observer { pinRes ->
            // Handle successful response in activity
            Log.d("MyTAG", ""+pinRes?.message)


            Toast.makeText(this, "Pin verification successful.", Toast.LENGTH_SHORT).show()

            // Do something with the modelRes data
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnContinue.text="Continue"

            if(bookingStatus=="1"){
                val intent= Intent(this@BookingPinActivity, BookingDetailAcceptedActivity::class.java)
                intent.putExtra("KeyBookingId",""+bookingId)
                intent.putExtra("KeyBookingStatus",""+bookingStatus)
                startActivity(intent)
                finish()
            }
            else{
                val intent= Intent(this@BookingPinActivity, BookingDetailCompletedActivity::class.java)
                intent.putExtra("KeyBookingId",""+bookingId)
                intent.putExtra("KeyBookingStatus",""+bookingStatus)
                startActivity(intent)
                finish()
            }

        })

        pinViewModel.errorLiveData.observe(this, Observer { errorMessage ->
            // Handle error response in activity
            Toast.makeText(this@BookingPinActivity, errorMessage, Toast.LENGTH_SHORT).show()
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnContinue.text="Continue"
        })

        // Trigger API call
        val token=sharedPreferencesHelper.getString("KeyToken","")
        val pin=""+binding.etOtp1.text+binding.etOtp2.text+binding.etOtp3.text+binding.etOtp4.text
        pinViewModel.pinData(""+token,""+bookingId,""+pin,""+bookingStatus)


    }
}