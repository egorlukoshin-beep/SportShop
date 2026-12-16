package com.example.sportshop

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.sportshop.databinding.ActivityOrderBinding

// Экран с данными оформленного заказа
class OrderActivity : AppCompatActivity() {

    private var _binding: ActivityOrderBinding? = null
    private val binding: ActivityOrderBinding
        get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val orderId = intent.getIntExtra(EXTRA_ORDER_ID, -1)
        val order = Shop.orders.find { it.id == orderId }
        if (order == null) {
            finish()
            return
        }

        _binding = ActivityOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // На экране успешного заказа StatusBar становится зелёным
        window.statusBarColor = ContextCompat.getColor(this, R.color.success_dark)

        showOrder(order)

        binding.btnToCatalog.setOnClickListener { finish() }
        binding.btnMyOrders.setOnClickListener {
            startActivity(Intent(this, OrdersActivity::class.java))
        }
    }

    private fun showOrder(order: Order) = with(binding) {
        tvOrderNumber.text = getString(R.string.order_number_format, order.id)
        tvDate.text = getString(R.string.order_date_format, order.date)
        tvCustomer.text = getString(R.string.order_customer_format, order.userLogin)
        tvAddress.text = getString(R.string.order_address_format, order.address)

        // Каждый товар на новой строке
        tvItems.text = order.items.joinToString("\n") { item ->
            getString(
                R.string.order_line_format,
                getString(item.product.nameRes),
                item.quantity,
                formatPrice(item.sum)
            )
        }
        tvTotal.text = getString(R.string.total_format, formatPrice(order.total))
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        const val EXTRA_ORDER_ID = "order_id"
    }
}
