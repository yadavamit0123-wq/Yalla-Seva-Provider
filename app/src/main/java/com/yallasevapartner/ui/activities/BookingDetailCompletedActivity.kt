package com.yallasevapartner.ui.activities

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityBookingDetailCompletedBinding
import com.yallasevapartner.ui.activities.agora.ChatActivity
import com.yallasevapartner.ui.activities.agora.VoiceCallActivity
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.booking.BookingDetailViewModel

class BookingDetailCompletedActivity : BaseActivity() {
    lateinit var binding: ActivityBookingDetailCompletedBinding
    lateinit var bookingDetailViewModel: BookingDetailViewModel
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    var CHANNEL_ID = ""
    var userId=""
    var lat=""
    var long=""
    var token=""
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityBookingDetailCompletedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()


        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(this)

        token=sharedPreferencesHelper.getString("KeyToken","")
        lat=sharedPreferencesHelper.getString("KeyCurrentLat","")
        long=sharedPreferencesHelper.getString("KeyCurrentLong","")

        userId=sharedPreferencesHelper.getString("KeyUserId","")


        bookingDetailViewModel= ViewModelProvider(this).get(BookingDetailViewModel::class.java)


        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@BookingDetailCompletedActivity ,this, ContextCompat.getDrawable(
                this@BookingDetailCompletedActivity , R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }


        val bookingId=intent.getStringExtra("KeyBookingId")
        if(bookingId != null) {
            bookingDetailApiCall(bookingId)
        }


    }


    private fun bookingDetailApiCall(bookingId: String) {
        binding.lpbLoader.visibility= View.VISIBLE
        binding.shimmerLoader.visibility= View.VISIBLE

        bookingDetailViewModel.bookingDetailLiveData.observe(this, Observer { bookingDetailRes ->
            // Handle successful response in activity
            Log.d("MyTAG", ""+bookingDetailRes?.message)
            val bookingId=bookingDetailRes?.data?._id


            bookingDetailRes?.data?.apply {

                binding.tvCategory.text = category_name

                Glide.with(this@BookingDetailCompletedActivity )
                    .load(category_image)
                    .placeholder(R.drawable.loading_gif)
                    .error(R.drawable.img_gray)
                    .into(binding.ivCategory)

                binding.tvBookingShowIdValue.text=bookingDetailRes.data.bookingId
                binding.tvDateValue.text = date
                binding.tvTotalPriceValue.text = "$price"

                val arrPin = pin.toString()
                Log.d("TAG19292", "bookingDetailApiCall: $arrPin")
                binding.tvPin0.text= arrPin[0].toString()
                binding.tvPin1.text= arrPin[1].toString()
                binding.tvPin2.text= arrPin[2].toString()
                binding.tvPin3.text= arrPin[3].toString()


                binding.tvPlaceValue.text = "Noida"
                binding.tvTimeValue.text = "$hour $time"
                binding.tvStatusValue.text = when (booking_status) {
                    0 -> "Initiated"
                    1 -> "Accepted"
                    2 -> "Completed"
                    3 -> "Canceled"
                    else -> ""
                }
                val paymentStatus=intent.getStringExtra("KeyPaymentStatus")

                binding.tvPaymentStatus.apply {
                    if(paymentStatus=="Paid"){
                        binding.llPin.visibility=View.GONE
                        text="Payment received"
                        setTextColor(ContextCompat.getColor(this@BookingDetailCompletedActivity,R.color.dark_green))
                        background=ContextCompat.getDrawable(this@BookingDetailCompletedActivity,R.color.opacity_green)
                    }
                    else{
                        binding.llPin.visibility=View.VISIBLE
                        text="Payment Pending"
                        setTextColor(ContextCompat.getColor(this@BookingDetailCompletedActivity,R.color.star_yellow))
                        background=ContextCompat.getDrawable(this@BookingDetailCompletedActivity,R.color.opacity_yellow)
                    }
                }

                customer_detail.apply {
                    Glide.with(this@BookingDetailCompletedActivity)
                        .load(userImg)
                        .placeholder(R.drawable.loading_gif)
                        .error(R.drawable.img_gray_male)
                        .into(binding.ivProviderPic)

                    binding.tvPersonName.text = first_name + " " + last_name
                    binding.tvPersonPhone.text = mobile.toString()
                    binding.tvPersonEmail.text = email
                    binding.tvPersonAddress.text = address

                    val toUserId=_id

                    val arrPersonDetail=ArrayList<String>()
                    arrPersonDetail.add(userImg)
                    arrPersonDetail.add(first_name+" "+last_name)
                    arrPersonDetail.add("male")
                    arrPersonDetail.add("Bio")
                    arrPersonDetail.add(toUserId)
                    arrPersonDetail.add(userId)

                    CHANNEL_ID=userId+toUserId

                    binding.apply {
                        ivCallBtn.setOnClickListener {
                            Intent(this@BookingDetailCompletedActivity, VoiceCallActivity::class.java).apply {
                                putExtra("KeyPersonDetail", arrPersonDetail)
                                putExtra("KeyIsComingCall", false)
                                putExtra("KeyChannelId", CHANNEL_ID)
                                startActivity(this)
                            }

                        }

                        ivChatBtn.setOnClickListener {
                            val intent= Intent(this@BookingDetailCompletedActivity, ChatActivity::class.java)
                            intent.putExtra("KeyPersonDetail",arrPersonDetail)
                            startActivity(intent)
                        }

                        ivViewMapBtn.setOnClickListener {
                            val lat = lat // Assuming data is a valid object with latitude
                            val lng = long // Corrected to use longitude

                            if (lat != null && lng != null) {
                                val geoUri = "geo:0,0?q=$lat,$lng($first_name $last_name)"
                                val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(geoUri))
                                mapIntent.setPackage("com.google.android.apps.maps") // Specify package to ensure Google Maps is used

                                Log.d("My_TAG346", "geoUri: $geoUri")
                                startActivity(mapIntent)

                            } else {
                                Toast.makeText(this@BookingDetailCompletedActivity, "Invalid location data.", Toast.LENGTH_SHORT).show()
                                Log.d("My_TAG346", "Invalid latitude or longitude.")
                            }
                        }

                    }
                }
            }

            binding.lpbLoader.visibility= View.INVISIBLE
            binding.shimmerLoader.visibility= View.GONE
        })

        bookingDetailViewModel.errorLiveData.observe(this, Observer { errorMessage ->
            // Handle error response in activity
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()

            binding.lpbLoader.visibility= View.INVISIBLE
            binding.shimmerLoader.visibility= View.GONE
        })

        //Trigger API call
        bookingDetailViewModel.bookingDetailData(""+token,bookingId)


    }

    

    
}