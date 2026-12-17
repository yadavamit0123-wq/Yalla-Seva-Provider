package com.yallasevapartner.view_models

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import com.yallasevapartner.models_api.auth.verify_otp.res.OtpRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.ui.activities.LoginActivity.Companion.userType
import com.yallasevapartner.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OtpViewModel/*: ViewModel() {


    val otpLiveData: MutableLiveData<OtpRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun otpData(token:String,countryCode:String, otp:String,mobile:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getVerifyOtpApi(""+token
            ,countryCode,otp,mobile, userType)

        call.enqueue(object : Callback<OtpRes> {
            override fun onResponse(call: Call<OtpRes>, response: Response<OtpRes>) {
                if (response.isSuccessful) {
                    otpLiveData.value = response.body()
                }

                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        errorLiveData.value = errorResponse.message
                    } catch (e: Exception) {
                        errorLiveData.value = response.message()
                    }
                }
            }

            override fun onFailure(call: Call<OtpRes>, t: Throwable) {
                Log.d("TAG222", "onFailure OtpRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/