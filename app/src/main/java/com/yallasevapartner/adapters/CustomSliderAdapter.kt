package com.yallasevapartner.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.viewpager.widget.PagerAdapter
import com.bumptech.glide.Glide
import com.yallasevapartner.R

class CustomSliderAdapter (val context: Context, private val images: ArrayList<String>) : PagerAdapter() {
    private val inflater: LayoutInflater = LayoutInflater.from(context)

    override fun getCount(): Int {
        return images.size
    }

    override fun instantiateItem(container: ViewGroup, position: Int): Any {
        val view = inflater.inflate(R.layout.slider_service_provider, container, false)

        val ivServiceProvider = view.findViewById<ImageView>(R.id.ivServiceProvider)

        //ivServiceProvider.setImageResource(images[position])
        Glide.with(context)
            .load(images[position])
            .error(R.drawable.img_gray)
            .thumbnail(Glide.with(context).load(R.drawable.shimmer_gif))
//            .placeholder(R.drawable.img_gray)
            .into(ivServiceProvider)

        container.addView(view)
        return view
    }

    override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
        container.removeView(`object` as View)
    }

    override fun isViewFromObject(view: View, `object`: Any): Boolean {
        return view == `object`
    }
}