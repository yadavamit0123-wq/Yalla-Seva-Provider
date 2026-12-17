package com.yallasevapartner.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.yallasevapartner.R
import com.yallasevapartner.databinding.LayoutAddressItemBinding
import com.yallasevapartner.models_api.auth.pincode.res.Address

class AddressesListAdapter (val context: Context, val arrListAddress: MutableList<Address>,
                            val listener: OnAddressClickListener
) : RecyclerView.Adapter<AddressesListAdapter.ViewHolder>(){



    interface OnAddressClickListener {
        fun onAddressClick(address: Address)
    }

    class ViewHolder(val binding: LayoutAddressItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(context)
        val binding = LayoutAddressItemBinding.inflate(inflater, parent, false)
        R.layout.layout_address_item

//        val lp = binding.root.layoutParams
//        lp.width = parent.measuredWidth / 4

        return ViewHolder(binding)
    }
    override fun getItemCount(): Int {
        return arrListAddress.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        arrListAddress[position].apply {
            with(holder.binding) {
                tvAddress.text = "$postalLocation, $province, $district, $state"
                tvAddress.setOnClickListener {
                    listener.onAddressClick(this@apply)
                }
            }
        }

    }

    fun clearAll() {
        arrListAddress.clear()
        notifyDataSetChanged()
    }
    fun addAll(newData: ArrayList<Address>) {
        newData?.let {
            arrListAddress.addAll(it)
            notifyDataSetChanged()
        }
    }


}