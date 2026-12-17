package com.yallasevapartner.view_models

class HomeItemViewModel /*: ViewModel() {

    val homeItemLiveData: MutableLiveData<HomeItemRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun homeItemData(search:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getHomeItemApi(search)

        call.enqueue(object : Callback<HomeItemRes> {
            override fun onResponse(call: Call<HomeItemRes>, response: Response<HomeItemRes>) {
                if (response.isSuccessful) {
                    homeItemLiveData.value = response.body()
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

            override fun onFailure(call: Call<HomeItemRes>, t: Throwable) {
                Log.d("TAG222", "onFailure HomeItemRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/