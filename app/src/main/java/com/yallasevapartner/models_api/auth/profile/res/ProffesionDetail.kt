package com.yallasevapartner.models_api.auth.profile.res

data class ProffesionDetail(
    val _id: String,
    val area: String,
    val bio: String,
    val category: List<Category>,
    val district: String,
    val experience: Int,
    val pictures: List<Picture>,
    val pinCode: String,
    val rating: Double,
    val referalCode: String,
    val state: String,
    val town: String
)