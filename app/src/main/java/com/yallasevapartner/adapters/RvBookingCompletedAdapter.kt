package com.yallasevapartner.adapters

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallasevapartner.R
import com.yallasevapartner.models_api.bookings.all_bookings.res.AllBookingList
import com.yallasevapartner.ui.activities.BookingDetailCompletedActivity

class RvBookingCompletedAdapter (val context: Context, val arrListBooking: MutableList<AllBookingList>) : RecyclerView.Adapter<RvBookingCompletedAdapter.ViewHolder>(){


    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivCategory : ImageView = itemView.findViewById(R.id.ivCategory)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val ivPerson : ImageView = itemView.findViewById(R.id.ivPerson)
        val tvPersonName: TextView = itemView.findViewById(R.id.tvPersonName)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvViewBtn: TextView = itemView.findViewById(R.id.tvViewBtn)
        val tvStatusTag: TextView = itemView.findViewById(R.id.tvStatusTag)
        val tvBookingId: TextView = itemView.findViewById(R.id.tvBookingId)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_booking_items, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListBooking.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        arrListBooking[position].apply {
            holder.tvStatusTag.apply {
                if(payment_status=="Paid"){
                    text="Payment Received"
                    setTextColor(ContextCompat.getColor(context,R.color.dark_green))
                    background= ContextCompat.getDrawable(context,R.color.opacity_green)
                }
                else{
                    text="Payment pending"
                    setTextColor(ContextCompat.getColor(context,R.color.star_yellow))
                    background= ContextCompat.getDrawable(context,R.color.opacity_yellow)
                }
            }
            holder.tvBookingId.text=bookingId

            holder.tvCategory.text = category_name
            Glide.with(context)
                .load(category_image)
                .placeholder(R.drawable.loading_gif)
                .error(R.drawable.img_gray)
                .into(holder.ivCategory)
            holder.tvDate.text = date
            holder.tvPrice.text = price.toString()

            customer_detail.apply {
                holder.tvPersonName.text = "$first_name $last_name"
                Glide.with(context)
                    .load(userImg)
                    .placeholder(R.drawable.loading_gif)
                    .error(R.drawable.img_gray_male)
                    .into(holder.ivPerson)
            }


            holder.tvViewBtn.setOnClickListener {
                val intent= Intent(context, BookingDetailCompletedActivity::class.java)
                intent.putExtra("KeyBookingId",""+_id)
                intent.putExtra("KeyPaymentStatus",payment_status)
                context.startActivity(intent)
            }
        }

    }


    fun addAll(newData: ArrayList<AllBookingList>?) {
        newData?.let {

            Log.d("TAG4343", "arr size adp:"+newData.size)
            arrListBooking.addAll(it)
            notifyDataSetChanged()
        }
    }
    fun clearAll() {
        arrListBooking.clear()
        notifyDataSetChanged()
    }


}


