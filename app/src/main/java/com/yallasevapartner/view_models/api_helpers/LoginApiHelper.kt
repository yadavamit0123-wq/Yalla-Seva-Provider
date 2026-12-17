package com.yallasevapartner.view_models.api_helpers

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.gson.Gson
import com.yallasevapartner.models_api.auth.credentials.res.GetCredentialsRes
import com.yallasevapartner.models_api.auth.help_support.req.HelpSupportReq
import com.yallasevapartner.models_api.auth.help_support.res.HelpSupportRes
import com.yallasevapartner.models_api.auth.login.req.LoginReq
import com.yallasevapartner.models_api.auth.login.res.LoginRes
import com.yallasevapartner.models_api.auth.pincode.res.PincodeAddressRes
import com.yallasevapartner.models_api.auth.profile.res.ProfileRes
import com.yallasevapartner.models_api.auth.verify_otp.res.OtpRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.models_api.listing.cms.res.CmsRes
import com.yallasevapartner.ui.activities.LoginActivity.Companion.userType
import com.yallasevapartner.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object LoginApiHelper {

    fun loginApiCall(
        context: Context,
        loginReq: LoginReq,
        callback: (loginRes: LoginRes?) -> Unit
    ) {

        var receivedData: LoginRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.postLoginApi(loginReq)

        call.enqueue(object : Callback<LoginRes> {
            override fun onResponse(
                call: Call<LoginRes>,
                response: Response<LoginRes>
            ) {
                if (response.isSuccessful) {

                    val loginRes = response.body()


                    receivedData= loginRes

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

            override fun onFailure(call: Call<LoginRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }


    fun otpApiCall(
        context: Context,
        token:String,countryCode:String, otp:String,mobile:String,
        callback: (otpRes: OtpRes?) -> Unit
    ) {

        var receivedData: OtpRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.getVerifyOtpApi(""+token
            ,countryCode,otp,mobile, userType)

        call.enqueue(object : Callback<OtpRes> {
            override fun onResponse(
                call: Call<OtpRes>,
                response: Response<OtpRes>
            ) {
                if (response.isSuccessful) {

                    val otpRes = response.body()


                    receivedData= otpRes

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

            override fun onFailure(call: Call<OtpRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }

    fun getCredentialsApiCall(
        context: Context,
        token:String,
        callback: (getCredentialsRes: GetCredentialsRes?) -> Unit
    ) {

        var receivedData: GetCredentialsRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.getCredentialsApi(""+token)

        call.enqueue(object : Callback<GetCredentialsRes> {
            override fun onResponse(
                call: Call<GetCredentialsRes>,
                response: Response<GetCredentialsRes>
            ) {
                if (response.isSuccessful) {

                    val getCredentialsRes = response.body()


                    receivedData= getCredentialsRes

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

            override fun onFailure(call: Call<GetCredentialsRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }

    fun profileApiCall(
        context: Context,
        token:String,
        callback: (profileRes: ProfileRes?) -> Unit
    ) {

        var receivedData: ProfileRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.getProfileApi(""+token)

        call.enqueue(object : Callback<ProfileRes> {
            override fun onResponse(
                call: Call<ProfileRes>,
                response: Response<ProfileRes>
            ) {
                if (response.isSuccessful) {

                    val profileRes = response.body()


                    receivedData= profileRes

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

            override fun onFailure(call: Call<ProfileRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }

    fun cmsApiCall(
        context: Context,
        search:String,
        callback: (cmsRes: CmsRes?) -> Unit
    ) {

        var receivedData: CmsRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.getCmsApi(""+search)

        call.enqueue(object : Callback<CmsRes> {
            override fun onResponse(
                call: Call<CmsRes>,
                response: Response<CmsRes>
            ) {
                if (response.isSuccessful) {

                    val cmsRes = response.body()


                    receivedData= cmsRes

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

            override fun onFailure(call: Call<CmsRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }

    fun helpSupportApiCall(
        context: Context,
        token: String,
        helpSupportReq: HelpSupportReq,
        callback: (helpSupportRes: HelpSupportRes?) -> Unit
    ) {


        var receivedData: HelpSupportRes? = null

        val apiService = RetrofitBuilder.apiService

        val call = apiService.postHelpSupportApi(""+token,helpSupportReq)

        call.enqueue(object : Callback<HelpSupportRes> {
            override fun onResponse(
                call: Call<HelpSupportRes>,
                response: Response<HelpSupportRes>
            ) {
                if (response.isSuccessful) {

                    val helpSupportRes = response.body()


                    receivedData= helpSupportRes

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

            override fun onFailure(call: Call<HelpSupportRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }



    fun pincodeApiCall(
        context: Context,
        pinCode:String,
        callback: (pincodeAddressRes: PincodeAddressRes?) -> Unit
    ) {

        var receivedData: PincodeAddressRes? = null

        val apiService = RetrofitBuilder.apiServicePincode
        val call = apiService.getPincodeAddressApi(zipCode = ""+pinCode)

        call.enqueue(object : Callback<PincodeAddressRes> {
            override fun onResponse(
                call: Call<PincodeAddressRes>,
                response: Response<PincodeAddressRes>
            ) {
                if (response.isSuccessful) {

                    val pincodeAddressRes = response.body()


                    receivedData= pincodeAddressRes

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

            override fun onFailure(call: Call<PincodeAddressRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }


}