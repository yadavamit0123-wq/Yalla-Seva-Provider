package com.yallasevapartner.models_api.bookings.all_bookings.res

data class AllBookingList(
    val _id: String,
    val bookingId: String,
    val booking_status: Int,
    val category_image: String,
    val category_name: String,
    val createdAt: String,
    val customer_detail: CustomerDetail,
    val date: String,
    val hour: String,
    val payment_status: String,
    val price: Int,
    val service_provider: String,
    val userId: String,
    val leadStatus: String? = null
)