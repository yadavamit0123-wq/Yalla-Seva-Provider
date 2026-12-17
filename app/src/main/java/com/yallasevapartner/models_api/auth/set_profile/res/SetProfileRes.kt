package com.yallasevapartner.models_api.auth.set_profile.res

data class SetProfileRes(
    val `data`: SetProfileResData,
    val message: String,
    val status_code: Int
)