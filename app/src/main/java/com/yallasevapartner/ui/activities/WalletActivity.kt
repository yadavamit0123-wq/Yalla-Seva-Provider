package com.yallasevapartner.ui.activities

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.yallasevapartner.R
import com.yallasevapartner.adapters.WalletHistoryAdapter
import com.yallasevapartner.databinding.ActivityWalletBinding
import com.yallasevapartner.models_api.wallet.RechargeConfirmReq
import com.yallasevapartner.utils.MyConstants.RAZORPAY_KEY_ID
import com.yallasevapartner.utils.SharedPreferencesHelper
import com.yallasevapartner.view_models.api_helpers.WalletApiHelper
import org.json.JSONObject

class WalletActivity : BaseActivity(), PaymentResultWithDataListener {
    private lateinit var binding: ActivityWalletBinding
    private lateinit var prefs: SharedPreferencesHelper
    private var token = ""
    private var pendingOrderId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightStatusBar()
        prefs = SharedPreferencesHelper.getInstance(this)
        token = prefs.getString("KeyToken", "")
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.ivBackBtn.setOnClickListener { finish() }
        binding.btnRecharge.setOnClickListener { askAmount() }
        loadWallet()
    }

    private fun loadWallet() {
        WalletApiHelper.getWallet(this, token) { res ->
            val data = res?.data
            binding.tvBalance.text = "₹${(data?.balance ?: 0.0).toInt()}"
            val items = data?.transactions.orEmpty()
            binding.tvEmpty.visibility = if (items.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
            binding.rvHistory.adapter = WalletHistoryAdapter(items)
        }
    }

    private fun askAmount() {
        val input = EditText(this)
        input.hint = "Amount in ₹"
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        AlertDialog.Builder(this)
            .setTitle("Recharge wallet")
            .setView(input)
            .setPositiveButton("Pay") { _, _ ->
                val amount = input.text.toString().toIntOrNull() ?: 0
                if (amount < 1) Toast.makeText(this, "Enter at least ₹1", Toast.LENGTH_SHORT).show()
                else startRecharge(amount)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun startRecharge(amount: Int) {
        WalletApiHelper.rechargeOrder(this, token, amount) { res ->
            val order = res?.data ?: return@rechargeOrder
            if (order.orderId.isNullOrEmpty()) return@rechargeOrder
            pendingOrderId = order.orderId
            val checkout = Checkout()
            checkout.setKeyID(RAZORPAY_KEY_ID)
            checkout.setImage(R.drawable.img_gray_male)
            val payload = JSONObject()
            payload.put("name", "Yalla Seva Wallet")
            payload.put("description", "Wallet recharge")
            payload.put("currency", "INR")
            payload.put("order_id", pendingOrderId)
            payload.put("amount", order.amount ?: amount * 100)
            payload.put("theme.color", "#3c82fd")
            checkout.open(this, payload)
        }
    }

    override fun onPaymentSuccess(paymentId: String?, data: PaymentData?) {
        WalletApiHelper.confirmRecharge(
            this, token,
            RechargeConfirmReq(data?.orderId ?: pendingOrderId, data?.paymentId ?: paymentId.orEmpty(), data?.signature.orEmpty())
        ) {
            Toast.makeText(this, it?.message ?: "Recharge done", Toast.LENGTH_SHORT).show()
            loadWallet()
        }
    }

    override fun onPaymentError(code: Int, message: String?, data: PaymentData?) {
        Toast.makeText(this, "Recharge cancelled", Toast.LENGTH_SHORT).show()
    }
}
