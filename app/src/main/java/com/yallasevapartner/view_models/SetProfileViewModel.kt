package com.yallasevapartner.view_models

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.auth.set_profile.req.SetProfileReq
import com.yallasevapartner.models_api.auth.set_profile.res.SetProfileRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SetProfileViewModel: ViewModel() {


    val setProfileLiveData: MutableLiveData<SetProfileRes?> = MutableLiveData() //8 changes
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun setProfileData(token:String,setProfileReq: SetProfileReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postSetProfileApi(""+token
            ,setProfileReq)

        call.enqueue(object : Callback<SetProfileRes> {
            override fun onResponse(call: Call<SetProfileRes>, response: Response<SetProfileRes>) {
                if (response.isSuccessful) {
                    setProfileLiveData.value = response.body()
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

            override fun onFailure(call: Call<SetProfileRes>, t: Throwable) {
                Log.d("TAG222", "onFailure SetProfileRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}