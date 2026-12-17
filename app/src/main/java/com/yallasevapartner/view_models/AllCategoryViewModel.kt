package com.yallasevapartner.view_models

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.models_api.listing.all_category.res.AllCategoryRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AllCategoryViewModel: ViewModel() {


    val allCategoryLiveData: MutableLiveData<AllCategoryRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun allCategoryData(page:String,limit:String,search:String,status:Boolean) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getAllCategoryApi(""+page,""+limit,""+search,status)

        call.enqueue(object : Callback<AllCategoryRes> {
            override fun onResponse(call: Call<AllCategoryRes>, response: Response<AllCategoryRes>) {
                if (response.isSuccessful) {
                    allCategoryLiveData.value = response.body()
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

            override fun onFailure(call: Call<AllCategoryRes>, t: Throwable) {
                Log.d("MyTAG", "onFailure AllCategoryRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}