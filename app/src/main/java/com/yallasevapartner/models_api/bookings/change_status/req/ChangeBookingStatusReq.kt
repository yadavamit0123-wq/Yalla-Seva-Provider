package com.yallasevapartner.models_api.bookings.change_status.req

data class ChangeBookingStatusReq(
    val booking_status: Int,
    val id: String
)