package com.yallasevapartner.models_api.auth.profile.res

data class ProfileRes(
    val `data`: ProfileResData,
    val message: String,
    val status_code: Int
)