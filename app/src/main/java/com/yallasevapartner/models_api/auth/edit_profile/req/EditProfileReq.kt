package com.yallasevapartner.models_api.auth.edit_profile.req

data class EditProfileReq(
    val type: Int,
//    val isVerified : Int,
//    val verifiedBy :String,
    val aadhar_card: String,
    val bio: String,
    val countryCode: String,
    val dob: String,
    val email: String,
    val experience: String,

    val first_name: String,
    val gender: String,
    val last_name: String,

    val lat: Double,
    val long: Double,
    val cityName:String,
    val min_price: String,

    val mobile: String,
    val pictures: ArrayList<Picture>,
    val services: ArrayList<Service>,

    val userImg: String,

    val state: String,
    val pinCode: String,
    val town: String,
    val area: String,
    val district: String
)