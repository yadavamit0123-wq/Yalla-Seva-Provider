package com.yallasevapartner.models_api.agora



data class FirebaseNotificationBody(
    val `data`: NotificationData?,
    val notification: Notification?,
    val to: String?
)
data class NotificationData(
    val hello: String?,
    val alert:String?,
    val chatType : String?
)

data class Notification(
    val body: String?,
    val title: String?
)

data class SendNotificationData(
    var toUserId : String?,
    var channelName : String?,
    var callAction : String?,
)