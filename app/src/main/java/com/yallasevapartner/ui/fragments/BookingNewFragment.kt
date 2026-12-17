package com.yallasevapartner.ui.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.yallasevapartner.adapters.RvBookingNewAdapter
import com.yallasevapartner.databinding.FragmentBookingNewBinding
import com.yallasevapartner.models_api.bookings.all_bookings.res.AllBookingList
import com.yallasevapartner.ui.activities.BaseFragment
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.AllBookingViewModel

class BookingNewFragment : BaseFragment()  {
    lateinit var binding: FragmentBookingNewBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    lateinit var allBookingViewModel: AllBookingViewModel
    var arrListBookingNew=ArrayList<AllBookingList>()
    var token=""

    private var isLoading = false
    private var currentPage = 1
    private var totalPage = 1
    private var limit = 5
    private var status="0"

    override fun onResume() {
        super.onResume()

        if (!NetworkUtils.isInternetAvailable(requireContext())) {
            NetworkUtils.askToEnableInternet(requireContext())
        } else {
            // Internet connection is available, proceed with your logic

            allBookingApiCall()

        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentBookingNewBinding.inflate(layoutInflater)

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(requireContext())
        allBookingViewModel= ViewModelProvider(this).get(AllBookingViewModel::class.java)
        token=sharedPreferencesHelper.getString("KeyToken","")
        setupRecyclerView()


        val swipeRefreshLayout: SwipeRefreshLayout = binding.swipeRefreshLayout
        swipeRefreshLayout.setOnRefreshListener {
            // Handle the refresh action
            refreshData()
        }

        binding.rvBookingNew.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (!recyclerView.canScrollVertically(1) && newState == RecyclerView.SCROLL_STATE_IDLE) {
                    // End of list reached, load more data
                    if (!isLoading && currentPage < totalPage) {
                        if (!NetworkUtils.isInternetAvailable(requireContext())) {
                            NetworkUtils.askToEnableInternet(requireContext())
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




        return binding.root
    }

    private fun loadMoreData() {

        allBookingViewModel.allBookingLiveData.observe(viewLifecycleOwner,Observer{allBookingRes->
            Log.d("MyTAG", "ApiCall: ${allBookingRes?.message}")

            val allBookingData= allBookingRes?.data?.data
            if(allBookingData != null) {
                arrListBookingNew=allBookingData
            }

            (binding.rvBookingNew.adapter as? RvBookingNewAdapter)?.addAll(arrListBookingNew)


            isLoading = false
            binding.pbLoaderBottom.visibility = View.GONE
        })
        allBookingViewModel.errorLiveData.observe(viewLifecycleOwner, Observer{ errorMessage->
            Log.d("MyTAG", "ApiCall: $errorMessage")


            isLoading = false
            binding.pbLoaderBottom.visibility = View.GONE
            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
        })



        allBookingViewModel.allBookingData(token,""+currentPage,""+limit,"","new")

    }

    private fun allBookingApiCall() {
        currentPage=1
        binding.lpbLoader.visibility = View.VISIBLE
        binding.shimmerLoader.visibility = View.VISIBLE

        allBookingViewModel.allBookingLiveData.observe(viewLifecycleOwner,Observer{allBookingRes->


            Log.d("MyTAG", "ApiCall: ${allBookingRes?.message}")


            val allBookingData= allBookingRes?.data?.data
            if(allBookingData != null) {
                arrListBookingNew=allBookingData
            }

            Log.d("TAG14141", "allBookingApiCall allBookingRes: $allBookingRes")
            Log.d("TAG14141", "allBookingApiCall allBookingData: $allBookingData")
            Log.d("TAG14141", "allBookingApiCall arrListBookingNew: $arrListBookingNew")

            if(arrListBookingNew.isNotEmpty()){
                binding.ivNoData.visibility=View.GONE
            }
            else{
                binding.ivNoData.visibility=View.VISIBLE
            }

            (binding.rvBookingNew.adapter as?
                    RvBookingNewAdapter)?.apply {
                clearAll() // Clear existing data in the adapter
                addAll(arrListBookingNew) // Add new data to the adapter
            }
            val totalCount=(allBookingRes?.data?.total_count ?: 1)
            totalPage = (Math.ceil(totalCount.toDouble() / limit)).toInt()
            binding.lpbLoader.visibility =View.GONE
            binding.shimmerLoader.visibility =View.GONE

        })
        allBookingViewModel.errorLiveData.observe(viewLifecycleOwner, Observer{ errorMessage->
            Log.d("MyTAG", "ApiCall: $errorMessage")


            binding.lpbLoader.visibility =View.GONE
            binding.shimmerLoader.visibility =View.GONE
            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
        })



        allBookingViewModel.allBookingData(token,""+currentPage,""+limit,"","new")


    }

    private fun refreshData() {
        if (!NetworkUtils.isInternetAvailable(requireContext())) {
            NetworkUtils.askToEnableInternet(requireContext())
        } else {
            currentPage = 1
            totalPage=1
            isLoading = false

            // Clear existing data
            arrListBookingNew.clear()

            // Make API call to fetch updated data
            allBookingApiCall()
        }
        binding.swipeRefreshLayout.isRefreshing = false
    }

    private fun setupRecyclerView() {
        binding.rvBookingNew.layoutManager = LinearLayoutManager(requireContext(),
            LinearLayoutManager.VERTICAL,false)

        binding.rvBookingNew.adapter = RvBookingNewAdapter(requireContext(), mutableListOf())
    }

    

}