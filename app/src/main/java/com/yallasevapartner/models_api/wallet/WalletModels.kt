package com.yallasevapartner.models_api.wallet

data class WalletRes(val data: WalletData?, val message: String?, val status_code: Int?)
data class WalletData(val balance: Double?, val transactions: List<WalletTxn>?)
data class WalletTxn(val type: String?, val source: String?, val amount: Double?, val note: String?, val createdAt: String?)
data class RechargeOrderReq(val amount: Int)
data class RechargeOrderRes(val data: RechargeOrderData?, val message: String?, val status_code: Int?)
data class RechargeOrderData(val orderId: String?, val amount: Int?, val currency: String?)
data class RechargeConfirmReq(val orderId: String, val paymentId: String, val signature: String)
