package com.yallasevapartner.models_api.auth.verify_otp.res

data class OtpRes(
    val `data`: OtpResData,
    val message: String,
    val status_code: Int
)