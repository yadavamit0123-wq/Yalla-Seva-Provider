package com.yallasevapartner.models_api.bookings.all_bookings.res

data class AllBookingRes(
    val `data`: AllBookingResData,
    val message: String,
    val status_code: Int
)