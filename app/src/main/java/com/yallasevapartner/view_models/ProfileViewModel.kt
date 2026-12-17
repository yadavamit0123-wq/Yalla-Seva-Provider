package com.yallasevapartner.view_models

class ProfileViewModel/*: ViewModel() {


    val profileLiveData: MutableLiveData<ProfileRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun profileData(token:String,type:Int=0) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getProfileApi(""+token,type)

        call.enqueue(object : Callback<ProfileRes> {
            override fun onResponse(call: Call<ProfileRes>, response: Response<ProfileRes>) {
                if (response.isSuccessful) {
                    profileLiveData.value = response.body()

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

            override fun onFailure(call: Call<ProfileRes>, t: Throwable) {
                Log.d("TAG222", "onFailure ProfileRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/