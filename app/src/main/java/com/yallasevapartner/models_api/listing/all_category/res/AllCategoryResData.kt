package com.yallasevapartner.models_api.listing.all_category.res

data class AllCategoryResData(
    val Category: ArrayList<CategoryDetails>,
    val limit: Int,
    val page: Int,
    val total_Category: Int
)