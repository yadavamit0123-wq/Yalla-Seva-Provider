package com.yallasevapartner.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.facebook.shimmer.ShimmerFrameLayout
import com.yallasevapartner.R

class OfferCategoriesAdapter (val context: Context, val arrListCategory: MutableList<String>)
    : RecyclerView.Adapter<OfferCategoriesAdapter.ViewHolder>(){


    companion object{
        var shimmerOn=true
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivCategory : ImageView = itemView.findViewById(R.id.ivCategory)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val clCategory: ConstraintLayout = itemView.findViewById(R.id.clCategory)
        val shimmerCategoryItem: ShimmerFrameLayout = itemView.findViewById(R.id.shimmerCategoryItem)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_categories_items, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListCategory.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        Log.d("TAG64647", "onBindViewHolder: $shimmerOn")
        if(!shimmerOn){
            holder.shimmerCategoryItem.hideShimmer()
            arrListCategory[position].apply {
/*
                holder.tvCategory.apply {
                    setTextColor(Color.BLACK)
                    setBackgroundColor(Color.TRANSPARENT)
                    text = name
                }

                Glide.with(context)
                    .load(image)
                    .thumbnail(Glide.with(context).load(R.drawable.loading_gif)) // Placeholder image while loading
                    .error(R.drawable.img_gray) // Image to display if the load fails
                    .into(holder.ivCategory)*/
            }


        }



    }

    

    fun addAll(newData: MutableList<String>?) {
        newData?.let {
            arrListCategory.addAll(it)
            notifyDataSetChanged()
        }
    }
    fun clearAll() {
        arrListCategory.clear()
        notifyDataSetChanged()
    }

}