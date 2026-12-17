package com.yallasevapartner.view_models.my_profile_page

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.auth.update_visibility.res.UpdateVisibilityRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UpdateVisibilityViewModel: ViewModel() {


    val updateVisibilityLiveData: MutableLiveData<UpdateVisibilityRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun updateVisibilityData(token:String,isActive:Int) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getUpdateVisibilityApi(""+token,isActive)

        call.enqueue(object : Callback<UpdateVisibilityRes> {
            override fun onResponse(call: Call<UpdateVisibilityRes>, response: Response<UpdateVisibilityRes>) {
                if (response.isSuccessful) {
                    updateVisibilityLiveData.value = response.body()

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

            override fun onFailure(call: Call<UpdateVisibilityRes>, t: Throwable) {
                Log.d("TAG222", "onFailure UpdateVisibilityRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}