package com.yallasevapartner.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yallasevapartner.R
import com.google.android.libraries.places.api.model.AutocompletePrediction

class SearchResultsAdapter (private val itemClickListener: (AutocompletePrediction) -> Unit) :
    RecyclerView.Adapter<SearchResultsAdapter.ViewHolder>() {

    private var searchResults: List<AutocompletePrediction> = emptyList()

    fun setSearchResults(results: List<AutocompletePrediction>) {
        searchResults = results
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_rv_search_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val prediction = searchResults[position]
        holder.bind(prediction)

        holder.itemView.setOnClickListener {
            itemClickListener.invoke(prediction)
        }
    }

    override fun getItemCount(): Int = searchResults.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(prediction: AutocompletePrediction) {
            // Bind the prediction data to your UI components
            val textViewResult: TextView = itemView.findViewById(R.id.textViewResult)
            textViewResult.text = prediction.getFullText(null).toString()

            // You can add more UI components and bind other data as needed
        }
    }
}
