package com.yallasevapartner.view_models.api_helpers

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.gson.Gson
import com.yallaseva.models_api.bookings.create_order.req.CreateOrderReq
import com.yallaseva.models_api.bookings.create_order.res.CreateOrderRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.models_api.subscription.buy.req.SubscriptionBuyReq
import com.yallasevapartner.models_api.subscription.buy.res.SubscriptionBuyRes
import com.yallasevapartner.models_api.subscription.my_subscription.details.res.MySubscriptionDetailsRes
import com.yallasevapartner.models_api.subscription.offers.res.SubscriptionOffersRes
import com.yallasevapartner.models_api.subscription.offers_details.res.SubscriptionOfferDetailsRes
import com.yallasevapartner.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object SubscriptionApiHelper {
    

    fun subscriptionOffersApiCall(
        context: Context,
        token: String,
        currentPage: String,
        limit: String,
        callback: (subscriptionOffersRes: SubscriptionOffersRes?) -> Unit
    ) {


        var receivedData: SubscriptionOffersRes? = null

        val apiService = RetrofitBuilder.apiService

        val call = apiService.getSubscriptionOffersApi(""+token, currentPage,limit,status = true)

        call.enqueue(object : Callback<SubscriptionOffersRes> {
            override fun onResponse(
                call: Call<SubscriptionOffersRes>,
                response: Response<SubscriptionOffersRes>
            ) {
                if (response.isSuccessful) {

                    val subscriptionOffersRes = response.body()


                    receivedData= subscriptionOffersRes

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

            override fun onFailure(call: Call<SubscriptionOffersRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }



    fun subscriptionOfferDetailsApiCall(
        context: Context,
        token: String,
        offerId: String,
        callback: (subscriptionOfferDetailsRes: SubscriptionOfferDetailsRes?) -> Unit
    ) {


        var receivedData: SubscriptionOfferDetailsRes? = null

        val apiService = RetrofitBuilder.apiService

        val call = apiService.getSubscriptionOfferDetailsApi(""+token,""+offerId)

        call.enqueue(object : Callback<SubscriptionOfferDetailsRes> {
            override fun onResponse(
                call: Call<SubscriptionOfferDetailsRes>,
                response: Response<SubscriptionOfferDetailsRes>
            ) {
                if (response.isSuccessful) {

                    val subscriptionOfferDetailsRes = response.body()


                    receivedData= subscriptionOfferDetailsRes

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

            override fun onFailure(call: Call<SubscriptionOfferDetailsRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }

    fun subscriptionBuyApiCall(
        context: Context,
        token: String,
        subscriptionBuyReq: SubscriptionBuyReq,
        callback: (subscriptionBuyRes: SubscriptionBuyRes?) -> Unit
    ) {


        var receivedData: SubscriptionBuyRes? = null

        val apiService = RetrofitBuilder.apiService

        val call = apiService.postSubscriptionBuyApi(""+token,subscriptionBuyReq)

        call.enqueue(object : Callback<SubscriptionBuyRes> {
            override fun onResponse(
                call: Call<SubscriptionBuyRes>,
                response: Response<SubscriptionBuyRes>
            ) {
                if (response.isSuccessful) {

                    val subscriptionBuyRes = response.body()


                    receivedData= subscriptionBuyRes

                    receivedData?.let { callback(it) }

                } else {

                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                        Toast.makeText(context, "Subscription Failed, $errorMessage", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                        Toast.makeText(context, "Subscription Failed, $errorMessage", Toast.LENGTH_SHORT).show()
                    }
                    callback(receivedData)
                }
            }

            override fun onFailure(call: Call<SubscriptionBuyRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }


    fun mySubscriptionDetailsApiCall(
        context: Context,
        token: String,
        callback: (mySubscriptionDetailsRes: MySubscriptionDetailsRes?) -> Unit
    ) {


        var receivedData: MySubscriptionDetailsRes? = null

        val apiService = RetrofitBuilder.apiService

        val call = apiService.getMySubscriptionDetailsApi(""+token)

        call.enqueue(object : Callback<MySubscriptionDetailsRes> {
            override fun onResponse(
                call: Call<MySubscriptionDetailsRes>,
                response: Response<MySubscriptionDetailsRes>
            ) {
                if (response.isSuccessful) {

                    val mySubscriptionDetailsRes = response.body()


                    receivedData= mySubscriptionDetailsRes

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

            override fun onFailure(call: Call<MySubscriptionDetailsRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }

    fun createOrderApiCall(
        context: Context,
        createOrderReq: CreateOrderReq,
        callback: (createOrderRes: CreateOrderRes?) -> Unit
    ) {
        val apiService = RetrofitBuilder.razorpayApiService
        val call = apiService.createOrderApi(createOrderReq)

        var receivedData: CreateOrderRes? = null

        call.enqueue(object : Callback<CreateOrderRes> {
            override fun onResponse(
                call: Call<CreateOrderRes>,
                response: Response<CreateOrderRes>
            ) {
                if(response.isSuccessful) {
                    val createOrderRes = response.body()
                    receivedData = createOrderRes
                    receivedData?.let { callback(it) }
                } else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("OrderError", "ApiCall: $errorMessage")
                        Toast.makeText(context, "$errorMessage", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("OrderError", "ApiCall: $errorMessage")
                        Toast.makeText(context, "$errorMessage", Toast.LENGTH_SHORT).show()
                    }
                    callback(receivedData)
                }
            }

            override fun onFailure(call: Call<CreateOrderRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("OrderFailure", "Try Again! " + t.message)
                callback(receivedData)
            }
        })

    }



}