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
import com.yallasevapartner.adapters.RvBookingAcceptedAdapter
import com.yallasevapartner.databinding.FragmentBookingAcceptedBinding
import com.yallasevapartner.models_api.bookings.all_bookings.res.AllBookingList
import com.yallasevapartner.ui.activities.BaseFragment
import com.yallasevapartner.utils.NetworkUtils
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.AllBookingViewModel

class BookingAcceptedFragment : BaseFragment()  {
    lateinit var binding: FragmentBookingAcceptedBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    lateinit var allBookingViewModel: AllBookingViewModel
    var arrListBookingAccepted=ArrayList<AllBookingList>()
    var token=""

    private var isLoading = false
    private var currentPage = 1
    private var totalPage = 1
    private var limit = 5
    private var status="1"
    private var leadFilter="viewed"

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
        binding= FragmentBookingAcceptedBinding.inflate(layoutInflater)
        leadFilter = arguments?.getString("lead") ?: "viewed"

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(requireContext())
        allBookingViewModel= ViewModelProvider(this).get(AllBookingViewModel::class.java)
        token=sharedPreferencesHelper.getString("KeyToken","")
        setupRecyclerView()


        val swipeRefreshLayout: SwipeRefreshLayout = binding.swipeRefreshLayout
        swipeRefreshLayout.setOnRefreshListener {
            // Handle the refresh action
            refreshData()
        }

        binding.rvBookingAccepted.addOnScrollListener(object : RecyclerView.OnScrollListener() {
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

        allBookingViewModel.allBookingLiveData.observe(viewLifecycleOwner, Observer{ allBookingRes->
            Log.d("MyTAG", "ApiCall: ${allBookingRes?.message}")

            val allBookingData= allBookingRes?.data?.data
            if(allBookingData != null) {
                arrListBookingAccepted=allBookingData
            }

            (binding.rvBookingAccepted.adapter as? RvBookingAcceptedAdapter)?.addAll(arrListBookingAccepted)


            isLoading = false
            binding.pbLoaderBottom.visibility = View.GONE
        })
        allBookingViewModel.errorLiveData.observe(viewLifecycleOwner, Observer{ errorMessage->
            Log.d("MyTAG", "ApiCall: $errorMessage")


            isLoading = false
            binding.pbLoaderBottom.visibility = View.GONE
            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
        })



        allBookingViewModel.allBookingData(token,""+currentPage,""+limit,"",leadFilter)

    }

    private fun allBookingApiCall() {
        currentPage=1
        binding.lpbLoader.visibility = View.VISIBLE
        binding.shimmerLoader.visibility =View.VISIBLE

        allBookingViewModel.allBookingLiveData.observe(viewLifecycleOwner,Observer{allBookingRes->


            Log.d("MyTAG", "ApiCall: ${allBookingRes?.message}")


            val allBookingData= allBookingRes?.data?.data
            if(allBookingData != null) {
                arrListBookingAccepted=allBookingData
            }

            Log.d("TAG14141", "allBookingApiCall allBookingRes: $allBookingRes")
            Log.d("TAG14141", "allBookingApiCall allBookingData: $allBookingData")
            Log.d("TAG14141", "allBookingApiCall arrListBookingAccepted: $arrListBookingAccepted")

            if(arrListBookingAccepted.isNotEmpty()){
                binding.ivNoData.visibility=View.GONE
            }
            else{
                binding.ivNoData.visibility=View.VISIBLE
            }

            (binding.rvBookingAccepted.adapter as?
                    RvBookingAcceptedAdapter)?.apply {
                clearAll() // Clear existing data in the adapter
                addAll(arrListBookingAccepted) // Add new data to the adapter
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



        allBookingViewModel.allBookingData(token,""+currentPage,""+limit,"",leadFilter)


    }

    private fun refreshData() {
        if (!NetworkUtils.isInternetAvailable(requireContext())) {
            NetworkUtils.askToEnableInternet(requireContext())
        } else {
            // Reset pagination variables
            currentPage = 1
            totalPage = 1
            isLoading = false

            // Clear existing data
            arrListBookingAccepted.clear()

            // Make API call to fetch updated data
            allBookingApiCall()
        }
        // Stop the refreshing animation
        binding.swipeRefreshLayout.isRefreshing = false
    }

    private fun setupRecyclerView() {
        binding.rvBookingAccepted.layoutManager = LinearLayoutManager(requireContext(),
            LinearLayoutManager.VERTICAL,false)

        binding.rvBookingAccepted.adapter = RvBookingAcceptedAdapter(requireContext(), mutableListOf())
    }

    

}