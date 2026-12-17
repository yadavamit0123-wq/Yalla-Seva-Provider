package com.yallasevapartner.models_api.listing.read_notification.res

data class ReadNotificationData(
    val __v: Int,
    val _id: String,
    val bookingId: String,
    val categoryId: String,
    val createdAt: String,
    val description: String,
    val is_read: String,
    val title: String,
    val updatedAt: String,
    val userId: String,
    val userType: String
)