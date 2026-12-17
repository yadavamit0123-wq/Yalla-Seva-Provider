package com.yallasevapartner.models_api.subscription.offers.res

data class Data(
    val count: Int,
    val free_plan_used: Int,
    val result: ArrayList<Offer>
)