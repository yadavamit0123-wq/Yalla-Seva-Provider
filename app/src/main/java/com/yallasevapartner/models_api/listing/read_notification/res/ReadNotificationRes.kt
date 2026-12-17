package com.yallasevapartner.models_api.listing.read_notification.res

data class ReadNotificationRes(
    val `data`: ReadNotificationData,
    val message: String,
    val status_code: Int
)