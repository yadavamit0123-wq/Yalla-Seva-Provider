package com.yallasevapartner.ui.activities.subscription

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.graphics.drawable.RippleDrawable
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.yallasevapartner.R
import com.yallasevapartner.adapters.PremiumOffersAdapter
import com.yallasevapartner.databinding.FragmentPlanExpiredDialogBinding
import com.yallasevapartner.models_api.subscription.offers.res.Offer
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper
import com.yallasevapartner.view_models.api_helpers.SubscriptionApiHelper

class PlanExpiredDialogFragment(val onDismissDialog: ()-> Unit, onShow: () -> Unit) : DialogFragment()
    , PremiumOffersAdapter.OfferSelectionListener
{
    private lateinit var binding : FragmentPlanExpiredDialogBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    var token=""
    var userId=""

    var orderIdIs=""
    var offerId=""
    var price=0.0

    var name=""
    var phoneNumber=""
    var email=""
    var subscriptionType=1
    var freePlanUsed=1
    var planExpiredInDays=0L

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPlanExpiredDialogBinding.inflate(layoutInflater)
        sharedPreferencesHelper = SharedPreferencesHelper.getInstance(requireContext())

        token=sharedPreferencesHelper.getString("KeyToken","")
        userId=sharedPreferencesHelper.getString("KeyUserId","")

        arguments?.let {
            name = it.getString("KeyUserName", "")
            phoneNumber = it.getString("KeyPhoneNumber", "")
            email = it.getString("KeyEmail", "")
            subscriptionType = it.getInt("KeySubscriptionType", 0)
            freePlanUsed = it.getInt("KeyFreePlanUsed", 1)
            planExpiredInDays = it.getLong("KeyPlanExpiredInDays", 0)

        }
        binding.apply {
            if(planExpiredInDays<0L){
                tvWarning.text="Your plan has expired."
                tvWarningDescription.text="Your plan has expired, and you have been set to inactive. Customers can no longer reach you. Please re-subscribe to become visible again."
            }
            else if(planExpiredInDays==0L){
                tvWarning.text="Your plan will expire today."
                tvWarningDescription.text="After your plan expires, you will be set to inactive, and customers will no longer be able to reach you."
            }
            else if(planExpiredInDays==1L){
                tvWarning.text="Your plan will expire tomorrow."
                tvWarningDescription.text="After your plan expires, you will be set to inactive, and customers will no longer be able to reach you."
            }
            else{
                tvWarning.text="Your plan will expire in $planExpiredInDays Days."
                tvWarningDescription.text="After your plan expires, you will be set to inactive, and customers will no longer be able to reach you."
            }
        }

        Log.d("MyTAG38474893", "onCreateView: $name, $phoneNumber, $email")

//        mySubscriptionDetailsApi()
        setupRecyclerView()
        LoginApiHelper.profileApiCall(requireContext(), "" + token) { profileRes ->
            if (!isAdded) return@profileApiCall
            if (profileRes?.status_code == 1 && profileRes.data?.providerSubscriptionEnabled == false) {
                dismissAllowingStateLoss()
            } else {
                subscriptionOffersApi()
            }
        }


        binding.ivBackBtn.apply {
            background=createRippleDrawable(requireContext(),this, ContextCompat.getDrawable(
                requireContext(), R.drawable.login_arrow_back
            ))
            setOnClickListener {
                dismiss()
            }
        }
        binding.ivCloseBtn.apply {
            background=createRippleDrawable(requireContext(),this, ContextCompat.getDrawable(
                requireContext(), R.drawable.ic_cross
            ))
            setOnClickListener {
                dismiss()
            }
        }

        binding.btnSubscribeNow.setOnClickListener {
            val intent= Intent(requireContext(), SubscriptionOffersActivity::class.java)
            intent.putExtra("KeyUserName",name)
            intent.putExtra("KeyPhoneNumber",phoneNumber)
            intent.putExtra("KeyEmail",email)
            intent.putExtra("KeySubscriptionType",subscriptionType)
            intent.putExtra("KeyFreePlanUsed",freePlanUsed)
            intent.putExtra("KeyPlanExpiredInDays",planExpiredInDays)
            startActivity(intent)
            dismiss()
        }

        return binding.root
    }

    private fun subscriptionOffersApi() {

        binding.lpbLoader.visibility= View.VISIBLE
        binding.clLoader.visibility= View.VISIBLE

        SubscriptionApiHelper.subscriptionOffersApiCall(requireContext(),""+token,""+1,""+10)
        { subscriptionOffersRes->

            if(subscriptionOffersRes!=null){

                Log.d("MyTAG", "subscriptionOffersApiCall: ${subscriptionOffersRes?.message}")

                val subscriptionOffers= subscriptionOffersRes?.data
                val firstOffer = subscriptionOffers?.result?.firstOrNull()
                if (firstOffer == null) {
                    if (isAdded) dismissAllowingStateLoss()
                    return@subscriptionOffersApiCall
                }

                offerId=firstOffer._id.toString()
                (binding.rvPremiumOffers.adapter as?
                        PremiumOffersAdapter)?.apply {
                    clearAll()
                    addAll(subscriptionOffers?.result)
                }

                Log.d("MyTAG377389", "offerId: $offerId")
                binding.lpbLoader.visibility= View.GONE
                binding.clLoader.visibility= View.GONE
            }
            else{
                if (isAdded) dismissAllowingStateLoss()
            }
        }

    }

    /*private fun mySubscriptionDetailsApi() {

        SubscriptionApiHelper.mySubscriptionDetailsApiCall(requireContext(),""+token)
        { mySubscriptionDetailsRes->

            if(mySubscriptionDetailsRes!=null){
                binding.apply {
                    cvHaveSubscription.visibility= View.VISIBLE
                    cvNoSubscription.visibility= View.GONE
                }

                Log.d("MyTAG", "subscriptionOffersApiCall: ${mySubscriptionDetailsRes?.message}")

                val details= mySubscriptionDetailsRes?.data
                binding.apply {
                    tvTitle.text=details?.name
                    val remainingDays = getRemainingDays(details?.expired_at).toString()
                    tvExpiresIn.text = "$remainingDays Days"

                    if(details?.amount==0){
                        tvDuration.text="Enjoy your free trial for ${details?.duration} Months"
                    }
                    else{
                        tvDuration.text="You have paid ₹ ${details?.amount} for ${details?.duration} Months"
                    }


                }

            }
            else{
                binding.apply {

                    cvHaveSubscription.visibility= View.GONE
                    cvNoSubscription.visibility= View.VISIBLE
                }
            }
        }

    }*/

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


    private fun setupRecyclerView() {
        binding.apply {
            rvPremiumOffers.apply {
                adapter = PremiumOffersAdapter(requireContext(), mutableListOf(),this@PlanExpiredDialogFragment)
                layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val dialog = requireDialog()

        val window: Window? = dialog.window
        // Optional: Set dialog background to transparent
        window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Optional: Set dim amount
        window?.setDimAmount(0.4f)
        window?.setGravity(Gravity.BOTTOM or Gravity.CENTER)
        // Make the dialog full screen
        window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

        val layoutParams = window?.attributes
        layoutParams?.gravity = Gravity.BOTTOM
//        layoutParams?.y = 300 // Adjust this value to set the margin from the bottom
        window?.attributes = layoutParams

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

    }



    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismissDialog()
    }


    fun createRippleDrawable(context: Context, imageView: ImageView, contentDrawable: Drawable?): RippleDrawable {
        imageView.isClickable = true
        imageView.isFocusable = true

        // Set the tint mode to src_in
        imageView.setColorFilter(
            ContextCompat.getColor(context, R.color.transparent_color),
            PorterDuff.Mode.SRC_IN
        )
        val rippleColor=ContextCompat
            .getColor(context, R.color.color_dark_highlight)
        val rippleDrawable = RippleDrawable(
            ColorStateList.valueOf(rippleColor),
            contentDrawable,
            null
        )
        return rippleDrawable
    }


    override fun onOfferSelected(selectedOffer: Offer, position: Int) {
        binding.rvPremiumOffers.smoothScrollToPosition(position)

        offerId=selectedOffer._id
        if(selectedOffer.with_gst==0){
            binding.tvPaymentDescription.text="Currently you are using free trial."
            price=0.0+selectedOffer.with_gst
        }
        else{
            binding.tvPaymentDescription.text="You will be charged \u20B9 ${selectedOffer.with_gst}."
            price=0.0+selectedOffer.with_gst
        }
    }

    override fun onOfferViewDetailsClicked(offerId: String) {
        val intent= Intent(requireContext(),OfferDetailsActivity::class.java)
        intent.putExtra("KeyOfferId",offerId)
        intent.putExtra("KeyUserName",name)
        intent.putExtra("KeyPhoneNumber",phoneNumber)
        intent.putExtra("KeyEmail",email)
        intent.putExtra("KeySubscriptionType",subscriptionType)
        intent.putExtra("KeyFreePlanUsed",freePlanUsed)
        intent.putExtra("KeyPlanExpiredInDays",planExpiredInDays)
        startActivity(intent)
        dismiss()
    }
}