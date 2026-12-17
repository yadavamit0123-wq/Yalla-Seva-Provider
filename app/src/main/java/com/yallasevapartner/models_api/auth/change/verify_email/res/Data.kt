package com.yallasevapartner.models_api.auth.change.verify_email.res

data class Data(
    val token: String,
    val user: User
)