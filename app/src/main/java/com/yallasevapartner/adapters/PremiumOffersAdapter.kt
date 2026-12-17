package com.yallasevapartner.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.yallasevapartner.R
import com.yallasevapartner.databinding.ItemOfferBinding
import com.yallasevapartner.models_api.subscription.offers.res.Offer

class PremiumOffersAdapter(
    private val context: Context,
    private val arrOffers: MutableList<Offer>,
    private val listener: OfferSelectionListener
) : RecyclerView.Adapter<PremiumOffersAdapter.OfferViewHolder>() {

    lateinit var selectedOffer: Offer
    private var selectedPosition: Int = 0 // Set to 0 to make the first position selected by default

    interface OfferSelectionListener {
        fun onOfferSelected(selectedOffer: Offer,position: Int)
        fun onOfferViewDetailsClicked(offerId: String)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfferViewHolder {
        val binding = ItemOfferBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        R.layout.item_offer
        val lp = binding.root.layoutParams
        lp.width = (parent.measuredWidth / 1.5).toInt()
        return OfferViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OfferViewHolder, position: Int) {
        holder.bind(arrOffers[position], position)
    }

    override fun getItemCount(): Int = arrOffers.size

    inner class OfferViewHolder(val binding: ItemOfferBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(offer: Offer, position: Int) {
            with(binding) {
                tvTitle.text = offer.name
                tvDescription.text = offer.description

                if(offer.with_gst==0){
                    tvDuration.text = "${offer.duration} Months Free Trial"
                    clDiscount.visibility=ViewGroup.INVISIBLE
                }
                else{
                    tvDuration.text = "${offer.duration} Months"
                    if(offer.anually_discount==0)
                    {
                        clDiscount.visibility=ViewGroup.INVISIBLE
                    }
                    else{
                        clDiscount.visibility=ViewGroup.VISIBLE
                        tvDiscount.text="${offer.anually_discount} %\nDiscount"
                    }
                }

                // Change background and text color based on selection
                if (selectedPosition == position) {
                    llOffer.setBackgroundResource(R.drawable.bg_gradient_splash)
                    tvTitle.setTextColor(ContextCompat.getColor(context, android.R.color.white))
                    tvDuration.setTextColor(ContextCompat.getColor(context, android.R.color.white))
                    tvDescription.setTextColor(ContextCompat.getColor(context, android.R.color.white))
                } else {
                    llOffer.setBackgroundResource(R.color.card_light_blue)
                    tvTitle.setTextColor(ContextCompat.getColor(context, android.R.color.black))
                    tvDuration.setTextColor(ContextCompat.getColor(context, android.R.color.black))
                    tvDescription.setTextColor(ContextCompat.getColor(context, android.R.color.black))
                }

                // Handle click events for selection
                llOffer.setOnClickListener {
                    // If the clicked position is already selected, do nothing
                    if (selectedPosition == position) return@setOnClickListener

                    // Update the previous and new selected positions
                    val previousPosition = selectedPosition
                    selectedPosition = position
                    selectedOffer = offer

                    // Update UI for the newly selected and previously selected items
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)

                    // Notify the listener about the new selected offer
                    listener.onOfferSelected(selectedOffer,position)

                }

                btnViewDetails.setOnClickListener {
                    offer._id?.let { it1 -> listener.onOfferViewDetailsClicked(offer._id) }
                }
            }
        }
    }

    fun addAll(newData: ArrayList<Offer>?) {
        newData?.let {
            Log.d("TAG4343", "arr size adp:" + newData.size)
            arrOffers.addAll(it)
            notifyDataSetChanged()
        }
    }

    fun clearAll() {
        arrOffers.clear()
        notifyDataSetChanged()
    }
}
