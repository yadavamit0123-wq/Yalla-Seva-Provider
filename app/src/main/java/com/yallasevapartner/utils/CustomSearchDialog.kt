package com.yallasevapartner.utils

import android.app.Dialog
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.LinearLayoutManager
import com.yallasevapartner.R
import com.yallasevapartner.adapters.SearchResultsAdapter
import com.yallasevapartner.databinding.LayoutCustomSearchDialogBinding
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.TypeFilter
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient

class CustomSearchDialog(context: Context,private val locationSelectionCallback: LocationSelectionCallback) : Dialog(context) {
    lateinit var binding: LayoutCustomSearchDialogBinding
    lateinit var searchResultsAdapter: SearchResultsAdapter
    private lateinit var placesClient: PlacesClient
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window?.apply {
            // Set the dialog to full screen
            setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT
            )
        }
        binding=LayoutCustomSearchDialogBinding.inflate(layoutInflater)
        setContentView(binding.root)




        Places.initialize(context,
            context.getString(R.string.location_search_api_key))
        placesClient = Places.createClient(context)

        // Set up the adapter for RecyclerView (you need to create your adapter)
        searchResultsAdapter=SearchResultsAdapter { selectedPrediction ->
            // Handle the selected location
            binding.etSearchLocation.setText(selectedPrediction.getFullText(null))
            // Hide the RecyclerView after selection
            binding.etSearchLocation.clearFocus()
            binding.recyclerView.visibility = View.GONE
        }
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = searchResultsAdapter
        }

        binding.etSearchLocation.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if(binding.etSearchLocation.text.toString().isNotEmpty()) {
                    searchLocation(s.toString())
                }
                else{
                    binding.recyclerView.visibility= View.GONE
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Set up dismiss button click listener
        binding.btnSelect.setOnClickListener {
            val selectedLocation = binding.etSearchLocation.text.toString()
            locationSelectionCallback.onLocationSelected(selectedLocation)
            dismiss()
        }
    }


    private fun searchLocation(query: String) {

        val token = AutocompleteSessionToken.newInstance()

        val request = FindAutocompletePredictionsRequest.builder()
            .setSessionToken(token)
            .setQuery(query)
            .setTypeFilter(TypeFilter.ADDRESS)
            .build()

        placesClient.findAutocompletePredictions(request)
            .addOnSuccessListener { response ->
                // Handle the search results
                handleSearchResults(response.autocompletePredictions)
            }
            .addOnFailureListener { exception ->
                // Handle errors
                Toast.makeText(context, "Error: ${exception.message}", Toast.LENGTH_SHORT).show()
                Log.d("TAG404", "Error: ${exception.message}")
            }
    }

    private fun handleSearchResults(predictions: List<AutocompletePrediction>) {
        // Update the adapter data with new predictions
        searchResultsAdapter.setSearchResults(predictions)

        // Show/hide the RecyclerView based on the number of predictions
        binding.recyclerView.visibility = if (predictions.isNotEmpty() && binding.etSearchLocation.hasFocus()) View.VISIBLE else View.GONE
    }


    interface LocationSelectionCallback {
        fun onLocationSelected(location: String)
    }

}
