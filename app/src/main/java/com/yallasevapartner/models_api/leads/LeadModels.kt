package com.yallasevapartner.models_api.leads

data class LeadAcceptReq(val id: String)
data class LeadStatusReq(val id: String, val status: String)
data class LeadActionRes(val data: LeadActionData?, val message: String?, val status_code: Int?)
data class LeadActionData(
    val lowBalance: Boolean?,
    val required: Double?,
    val balance: Double?,
    val leadStatus: String?,
    val alreadyAccepted: Boolean?
)
