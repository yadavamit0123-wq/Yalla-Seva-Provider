package com.yallasevapartner.view_models.my_profile_page

class CmsViewModel/*: ViewModel() {


    val cmsLiveData: MutableLiveData<CmsRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun cmsData(search:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getCmsApi(""+search)

        call.enqueue(object : Callback<CmsRes> {
            override fun onResponse(call: Call<CmsRes>, response: Response<CmsRes>) {
                if (response.isSuccessful) {
                    cmsLiveData.value = response.body()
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

            override fun onFailure(call: Call<CmsRes>, t: Throwable) {
                Log.d("TAG222", "onFailure CmsRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/