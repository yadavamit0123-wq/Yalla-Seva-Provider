package com.yallasevapartner.models_api.admin_req.add_service.res

data class Data(
    val __v: Int,
    val _id: String,
    val createdAt: String,
    val image: String,
    val isActive: Boolean,
    val isDeleted: Boolean,
    val name: String,
    val price: Int,
    val updatedAt: String
)