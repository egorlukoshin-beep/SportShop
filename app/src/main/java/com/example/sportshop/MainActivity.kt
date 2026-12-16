package com.example.sportshop

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sportshop.databinding.ActivityMainBinding

// Главный экран - каталог товаров
class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding: ActivityMainBinding
        get() = _binding!!

    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Без входа каталог не показываем
        val user = Shop.currentUser
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showUserInfo(user)
        setupList()
        setupFilters()
        setupButtons()
    }

    override fun onResume() {
        super.onResume()
        // Вернулись с экрана корзины: обновляем кнопки и нижнюю панель
        if (_binding != null) {
            adapter.notifyDataSetChanged()
            updateCartBar()
        }
    }

    private fun showUserInfo(user: User) = with(binding) {
        tvUser.text = getString(R.string.hello_format, user.login)
        if (user.isAdmin) {
            tvRole.setText(R.string.role_admin)
            tvRole.setBackgroundResource(R.drawable.bg_badge_admin)
        } else {
            tvRole.setText(R.string.role_guest)
            tvRole.setBackgroundResource(R.drawable.bg_badge_guest)
        }
    }

    private fun setupList() {
        adapter = ProductAdapter(Shop.products) { product ->
            Shop.addToCart(product)
            updateCartBar()
        }
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = adapter
    }

    private fun setupFilters() = with(binding) {
        btnAll.setOnClickListener { selectCategory(null) }
        btnGames.setOnClickListener { selectCategory(Category.GAMES) }
        btnFitness.setOnClickListener { selectCategory(Category.FITNESS) }
        btnAccessories.setOnClickListener { selectCategory(Category.ACCESSORIES) }

        selectCategory(null)
    }

    // Показывает товары выбранной категории и подсвечивает нужную кнопку
    private fun selectCategory(category: Category?) {
        val list = if (category == null) {
            Shop.products
        } else {
            Shop.products.filter { it.category == category }
        }
        adapter.setProducts(list)

        val buttons = mapOf<Category?, Button>(
            null to binding.btnAll,
            Category.GAMES to binding.btnGames,
            Category.FITNESS to binding.btnFitness,
            Category.ACCESSORIES to binding.btnAccessories
        )
        for ((buttonCategory, button) in buttons) {
            if (buttonCategory == category) {
                button.setBackgroundResource(R.drawable.bg_filter_selected)
                button.setTextColor(ContextCompat.getColor(this, R.color.white))
            } else {
                button.setBackgroundResource(R.drawable.bg_filter)
                button.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
            }
        }
    }

    private fun setupButtons() = with(binding) {
        btnCart.setOnClickListener {
            startActivity(Intent(this@MainActivity, CartActivity::class.java))
        }
        btnOrders.setOnClickListener {
            startActivity(Intent(this@MainActivity, OrdersActivity::class.java))
        }
        // Явный Intent -> экран автора
        btnAuthor.setOnClickListener {
            startActivity(Intent(this@MainActivity, AuthorActivity::class.java))
        }
        btnLogout.setOnClickListener {
            Shop.logout()
            val intent = Intent(this@MainActivity, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    // Нижняя панель видна, только если в корзине есть товары
    private fun updateCartBar() {
        val count = Shop.cartCount()
        binding.cartBar.isVisible = count > 0
        binding.tvCartInfo.text = getString(
            R.string.cart_bar_format,
            count,
            formatPrice(Shop.cartTotal())
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
