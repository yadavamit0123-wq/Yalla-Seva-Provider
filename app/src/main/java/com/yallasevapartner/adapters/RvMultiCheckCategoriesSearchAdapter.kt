package com.yallasevapartner.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yallasevapartner.R
import com.yallasevapartner.databinding.LayoutCustomMultiCheckDialogBinding
import com.yallasevapartner.models_api.auth.edit_profile.req.Service
import com.yallasevapartner.models_api.listing.all_category.res.CategoryDetails

class RvMultiCheckCategoriesSearchAdapter(
    val context: Context, val arrListService: MutableList<CategoryDetails>,
    val click: OnMultiCheckCategoriesSearchItemClickListener,
    val multiCheckListBinding: LayoutCustomMultiCheckDialogBinding
) : RecyclerView.Adapter<RvMultiCheckCategoriesSearchAdapter.ViewHolder>(){

    val arrListSelectedItem= ArrayList<Service>()
    val arrListSelectedItemName= ArrayList<String>()

    interface OnMultiCheckCategoriesSearchItemClickListener {
        fun onMultiCheckCategoriesSearchItemClick(
            categoryDetails: CategoryDetails,
            isChecked: Boolean,
            multiCheckListBinding: LayoutCustomMultiCheckDialogBinding
        )
    }
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val llItem=itemView.findViewById<LinearLayout>(R.id.llItem)
        val cbItem=itemView.findViewById<CheckBox>(R.id.cbItem)
        val tvItem=itemView.findViewById<TextView>(R.id.tvItem)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.layout_rv_multi_check,
            parent, false))
    }

    override fun getItemCount(): Int {
        return arrListService.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        arrListService[position].apply {

            holder.tvItem.setText(name)

            holder.cbItem.isChecked = arrListSelectedItem.contains(Service(_id))
        }



        holder.llItem.setOnClickListener {
            arrListService[position].apply {
            holder.cbItem.isChecked = holder.cbItem.isChecked != true
            Log.d("TAG14314", "position: $position, name:${name}, id:${_id}, isChecked:${holder.cbItem.isChecked}")}

            click.onMultiCheckCategoriesSearchItemClick(arrListService[position], holder.cbItem.isChecked,multiCheckListBinding)
            multiCheckListBinding.etSearchService.apply {
                clearFocus()
                setText("")
            }
        }
    }

//    fun updateArrListSelectedItem(selectedItemId: String, selectedItemName: String) {
//        if(!arrListSelectedItem.contains(Service(selectedItemId))){
//            arrListSelectedItem.add(Service(selectedItemId))
//            arrListSelectedItemName.add(selectedItemName)
//        }
//        else{
//            arrListSelectedItem.remove(Service(selectedItemId))
//            arrListSelectedItemName.remove(selectedItemName)
//        }
//        Log.d("TAG14314", "new: $arrListSelectedItem")
//    }

    fun addAll(newData: ArrayList<CategoryDetails>?) {
        newData?.let {
            arrListService.addAll(it)
            notifyDataSetChanged()
        }
    }

    fun clearAll() {
        arrListService.clear()
        notifyDataSetChanged()
    }

    fun setPreviousSelectedItems(
        selectedItemsIds: ArrayList<Service>,
        selectedItemsNames: ArrayList<String>
    ){
        arrListSelectedItem.clear()
        arrListSelectedItemName.clear()


//        for (i in selectedItemsIds.indices){
//            updateArrListSelectedItem(selectedItemsIds[i].serviceId,selectedItemsNames[i])
//        }


        notifyDataSetChanged()
    }


}