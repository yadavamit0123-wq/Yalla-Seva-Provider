package com.yallasevapartner.models_api.auth.credentials.res

data class GetCredentialsRes(
    val `data`: Data,
    val message: String,
    val status_code: Int
)