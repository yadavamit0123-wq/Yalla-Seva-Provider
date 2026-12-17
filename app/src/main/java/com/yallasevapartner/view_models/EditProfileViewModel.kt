package com.yallasevapartner.view_models

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import com.yallasevapartner.models_api.auth.change.email.req.ChangeEmailReq
import com.yallasevapartner.models_api.auth.change.email.res.ChangeEmailRes
import com.yallasevapartner.models_api.auth.change.phone.req.ChangePhoneReq
import com.yallasevapartner.models_api.auth.change.phone.res.ChangePhoneRes
import com.yallasevapartner.models_api.auth.change.verify_email.req.VerifyEmailReq
import com.yallasevapartner.models_api.auth.change.verify_email.res.VerifyEmailRes
import com.yallasevapartner.models_api.auth.change.verify_phone.req.VerifyPhoneReq
import com.yallasevapartner.models_api.auth.change.verify_phone.res.VerifyPhoneRes
import com.yallasevapartner.models_api.auth.edit_profile.req.EditProfileReq
import com.yallasevapartner.models_api.auth.edit_profile.res.EditProfileRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditProfileViewModel: ViewModel() {


    val editProfileLiveData: MutableLiveData<EditProfileRes?> = MutableLiveData() //8 changes
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun editProfileData(token:String,editProfileReq: EditProfileReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postEditProfileApi(""+token
            ,editProfileReq)

        call.enqueue(object : Callback<EditProfileRes> {
            override fun onResponse(call: Call<EditProfileRes>, response: Response<EditProfileRes>) {
                if (response.isSuccessful) {
                    editProfileLiveData.value = response.body()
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

            override fun onFailure(call: Call<EditProfileRes>, t: Throwable) {
                Log.d("MyTAG", "onFailure EditProfileRes: $t")
                Log.d("MyTAG05668", "onFailure EditProfileRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }



    val changePhoneLiveData: MutableLiveData<ChangePhoneRes?> = MutableLiveData() //8 changes
    val errorChangePhoneLiveData: MutableLiveData<String> = MutableLiveData()


    fun changePhoneData(token:String,changePhoneReq: ChangePhoneReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postChangePhoneApi(""+token
            ,changePhoneReq)

        call.enqueue(object : Callback<ChangePhoneRes> {
            override fun onResponse(call: Call<ChangePhoneRes>, response: Response<ChangePhoneRes>) {
                if (response.isSuccessful) {
                    changePhoneLiveData.value = response.body()
                }

                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        errorChangePhoneLiveData.value = errorResponse.message
                    } catch (e: Exception) {
                        errorChangePhoneLiveData.value = response.message()
                    }
                }
            }

            override fun onFailure(call: Call<ChangePhoneRes>, t: Throwable) {
                Log.d("TAG222", "onFailure ChangePhoneRes: $t")
                errorChangePhoneLiveData.value = "Try Again! $t"
            }
        })
    }



    val verifyPhoneLiveData: MutableLiveData<VerifyPhoneRes?> = MutableLiveData() //8 changes
    val errorVerifyPhoneLiveData: MutableLiveData<String> = MutableLiveData()


    fun verifyPhoneData(otpToken:String,verifyPhoneReq: VerifyPhoneReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postVerifyPhoneApi(""+otpToken
            ,verifyPhoneReq)

        call.enqueue(object : Callback<VerifyPhoneRes> {
            override fun onResponse(call: Call<VerifyPhoneRes>, response: Response<VerifyPhoneRes>) {
                if (response.isSuccessful) {
                    verifyPhoneLiveData.value = response.body()
                }

                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        errorVerifyPhoneLiveData.value = errorResponse.message
                    } catch (e: Exception) {
                        errorVerifyPhoneLiveData.value = response.message()
                    }
                }
            }

            override fun onFailure(call: Call<VerifyPhoneRes>, t: Throwable) {
                Log.d("TAG222", "onFailure VerifyPhoneRes: $t")
                errorVerifyPhoneLiveData.value = "Try Again! $t"
            }
        })
    }

    /////////////

    val changeEmailLiveData: MutableLiveData<ChangeEmailRes?> = MutableLiveData() //8 changes
    val errorChangeEmailLiveData: MutableLiveData<String> = MutableLiveData()


    fun changeEmailData(token:String,changeEmailReq: ChangeEmailReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postChangeEmailApi(""+token
            ,changeEmailReq)

        call.enqueue(object : Callback<ChangeEmailRes> {
            override fun onResponse(call: Call<ChangeEmailRes>, response: Response<ChangeEmailRes>) {
                if (response.isSuccessful) {
                    changeEmailLiveData.value = response.body()
                }

                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        errorChangeEmailLiveData.value = errorResponse.message
                    } catch (e: Exception) {
                        errorChangeEmailLiveData.value = response.message()
                    }
                }
            }

            override fun onFailure(call: Call<ChangeEmailRes>, t: Throwable) {
                Log.d("TAG222", "onFailure ChangeEmailRes: $t")
                errorChangeEmailLiveData.value = "Try Again! $t"
            }
        })
    }



    val verifyEmailLiveData: MutableLiveData<VerifyEmailRes?> = MutableLiveData() //8 changes
    val errorVerifyEmailLiveData: MutableLiveData<String> = MutableLiveData()


    fun verifyEmailData(otpToken:String,verifyEmailReq: VerifyEmailReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postVerifyEmailApi(""+otpToken
            ,verifyEmailReq)

        call.enqueue(object : Callback<VerifyEmailRes> {
            override fun onResponse(call: Call<VerifyEmailRes>, response: Response<VerifyEmailRes>) {
                if (response.isSuccessful) {
                    verifyEmailLiveData.value = response.body()
                }

                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        errorVerifyEmailLiveData.value = errorResponse.message
                    } catch (e: Exception) {
                        errorVerifyEmailLiveData.value = response.message()
                    }
                }
            }

            override fun onFailure(call: Call<VerifyEmailRes>, t: Throwable) {
                Log.d("TAG222", "onFailure VerifyEmailRes: $t")
                errorVerifyEmailLiveData.value = "Try Again! $t"
            }
        })
    }



}