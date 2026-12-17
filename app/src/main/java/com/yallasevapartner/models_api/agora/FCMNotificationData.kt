package com.yallasevapartner.models_api.agora

data class FCMNotificationData(
    val channelName: String,
    val fromUserId: String,
    val toUserId:String,
    val notificationType:String,
    val fromUserGender: String,
    val fromUserName: String,
    val fromUserPic: String,
    val content:String,
    val title:String
)


//google.delivered_priority ->  normal
//google.sent_time ->  1729171869865
//google.ttl ->  2419200
//google.original_priority ->  normal
//google.product_id ->  111881503
//body ->  channelName:66a205c8c82dbef16963ee16669f8bbe9d4420b7968496b9,fromUserId:669f8bbe9d4420b7968496b9,toUserId:66a205c8c82dbef16963ee16,notificationType:2,fromUserGender:male,fromUserName:Aman Verma,fromUserPic:https://yallas-bucket.s3.ap-south-1.amazonaws.com/androidImages/tmp_image_file_17217321345977220542154248244732.jpg,content:Gmgngntj
//from ->  915456267907
//title ->  Text-Message from Aman Verma
//google.message_id ->  0:1729171869873729%5ce83aa9f9fd7ecd
//google.c.sender.id ->  915456267907
//notificationType ->  2
