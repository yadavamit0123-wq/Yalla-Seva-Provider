package com.yallasevapartner.view_models.notification

class NotificationViewModel/*: ViewModel() {


    val allNotificationLiveData: MutableLiveData<AllNotificationRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun allNotificationData(token:String,page:String,limit:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getAllNotificationApi(""+token, page,limit)

        call.enqueue(object : Callback<AllNotificationRes> {
            override fun onResponse(call: Call<AllNotificationRes>, response: Response<AllNotificationRes>) {
                if (response.isSuccessful) {
                    allNotificationLiveData.value = response.body()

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

            override fun onFailure(call: Call<AllNotificationRes>, t: Throwable) {
                Log.d("TAG222", "onFailure AllNotificationRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }


    val readNotificationLiveData: MutableLiveData<ReadNotificationRes?> = MutableLiveData()
    val readErrorLiveData: MutableLiveData<String> = MutableLiveData()


    fun readNotificationData(token:String,notificationId:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getReadNotificationApi(""+token, ""+notificationId)

        call.enqueue(object : Callback<ReadNotificationRes> {
            override fun onResponse(call: Call<ReadNotificationRes>, response: Response<ReadNotificationRes>) {
                if (response.isSuccessful) {
                    readNotificationLiveData.value = response.body()

                }

                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        readErrorLiveData.value = errorResponse.message
                    } catch (e: Exception) {
                        readErrorLiveData.value = response.message()
                    }
                }
            }

            override fun onFailure(call: Call<ReadNotificationRes>, t: Throwable) {
                Log.d("TAG222", "onFailure ReadNotificationRes: $t")
                readErrorLiveData.value = "Try Again! $t"
            }
        })
    }



}*/