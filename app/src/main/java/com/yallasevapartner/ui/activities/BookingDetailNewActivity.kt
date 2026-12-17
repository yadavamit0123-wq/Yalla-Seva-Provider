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
import com.yallasevapartner.databinding.ActivityBookingDetailNewBinding
import com.yallasevapartner.ui.activities.agora.ChatActivity
import com.yallasevapartner.ui.activities.agora.VoiceCallActivity
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.LeadApi
import com.yallasevapartner.view_models.booking.BookingDetailViewModel

class BookingDetailNewActivity : BaseActivity() {
    lateinit var binding: ActivityBookingDetailNewBinding
    lateinit var bookingDetailViewModel: BookingDetailViewModel
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    var CHANNEL_ID = ""
    var userId=""
    var lat=""
    var long=""
    var token=""
    private var openedAsPending = false
    private var markedViewed = false
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityBookingDetailNewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()


        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        token=sharedPreferencesHelper.getString("KeyToken","")
        lat=sharedPreferencesHelper.getString("KeyCurrentLat","")
        long=sharedPreferencesHelper.getString("KeyCurrentLong","")

        userId=sharedPreferencesHelper.getString("KeyUserId","")


        bookingDetailViewModel= ViewModelProvider(this).get(BookingDetailViewModel::class.java)


        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@BookingDetailNewActivity,this, ContextCompat.getDrawable(
                this@BookingDetailNewActivity, R.drawable.login_arrow_back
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

    private fun startServiceApiCall(bookingId: String) {
        showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
        binding.btnStartService.text="Start Service"


        val intent= Intent(this,BookingPinActivity::class.java)
        intent.putExtra("KeyBookingId",bookingId)
        intent.putExtra("KeyBookingStatus","1")
        startActivity(intent)
        finish()
    }


    private fun bookingDetailApiCall(bookingId: String) {
        binding.lpbLoader.visibility=View.VISIBLE
        binding.shimmerLoader.visibility=View.VISIBLE

        bookingDetailViewModel.bookingDetailLiveData.observe(this, Observer { bookingDetailRes ->
            // Handle successful response in activity
            Log.d("MyTAG", ""+bookingDetailRes?.message)
            //val bookingId=bookingDetailRes?.data?._id


            bookingDetailRes?.data?.apply {

                binding.tvCategory.text = category_name

                Glide.with(this@BookingDetailNewActivity)
                    .load(category_image)
                    .placeholder(R.drawable.loading_gif)
                    .error(R.drawable.img_gray)
                    .into(binding.ivCategory)

                binding.tvBookingShowIdValue.text = bookingDetailRes.data.bookingId
                binding.tvDateValue.text = date
                binding.tvTotalPriceValue.text = "$price"


                binding.tvPlaceValue.text = "Noida"
                binding.tvTimeValue.text = "$hour $time"
                val leadState = bookingDetailRes.data.leadStatus.orEmpty()
                val locked = bookingDetailRes.data.detailsLocked == true
                if (leadState == "pending") openedAsPending = true
                binding.tvStatusValue.text = when (leadState) {
                    "pending", "new" -> "New"
                    "viewed" -> "Viewed"
                    "contacted" -> "Contacted"
                    "completed" -> "Completed"
                    "cancelled" -> "Cancelled"
                    else -> when (booking_status) {
                        0 -> "Initiated"
                        1 -> "Accepted"
                        2 -> "Completed"
                        3 -> "Canceled"
                        else -> ""
                    }
                }
                binding.btnCancelLead.visibility = if (leadState == "pending" || leadState == "new" || leadState == "viewed" || leadState == "contacted") View.VISIBLE else View.GONE
                binding.btnCancelLead.setOnClickListener {
                    LeadApi.updateStatus(this@BookingDetailNewActivity, token, bookingId, "cancelled")
                    finish()
                }
                if (!locked && leadState == "new" && !openedAsPending && !markedViewed) {
                    markedViewed = true
                    LeadApi.updateStatus(this@BookingDetailNewActivity, token, bookingId, "viewed")
                }

                customer_detail.apply {
                    Glide.with(this@BookingDetailNewActivity)
                        .load(userImg)
                        .placeholder(R.drawable.loading_gif)
                        .error(R.drawable.img_gray_male)
                        .into(binding.ivProviderPic)

                    binding.tvPersonName.text = first_name + " " + last_name
                    binding.tvPersonPhone.text = if (locked) "Accept the lead to see details" else mobile.toString()
                    binding.tvPersonEmail.text = if (locked) "" else email
                    binding.tvPersonAddress.text = if (locked) "" else address
                    binding.ivCallBtn.visibility = if (locked) View.GONE else View.VISIBLE
                    binding.ivChatBtn.visibility = if (locked) View.GONE else View.VISIBLE
                    binding.ivViewMapBtn.visibility = if (locked) View.GONE else View.VISIBLE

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
                            LeadApi.updateStatus(this@BookingDetailNewActivity, token, bookingId, "contacted")
                            Intent(this@BookingDetailNewActivity, VoiceCallActivity::class.java).apply {
                                putExtra("KeyPersonDetail", arrPersonDetail)
                                putExtra("KeyIsComingCall", false)
                                putExtra("KeyChannelId", CHANNEL_ID)
                                startActivity(this)
                            }

                        }

                        ivChatBtn.setOnClickListener {
                            LeadApi.updateStatus(this@BookingDetailNewActivity, token, bookingId, "contacted")
                            val intent= Intent(this@BookingDetailNewActivity, ChatActivity::class.java)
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
                                Toast.makeText(this@BookingDetailNewActivity, "Invalid location data.", Toast.LENGTH_SHORT).show()
                                Log.d("My_TAG346", "Invalid latitude or longitude.")
                            }
                        }



                    }
                }

                binding.btnStartService.text = if (locked) "Accept lead" else "Start Service"
                binding.btnStartService.setOnClickListener {
                    if (locked) {
                        LeadApi.accept(this@BookingDetailNewActivity, token, bookingId) { res ->
                            if (res?.status_code == 1) bookingDetailApiCall(bookingId)
                        }
                    } else {
                        showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Starting...",0)
                        binding.btnStartService.text = ""
                        startServiceApiCall(bookingId)
                    }
                }


            }

            binding.lpbLoader.visibility=View.INVISIBLE
            binding.shimmerLoader.visibility=View.GONE
        })

        bookingDetailViewModel.errorLiveData.observe(this, Observer { errorMessage ->
            // Handle error response in activity
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
            binding.lpbLoader.visibility=View.INVISIBLE
            binding.shimmerLoader.visibility=View.GONE
        })

        //Trigger API call
        bookingDetailViewModel.bookingDetailData(""+token,bookingId)


    }

    

    
}