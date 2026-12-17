package com.yallasevapartner.adapters

import DownloadPdfTask
import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallasevapartner.R
import com.yallasevapartner.utils.NetworkUtils

class RvAddMoreDocumentAdapter (val context: Context, val arrListDocumentLink: MutableList<String>,
                                val crossClick:ClickListener
) : RecyclerView.Adapter<RvAddMoreDocumentAdapter.ViewHolder>(){

    interface ClickListener{
        fun crossClickListener(docUrl: String)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivItem : ImageView = itemView.findViewById(R.id.ivItem)
        val ivRemoveDoc : ImageView = itemView.findViewById(R.id.ivRemoveDoc)
        val ivPdfIcon : ImageView = itemView.findViewById(R.id.ivPdfIcon)
        val pbItem : ProgressBar = itemView.findViewById(R.id.pbItem)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_add_more_document, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListDocumentLink.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        var url=arrListDocumentLink[position]

        if(url.substring(url.length-4)==".pdf"){
            DownloadPdfTask(context) { bitmap ->
                holder.pbItem.visibility= View.VISIBLE
                holder.ivItem.visibility=View.VISIBLE
                displayPdfOnIV(bitmap,holder)
            }.execute(arrListDocumentLink[position])
        }
        else{
            holder.pbItem.visibility= View.VISIBLE
            holder.ivPdfIcon.visibility= View.GONE
            holder.ivItem.visibility=View.VISIBLE
            Glide.with(context)
                .load(url)
                .placeholder(R.drawable.loading_gif)
                .error(R.drawable.img_gray) // Image to display if the load fails
                .into(holder.ivItem)
            holder.pbItem.visibility= View.GONE
        }

        holder.ivRemoveDoc.setOnClickListener {
            if (!NetworkUtils.isInternetAvailable(context)) {
                NetworkUtils.askToEnableInternet(context)
            } else {
                crossClick.crossClickListener(url)
            }

        }

        holder.ivItem.setOnClickListener {
            /*val intent=Intent(context, RequestDetailActivity::class.java)
            intent.putExtra("keyRequirementRequest",arrListDocumentLink[position])
            intent.putExtra("isFromNewReqList",true)
            context.startActivity(intent)
//            click.viewProducts("Aditya","View",1000)*/
        }
    }

    private fun displayPdfOnIV(bitmap: Bitmap, holder: ViewHolder) {
        holder.ivItem.setImageBitmap(bitmap)
        holder.ivPdfIcon.visibility= View.VISIBLE
        holder.pbItem.visibility= View.GONE
    }
    fun addAll(newData: ArrayList<String>?) {
        newData?.let {
            arrListDocumentLink.addAll(it)
            notifyDataSetChanged()
        }
    }
    fun addNewDoc(newDocUrl:String) {
        arrListDocumentLink.add(newDocUrl)

        notifyDataSetChanged()

    }
    fun removeDoc(docUrl:String) {
        arrListDocumentLink.remove(docUrl)

        notifyDataSetChanged()

    }

    fun clearAll() {
        arrListDocumentLink.clear()
        notifyDataSetChanged()
    }

}