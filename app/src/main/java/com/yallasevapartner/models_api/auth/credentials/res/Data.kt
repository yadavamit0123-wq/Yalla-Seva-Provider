package com.yallasevapartner.models_api.auth.credentials.res
data class Data(
    val accessKey: String,
    val bucketName: String,
    val keyId: String,
    val region: String
)