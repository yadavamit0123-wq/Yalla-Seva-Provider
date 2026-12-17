package com.yallasevapartner.view_models.agora

class SendNotificationViewModel /*: ViewModel() {

    val sendNotificationLiveData: MutableLiveData<SendNotificationRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()

    private var isSendingNotification = false // Flag to track if notification is being sent

    fun sendNotificationData(token: String, sendNotificationReq: SendNotificationReq) {
        // Check if notification is already being sent
        if (isSendingNotification) {
            return  // Don't send notification if already in progress
        }

        // Set flag to indicate that notification is being sent
        isSendingNotification = true

        val apiService = RetrofitBuilder.apiService
        val call = apiService.postSendNotificationApi(token, sendNotificationReq)

        call.enqueue(object : Callback<SendNotificationRes> {
            override fun onResponse(call: Call<SendNotificationRes>, response: Response<SendNotificationRes>) {
                isSendingNotification = false // Reset flag on response
                if (response.isSuccessful) {
                    sendNotificationLiveData.value = response.body()
                } else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        errorLiveData.value = errorResponse.message
                    } catch (e: Exception) {
                        errorLiveData.value = response.message()
                    }
                }
            }

            override fun onFailure(call: Call<SendNotificationRes>, t: Throwable) {
                isSendingNotification = false // Reset flag on failure
                Log.d("TAG222", "onFailure SendNotificationRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}
*/