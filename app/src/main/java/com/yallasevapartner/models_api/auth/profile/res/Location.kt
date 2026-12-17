package com.yallasevapartner.models_api.auth.profile.res

data class Location(
    val coordinates: List<Double>,
    val type: String
)