package com.yallasevapartner.utils

import android.content.Context
import com.example.livedoctorapp_aadityaappsinvo.utils.getExpiryInSeconds
import com.yallasevapartner.R
import com.yallasevapartner.utils_agora.ChatTokenBuilder2
import com.yallasevapartner.utils_agora.RtcTokenBuilder2


object TokenBuilder {


    fun getChatAppToken(context: Context): String {
        val appId = context.getString(R.string.APP_ID)
        val appCertificate = context.getString(R.string.APP_CERTIFICATE)
        val chatAppToken = ChatTokenBuilder2().buildAppToken(appId, appCertificate, getExpiryInSeconds(5))

        return chatAppToken ?: ""
    }

    fun getChatUserToken(context: Context, userId: String) : String{
        val appId = context.getString(R.string.APP_ID)
        val appCertificate = context.getString(R.string.APP_CERTIFICATE)

        val chatAppToken = ChatTokenBuilder2().buildUserToken(appId,appCertificate, userId, getExpiryInSeconds(5))

        return chatAppToken ?: ""


    }

    fun getRtcTokenOfUid(context: Context, uid : Int, channelName : String, role : RtcTokenBuilder2.Role): String {
        val appId = context.getString(R.string.APP_ID)
        val appCertificate = context.getString(R.string.APP_CERTIFICATE)

        val rtcUidToken = RtcTokenBuilder2().buildTokenWithUid(appId, appCertificate, channelName, uid,role, getExpiryInSeconds(5),0 )

        return rtcUidToken ?: ""
    }
    fun getRtcTokenOfUserAccount(context: Context, uid : String, channelName : String, role : RtcTokenBuilder2.Role): String {
        val appId = context.getString(R.string.APP_ID)
        val appCertificate = context.getString(R.string.APP_CERTIFICATE)

        val rtcUidToken = RtcTokenBuilder2().buildTokenWithUserAccount(appId, appCertificate, channelName, uid,role, getExpiryInSeconds(5),0)


        return rtcUidToken ?: ""
    }
}