package com.yallasevapartner.models_api.send_notification.req

data class SendNotificationReq(
    val id: String,
    val msg: String,
    val title: String,
    val notificationType: Int
)

/**
{
"id":"6629eb07cc72566087f54d97",
"title" : "Voice-Call",
"msg"   : "channelName:6629ec15cc72566087f54dc26629eb07cc72566087f54d97,fromUserName:Aaditya Customer,fromUserGender:male,fromUserId:6629ec15cc72566087f54dc2,fromUserPic:https://yallas-bucket.s3.ap-south-1.amazonaws.com/androidImages/tmp_image_file_17140234573746463015225057622702.jpg,toUserId:6629eb07cc72566087f54d97",
"notificationType": 1
}

 */