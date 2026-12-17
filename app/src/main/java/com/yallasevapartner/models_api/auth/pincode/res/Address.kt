package com.yallasevapartner.models_api.auth.pincode.res

data class Address(
    val country: String,
    val district: String,
    val districtId: String,
    val id: String,
    val latitude: String,
    val longitude: String,
    val postalCode: String,
    val postalLocation: String,
    val province: String,
    val provinceId: String,
    val state: String,
    val stateId: String
)