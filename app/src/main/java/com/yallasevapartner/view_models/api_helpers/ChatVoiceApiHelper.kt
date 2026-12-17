package com.yallasevapartner.view_models.api_helpers

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.gson.Gson
import com.yallasevapartner.models_api.agora.add_to_chat.req.AddToChatReq
import com.yallasevapartner.models_api.agora.add_to_chat.res.AddToChatRes
import com.yallasevapartner.models_api.auth.update_device_token.req.UpdateDeviceTokenReq
import com.yallasevapartner.models_api.auth.update_device_token.res.UpdateDeviceTokenRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.models_api.send_notification.req.SendNotificationReq
import com.yallasevapartner.models_api.send_notification.res.SendNotificationRes
import com.yallasevapartner.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


object ChatVoiceApiHelper {

    fun sendNotificationApiCall(
        context: Context,
        token:String,
        sendNotificationReq: SendNotificationReq,
        callback: (sendNotificationRes: SendNotificationRes?) -> Unit
    ) {

        var receivedData: SendNotificationRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.postSendNotificationApi(token, sendNotificationReq)

        call.enqueue(object : Callback<SendNotificationRes> {
            override fun onResponse(
                call: Call<SendNotificationRes>,
                response: Response<SendNotificationRes>
            ) {
                if (response.isSuccessful) {

                    val sendNotificationRes = response.body()


                    receivedData= sendNotificationRes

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

            override fun onFailure(call: Call<SendNotificationRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }


    fun updateDeviceTokenApiCall(
        context: Context,
        token:String,
        updateDeviceTokenReq: UpdateDeviceTokenReq,
        callback: (updateDeviceTokenRes: UpdateDeviceTokenRes?) -> Unit
    ) {

        var receivedData: UpdateDeviceTokenRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.postUpdateDeviceTokenApi(""+token,updateDeviceTokenReq)

        call.enqueue(object : Callback<UpdateDeviceTokenRes> {
            override fun onResponse(
                call: Call<UpdateDeviceTokenRes>,
                response: Response<UpdateDeviceTokenRes>
            ) {
                if (response.isSuccessful) {

                    val updateDeviceTokenRes = response.body()

                    Log.d("MyTAG12345",""+updateDeviceTokenRes?.data?.deviceId)

                    receivedData= updateDeviceTokenRes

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

            override fun onFailure(call: Call<UpdateDeviceTokenRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }



    fun addToChatApiCall(
        context: Context,
        token:String,
        addToChatReq: AddToChatReq,
        callback: (addToChatRes: AddToChatRes?) -> Unit
    ) {

        var receivedData: AddToChatRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.postAddToChatApi(""+token,addToChatReq)

        call.enqueue(object : Callback<AddToChatRes> {
            override fun onResponse(
                call: Call<AddToChatRes>,
                response: Response<AddToChatRes>
            ) {
                if (response.isSuccessful) {

                    val addToChatRes = response.body()

                    Log.d("MyTAG12345",""+addToChatRes?.message)

                    receivedData= addToChatRes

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

            override fun onFailure(call: Call<AddToChatRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }

}