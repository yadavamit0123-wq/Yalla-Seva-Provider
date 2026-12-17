package com.yallasevapartner.models_api.listing.all_notification.res

data class NotificationList(
    val count: Int,
    val unread_count: Int,
    val result: ArrayList<NotificationDetails>
)