package com.yallasevapartner.models_api.auth.set_profile.req

import com.yallasevapartner.models_api.auth.edit_profile.req.Service

data class SetProfileReq(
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

    val profile_completed: String,
    val services: ArrayList<Service>,

    val pinCode: String,
    val district: String,
    val area: String,
    val state: String,
    val town: String,

    val referalCode: String,

    val userImg: String,
    val id: String
)