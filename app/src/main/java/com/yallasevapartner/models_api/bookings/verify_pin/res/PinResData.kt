package com.yallasevapartner.models_api.bookings.verify_pin.res

data class PinResData(
    val __v: Int,
    val _id: String,
    val address: String,
    val bookingId: String,
    val booking_status: Int,
    val categoryId: String,
    val createdAt: String,
    val date: String,
    val hour: String,
    val lat: Double,
    val long: Double,
    val payment_status: String,
    val pin: Int,
    val price: Int,
    val service_provider: String,
    val time: String,
    val updatedAt: String,
    val userId: String
)