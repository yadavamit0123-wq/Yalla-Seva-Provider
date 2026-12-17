package com.yallasevapartner.models_api.listing.all_category.res

data class CategoryDetails(
    val _id: String,
    val image: String,
    val isActive: Boolean,
    val name: String,
    val price: Int,
    val uniqueId: String
)