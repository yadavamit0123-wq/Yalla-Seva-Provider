package com.yallasevapartner.models_api.auth.change.phone.req

data class ChangePhoneReq(
    val countryCode: String,
    val mobile: String
)