package com.yallasevapartner.models_api.auth.login.res

data class LoginRes(
    val `data`: LoginResData,
    val message: String,
    val status_code: Int
)