package com.yallasevapartner.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.yallasevapartner.adapters.RvChatUsersListAdapter
import com.yallasevapartner.databinding.FragmentHomeChatInboxBinding
import com.yallasevapartner.models.ModelChatList
import com.yallasevapartner.models_api.agora.chat_users_list.res.ChatUsersListRes
import com.yallasevapartner.models_api.error.res.ErrorRes
import com.yallasevapartner.ui.activities.BaseFragment
import com.yallasevapartner.ui.activities.agora.ChatActivity
import com.yallasevapartner.utils.RetrofitBuilder
import com.yallasevapartner.utils.SharedPreferencesHelper
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeChatInboxFragment : BaseFragment(), RvChatUsersListAdapter.ChatUserClickListener {
    lateinit var binding: FragmentHomeChatInboxBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    var token=""

    var arrListChatUsers=ArrayList<ModelChatList>()
    private var isLoading = false
    private var currentPage = 1
    private var totalPage = 1
    private var limit = 10
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentHomeChatInboxBinding.inflate(layoutInflater)


        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(requireContext())
        token=sharedPreferencesHelper.getString("KeyToken","")

        setupRecyclerView()


        binding.swipeRefreshLayout.setOnRefreshListener {
            // Handle the refresh action
            refreshData()
        }

        binding.rvChatUsersList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (!recyclerView.canScrollVertically(1) && newState == RecyclerView.SCROLL_STATE_IDLE) {
                    // End of list reached, load more data
                    if (!isLoading && currentPage < totalPage) {
                        isLoading = true
                        currentPage++
                        binding.pbLoaderBottom.visibility = View.VISIBLE
                        loadMoreData()
                    }
                }
            }
        })



        binding.ivSearchIcon.setOnClickListener {
            chatUsersListApiCall()
        }
        binding.etSearchUsers.doOnTextChanged { text, start, before, count ->
            chatUsersListApiCall()
        }

        binding.etSearchUsers.onSearch{}

        chatUsersListApiCall()


        return binding.root
    }
    private fun loadMoreData() {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getChatUsersListApi(""+token,
            ""+currentPage,""+limit,""+binding.etSearchUsers.text.toString())

        call.enqueue(object : retrofit2.Callback<ChatUsersListRes> {
            override fun onResponse(
                call: Call<ChatUsersListRes>,
                response: Response<ChatUsersListRes>
            ) {
                isLoading = false
                binding.pbLoaderBottom.visibility = View.INVISIBLE

                if (response.isSuccessful) {
                    val chatUsersListRes = response.body()

                    val arrListUsers = chatUsersListRes?.data?.data

                    // Append new data to the adapter
                    (binding.rvChatUsersList.adapter as? RvChatUsersListAdapter)?.addAll(arrListUsers)

                    Log.d("TAG12121", "\nloadCall:$arrListUsers")
                }
                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
                    }
                    isLoading = false
                    binding.pbLoaderBottom.visibility = View.GONE
                }
            }

            override fun onFailure(
                call: Call<ChatUsersListRes>,
                t: Throwable
            ) {
                isLoading = false
                binding.pbLoaderBottom.visibility = View.GONE
                Log.d("TAG222", "onFailure ChatUsersListRes: $t")
                Toast.makeText(requireContext(), "Try Again! $t", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun chatUsersListApiCall(){
        currentPage=1
        binding.lpbLoader.visibility=View.VISIBLE
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getChatUsersListApi(""+ token,""+currentPage,""+limit,""+binding.etSearchUsers.text.toString())

        call.enqueue(object : Callback<ChatUsersListRes> {
            override fun onResponse(
                call: Call<ChatUsersListRes>,
                response: Response<ChatUsersListRes>
            ) {
                if (response.isSuccessful) {

                    val chatUsersListRes = response.body()

                    val arrListUsers = chatUsersListRes?.data?.data
                    if(arrListUsers?.isEmpty() == true){
                        binding.tvNoData.visibility=View.VISIBLE
                    }
                    else{
                        binding.tvNoData.visibility=View.GONE
                    }

                    // Append new data to the adapter
                    (binding.rvChatUsersList.adapter as? RvChatUsersListAdapter)?.apply {
                        clearAll()
                        addAll(arrListUsers)
                    }

                    val totalCount=(chatUsersListRes?.data?.count ?: 1)
                    totalPage = (Math.ceil(totalCount.toDouble() / limit)).toInt()

                    binding.lpbLoader.visibility=View.INVISIBLE

                    Log.d("TAG12121", "\napiCall:$arrListUsers")
                } else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
                    }
                    isLoading = false
                    binding.pbLoaderBottom.visibility = View.GONE
                }
            }

            override fun onFailure(call: Call<ChatUsersListRes>, t: Throwable) {
                Log.d("TAG222", "onFailure ChatUsersListRes: $t")
                Toast.makeText(requireContext(), "Try Again! $t", Toast.LENGTH_SHORT).show()
                binding.lpbLoader.visibility=View.INVISIBLE
            }
        })
    }


    private fun refreshData() {
        // Reset pagination variables
        currentPage = 1
        totalPage = 1
        isLoading = false

        // Clear existing data
        arrListChatUsers.clear()

        // Make API call to fetch updated data
        chatUsersListApiCall()

        // Stop the refreshing animation
        binding.swipeRefreshLayout.isRefreshing = false
    }

    private fun setupRecyclerView() {

        binding.rvChatUsersList.layoutManager = LinearLayoutManager(requireContext(),LinearLayoutManager.VERTICAL,false)

        binding.rvChatUsersList.adapter = RvChatUsersListAdapter(requireContext(), mutableListOf(), this)
    }


    fun EditText.onSearch(onSearch : () -> Unit){
        this.setOnEditorActionListener { textView, actionID, keyEvent ->

            if(actionID == EditorInfo.IME_ACTION_SEARCH) {
                Log.d("TAG56326523",textView.text.toString())
                chatUsersListApiCall()
            }
            return@setOnEditorActionListener true
        }
    }

    override fun onUserClick(arrPersonDetail: ArrayList<String>) {
        val intent= Intent(requireContext(), ChatActivity::class.java)
        intent.putExtra("KeyPersonDetail",arrPersonDetail)
        startActivity(intent)
    }


    override fun onProfilePicClick(ivPic: ImageView, imageUrl: String, gender: String) {
        showProfilePicDialog(requireContext(),ivPic,imageUrl,gender)
    }
}