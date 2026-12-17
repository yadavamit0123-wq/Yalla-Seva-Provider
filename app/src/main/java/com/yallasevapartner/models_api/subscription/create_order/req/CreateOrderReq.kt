package com.yallaseva.models_api.bookings.create_order.req

data class CreateOrderReq(
    val amount: Int,
    val currency: String,
    val receipt: String
)