package com.yallasevapartner.models_api.auth.pincode.res

data class PincodeAddressRes(
    val message: String,
    val result: ArrayList<Address>,
    val status: Boolean
)