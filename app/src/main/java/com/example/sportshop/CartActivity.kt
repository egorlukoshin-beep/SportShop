package com.example.sportshop

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sportshop.databinding.ActivityCartBinding

// Корзина и оформление заказа
class CartActivity : AppCompatActivity() {

    private var _binding: ActivityCartBinding? = null
    private val binding: ActivityCartBinding
        get() = _binding!!

    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Shop.currentUser == null) {
            finish()
            return
        }

        _binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = CartAdapter { refresh() }
        binding.rvCart.layoutManager = LinearLayoutManager(this)
        binding.rvCart.adapter = adapter

        binding.btnBack.setOnClickListener { finish() }
        binding.btnToCatalog.setOnClickListener { finish() }
        binding.btnOrder.setOnClickListener { makeOrder() }

        refresh()
    }

    // Обновляет итоговую сумму и переключает вид "корзина / пустая корзина"
    private fun refresh() {
        val isEmpty = Shop.cart.isEmpty()
        binding.layoutContent.isVisible = !isEmpty
        binding.layoutEmpty.isVisible = isEmpty
        binding.tvTotal.text = getString(R.string.total_format, formatPrice(Shop.cartTotal()))
    }

    private fun makeOrder() {
        val address = binding.etAddress.text.toString().trim()

        if (address.length < 5) {
            // Адрес не заполнен: подсвечиваем поле красным и показываем ошибку
            binding.etAddress.setBackgroundResource(R.drawable.bg_input_error)
            binding.tvError.isVisible = true
            return
        }

        val order = Shop.makeOrder(address)

        val intent = Intent(this, OrderActivity::class.java)
        intent.putExtra(OrderActivity.EXTRA_ORDER_ID, order.id)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
