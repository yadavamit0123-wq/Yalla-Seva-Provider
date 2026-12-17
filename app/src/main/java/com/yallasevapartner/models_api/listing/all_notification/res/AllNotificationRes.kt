package com.yallasevapartner.models_api.listing.all_notification.res

data class AllNotificationRes(
    val `data`: NotificationList,
    val message: String,
    val status_code: Int
)