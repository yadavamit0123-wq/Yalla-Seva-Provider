package com.yallasevapartner.utils

import com.yallasevapartner.interfaces.ApiService
import com.yallasevapartner.utils.MyConstants.BASE_URL
import com.yallasevapartner.utils.MyConstants.PINCODE_BASE_URL
import com.yallasevapartner.utils.MyConstants.RAZORPAY_BASE_URL
import com.yallasevapartner.utils.MyConstants.RAZORPAY_KEY_ID
import com.yallasevapartner.utils.MyConstants.RAZORPAY_KEY_SECRET
import okhttp3.Credentials
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitBuilder {



    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)

    private val retrofitPincode: Retrofit = Retrofit.Builder()
        .baseUrl(PINCODE_BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiServicePincode: ApiService = retrofitPincode.create(ApiService::class.java)



    private val razorpayClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header(
                    "Authorization",
                    Credentials.basic("$RAZORPAY_KEY_ID", "$RAZORPAY_KEY_SECRET")
                )
                .build()
            chain.proceed(request)
        }
        .build()

    private val razorpayRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl(RAZORPAY_BASE_URL)
        .client(razorpayClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val razorpayApiService: ApiService = razorpayRetrofit.create(ApiService::class.java)

}
