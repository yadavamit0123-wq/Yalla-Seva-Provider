package com.yallasevapartner.ui.fragments

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.yallasevapartner.R
import com.yallasevapartner.databinding.FragmentHomeProfileBinding
import com.yallasevapartner.databinding.LayoutCustomAlertDialogBinding
import com.yallasevapartner.ui.activities.BaseFragment
import com.yallasevapartner.ui.activities.EditProfileActivity
import com.yallasevapartner.ui.activities.LoginActivity
import com.yallasevapartner.ui.activities.MyEarningActivity
import com.yallasevapartner.ui.activities.WalletActivity
import com.yallasevapartner.ui.activities.about_app.AboutUsActivity
import com.yallasevapartner.ui.activities.about_app.HelpSupportActivity
import com.yallasevapartner.ui.activities.about_app.PrivacyPolicyActivity
import com.yallasevapartner.ui.activities.about_app.TermsConditionsActivity
import com.yallasevapartner.ui.activities.subscription.SubscriptionOffersActivity
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.NetworkUtils.askToEnableInternet
import com.yallasevapartner.utils.NetworkUtils.isInternetAvailable
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper
import com.yallasevapartner.view_models.my_profile_page.LogoutViewModel
import com.yallasevapartner.view_models.my_profile_page.UpdateVisibilityViewModel

class HomeProfileFragment : BaseFragment() {
    lateinit var binding: FragmentHomeProfileBinding
    lateinit var sharedPreferencesHelper:SharedPreferencesHelper
    lateinit var logoutViewModel: LogoutViewModel
//    lateinit var profileViewModel: ProfileViewModel
    lateinit var updateVisibilityViewModel: UpdateVisibilityViewModel

    var profilePicUrl=""
    var gender=""
    var token=""

    var myName=""
    var myEmail=""
    var myPhoneNumber=""

    var subscriptionType=0
    var freePlanUsed=1
    var planExpiredInDays=0L

    override fun onResume() {
        super.onResume()

        if (!isInternetAvailable(requireContext())) {
            askToEnableInternet(requireContext())
        } else {
            profileApiCall()
            // Internet connection is available, proceed with your logic
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding=FragmentHomeProfileBinding.inflate(layoutInflater)

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(requireContext())
        logoutViewModel=ViewModelProvider(this).get(LogoutViewModel::class.java)
//        profileViewModel=ViewModelProvider(this).get(ProfileViewModel::class.java)
        updateVisibilityViewModel=ViewModelProvider(this).get(UpdateVisibilityViewModel::class.java)

        token=sharedPreferencesHelper.getString("KeyToken","")

        binding.switchActive.apply {
            setOnClickListener {
                if (!NetworkUtils.isInternetAvailable(requireContext())) {
                    NetworkUtils.askToEnableInternet(requireContext())
                } else {

                    if(isChecked) {
                        updateVisibilityApiCall(1,isChecked)
                    } else {
                        updateVisibilityApiCall(0,isChecked)
                    }
                }


            }

        }

        binding.ivEditProfile.apply {
            background=createRippleDrawable(context,this,
                ContextCompat.getDrawable(context,R.drawable.profile_edit_ic))

            setOnClickListener {
                if (!NetworkUtils.isInternetAvailable(requireContext())) {
                    NetworkUtils.askToEnableInternet(requireContext())
                } else {
                    val intent =Intent(context, EditProfileActivity::class.java)
                    startActivity(intent)
                }

            }
        }

        binding.tvLogout.setOnClickListener {
            if (!NetworkUtils.isInternetAvailable(requireContext())) {
                NetworkUtils.askToEnableInternet(requireContext())
            } else {
                showLogoutAlertDialog()
            }

        }

        binding.ivProfilePic.apply {
            setOnClickListener {
                showProfilePicDialog(requireContext(),this,profilePicUrl,gender)
            }
        }

        binding.apply {
            llWallet.setOnClickListener {
                startActivity(Intent(requireContext(), WalletActivity::class.java))
            }
            llMyEarning.setOnClickListener {
                startActivity(Intent(requireContext(),MyEarningActivity::class.java))
            }
            llSubscription.setOnClickListener {
                val intent= Intent(requireContext(), SubscriptionOffersActivity::class.java)
                intent.putExtra("KeyUserName",myName)
                intent.putExtra("KeyPhoneNumber",myPhoneNumber)
                intent.putExtra("KeyEmail",myEmail)
                intent.putExtra("KeySubscriptionType",subscriptionType)
                intent.putExtra("KeyFreePlanUsed",freePlanUsed)
                intent.putExtra("KeyPlanExpiredInDays",planExpiredInDays)
                startActivity(intent)
            }
            llAboutUs.setOnClickListener {
                startActivity(Intent(requireContext(), AboutUsActivity::class.java))
            }
            llHelpSupport.setOnClickListener {
                startActivity(Intent(requireContext(), HelpSupportActivity::class.java))
            }
            llTermsCondition.setOnClickListener {
                startActivity(Intent(requireContext(), TermsConditionsActivity::class.java))
            }
            llPrivacyPolicy.setOnClickListener {
                startActivity(Intent(requireContext(), PrivacyPolicyActivity::class.java))
            }
        }




        return binding.root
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

    private fun showLogoutAlertDialog() {
        val builder = AlertDialog.Builder(requireContext())
        //builder.setTitle("Alert!")

        val alertDialogBinding= LayoutCustomAlertDialogBinding
            .inflate(layoutInflater)
        builder.setView(alertDialogBinding.root)

        alertDialogBinding.tvAlert.text="Alert!"
        alertDialogBinding.tvMessage.text="Do you want to logout?"
        alertDialogBinding.tvPositiveBtn.setTextColor(Color.RED)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        alertDialogBinding.tvPositiveBtn.setOnClickListener {

            logOutApiCall()
            sendDialogDataToActivity("Yes")
            dialog.dismiss()
        }
        alertDialogBinding.tvNegativeBtn.setOnClickListener {
            sendDialogDataToActivity("No")
            dialog.dismiss()
        }


    }

    private fun sendDialogDataToActivity(data: String) {
        Log.d("MyTAG", "receivedAlertData: $data")
    }

    private fun logOutApiCall(){

        logoutViewModel.logoutLiveData.observe(viewLifecycleOwner, Observer {logoutRes->
            Log.d("MyTAG", "logOutApiCall: ${logoutRes?.message}")


        })

        logoutViewModel.errorLiveData.observe(viewLifecycleOwner, Observer{errorMessage->
            Log.d("MyTAG", "logoutApiCallError: $errorMessage")

            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
        })

        logoutViewModel.logoutData(""+token)

        //sharedPreferencesHelper.putString("KeyIsProfileSetupDone","false")
        sharedPreferencesHelper.putString("KeyIsAlreadyLoggedIn","false")
        //sharedPreferencesHelper.clearAll()

        val intent= Intent(requireContext(),LoginActivity::class.java)
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)

    }


    private fun updateVisibilityApiCall(isActive:Int,checked:Boolean){

        updateVisibilityViewModel.updateVisibilityLiveData.observe(viewLifecycleOwner, Observer {updateVisibilityRes->
            Log.d("MyTAG", "updateVisibilityApiCall: ${updateVisibilityRes?.message}")

            binding.switchActive.apply {
                text = if(isChecked){
                    "Active"
                } else{
                    "Inactive"
                }
            }
        })

        updateVisibilityViewModel.errorLiveData.observe(viewLifecycleOwner, Observer{errorMessage->
            Log.d("MyTAG", "updateVisibilityApiCallError: $errorMessage")

            binding.switchActive.isChecked=!checked
            binding.switchActive.apply {
                text = if(isChecked){
                    "Active"
                } else{
                    "Inactive"
                }
            }
            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
        })

        updateVisibilityViewModel.updateVisibilityData(""+token, isActive)


    }


    private fun profileApiCall() {
        token=sharedPreferencesHelper.getString("KeyToken","")


        LoginApiHelper.profileApiCall(requireContext(),""+token){ profileRes->
            if(isAdded && context!=null && profileRes!=null && profileRes.status_code==1){
                val profileData=profileRes.data
                Log.d("MyTAG", "Edit profileApiCall: ${profileRes?.message}")
                binding.apply {

                    gender=profileData.gender.trim()
                    profilePicUrl=profileData.userImg
                    Glide.with(requireContext())
                        .load(profilePicUrl)
                        .placeholder(R.drawable.loading_gif)
                        .error(if (gender == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                        .into(binding.ivProfilePic)

                    if(profileData.isVisible==0){
                        switchActive.isChecked=false
                        switchActive.text="Inactive"
                    }
                    else{
                        switchActive.isChecked=true
                        switchActive.text="Active"
                    }

                    profileData.apply {
                        myName="$first_name $last_name"
                        myEmail=email
                        myPhoneNumber=mobile

                        freePlanUsed=free_plan_used
                        planExpiredInDays=getRemainingDays(expired_at)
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
                        binding.llSubscription.visibility = if (providerSubscriptionEnabled == false) View.GONE else View.VISIBLE
                    }

                }

            }
            else{

            }
        }


    }


}
