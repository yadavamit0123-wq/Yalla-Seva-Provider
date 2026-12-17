package com.yallasevapartner.models_api.auth.login.req

data class LoginReq(
    val countryCode: String,
    val mobile: String,
    val userType: Int
)