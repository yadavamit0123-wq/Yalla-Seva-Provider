package com.yallasevapartner.view_models.agora

class AddToChatViewModel/*: ViewModel() {


    val addToChatLiveData: MutableLiveData<AddToChatRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun addToChatData(token:String, addToChatReq: AddToChatReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postAddToChatApi(""+token,addToChatReq)

        call.enqueue(object : Callback<AddToChatRes> {
            override fun onResponse(call: Call<AddToChatRes>, response: Response<AddToChatRes>) {
                if (response.isSuccessful) {
                    addToChatLiveData.value = response.body()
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

            override fun onFailure(call: Call<AddToChatRes>, t: Throwable) {
                Log.d("TAG222", "onFailure AddToChatRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/