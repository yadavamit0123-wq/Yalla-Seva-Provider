package com.yallasevapartner.models_api.listing.home_page.res

data class HomeCategories(
    val _id: String,
    val image: String,
    val isActive: Boolean,
    val name: String,
    val price: Int,
    val uniqueId: String
)