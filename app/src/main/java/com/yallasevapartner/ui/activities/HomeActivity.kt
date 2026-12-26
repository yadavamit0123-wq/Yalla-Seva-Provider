package com.yallasevapartner.ui.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityHomeBinding
import com.yallasevapartner.ui.activities.subscription.PlanExpiredDialogFragment
import com.yallasevapartner.ui.activities.subscription.SubscriptionDialogFragment
import com.yallasevapartner.ui.fragments.HomeBookingFragment
import com.yallasevapartner.ui.fragments.HomeChatInboxFragment
import com.yallasevapartner.ui.fragments.HomeProfileFragment
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.HomeApiHelper
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper
import com.yallasevapartner.view_models.my_profile_page.UpdateVisibilityViewModel
import np.com.susanthapa.curved_bottom_navigation.CbnMenuItem

class HomeActivity : BaseActivity() {
    lateinit var binding: ActivityHomeBinding
    private lateinit var sharedPreferencesHelper:SharedPreferencesHelper
//    lateinit var notificationViewModel: NotificationViewModel
//    lateinit var profileViewModel: ProfileViewModel
    lateinit var updateVisibilityViewModel: UpdateVisibilityViewModel
    var token=""
    var userId=""


    var myName=""
    var myEmail=""
    var myPhoneNumber=""

    var subscriptionType=0
    var freePlanUsed=1
    var planExpiredAt=""
    var isHaveSubscription=1
//    val planType=0 // 0-> No Subscription, 1-> Trial, 2-> Paid Subscription, 3-> Subscription will Expire, 4-> Subscription Expired

    override fun onResume() {
        super.onResume()

        Log.d("TAG894389894","fjdhjd")
        allNotificationApiCall()
        profileApiCall()
    }
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        fullScreenOnly()

        checkNotificationPermission()

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(this)

        val isLocationSaved=sharedPreferencesHelper.getBoolean("KeyIsLocationSaved",false)
        if(!isLocationSaved){
            Log.d("MyTAG","Location not saved.")
            getLocation()
        }
        else{
            Log.d("MyTAG","Location already saved.")
        }

//        notificationViewModel=ViewModelProvider(this).get(NotificationViewModel::class.java)
//        profileViewModel=ViewModelProvider(this).get(ProfileViewModel::class.java)
        updateVisibilityViewModel=ViewModelProvider(this).get(UpdateVisibilityViewModel::class.java)
        token=sharedPreferencesHelper.getString("KeyToken","")
        userId=sharedPreferencesHelper.getString("KeyUserId","")


        val userLat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0")
        val userLong=sharedPreferencesHelper.getString("KeyCurrentLong","0.0")
        val userLocation=sharedPreferencesHelper.getString("KeyCurrentLocation","")
        val userCity=sharedPreferencesHelper.getString("KeyCurrentCity","")
        val userCountry=sharedPreferencesHelper.getString("KeyCurrentCountry","")

        Log.d("TAG12122", "$userCity, $userCountry")
        binding.tvCityCountry.text="$userCity, $userCountry".toString()

//        binding.ivLogoAndName.setOnClickListener {
//            startActivity(Intent(this@HomeActivity, SetProfileActivity::class.java))
//        }


        binding.ivNotificationBtn.apply {
            background=createRippleDrawable(this@HomeActivity,this,ContextCompat.getDrawable(
                this@HomeActivity,R.drawable.home_notification_ic
            ))
            setOnClickListener {
                val intent=Intent(this@HomeActivity,NotificationActivity::class.java)
                startActivity(intent)
            }
        }

        val menuItems = arrayOf(
            CbnMenuItem(
                R.drawable.ic_chat,
                R.drawable.ic_chat_avd_vector),
            CbnMenuItem(
                R.drawable.ic_booking,
                R.drawable.ic_booking_avd_vector),
            CbnMenuItem(
                R.drawable.ic_profile,
                R.drawable.ic_profile_avd_vector)
        )


        binding.navView.selectedColor=ContextCompat.getColor(this,R.color.app_blue)

        binding.navView.setMenuItems(menuItems, 1)
        replaceFragment(HomeBookingFragment())

        binding.navView.setOnMenuItemClickListener { cbnMenuItem, index ->
            // handle your own navigation here

            when (index) {
                0 -> {
                    replaceFragment(HomeChatInboxFragment())

                }
                1 -> {
                    replaceFragment(HomeBookingFragment())

                }
                2 -> {
                    replaceFragment(HomeProfileFragment())

                }

            }
        }

        binding.switchActive.apply {
            setOnClickListener {
                if (!NetworkUtils.isInternetAvailable(this@HomeActivity)) {
                    NetworkUtils.askToEnableInternet(this@HomeActivity)
                } else {

                    if(isChecked) {
                        updateVisibilityApiCall(1,isChecked)
                    } else {
                        updateVisibilityApiCall(0,isChecked)
                    }
                }


            }

        }



    }

    private fun updateVisibilityApiCall(isActive:Int,checked:Boolean){

        updateVisibilityViewModel.updateVisibilityLiveData.observe(this, Observer {updateVisibilityRes->
            Log.d("MyTAG", "updateVisibilityApiCall: ${updateVisibilityRes?.message}")

            binding.switchActive.apply {
                binding.tvSwitchActive.text = if(isChecked){
                    "Active"
                } else{
                    "Inactive"
                }
            }
        })

        updateVisibilityViewModel.errorLiveData.observe(this, Observer{errorMessage->
            Log.d("MyTAG", "updateVisibilityApiCallError: $errorMessage")

            binding.switchActive.isChecked=!checked
            binding.switchActive.apply {
                binding.tvSwitchActive.text = if(isChecked){
                    "Active"
                } else{
                    "Inactive"
                }
            }
            Toast.makeText(this, ""+errorMessage, Toast.LENGTH_SHORT).show()
        })

        updateVisibilityViewModel.updateVisibilityData(""+token, isActive)


    }

    private fun profileApiCall() {
        token=sharedPreferencesHelper.getString("KeyToken","")

        LoginApiHelper.profileApiCall(this,""+token){ profileRes->
            if(profileRes!=null && profileRes.status_code==1){
                val profileData=profileRes.data
                Log.d("MyTAG", "Edit profileApiCall: ${profileRes?.message}")
                binding.apply {

                    if(profileData.isVisible==0){
                        switchActive.isChecked=false
                        tvSwitchActive.text="Inactive"
                    }
                    else{
                        switchActive.isChecked=true
                        tvSwitchActive.text="Active"
                    }


                    profileData.apply {
                        myName="$first_name $last_name"
                        myEmail=email
                        myPhoneNumber=mobile

                        sharedPreferencesHelper.putString("KeyUserName",myName)
                        sharedPreferencesHelper.putString("KeyPhoneNumber",myPhoneNumber)
                        sharedPreferencesHelper.putString("KeyEmail",myEmail)

                        freePlanUsed=free_plan_used
                        planExpiredAt=expired_at
                        var planExpiredInDays=getRemainingDays(expired_at)//"expired_at": "2024-12-20T06:30:50.721Z",
                        if(haveSubscription==0){
                            subscriptionType=0
                        }
                        else{
                            val amt=my_subscription.amount
                            if(amt>0){
                                subscriptionType=2
                            }
                            else{
                                subscriptionType=1
                            }
                        }




                        if (providerSubscriptionEnabled == false) {
                            supportFragmentManager.fragments.toList().forEach { fragment ->
                                when (fragment) {
                                    is SubscriptionDialogFragment -> fragment.dismissAllowingStateLoss()
                                    is PlanExpiredDialogFragment -> fragment.dismissAllowingStateLoss()
                                }
                            }
                            binding.switchActive.setOnClickListener {
                                if (!NetworkUtils.isInternetAvailable(this@HomeActivity)) {
                                    NetworkUtils.askToEnableInternet(this@HomeActivity)
                                } else {
                                    if (binding.switchActive.isChecked) {
                                        updateVisibilityApiCall(1, true)
                                    } else {
                                        updateVisibilityApiCall(0, false)
                                    }
                                }
                            }
                        } else {
                        val lastDialogTime = sharedPreferencesHelper.getLong("KeyLastOfferVisibleTime", 0L)

                        // Get the current time in milliseconds
                        val currentTime = System.currentTimeMillis()

                        // Check if 24 hours (in milliseconds) have passed
                        if (currentTime - lastDialogTime >=
                            1 * 60 *
                            6 * 1000) {

                            val subscriptionFragmentDialog = SubscriptionDialogFragment(onDismissDialog = {
                                Log.d("MyTAG12345", "onDismissDialog: ")
                                // Update the last dialog visibility time in SharedPreferences
                                sharedPreferencesHelper.putLong("KeyLastOfferVisibleTime", System.currentTimeMillis())
                            }, onShow = {
                                Log.d("MyTAG12345", "onShow: ")
                            })

                            val planExpiredFragmentDialog = PlanExpiredDialogFragment(onDismissDialog = {
                                Log.d("MyTAG12345", "onDismissDialog: ")
                                // Update the last dialog visibility time in SharedPreferences
                                sharedPreferencesHelper.putLong("KeyLastOfferVisibleTime", System.currentTimeMillis())
                            }, onShow = {
                                Log.d("MyTAG12345", "onShow: ")
                            })

                            val args = Bundle().apply {
                                putString("KeyUserName",myName)
                                putString("KeyPhoneNumber",myPhoneNumber)
                                putString("KeyEmail",myEmail)
                                putString("KeyEmail",myEmail)
                                putString("KeyEmail",myEmail)
                                putInt("KeySubscriptionType",subscriptionType)
                                putInt("KeyFreePlanUsed",freePlanUsed)
                                putLong("KeyPlanExpiredInDays",planExpiredInDays)
                            }
                            subscriptionFragmentDialog.arguments = args
                            planExpiredFragmentDialog.arguments = args

                            if(isHaveSubscription==0){
                                subscriptionFragmentDialog.show(supportFragmentManager,"")
                                updateVisibilityApiCall(0,false)
                                binding.switchActive.isChecked=false

                                binding.switchActive.apply {
                                    setOnClickListener {
                                        binding.switchActive.isChecked=false
                                        subscriptionFragmentDialog.show(supportFragmentManager, "")
                                    }

                                }
                            }
                            else{
                                //subscriptionFragmentDialog.show(supportFragmentManager,"")
//                                planExpiredInDays=planExpiredInDays-20
                                if(planExpiredInDays in 0..7) {
                                    planExpiredFragmentDialog.show(supportFragmentManager, "")

                                    updateVisibilityApiCall(1,true)
                                    binding.switchActive.isChecked=true
                                    binding.switchActive.apply {
                                        setOnClickListener {
                                            if (!NetworkUtils.isInternetAvailable(this@HomeActivity)) {
                                                NetworkUtils.askToEnableInternet(this@HomeActivity)
                                            } else {

                                                if(isChecked) {
                                                    updateVisibilityApiCall(1,isChecked)
                                                } else {
                                                    updateVisibilityApiCall(0,isChecked)
                                                }
                                            }


                                        }

                                    }
                                }
                                else if(planExpiredInDays<0){
                                    planExpiredFragmentDialog.show(supportFragmentManager, "")
                                    updateVisibilityApiCall(0,false)
                                    binding.switchActive.isChecked=false

                                    binding.switchActive.apply {
                                        setOnClickListener {
                                            binding.switchActive.isChecked=false
                                            planExpiredFragmentDialog.show(supportFragmentManager, "")
                                        }

                                    }
                                }
                                else{
                                    updateVisibilityApiCall(1,true)
                                    binding.switchActive.isChecked=true
                                    tvSwitchActive.text="Active"
                                }

                            }

                        }

                        }

                    }
                }

            }
            else{
            }
        }

    }

    private fun getRemainingDays(expiredAt: String?): Long {
        if (expiredAt.isNullOrEmpty()) return 0L

        try {
            val formatter = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
            formatter.timeZone = java.util.TimeZone.getTimeZone("UTC") // Parse as UTC
            val expiryDate = formatter.parse(expiredAt)
            val currentDate = java.util.Date()
            val diffInMillis = expiryDate.time - currentDate.time
            return diffInMillis / (1000 * 60 * 60 * 24)
        } catch (e: Exception) {
            e.printStackTrace()
            return 0L // Return 0 if there is an error in parsing
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.flHome, fragment)
            .commit()

        // Get SharedPreferences
    }


    private fun allNotificationApiCall() {

        HomeApiHelper.allNotificationApiCall(this,""+token,""+1,""+10)
        { allNotificationRes->

            if(allNotificationRes!=null){

                Log.d("MyTAG", "allNotificationApiCall: ${allNotificationRes?.message}")

                val allNotification= allNotificationRes?.data


                val totalNotifications=allNotification?.unread_count
                Log.d("TAG9459845", "Total Notification=: ${totalNotifications}")

                if(totalNotifications in 1..9) {
                    binding.tvUnreadNotifyCount.text=totalNotifications.toString()
                    binding.tvUnreadNotifyCount.visibility= View.VISIBLE
                    //                        showNotification("Unread Notification",n.title)
                }
                else if(totalNotifications != null) {
                    if(totalNotifications>9){
                        binding.tvUnreadNotifyCount.text="9+"
                        binding.tvUnreadNotifyCount.visibility= View.VISIBLE
                    } else{
                        binding.tvUnreadNotifyCount.visibility= View.GONE
                    }
                }


            }
            else{

            }
        }

    }




}