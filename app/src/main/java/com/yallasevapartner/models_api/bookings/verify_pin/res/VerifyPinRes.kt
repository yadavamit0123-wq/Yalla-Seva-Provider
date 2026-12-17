package com.yallasevapartner.models_api.bookings.verify_pin.res

data class VerifyPinRes(
    val `data`: PinResData,
    val message: String,
    val status_code: Int
)