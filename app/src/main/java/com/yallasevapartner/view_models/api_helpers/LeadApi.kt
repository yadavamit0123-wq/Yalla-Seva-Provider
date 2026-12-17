package com.yallasevapartner.view_models.api_helpers

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.yallasevapartner.models_api.leads.LeadAcceptReq
import com.yallasevapartner.models_api.leads.LeadActionRes
import com.yallasevapartner.models_api.leads.LeadStatusReq
import com.yallasevapartner.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object LeadApi {
    fun accept(activity: AppCompatActivity, token: String, bookingId: String, onDone: (LeadActionRes?) -> Unit) {
        RetrofitBuilder.apiService.postAcceptLeadApi(token, LeadAcceptReq(bookingId))
            .enqueue(object : Callback<LeadActionRes> {
                override fun onResponse(call: Call<LeadActionRes>, response: Response<LeadActionRes>) {
                    if (response.isSuccessful) onDone(response.body())
                    else {
                        val parsed = parse(response)
                        if (parsed?.data?.lowBalance == true) showLowBalance(activity, parsed.data.required)
                        else Toast.makeText(activity, parsed?.message ?: "Could not accept lead", Toast.LENGTH_SHORT).show()
                        onDone(null)
                    }
                }
                override fun onFailure(call: Call<LeadActionRes>, t: Throwable) {
                    Toast.makeText(activity, "Could not accept lead", Toast.LENGTH_SHORT).show()
                    onDone(null)
                }
            })
    }

    fun updateStatus(activity: AppCompatActivity, token: String, bookingId: String, status: String) {
        RetrofitBuilder.apiService.postLeadStatusApi(token, LeadStatusReq(bookingId, status))
            .enqueue(object : Callback<LeadActionRes> {
                override fun onResponse(call: Call<LeadActionRes>, response: Response<LeadActionRes>) {}
                override fun onFailure(call: Call<LeadActionRes>, t: Throwable) {}
            })
    }

    fun showLowBalance(activity: AppCompatActivity, required: Double?) {
        val amount = required?.toInt() ?: 5
        val root = FrameLayout(activity)
        root.setBackgroundColor(0x88000000.toInt())
        val card = TextView(activity)
        card.text = "Wallet balance is low.\nAdd at least ₹$amount to accept this lead."
        card.setTextColor(Color.BLACK)
        card.gravity = Gravity.CENTER
        card.setBackgroundColor(Color.WHITE)
        card.setPadding(48, 48, 48, 48)
        val params = FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER)
        params.leftMargin = 48
        params.rightMargin = 48
        root.addView(card, params)
        val dialog = Dialog(activity)
        dialog.setContentView(root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(true)
        root.setOnClickListener { dialog.dismiss() }
        card.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun parse(response: Response<LeadActionRes>): LeadActionRes? {
        return try { Gson().fromJson(response.errorBody()?.string(), LeadActionRes::class.java) } catch (e: Exception) { null }
    }
}
