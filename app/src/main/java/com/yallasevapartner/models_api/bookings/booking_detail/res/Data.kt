package com.yallasevapartner.models_api.bookings.booking_detail.res

data class Data(
    val _id: String,
    val address: String,
    val bookingId: String,
    val booking_status: Int,
    val categoryId: String,
    val category_image: String,
    val category_name: String,
    val customer_detail: CustomerDetail,
    val date: String,
    val hour: String,
    val lat: Double,
    val long: Double,
    val price: Int,
    val pin: String,
    val time: String,
    val leadStatus: String? = null,
    val detailsLocked: Boolean? = null
)