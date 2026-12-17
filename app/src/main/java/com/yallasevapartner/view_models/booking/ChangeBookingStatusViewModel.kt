package com.yallasevapartner.view_models.booking

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.bookings.change_status.req.ChangeBookingStatusReq
import com.yallasevapartner.models_api.bookings.change_status.res.ChangeBookingStatusRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChangeBookingStatusViewModel: ViewModel() {


    val changeBookingStatusLiveData: MutableLiveData<ChangeBookingStatusRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun changeBookingStatusData(token:String,changeBookingStatusReq: ChangeBookingStatusReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.putChangeBookingStatusApi(""+token,changeBookingStatusReq)

        call.enqueue(object : Callback<ChangeBookingStatusRes> {
            override fun onResponse(call: Call<ChangeBookingStatusRes>, response: Response<ChangeBookingStatusRes>) {
                if (response.isSuccessful) {
                    changeBookingStatusLiveData.value = response.body()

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

            override fun onFailure(call: Call<ChangeBookingStatusRes>, t: Throwable) {
                Log.d("TAG222", "onFailure ChangeBookingStatusRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}