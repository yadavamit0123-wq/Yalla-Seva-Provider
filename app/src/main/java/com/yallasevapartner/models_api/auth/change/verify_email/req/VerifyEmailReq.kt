package com.yallasevapartner.models_api.auth.change.verify_email.req

data class VerifyEmailReq(
    val email: String,
    val otp: String
)