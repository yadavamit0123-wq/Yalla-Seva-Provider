package com.yallasevapartner.models_api.bookings.all_bookings.res

data class CustomerDetail(
    val _id: String,
    val countryCode: Int,
    val email: String,
    val first_name: String,
    val last_name: String,
    val mobile: Long,
    val userImg: String
)