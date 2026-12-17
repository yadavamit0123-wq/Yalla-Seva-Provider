package com.yallasevapartner.ui.activities

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ActivityMyEarningBinding
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.my_profile_page.MyEarningViewModel
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener

class MyEarningActivity: BaseActivity() {
    lateinit var binding: ActivityMyEarningBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    lateinit var myEarningViewModel: MyEarningViewModel
    var token= ""
    lateinit var barData: BarData

    // on below line we are creating a
    // variable for bar data set
    lateinit var barDataSet: BarDataSet

    // on below line we are creating array list for bar data
    lateinit var barEntriesList: ArrayList<BarEntry>



    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityMyEarningBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)
        myEarningViewModel=ViewModelProvider(this).get(MyEarningViewModel::class.java)

        token=sharedPreferencesHelper.getString("KeyToken","")

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@MyEarningActivity,this, ContextCompat.getDrawable(
                this@MyEarningActivity, R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }



        getBarChartData()

        // on below line we are initializing our bar data set
        barDataSet = BarDataSet(barEntriesList, "Earning")


        //barDataSet.setDrawValues(false)

        // on below line we are initializing our bar data
        barData = BarData(barDataSet)

        // on below line we are setting data to our bar chart
        binding.idBarChart.data = barData

        binding.idBarChart.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
            override fun onValueSelected(e: Entry?, h: Highlight?) {
                // Show values only for the selected entry
                //barDataSet.setDrawValues(true)
                binding.idBarChart.invalidate()
            }

            override fun onNothingSelected() {
                // Hide values when nothing is selected
                //barDataSet.setDrawValues(false)
                binding.idBarChart.invalidate()
            }
        })

        // on below line we are setting colors for our bar chart text
        barDataSet.valueTextColor = Color.BLACK

        barDataSet.setColor(resources.getColor(R.color.app_blue))

        barDataSet.valueTextSize = 12f


        binding.idBarChart.setNoDataTextColor(Color.BLACK)
        binding.idBarChart.setNoDataText("No Data Found")

        // on below line we are enabling description as false
        binding.idBarChart.description.isEnabled = false

        if (!NetworkUtils.isInternetAvailable(this)) {
            NetworkUtils.askToEnableInternet(this)
        } else {
            // Internet connection is available, proceed with your logic
            myEarningApiCall()

        }

    }

    private fun getBarChartData() {
        barEntriesList = ArrayList()

        // on below line we are adding data
        // to our bar entries list
        barEntriesList.add(BarEntry(1f, 0f))
        barEntriesList.add(BarEntry(2f, 0f))
        barEntriesList.add(BarEntry(3f, 0f))
        barEntriesList.add(BarEntry(4f, 0f))
        barEntriesList.add(BarEntry(5f, 0f))
        barEntriesList.add(BarEntry(6f, 0f))
        barEntriesList.add(BarEntry(7f, 0f))

    }

    private fun myEarningApiCall() {
        myEarningViewModel.myEarningLiveData.observe(this, Observer { myEarningRes ->
            Log.d("MyTAG", "myEarningApiCall: ${myEarningRes?.message}")

            val data = myEarningRes?.data

            binding.apply {
                if (data != null) {
                    tvTotalDuePayment.text = data.due_payment.toFloat().toString()
                    tvTotalReceivePayment.text = data.compelete_payment.toFloat().toString()

                    // Update barEntriesList with new data
                    barEntriesList = ArrayList()
                    for (i in 0 until data.data.size) {
                        // Assuming data.data[i] contains the new values
                        barEntriesList.add(BarEntry((i + 1).toFloat(), data.data[i].count.toFloat() ))
                        Log.d("TAG984594", "entry:${i+1},count=${data.data[i].count.toFloat()}")
                    }

                    // Reinitialize barDataSet and barData with updated barEntriesList
                    barDataSet = BarDataSet(barEntriesList, "Earnings")
                    barData = BarData(barDataSet)

                    // Set data to the BarChart
                    binding.idBarChart.data = barData
                    barDataSet.valueTextColor = Color.BLACK

                    barDataSet.setColor(resources.getColor(R.color.app_blue))

                    barDataSet.valueTextSize = 12f


                    binding.idBarChart.setNoDataTextColor(Color.BLACK)
                    binding.idBarChart.setNoDataText("No Data Found")

                    // on below line we are enabling description as false
                    binding.idBarChart.description.isEnabled = false
                    // Notify the BarChart about changes
                    binding.idBarChart.invalidate()
                }
            }
        })

        myEarningViewModel.errorLiveData.observe(this, Observer { errorMessage ->
            Log.d("MyTAG", "myEarningApiCallError: $errorMessage")
            Toast.makeText(this, "" + errorMessage, Toast.LENGTH_SHORT).show()
        })

        myEarningViewModel.myEarningData("$token", 1)
    }

}