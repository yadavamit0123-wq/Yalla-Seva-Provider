package com.yallasevapartner.models_api.auth.update_device_token.res

data class Data(
    val __v: Int,
    val _id: String,
    val createdAt: String,
    val deviceId: String,
    val deviceToken: String,
    val updatedAt: String,
    val userId: String,
    val userType: String
)