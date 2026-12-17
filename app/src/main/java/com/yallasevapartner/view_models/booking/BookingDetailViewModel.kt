package com.yallasevapartner.view_models.booking

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.bookings.booking_detail.res.BookingDetailRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BookingDetailViewModel: ViewModel() {


    val bookingDetailLiveData: MutableLiveData<BookingDetailRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun bookingDetailData(token:String,bookingId:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getBookingDetailApi(""+token,bookingId)

        call.enqueue(object : Callback<BookingDetailRes> {
            override fun onResponse(call: Call<BookingDetailRes>, response: Response<BookingDetailRes>) {
                if (response.isSuccessful) {
                    bookingDetailLiveData.value = response.body()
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

            override fun onFailure(call: Call<BookingDetailRes>, t: Throwable) {
                Log.d("TAG222", "onFailure BookingDetailRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}