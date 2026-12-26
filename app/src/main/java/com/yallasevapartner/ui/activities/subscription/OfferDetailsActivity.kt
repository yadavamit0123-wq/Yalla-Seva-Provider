package com.yallasevapartner.ui.activities.subscription

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.yallaseva.models_api.bookings.create_order.req.CreateOrderReq
import com.yallasevapartner.R
import com.yallasevapartner.adapters.OfferCategoriesAdapter
import com.yallasevapartner.databinding.ActivityOfferDetailsBinding
import com.yallasevapartner.models_api.subscription.buy.req.SubscriptionBuyReq
import com.yallasevapartner.ui.activities.BaseActivity
import com.yallasevapartner.utils.MyConstants.RAZORPAY_KEY_ID
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.LoginApiHelper
import com.yallasevapartner.view_models.api_helpers.SubscriptionApiHelper
import org.json.JSONException
import org.json.JSONObject

class OfferDetailsActivity : BaseActivity(), PaymentResultWithDataListener {
    lateinit var binding: ActivityOfferDetailsBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    var token=""
    var offerId=""
    var price=0.0

    var offerIdIs=""

    var name=""
    var phoneNumber=""
    var email=""

    var subscriptionType=0 // 0-> no subscription, 1-> free subscription, 2-> paid subscription

    var freePlanUsed=1
    var planExpiredInDays=0L

    override fun onResume() {
        super.onResume()
        if (token.isNotEmpty()) {
            LoginApiHelper.profileApiCall(this, "" + token) { profileRes ->
                if (isFinishing) return@profileApiCall
                if (profileRes?.status_code == 1 && profileRes.data?.providerSubscriptionEnabled == false) {
                    finish()
                } else {
                    subscriptionOfferDetailsApi()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityOfferDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper = SharedPreferencesHelper.getInstance(this)

        token=sharedPreferencesHelper.getString("KeyToken","")

        offerId=intent.getStringExtra("KeyOfferId")!!

        name= intent.getStringExtra("KeyUserName").toString()
        phoneNumber= intent.getStringExtra("KeyPhoneNumber").toString()
        email= intent.getStringExtra("KeyEmail").toString()
        subscriptionType= intent.getIntExtra("KeySubscriptionType",0)
        freePlanUsed= intent.getIntExtra("KeyFreePlanUsed",1)
        planExpiredInDays= intent.getLongExtra("KeyPlanExpiredInDays",1)

        setupRecyclerView()

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@OfferDetailsActivity,this, ContextCompat.getDrawable(
                this@OfferDetailsActivity, R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }

    }

    private fun setupRecyclerView() {
        binding.apply {
            rvCategories.apply {
                layoutManager = LinearLayoutManager(this@OfferDetailsActivity, LinearLayoutManager.HORIZONTAL, false)
                adapter = OfferCategoriesAdapter(this@OfferDetailsActivity, mutableListOf())
            }
        }

    }

    private fun subscriptionOfferDetailsApi() {
        binding.lpbLoader.visibility= View.VISIBLE
        binding.clLoader.visibility= View.VISIBLE

        SubscriptionApiHelper.subscriptionOfferDetailsApiCall(this,""+token,""+offerId)
        { subscriptionOfferDetailsRes->

            if(subscriptionOfferDetailsRes!=null){

                Log.d("MyTAG", "subscriptionOfferDetailsApiCall: ${subscriptionOfferDetailsRes?.message}")

                val subscriptionOfferDetails= subscriptionOfferDetailsRes?.data


                binding.apply {
                    if(subscriptionOfferDetails!=null){
                        subscriptionOfferDetails.apply {
                            tvTitle.text=name
                            tvDescription.text=description

                            tvValidFor.text="${duration} Months"

                            tvPerMonthPriceValue.text= "₹ "+monthly_amount
                            tvAnnualPriceValue.text= "₹ "+subscription_amount
                            tvDifferenceAmountValue.text= "₹ "+diffrence_amount
                            tvGstValue.text= "₹ "+gst_amount
                            tvTotalAmountValue.text= "₹ "+with_gst

                            if(with_gst==0){
                                clDiscount.visibility= ViewGroup.INVISIBLE
                            }
                            else{
                                if(anually_discount==0)
                                {
                                    clDiscount.visibility= ViewGroup.INVISIBLE
                                }
                                else{
                                    clDiscount.visibility= ViewGroup.VISIBLE
                                    tvDiscount.text="${anually_discount} %\nDiscount"
                                }
                            }

                            OfferCategoriesAdapter.shimmerOn=false
//                            (rvCategories.adapter as OfferCategoriesAdapter).apply {
//                                clearAll()
//                                addAll(services)
//                            }

                            changeBtnUi(0.0+with_gst)

                        }
                    }
                }

                binding.lpbLoader.visibility= View.GONE
                binding.clLoader.visibility= View.GONE

            }
            else{
                finish()
            }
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
            // open razorpay to checkout activity
            checkout.open(this@OfferDetailsActivity, objectJson)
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

                Toast.makeText(this@OfferDetailsActivity, "Successfully Subscribed.", Toast.LENGTH_SHORT).show()

                sharedPreferencesHelper.putString("KeyRefreshSubscriptionPage","Refresh")

                binding.lpbLoader.visibility= View.GONE
                binding.clLoader.visibility= View.GONE
            }
            else{
                LoginApiHelper.profileApiCall(this@OfferDetailsActivity, "" + token) { profileRes ->
                    if (isFinishing) return@profileApiCall
                    if (profileRes?.status_code == 1 && profileRes.data?.providerSubscriptionEnabled == false) {
                        finish()
                    } else {
                        Toast.makeText(this@OfferDetailsActivity, "Please try again later!", Toast.LENGTH_SHORT).show()
                        binding.lpbLoader.visibility= View.GONE
                        binding.clLoader.visibility= View.GONE
                    }
                }
            }
        }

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
                        SubscriptionApiHelper.createOrderApiCall(this@OfferDetailsActivity, createOrderReq){ createOrderRes->
                            if (createOrderRes != null) {
                                val orderId=createOrderRes.id // from razor_pay
                                Log.d("TAG878781212", "orderId: $orderId")

                                startPayment(""+createOrderRes.amount,""+orderId,""+offerId,
                                    ""+name,""+phoneNumber,""+email)
                            }
                            else{
                                Toast.makeText(this@OfferDetailsActivity, "Try Again!", Toast.LENGTH_SHORT).show()
                                finish()
                            }
                        }
                    }
                }
            }
        }
    }

}