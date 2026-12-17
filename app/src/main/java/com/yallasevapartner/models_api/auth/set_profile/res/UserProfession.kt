package com.yallasevapartner.models_api.auth.set_profile.res

data class UserProfession(
    val CategoryId: ArrayList<CategoryId>,
    val __v: Int,
    val _id: String,
    val bio: String,
    val createdAt: String,
    val experience: Int,
    val min_price: Int,
    val pictures: ArrayList<Picture>,
    val updatedAt: String,
    val userId: String
)