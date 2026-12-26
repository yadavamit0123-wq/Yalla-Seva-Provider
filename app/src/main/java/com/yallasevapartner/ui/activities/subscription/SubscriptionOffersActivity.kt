package com.yallasevapartner.ui.activities.subscription

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.yallaseva.models_api.bookings.create_order.req.CreateOrderReq
import com.yallasevapartner.R
import com.yallasevapartner.adapters.PremiumOffersAdapter
import com.yallasevapartner.databinding.ActivitySubscriptionOffersBinding
import com.yallasevapartner.models_api.subscription.buy.req.SubscriptionBuyReq
import com.yallasevapartner.models_api.subscription.offers.res.Offer
import com.yallasevapartner.ui.activities.BaseActivity
import com.yallasevapartner.utils.MyConstants.RAZORPAY_KEY_ID
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper
import com.yallasevapartner.view_models.api_helpers.SubscriptionApiHelper
import org.json.JSONException
import org.json.JSONObject

class SubscriptionOffersActivity : BaseActivity(), PremiumOffersAdapter.OfferSelectionListener,
    PaymentResultWithDataListener {
    lateinit var binding: ActivitySubscriptionOffersBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    var token=""


    var offerIdIs=""
    var offerId=""
    var price=0.0

    var name=""
    var phoneNumber=""
    var email=""

    var subscriptionType=0 // 0-> no subscription, 1-> free subscription, 2-> paid subscription
    var freePlanUsed=1
    var planExpiredInDays=0L

    override fun onResume() {
        super.onResume()
        if (::sharedPreferencesHelper.isInitialized) {
            if(sharedPreferencesHelper.getString("KeyRefreshSubscriptionPage","")=="Refresh"){
                sharedPreferencesHelper.putString("KeyRefreshSubscriptionPage","NotRefresh")
            }
            loadPlansIfSubscriptionEnabled()
        }
    }

    private fun loadPlansIfSubscriptionEnabled() {
        LoginApiHelper.profileApiCall(this, "" + token) { profileRes ->
            if (isFinishing) return@profileApiCall
            if (profileRes?.status_code == 1 && profileRes.data?.providerSubscriptionEnabled == false) {
                finish()
            } else {
                mySubscriptionDetailsApi()
                subscriptionOffersApi()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivitySubscriptionOffersBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper = SharedPreferencesHelper.getInstance(this)

        token=sharedPreferencesHelper.getString("KeyToken","")

        name= intent.getStringExtra("KeyUserName").toString()
        phoneNumber= intent.getStringExtra("KeyPhoneNumber").toString()
        email= intent.getStringExtra("KeyEmail").toString()
        subscriptionType= intent.getIntExtra("KeySubscriptionType",0)
        freePlanUsed= intent.getIntExtra("KeyFreePlanUsed",1)
        planExpiredInDays= intent.getLongExtra("KeyPlanExpiredInDays",0)


        changeBtnUi(price)

        Log.d("MyTAG377389", "name: $name, phoneNumber: $phoneNumber, email: $email")


        setupRecyclerView()

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@SubscriptionOffersActivity,this, ContextCompat.getDrawable(
                this@SubscriptionOffersActivity, R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }
        binding.ivCloseBtn.apply {
            background=createRippleDrawable(this@SubscriptionOffersActivity,this, ContextCompat.getDrawable(
                this@SubscriptionOffersActivity, R.drawable.ic_cross
            ))
            setOnClickListener {
                finish()
            }
        }




        binding.btnPay.setOnClickListener {
            if(binding.btnPay.text=="Pay Now"){
                val amount = Math.round(price.toFloat() * 100)
                val createOrderReq = CreateOrderReq(0+amount,"INR",""+offerId)
                SubscriptionApiHelper.createOrderApiCall(this, createOrderReq){ createOrderRes->
                    if (createOrderRes != null) {
                        val orderId=createOrderRes.id // from razor_pay
                        Log.d("TAG878781212", "orderId: $orderId")

                        startPayment(""+createOrderRes.amount,""+orderId,""+offerId,
                            ""+name,""+phoneNumber,""+email)
                    }
                    else{
                        Toast.makeText(this, "Try Again!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            }

        }


    }




    fun refreshPage(){
        //MySubscription API
        subscriptionOffersApi()
        mySubscriptionDetailsApi()
    }


    private fun subscriptionOffersApi() {

        binding.lpbLoader.visibility= View.VISIBLE
        binding.clLoader.visibility= View.VISIBLE

        SubscriptionApiHelper.subscriptionOffersApiCall(this,""+token,""+1,""+10)
        { subscriptionOffersRes->

            if(subscriptionOffersRes!=null){

                Log.d("MyTAG", "subscriptionOffersApiCall: ${subscriptionOffersRes?.message}")

                val subscriptionOffers= subscriptionOffersRes?.data
                val firstOffer = subscriptionOffers?.result?.firstOrNull()
                if (firstOffer == null) {
                    finish()
                    return@subscriptionOffersApiCall
                }

                offerId=firstOffer._id.toString()
//                freePlanUsed= subscriptionOffers?.free_plan_used!!


                (binding.rvPremiumOffers.adapter as?
                        PremiumOffersAdapter)?.apply {
                    clearAll()
                    addAll(subscriptionOffers?.result)
                }

                binding.lpbLoader.visibility= View.GONE
                binding.clLoader.visibility= View.GONE
            }
            else{
                finish()
            }
        }

    }

    private fun mySubscriptionDetailsApi() {

        SubscriptionApiHelper.mySubscriptionDetailsApiCall(this,""+token)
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

                    if(details?.amount==0){
                        subscriptionType=1
                        changeBtnUi(price)
                    }
                    else{
                        subscriptionType=2
                        changeBtnUi(price)
                    }
                }

            }
            else{
                binding.apply {
                    subscriptionType=0
                    btnPay.isEnabled=true
                    cvHaveSubscription.visibility= View.GONE
                    cvNoSubscription.visibility= View.VISIBLE
                }
            }
        }

    }



    private fun setupRecyclerView() {
        binding.apply {
            rvPremiumOffers.apply {
                adapter = PremiumOffersAdapter(this@SubscriptionOffersActivity, mutableListOf(),this@SubscriptionOffersActivity)
                layoutManager = LinearLayoutManager(this@SubscriptionOffersActivity, LinearLayoutManager.HORIZONTAL, false)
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



    private fun startPayment(amount:String, orderId:String, offerId:String, name:String, phoneNumber:String, email:String) {
        Log.d("MyTAG7847834", "bookingId3: $offerId")
        Log.d("TAG878781212", "orderId: $orderId")

        offerIdIs =offerId
        // initialize Razorpay account.
        val checkout = Checkout()

        // set your id as below
        checkout.setKeyID(RAZORPAY_KEY_ID)

        // set image
        checkout.setImage(R.drawable.img_gray_male)

        // initialize json object
        val objectJson = JSONObject()
        try {
            // to put name
            objectJson.put("name", ""+name)

            val note=if(offerId.isEmpty()) "NA" else "Offer Id: "+offerId
            // put description
            objectJson.put("description", ""+note)

            // to set theme color
            objectJson.put("theme.color", "")

            // put the currency
            objectJson.put("currency", "INR")

            // Pass the order_id from backend
            Log.d("TAG878781212", "orderId1: $orderId")
            objectJson.put("order_id", orderId) // Include the generated order ID ord_326565

            // put amount
            objectJson.put("amount", amount)

            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 1)

            objectJson.put("retry", retryObj)

            val prefillObj = JSONObject()
            prefillObj.put("email", ""+email)
            prefillObj.put("contact", ""+phoneNumber)

            objectJson.put("prefill", prefillObj)



            // open razorpay to checkout activity
            Log.d("TAG878781212", "objectJson: $objectJson")
            checkout.open(this@SubscriptionOffersActivity, objectJson)
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }



    override fun onPaymentSuccess(p0: String?, p1: PaymentData?) {

        val paymentId = p1?.paymentId
        val orderId = p1?.orderId
        val paymentSignature = p1?.signature

        // Log and Toast the details for debugging
        Toast.makeText(this, "Payment successful.", Toast.LENGTH_SHORT).show()
        Log.d("TAG878781212", "Payment successful: Payment ID = $paymentId, Order ID = $orderId, Signature = $paymentSignature, amt= $price")

        subscriptionBuyApi()
    }
    override fun onPaymentError(p0: Int, p1: String?, p2: PaymentData?) {

        Toast.makeText(this, "Payment Failed!", Toast.LENGTH_SHORT).show()
        Log.d("TAG1212", "Payment Failed due to error ")

    }




    private fun subscriptionBuyApi() {

        binding.lpbLoader.visibility= View.VISIBLE
        binding.clLoader.visibility= View.VISIBLE

        val subscriptionBuyReq= SubscriptionBuyReq(""+offerId)

        SubscriptionApiHelper.subscriptionBuyApiCall(this,""+token, subscriptionBuyReq = subscriptionBuyReq)
        { subscriptionBuyRes->

            if(subscriptionBuyRes!=null){

                Log.d("MyTAG545495", "subscriptionBuyApiCall: ${subscriptionBuyRes?.message}")

                val subscriptionBuy= subscriptionBuyRes

                Toast.makeText(this@SubscriptionOffersActivity, "Successfully Subscribed.", Toast.LENGTH_SHORT).show()
                refreshPage()

                binding.lpbLoader.visibility= View.GONE
                binding.clLoader.visibility= View.GONE
            }
            else{
                LoginApiHelper.profileApiCall(this@SubscriptionOffersActivity, "" + token) { profileRes ->
                    if (isFinishing) return@profileApiCall
                    if (profileRes?.status_code == 1 && profileRes.data?.providerSubscriptionEnabled == false) {
                        finish()
                    } else {
                        Toast.makeText(this@SubscriptionOffersActivity, "Please try again later!", Toast.LENGTH_SHORT).show()
                        refreshPage()
                        binding.lpbLoader.visibility= View.GONE
                        binding.clLoader.visibility= View.GONE
                    }
                }
            }
        }

    }


    override fun onOfferSelected(selectedOffer: Offer, position: Int) {
        binding.rvPremiumOffers.smoothScrollToPosition(position)

        offerId=selectedOffer._id
        binding.apply {
            selectedOffer.apply {
                changeBtnUi(0.0+with_gst)
            }
        }
    }

    override fun onOfferViewDetailsClicked(offerId: String) {
        val intent= Intent(this@SubscriptionOffersActivity,OfferDetailsActivity::class.java)
        intent.putExtra("KeyOfferId",offerId)
        intent.putExtra("KeyUserName",name)
        intent.putExtra("KeyPhoneNumber",phoneNumber)
        intent.putExtra("KeyEmail",email)
        intent.putExtra("KeySubscriptionType",subscriptionType)
        intent.putExtra("KeyFreePlanUsed",freePlanUsed)
        intent.putExtra("KeyPlanExpiredInDays",planExpiredInDays)
        startActivity(intent)
    }


    private fun changeBtnUi(price:Double) {
        binding.apply {
            if(subscriptionType==1){
                btnPay.isEnabled=false
                btnPay.text="Pay Now"
                tvPaymentDescription.text="Currently you are using free trial."
            }
            else if(subscriptionType==2){
                btnPay.isEnabled=false
                btnPay.text="Pay Now"
                tvPaymentDescription.text="Currently you have a paid subscription."
            }
            else {
                if(price == 0.0 && freePlanUsed == 1) {
                    btnPay.isEnabled = false
                    btnPay.text = "Claim Now"
                    tvPaymentDescription.text = "You have already used your free trial."
                } else if(price == 0.0 && freePlanUsed == 0) {
                    btnPay.isEnabled = true
                    btnPay.text = "Claim Now"
                    tvPaymentDescription.text = "Activate your free trial now."
                    btnPay.setOnClickListener {
                        subscriptionBuyApi()
                    }
                } else {
                    btnPay.isEnabled = true
                    btnPay.text = "Pay Now"
                    tvPaymentDescription.text = "You will be charged \u20B9 ${price}."

                    btnPay.setOnClickListener {
                        val amount = Math.round(price.toFloat() * 100)
                        val createOrderReq = CreateOrderReq(0+amount,"INR",""+offerId)
                        SubscriptionApiHelper.createOrderApiCall(this@SubscriptionOffersActivity, createOrderReq){ createOrderRes->
                            if (createOrderRes != null) {
                                val orderId=createOrderRes.id // from razor_pay
                                Log.d("TAG878781212", "orderId: $orderId")

                                startPayment(""+createOrderRes.amount,""+orderId,""+offerId,
                                    ""+name,""+phoneNumber,""+email)
                            }
                            else{
                                Toast.makeText(this@SubscriptionOffersActivity, "Try Again!", Toast.LENGTH_SHORT).show()
                                finish()
                            }
                        }
                    }
                }
            }
        }
    }


}