package com.yallasevapartner.ui.activities

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.yallasevapartner.R
import com.yallasevapartner.adapters.RvNotificationListAdapter
import com.yallasevapartner.databinding.ActivityNotificationBinding
import com.yallasevapartner.databinding.LayoutCustomNotificationReadDialogBinding
import com.yallasevapartner.models_api.listing.all_notification.res.NotificationDetails
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.HomeApiHelper

class NotificationActivity : BaseActivity() ,RvNotificationListAdapter.NotificationClick{
    lateinit var binding: ActivityNotificationBinding
    var arrListAllNotification=ArrayList<NotificationDetails>()
//    lateinit var notificationViewModel: NotificationViewModel
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    var token=""
    private var isLoading = false
    private var currentPage = 1
    private var totalPage = 1
    private var limit = 10


    override fun onResume() {
        super.onResume()

        if (!NetworkUtils.isInternetAvailable(this)) {
            NetworkUtils.askToEnableInternet(this)
        } else {
            // Internet connection is available, proceed with your logic

            allNotificationApiCall()

        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)
//        notificationViewModel= ViewModelProvider(this).get(NotificationViewModel::class.java)

        setupRecyclerView()


        val swipeRefreshLayout: SwipeRefreshLayout = binding.swipeRefreshLayout
        swipeRefreshLayout.setOnRefreshListener {
            // Handle the refresh action
            refreshData()
        }


        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@NotificationActivity,this,ContextCompat.getDrawable(
                this@NotificationActivity,R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }
        binding.rvNotification.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
        binding.rvNotification.adapter = RvNotificationListAdapter(this, mutableListOf(), this)


        binding.rvNotification.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (!recyclerView.canScrollVertically(1) && newState == RecyclerView.SCROLL_STATE_IDLE) {
                    // End of list reached, load more data
                    if (!isLoading && currentPage < totalPage) {
                        if (!NetworkUtils.isInternetAvailable(this@NotificationActivity)) {
                            NetworkUtils.askToEnableInternet(this@NotificationActivity)
                        } else {

                            isLoading = true
                            currentPage++
                            binding.pbLoaderBottom.visibility = View.VISIBLE


                            loadMoreData()
                        }


                    }
                }
            }
        })

    }

    private fun allNotificationApiCall() {
        currentPage=1
        binding.lpbLoader.visibility = View.VISIBLE
        binding.shimmerLoader.visibility = View.VISIBLE

        token=sharedPreferencesHelper.getString("KeyToken","")
        HomeApiHelper.allNotificationApiCall(this,""+token,""+currentPage,""+limit)
        { allNotificationRes->

            if(allNotificationRes!=null){

                Log.d("MyTAG", "allNotificationApiCall: ${allNotificationRes?.message}")

                val allNotification= allNotificationRes?.data
                if(allNotification != null) {
                    arrListAllNotification=allNotification.result
                }
                if(arrListAllNotification.isNotEmpty()){
                    binding.tvNoData.visibility= View.GONE
                }
                else{
                    binding.tvNoData.visibility= View.VISIBLE
                }

                (binding.rvNotification.adapter as? RvNotificationListAdapter)?.apply {
                    clearAll() // Clear existing data in the adapter
                    addAll(arrListAllNotification) // Add new data to the adapter
                }

                val totalCount=(allNotificationRes?.data?.count ?: 1)
                totalPage = (Math.ceil(totalCount.toDouble() / limit)).toInt()
                binding.lpbLoader.visibility = View.GONE
                binding.shimmerLoader.visibility = View.GONE
            }
            else{
                binding.lpbLoader.visibility =View.INVISIBLE
//                binding.shimmerLoader.visibility =View.GONE
            }
        }

    }


    private fun loadMoreData() {

        HomeApiHelper.allNotificationApiCall(this,""+token,""+currentPage,""+limit)
        { allNotificationRes->

            if(allNotificationRes!=null){

                Log.d("MyTAG", "ApiCall: ${allNotificationRes?.message}")

                val allNotification= allNotificationRes?.data
                if(allNotification != null) {
                    arrListAllNotification=allNotification.result
                }

                (binding.rvNotification.adapter as? RvNotificationListAdapter)?.addAll(arrListAllNotification)


                isLoading = false
                binding.pbLoaderBottom.visibility = View.GONE
            }
            else{
                isLoading = false
                binding.pbLoaderBottom.visibility = View.GONE
            }
        }


    }

    private fun refreshData() {

        if (!NetworkUtils.isInternetAvailable(this)) {
            NetworkUtils.askToEnableInternet(this)
        } else {

            // Reset pagination variables
            currentPage = 1
            totalPage=1
            isLoading = false

            // Clear existing data
            arrListAllNotification.clear()

            // Make API call to fetch updated data
            allNotificationApiCall()

        }
        // Stop the refreshing animation
        binding.swipeRefreshLayout.isRefreshing = false
    }

    private fun setupRecyclerView() {
        binding.rvNotification.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
        binding.rvNotification.adapter = RvNotificationListAdapter(this, mutableListOf(), this)
    }




    

    

    override fun onNotificationClick(notificationDetails: NotificationDetails) {
        showNotificationReadDialog(notificationDetails)
    }

    private fun showNotificationReadDialog(notificationDetails: NotificationDetails) {
        val builder = AlertDialog.Builder(this)

        R.layout.layout_custom_notification_read_dialog
        val alertDialogBinding= LayoutCustomNotificationReadDialogBinding
            .inflate(LayoutInflater.from(this))
        builder.setView(alertDialogBinding.root)

        alertDialogBinding.tvTitle.text=notificationDetails.title
        alertDialogBinding.tvBody.text=notificationDetails.description
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        if(notificationDetails.is_read=="Yes"){
            alertDialogBinding.tvPositiveBtn.visibility=View.GONE
            alertDialogBinding.vDivider.visibility=View.GONE
        }
        else{
            alertDialogBinding.tvPositiveBtn.visibility=View.VISIBLE
            alertDialogBinding.vDivider.visibility=View.VISIBLE
        }

        dialog.show()

        alertDialogBinding.tvPositiveBtn.setOnClickListener {
            if (notificationDetails.is_read!="Yes") {
                notificationReadApiCall(notificationDetails._id)
            }
            dialog.dismiss()

        }


    }

    private fun notificationReadApiCall(notificationId: String) {
        token=sharedPreferencesHelper.getString("KeyToken","")

        HomeApiHelper.notificationReadApiCall(this,""+token,""+notificationId)
        { readNotificationRes->

            if(readNotificationRes!=null){

                Log.d("MyTAG", "ReadNotificationApiCall: ${readNotificationRes?.message}")

                val data= readNotificationRes?.data

                refreshData()
            }
            else{

            }
        }
    }
}