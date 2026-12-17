package com.yallasevapartner.models_api.subscription.offers_details.res

data class Data(
    val _id: String,
    val anually_discount: Int,
    val createdAt: String,
    val description: String,
    val diffrence_amount: Int,
    val duration: Int,
    val gst_amount: Double,
    val is_active: Boolean,
    val monthly_amount: Int,
    val name: String,
    val subscription_amount: Int,
    val with_gst: Int,
    val without_gst: Int
)