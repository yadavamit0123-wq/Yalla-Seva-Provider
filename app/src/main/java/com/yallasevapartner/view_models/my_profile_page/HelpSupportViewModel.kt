package com.yallasevapartner.view_models.my_profile_page

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.auth.help_support.req.HelpSupportReq
import com.yallasevapartner.models_api.auth.help_support.res.HelpSupportRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HelpSupportViewModel/*: ViewModel() {


    val helpSupportLiveData: MutableLiveData<HelpSupportRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun helpSupportData(token:String,helpSupportReq: HelpSupportReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postHelpSupportApi(""+token,helpSupportReq)

        call.enqueue(object : Callback<HelpSupportRes> {
            override fun onResponse(call: Call<HelpSupportRes>, response: Response<HelpSupportRes>) {
                if (response.isSuccessful) {
                    helpSupportLiveData.value = response.body()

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

            override fun onFailure(call: Call<HelpSupportRes>, t: Throwable) {
                Log.d("TAG222", "onFailure HelpSupportRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/