package com.yallasevapartner.models_api.auth.edit_profile.res

data class EditProfileRes(
    val `data`: EditProfileResData,
    val message: String,
    val status_code: Int
)