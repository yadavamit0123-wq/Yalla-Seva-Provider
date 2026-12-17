package com.yallasevapartner.view_models.my_profile_page

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.auth.my_earning.res.MyEarningRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MyEarningViewModel: ViewModel() {


    val myEarningLiveData: MutableLiveData<MyEarningRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun myEarningData(token:String,type:Int) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getMyEarningApi(""+token,type)

        call.enqueue(object : Callback<MyEarningRes> {
            override fun onResponse(call: Call<MyEarningRes>, response: Response<MyEarningRes>) {
                if (response.isSuccessful) {
                    myEarningLiveData.value = response.body()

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

            override fun onFailure(call: Call<MyEarningRes>, t: Throwable) {
                Log.d("TAG222", "onFailure MyEarningRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}