package com.yallasevapartner.view_models.api_helpers

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.gson.Gson
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.models_api.listing.all_notification.res.AllNotificationRes
import com.yallasevapartner.models_api.listing.home_page.res.HomeItemRes
import com.yallasevapartner.models_api.listing.read_notification.res.ReadNotificationRes
import com.yallasevapartner.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object HomeApiHelper {
    
    fun homeItemApiCall(
        context: Context,
        search: String,
        callback: (homeItemRes: HomeItemRes?) -> Unit
    ) {

        
        var receivedData: HomeItemRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.getHomeItemApi(search)

        call.enqueue(object : Callback<HomeItemRes> {
            override fun onResponse(
                call: Call<HomeItemRes>,
                response: Response<HomeItemRes>
            ) {
                if (response.isSuccessful) {

                    val homeItemRes = response.body()


                    receivedData= homeItemRes

                    receivedData?.let { callback(it) }

                } else {

                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                        Toast.makeText(context, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                        Toast.makeText(context, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    }
                    callback(receivedData)
                }
            }

            override fun onFailure(call: Call<HomeItemRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }


    fun allNotificationApiCall(
        context: Context,
        token: String,
        currentPage: String,
        limit: String,
        callback: (allNotificationRes: AllNotificationRes?) -> Unit
    ) {


        var receivedData: AllNotificationRes? = null

        val apiService = RetrofitBuilder.apiService

        val call = apiService.getAllNotificationApi(""+token, currentPage,limit)

        call.enqueue(object : Callback<AllNotificationRes> {
            override fun onResponse(
                call: Call<AllNotificationRes>,
                response: Response<AllNotificationRes>
            ) {
                if (response.isSuccessful) {

                    val allNotificationRes = response.body()


                    receivedData= allNotificationRes

                    receivedData?.let { callback(it) }

                } else {

                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                        Toast.makeText(context, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                        Toast.makeText(context, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    }
                    callback(receivedData)
                }
            }

            override fun onFailure(call: Call<AllNotificationRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }


    fun notificationReadApiCall(
        context: Context,
        token: String,
        notificationId:String,
        callback: (readNotificationRes: ReadNotificationRes?) -> Unit
    ) {


        var receivedData: ReadNotificationRes? = null

        val apiService = RetrofitBuilder.apiService

        val call = apiService.getReadNotificationApi(""+token, ""+notificationId)

        call.enqueue(object : Callback<ReadNotificationRes> {
            override fun onResponse(
                call: Call<ReadNotificationRes>,
                response: Response<ReadNotificationRes>
            ) {
                if (response.isSuccessful) {

                    val readNotificationRes = response.body()


                    receivedData= readNotificationRes

                    receivedData?.let { callback(it) }

                } else {

                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                        Toast.makeText(context, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                        Toast.makeText(context, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    }
                    callback(receivedData)
                }
            }

            override fun onFailure(call: Call<ReadNotificationRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }
        
    
}