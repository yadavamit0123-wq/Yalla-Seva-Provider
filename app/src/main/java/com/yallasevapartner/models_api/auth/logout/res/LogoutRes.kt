package com.yallasevapartner.models_api.auth.logout.res

data class LogoutRes(
    val `data`: LogoutResData,
    val message: String,
    val status_code: Int
)