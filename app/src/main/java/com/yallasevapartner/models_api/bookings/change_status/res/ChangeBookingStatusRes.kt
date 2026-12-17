package com.yallasevapartner.models_api.bookings.change_status.res

data class ChangeBookingStatusRes(
    val `data`: Data,
    val message: String,
    val status_code: Int
)