package com.yallasevapartner.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallasevapartner.R
import com.yallasevapartner.models_api.agora.chat_users_list.res.UserData
import com.yallasevapartner.utils.SharedPreferencesHelper

class RvChatUsersListAdapter (val context: Context, val arrListChat: MutableList<UserData>,
                              val userClick: ChatUserClickListener
) : RecyclerView.Adapter<RvChatUsersListAdapter.ViewHolder>(){

    interface ChatUserClickListener{
        fun onUserClick(arrPersonDetail: ArrayList<String>)
        fun onProfilePicClick(ivPic:ImageView, imageUrl:String,gender:String)
    }

    lateinit var mParent: ViewGroup
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivProfilePic : ImageView = itemView.findViewById(R.id.ivProfilePic)
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvBio: TextView = itemView.findViewById(R.id.tvBio)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val llChatItem: LinearLayout = itemView.findViewById(R.id.llChatItem)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        mParent=parent
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_chat_list, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListChat.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(context)
        val userId=sharedPreferencesHelper.getString("KeyUserId","")

        val arrPersonDetail=ArrayList<String>()
        arrListChat[position].apply {

            arrPersonDetail.add(userImg)
            arrPersonDetail.add(first_name+" "+last_name)
            arrPersonDetail.add(gender)
            arrPersonDetail.add(bio)
            arrPersonDetail.add(_id)
            arrPersonDetail.add(userId)

            Log.d("TAG8598598", "toId: $_id")

            holder.tvName.text = first_name+" "+last_name
            holder.tvBio.text = if(bio.isNotEmpty()) bio else "Hey! I'm available"
            Glide.with(context)
                .load(userImg)
                .placeholder(R.drawable.loading_gif)
                .error(if (gender == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                .into(holder.ivProfilePic)

            holder.llChatItem.setOnClickListener {
                userClick.onUserClick(arrPersonDetail)

            }
        }


        holder.ivProfilePic.apply {
            setOnClickListener {
                userClick.onProfilePicClick(this,arrListChat[position].userImg,arrListChat[position].gender)
            }
        }

    }



    fun clearAll(){
        arrListChat.clear()
        notifyDataSetChanged()
    }

    fun addAll(newData: ArrayList<UserData>?) {
        newData?.let {
            arrListChat.addAll(it)
            notifyDataSetChanged()
        }
    }


}