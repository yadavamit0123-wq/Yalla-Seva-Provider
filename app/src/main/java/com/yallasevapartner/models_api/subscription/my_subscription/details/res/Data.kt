package com.yallasevapartner.models_api.subscription.my_subscription.details.res

data class Data(
    val __v: Int,
    val _id: String,
    val amount: Int,
    val createdAt: String,
    val description: String,
    val duration: Int,
    val expired_at: String,
    val name: String,
    val subscription_id: String,
    val updatedAt: String,
    val user_id: String
)