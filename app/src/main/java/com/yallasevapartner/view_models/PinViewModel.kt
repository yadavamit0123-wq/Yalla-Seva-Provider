package com.yallasevapartner.view_models

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import com.yallasevapartner.models_api.bookings.verify_pin.res.VerifyPinRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PinViewModel: ViewModel() {


    val pinLiveData: MutableLiveData<VerifyPinRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun pinData(token:String,booking_id:String, pin:String,bookingStatus:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getVerifyPinApi(""+token
            ,booking_id,pin,""+bookingStatus)

        call.enqueue(object : Callback<VerifyPinRes> {
            override fun onResponse(call: Call<VerifyPinRes>, response: Response<VerifyPinRes>) {
                if (response.isSuccessful) {
                    pinLiveData.value = response.body()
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

            override fun onFailure(call: Call<VerifyPinRes>, t: Throwable) {
                Log.d("TAG222", "onFailure PinRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}