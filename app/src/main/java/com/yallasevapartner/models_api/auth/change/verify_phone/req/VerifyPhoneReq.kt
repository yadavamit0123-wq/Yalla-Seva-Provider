package com.yallasevapartner.models_api.auth.change.verify_phone.req

data class VerifyPhoneReq(
    val countryCode: String,
    val mobile: String,
    val otp: String
)