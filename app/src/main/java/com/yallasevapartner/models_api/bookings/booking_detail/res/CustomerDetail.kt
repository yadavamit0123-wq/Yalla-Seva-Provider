package com.yallasevapartner.models_api.bookings.booking_detail.res

data class CustomerDetail(
    val _id: String,
    val coordinate: List<Double>,
    val countryCode: Int,
    val email: String,
    val first_name: String,
    val last_name: String,
    val mobile: Long,
    val userImg: String
)