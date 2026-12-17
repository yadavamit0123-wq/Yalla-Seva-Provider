package com.yallasevapartner.models_api.bookings.all_bookings.res

data class AllBookingResData(
    val `data`: ArrayList<AllBookingList>,
    val limit: Int,
    val page: Int,
    val status: String,
    val total_count: Int
)