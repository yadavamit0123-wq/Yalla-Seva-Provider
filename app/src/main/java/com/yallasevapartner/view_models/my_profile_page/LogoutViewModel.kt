package com.yallasevapartner.view_models.my_profile_page

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.auth.logout.res.LogoutRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LogoutViewModel: ViewModel() {


    val logoutLiveData: MutableLiveData<LogoutRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun logoutData(token:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.putLogoutApi(""+token)

        call.enqueue(object : Callback<LogoutRes> {
            override fun onResponse(call: Call<LogoutRes>, response: Response<LogoutRes>) {
                if (response.isSuccessful) {
                    logoutLiveData.value = response.body()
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

            override fun onFailure(call: Call<LogoutRes>, t: Throwable) {
                Log.d("TAG222", "onFailure LogoutRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}