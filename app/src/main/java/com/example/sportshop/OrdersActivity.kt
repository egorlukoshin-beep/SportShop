package com.example.sportshop

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.sportshop.databinding.ActivityOrdersBinding
import com.example.sportshop.databinding.ItemOrderBinding

// Список заказов: администратор видит все, покупатель - только свои
class OrdersActivity : AppCompatActivity() {

    private var _binding: ActivityOrdersBinding? = null
    private val binding: ActivityOrdersBinding
        get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val user = Shop.currentUser
        if (user == null) {
            finish()
            return
        }

        _binding = ActivityOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        if (user.isAdmin) {
            binding.tvScreenTitle.setText(R.string.orders_title_admin)
        } else {
            binding.tvScreenTitle.setText(R.string.orders_title_user)
        }

        val orders = if (user.isAdmin) {
            Shop.orders
        } else {
            Shop.orders.filter { it.userLogin == user.login }
        }

        binding.tvEmpty.isVisible = orders.isEmpty()

        // Новые заказы показываем сверху
        for (order in orders.reversed()) {
            val itemBinding = ItemOrderBinding.inflate(layoutInflater, binding.ordersContainer, false)

            itemBinding.tvOrderNumber.text = getString(R.string.order_number_format, order.id)
            itemBinding.tvOrderDate.text = getString(R.string.order_date_format, order.date)
            itemBinding.tvOrderItems.text = order.items.joinToString("\n") { item ->
                getString(
                    R.string.order_line_format,
                    getString(item.product.nameRes),
                    item.quantity,
                    formatPrice(item.sum)
                )
            }
            itemBinding.tvOrderTotal.text = getString(R.string.total_format, formatPrice(order.total))

            // Имя покупателя видит только администратор
            itemBinding.tvOrderUser.isVisible = user.isAdmin
            itemBinding.tvOrderUser.text = getString(R.string.order_customer_format, order.userLogin)

            binding.ordersContainer.addView(itemBinding.root)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
