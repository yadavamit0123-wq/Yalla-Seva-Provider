package com.yallasevapartner.models_api.auth.edit_profile.res

data class UserProffesion(
    val CategoryId: List<CategoryId>,
    val __v: Int,
    val _id: String,
    val area: String,
    val bio: String,
    val createdAt: String,
    val district: String,
    val experience: Int,
    val min_price: Int,
    val pictures: List<Picture>,
    val pinCode: String,
    val rating: Double,
    val referalCode: String,
    val state: String,
    val town: String,
    val updatedAt: String,
    val userId: String
)