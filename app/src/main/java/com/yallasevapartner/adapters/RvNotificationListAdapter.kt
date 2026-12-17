package com.yallasevapartner.adapters

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.yallasevapartner.R
import com.yallasevapartner.models_api.listing.all_notification.res.NotificationDetails
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class RvNotificationListAdapter (val context: Context, val arrListNotification: MutableList<NotificationDetails>,
                                 val onClickNotification: NotificationClick
) : RecyclerView.Adapter<RvNotificationListAdapter.ViewHolder>(){



    interface NotificationClick{
        fun onNotificationClick(notificationDetails: NotificationDetails)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvNotificationMsg: TextView = itemView.findViewById(R.id.tvNotificationMsg)
        val tvNotificationTime: TextView = itemView.findViewById(R.id.tvNotificationTime)
        val llNotificationItem=itemView.findViewById<LinearLayout>(R.id.llNotificationItem)


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_notification_list, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListNotification.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        arrListNotification[position].apply {
            if (is_read!="Yes"){
                holder.tvNotificationMsg.text = description
                holder.tvNotificationMsg.setTypeface(null, Typeface.BOLD)
                holder.tvNotificationMsg.setTextColor(Color.BLACK)
            }
            else{
                holder.tvNotificationMsg.text = description
                holder.tvNotificationMsg.setTypeface(null, Typeface.NORMAL)
                holder.tvNotificationMsg.setTextColor(ContextCompat.getColor(context, R.color.text_gray))
            }


            holder.tvNotificationTime.text = formatDate(createdAt)
            holder.tvNotificationMsg.text = title



        }
        holder.llNotificationItem.setOnClickListener {
            onClickNotification.onNotificationClick(arrListNotification[position])
        }

    }

    private fun formatDate(timestamp: String): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")

        val date = sdf.parse(timestamp)

        // Convert to Indian Standard Time (IST) by adding 5 hours and 30 minutes
        val calendar = Calendar.getInstance()
        calendar.time = date!!
        calendar.add(Calendar.HOUR_OF_DAY, 5)
        calendar.add(Calendar.MINUTE, 30)

        // Format the date
        val indianDateFormat = SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.US)
        indianDateFormat.timeZone = TimeZone.getTimeZone("Asia/Kolkata")

        return indianDateFormat.format(calendar.time)
    }
    fun clearAll() {
        arrListNotification.clear()
        notifyDataSetChanged()
    }
    fun addAll(newData: ArrayList<NotificationDetails>?) {
        newData?.let {
            arrListNotification.addAll(it)
            notifyDataSetChanged()
        }
    }


}