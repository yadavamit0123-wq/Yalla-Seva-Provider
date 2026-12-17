package com.yallasevapartner.ui.fragments

import android.os.Bundle
import android.provider.Settings
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.yallasevapartner.databinding.FragmentHomeBookingBinding
import com.yallasevapartner.models_api.agora.gen_agora_token.req.GenAgoraTokenReq
import com.yallasevapartner.models_api.agora.gen_agora_token.res.GenAgoraTokenRes
import com.yallasevapartner.models_api.auth.update_device_token.req.UpdateDeviceTokenReq
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.ui.activities.BaseFragment
import com.yallasevapartner.utils.MyConstants.APP_KEY
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.RetrofitBuilder
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.ChatVoiceApiHelper
import com.yallasevapartner.view_models.api_helpers.HomeApiHelper
import io.agora.CallBack
import io.agora.chat.ChatClient
import io.agora.chat.ChatOptions
import retrofit2.Call
import retrofit2.Response


class HomeBookingFragment : BaseFragment() {
    lateinit var binding:FragmentHomeBookingBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
//    lateinit var updateDeviceTokenViewModel: UpdateDeviceTokenViewModel
//    lateinit var homeItemViewModel: HomeItemViewModel
    var token=""
    var userId=""
    var myDeviceId=""

    private var currentIndex = 0
//    private val arrSliderImages = intArrayOf(
//        R.drawable.service_providers_banner,
//        R.drawable.service_providers_banner,
//        R.drawable.service_providers_banner
//    )

    private var agoraChatClient: ChatClient? = null
    private val appKey = APP_KEY
    companion object{
        var isAgoraJoined = false
    }
    private fun setupChatClient() {
        val options = ChatOptions()
        if (appKey.isEmpty()) {
            showLog("You need to set your AppKey")
            return
        }
        options.appKey = appKey // Set your app key in options
        agoraChatClient = ChatClient.getInstance()
        agoraChatClient?.init(requireContext(), options) // Initialize the ChatClient
        agoraChatClient?.setDebugMode(true) // Enable debug info output
    }

    private fun showLog(text: String) {
        Log.d("TAG1232424", text)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=FragmentHomeBookingBinding.inflate(layoutInflater)

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(requireContext())


        myDeviceId = Settings.Secure.getString(requireActivity().contentResolver, Settings.Secure.ANDROID_ID)
        sharedPreferencesHelper.putString("KeyMyDeviceId",""+myDeviceId)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
//        updateDeviceTokenViewModel= ViewModelProvider(this).get(UpdateDeviceTokenViewModel::class.java)
//        homeItemViewModel=ViewModelProvider(this).get(HomeItemViewModel::class.java)


        token=sharedPreferencesHelper.getString("KeyToken","")
        userId=sharedPreferencesHelper.getString("KeyUserId","")

        setupChatClient()
        updateDeviceTokenApiCall()

        agoraChatClient!!.logout(true, object : CallBack {
            override fun onSuccess() {
                showLog("Sign out success!")
            }

            override fun onError(code: Int, error: String) {
                showLog(error)
            }
        })
//        if(!isAgoraJoined) {

            genAgoraTokenApiCall()
//        }


        val displayMetrics = DisplayMetrics()
        activity?.windowManager?.defaultDisplay?.getMetrics(displayMetrics)
        val displayHeight = displayMetrics.heightPixels

        val layoutParams = binding.viewPager.layoutParams as ViewGroup.LayoutParams
        layoutParams.height = displayHeight / 4
        binding.viewPager.layoutParams = layoutParams



       /* val sliderAdapter = SliderAdapter(requireContext(), arrSliderImages)
        binding.viewPager.adapter = sliderAdapter

        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                binding.viewPager.setCurrentItem(currentIndex, true)
                currentIndex = (currentIndex + 1) % arrSliderImages.size
                handler.postDelayed(this, 5000) // Set delay here as per your requirement
            }
        }
        handler.postDelayed(runnable, 0) // Set initial delay as per your requirement
*/

        if (!NetworkUtils.isInternetAvailable(requireContext())) {
            NetworkUtils.askToEnableInternet(requireContext())
        } else {
            homeItemApiCall()
        }


        return binding.root
    }

    fun updateDeviceTokenApiCall(){

        FirebaseMessaging.getInstance().token.addOnCompleteListener {
            if(it.isSuccessful && context!=null){
                val fcmToken = it.result

                Log.d("TAG6637337", "fcmToken=$fcmToken")
                val updateDeviceTokenReq= UpdateDeviceTokenReq(""+myDeviceId,fcmToken)

                ChatVoiceApiHelper.updateDeviceTokenApiCall(requireContext(),""+token,updateDeviceTokenReq){

                }
//                updateDeviceTokenViewModel.updateDeviceTokenData(token,updateDeviceTokenReq)
            }
        }
    }


    private fun genAgoraTokenApiCall() {
        val apiService = RetrofitBuilder.apiService

        token=sharedPreferencesHelper.getString("KeyToken","")
        val userId=sharedPreferencesHelper.getString("KeyUserId","")
        val genAgoraTokenReq=GenAgoraTokenReq(""+userId)
        val call = apiService.postGenAgoraTokenApi(""+token,genAgoraTokenReq)

        call.enqueue(object : retrofit2.Callback<GenAgoraTokenRes> {
            override fun onResponse(
                call: Call<GenAgoraTokenRes>,
                response: Response<GenAgoraTokenRes>
            ) {

                if (response.isSuccessful) {
                    val genAgoraTokenRes = response.body()


                    val agoraToken=genAgoraTokenRes?.data!!
                    sharedPreferencesHelper.putString("KeyAgoraToken",agoraToken)


//                    val agoraToken =  TokenBuilder.getChatUserToken(requireContext(), userId)
//                    sharedPreferencesHelper.putString("KeyAgoraToken",agoraToken)
                    joinLeave(agoraToken)
                }
                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
                    }

                }
            }

            override fun onFailure(
                call: Call<GenAgoraTokenRes>,
                t: Throwable
            ) {

                Log.d("TAG222", "onFailure GenAgoraTokenRes: $t")
                Toast.makeText(requireContext(), "Try Again! $t", Toast.LENGTH_SHORT).show()
            }
        })

    }



    fun joinLeave(agoraToken: String) {

        Log.d("TAG1313AGora", "userId $userId agoraToken $agoraToken")
        if(agoraChatClient?.isLoggedInBefore == false) {
            agoraChatClient!!.loginWithAgoraToken(userId, agoraToken, object : CallBack {
                override fun onSuccess() {
                    showLog("Signed in")
                    Log.d("TAG8584994", "login success")
                    isAgoraJoined = true
//                    runOnUiThread { binding.tvIsActive.text = "Connected" }
                }

                override fun onError(code: Int, error: String) {
                    if(code == 200) { // Already joined
                        Log.d("TAG1313AGora", "1code $code $error")
                        showLog(error)
                        isAgoraJoined = true
//                        runOnUiThread { binding.tvIsActive.text = "Connected" }
                    } else {

                        Log.d("TAG1313AGora", "2code $code $error")
                        showLog(error)
                    }
                }
            })
        }
    }


    val onPageChangeCallback = object : ViewPager2.OnPageChangeCallback(){
        override fun onPageScrollStateChanged(state: Int) {
            super.onPageScrollStateChanged(state)
            //binding.vpMyRequest.isUserInputEnabled = !(state == ViewPager2.SCROLL_STATE_DRAGGING)
        }

        override fun onPageScrolled(
            position: Int,
            positionOffset: Float,
            positionOffsetPixels: Int
        ) {
            super.onPageScrolled(position, positionOffset, positionOffsetPixels)
        }

        override fun onPageSelected(position: Int) {
            super.onPageSelected(position)
            binding.tlMyRequestTabs.getTabAt(position)?.select()

        }
    }

    private fun initViewPager() {

        try {
            binding.vpMyRequest.isSaveFromParentEnabled = false
            binding.vpMyRequest.isSaveEnabled = false

        }catch (e:Exception){}
        val viewPagerAdapter = ViewPagerAdapter(childFragmentManager,lifecycle)

        binding.vpMyRequest.adapter = viewPagerAdapter

        try {
            binding.vpMyRequest.registerOnPageChangeCallback(onPageChangeCallback)
        }catch (e:Exception){

        }

        TabLayoutMediator(binding.tlMyRequestTabs,binding.vpMyRequest,object : TabLayoutMediator.TabConfigurationStrategy{
            override fun onConfigureTab(tab: TabLayout.Tab, position: Int) {
            }
        })


        binding.tlMyRequestTabs.removeAllTabs()
        if(binding.tlMyRequestTabs.tabCount < 5){
            binding.tlMyRequestTabs.addTab(binding.tlMyRequestTabs.newTab().setText("New"))
            binding.tlMyRequestTabs.addTab(binding.tlMyRequestTabs.newTab().setText("Viewed"))
            binding.tlMyRequestTabs.addTab(binding.tlMyRequestTabs.newTab().setText("Contacted"))
            binding.tlMyRequestTabs.addTab(binding.tlMyRequestTabs.newTab().setText("Completed"))
            binding.tlMyRequestTabs.addTab(binding.tlMyRequestTabs.newTab().setText("Cancelled"))
        }

        binding.tlMyRequestTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.position?.let {
                    binding.vpMyRequest.currentItem = it
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })

    }



    class ViewPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
        FragmentStateAdapter(fragmentManager, lifecycle) {

        override fun getItemCount(): Int {
            return 5
        }

        override fun createFragment(position: Int): Fragment {
            return when(position){
                0 -> BookingNewFragment()
                1 -> BookingAcceptedFragment().apply { arguments = Bundle().apply { putString("lead", "viewed") } }
                2 -> BookingAcceptedFragment().apply { arguments = Bundle().apply { putString("lead", "contacted") } }
                3 -> BookingCompletedFragment()
                4 -> BookingCanceledFragment()
                else -> BookingNewFragment()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        initViewPager()
    }


    override fun onDestroy() {
        super.onDestroy()
        try {
            binding.vpMyRequest.unregisterOnPageChangeCallback(onPageChangeCallback)
        }catch (e:Exception){

        }
    }


    fun homeItemApiCall() {
        binding.shimmerLayout.startShimmer()

        HomeApiHelper.homeItemApiCall(requireContext(), ""){ homeItemRes->
            if(isAdded && context!=null && homeItemRes!=null){
                Log.d("MyTAG", "homeItemApiCall: "+homeItemRes?.message)


                val arrListBanner=homeItemRes?.data?.banner


                var arrListBannerImg=ArrayList<String>()
                if(arrListBanner != null) {
                    for (data in arrListBanner){
                        arrListBannerImg.add(data.image)
                    }
                }
                if(arrListBanner != null) {
                    if(arrListBanner.size!=0){
                        showBannerImageSlide(requireContext(),arrListBannerImg, binding.viewPager, binding.llDots,true)
                    }
                }


                binding.shimmerLayout.hideShimmer()
            }
            else{
                binding.shimmerLayout.hideShimmer()
            }
        }


    }


}