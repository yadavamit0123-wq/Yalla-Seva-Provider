package com.yallasevapartner.models_api.auth.verify_otp.res

data class OtpResData(
    val User: User,
    val token: String
)