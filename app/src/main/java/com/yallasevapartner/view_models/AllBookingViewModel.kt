package com.yallasevapartner.view_models

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.bookings.all_bookings.res.AllBookingRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AllBookingViewModel: ViewModel() {


    val allBookingLiveData: MutableLiveData<AllBookingRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun allBookingData(token:String,page:String,limit:String,status:String, lead:String = "") {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getAllBookingsApi(""+token,page,limit,status,lead)

        call.enqueue(object : Callback<AllBookingRes> {
            override fun onResponse(call: Call<AllBookingRes>, response: Response<AllBookingRes>) {
                if (response.isSuccessful) {
                    allBookingLiveData.value = response.body()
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

            override fun onFailure(call: Call<AllBookingRes>, t: Throwable) {
                Log.d("TAG222", "onFailure AllBookingRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}