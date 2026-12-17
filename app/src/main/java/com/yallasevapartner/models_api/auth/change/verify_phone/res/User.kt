package com.yallasevapartner.models_api.auth.change.verify_phone.res

data class User(
    val _id: String,
    val aadhar_card: String,
    val agora_userName: String,
    val agora_uuid: String,
    val countryCode: Int,
    val deviceToken: String,
    val dob: String,
    val email: String,
    val first_name: String,
    val gender: String,
    val googleId: String,
    val isActive: Int,
    val isDeleted: Int,
    val isEmailVerified: String,
    val isPhoneNumberVerified: String,
    val isVisible: Int,
    val last_name: String,
    val location: Location,
    val mobile: Long,
    val profile_completed: Int,
    val userId: String,
    val userImg: String,
    val userType: Int
)