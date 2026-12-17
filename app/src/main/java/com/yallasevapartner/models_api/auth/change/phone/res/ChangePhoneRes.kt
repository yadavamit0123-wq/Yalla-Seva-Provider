package com.yallasevapartner.models_api.auth.change.phone.res

data class ChangePhoneRes(
    val `data`: ChangePhoneResData,
    val message: String,
    val status_code: Int
)