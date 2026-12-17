package com.yallasevapartner.view_models.agora

class UpdateDeviceTokenViewModel /*: ViewModel() {


    val updateDeviceTokenLiveData: MutableLiveData<UpdateDeviceTokenRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun updateDeviceTokenData(token:String,updateDeviceTokenReq: UpdateDeviceTokenReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postUpdateDeviceTokenApi(""+token,updateDeviceTokenReq)

        call.enqueue(object : Callback<UpdateDeviceTokenRes> {
            override fun onResponse(call: Call<UpdateDeviceTokenRes>, response: Response<UpdateDeviceTokenRes>) {
                if (response.isSuccessful) {
                    updateDeviceTokenLiveData.value = response.body()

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

            override fun onFailure(call: Call<UpdateDeviceTokenRes>, t: Throwable) {
                Log.d("MyTAG_onFailure", "UpdateDeviceTokenRes: $t")
                errorLiveData.value = "Something went wrong!"
            }
        })
    }

    val genAgoraTokenLiveData: MutableLiveData<GenAgoraTokenRes?> = MutableLiveData()
    val errorGenAgoraTokenLiveData: MutableLiveData<String> = MutableLiveData()


    fun genAgoraTokenData(token:String,genAgoraTokenReq: GenAgoraTokenReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postGenAgoraTokenApi(""+token,genAgoraTokenReq)

        call.enqueue(object : Callback<GenAgoraTokenRes> {
            override fun onResponse(call: Call<GenAgoraTokenRes>, response: Response<GenAgoraTokenRes>) {
                if (response.isSuccessful) {
                    genAgoraTokenLiveData.value = response.body()

                }

                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        errorGenAgoraTokenLiveData.value = errorResponse.message
                    } catch (e: Exception) {
                        errorGenAgoraTokenLiveData.value = response.message()
                    }
                }
            }

            override fun onFailure(call: Call<GenAgoraTokenRes>, t: Throwable) {
                Log.d("TAG222", "onFailure GenAgoraTokenRes: $t")
                errorGenAgoraTokenLiveData.value = "Try Again! $t"
            }
        })
    }


}*/