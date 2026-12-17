package com.yallasevapartner.models_api.auth.profile.res

data class ProviderReview(
    val createdAt: String,
    val first_name: String,
    val last_name: String,
    val rating: Int,
    val review: String,
    val userImg: String
)