package com.yallasevapartner.view_models

class GetCredentialsViewModel/*: ViewModel() {


    val getCredentialsLiveData: MutableLiveData<GetCredentialsRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun getCredentialsData(token:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getCredentialsApi(""+token)

        call.enqueue(object : Callback<GetCredentialsRes> {
            override fun onResponse(call: Call<GetCredentialsRes>, response: Response<GetCredentialsRes>) {
                if (response.isSuccessful) {
                    getCredentialsLiveData.value = response.body()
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

            override fun onFailure(call: Call<GetCredentialsRes>, t: Throwable) {
                Log.d("TAG222", "onFailure GetCredentialsRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/