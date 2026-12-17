package com.yallasevapartner.view_models.agora

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallasevapartner.models_api.agora.chat_users_list.res.ChatUsersListRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChatUsersListViewModel: ViewModel() {


    val chatUsersListLiveData: MutableLiveData<ChatUsersListRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun chatUsersListData(token:String,page:String,limit:String,search:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getChatUsersListApi(""+token,""+page,""+limit,""+search)

        call.enqueue(object : Callback<ChatUsersListRes> {
            override fun onResponse(call: Call<ChatUsersListRes>, response: Response<ChatUsersListRes>) {
                if (response.isSuccessful) {
                    chatUsersListLiveData.value = response.body()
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

            override fun onFailure(call: Call<ChatUsersListRes>, t: Throwable) {
                Log.d("TAG222", "onFailure ChatUsersListRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}