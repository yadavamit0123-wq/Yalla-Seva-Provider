package com.yallasevapartner.view_models.admin_req.add_service

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.admin_req.add_service.req.AddServiceReq
import com.yallasevapartner.models_api.admin_req.add_service.res.AddServiceRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddServiceViewModel: ViewModel() {


    val addServiceLiveData: MutableLiveData<AddServiceRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun addServiceData(addServiceReq: AddServiceReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postAddServiceApi(addServiceReq)

        call.enqueue(object : Callback<AddServiceRes> {
            override fun onResponse(call: Call<AddServiceRes>, response: Response<AddServiceRes>) {
                if (response.isSuccessful) {
                    addServiceLiveData.value = response.body()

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

            override fun onFailure(call: Call<AddServiceRes>, t: Throwable) {
                Log.d("TAG222", "onFailure AddServiceRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}