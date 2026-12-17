package com.yallasevapartner.models_api.auth.change.does_exist.res

data class ValidateDetailsRes(
    val `data`: Data,
    val message: String,
    val status_code: Int
)