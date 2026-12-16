package com.example.sportshop

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------- Модели данных ----------

data class User(val login: String, val password: String, val isAdmin: Boolean)

enum class Category { GAMES, FITNESS, ACCESSORIES }

data class Product(
    val id: Int,
    val nameRes: Int,
    val descRes: Int,
    val price: Int,
    val category: Category,
    val iconRes: Int
)

class CartItem(val product: Product, var quantity: Int) {
    val sum: Int
        get() = product.price * quantity
}

data class Order(
    val id: Int,
    val userLogin: String,
    val items: List<CartItem>,
    val total: Int,
    val address: String,
    val date: String
)

// ---------- Хранилище данных магазина (в памяти) ----------

object Shop {

    // Тестовые аккаунты: гость1 / 123 и админ1 / 12345
    val users = mutableListOf(
        User("гость1", "123", false),
        User("админ1", "12345", true)
    )

    var currentUser: User? = null

    val products = listOf(
        Product(1, R.string.product_football, R.string.product_football_desc, 1990, Category.GAMES, R.drawable.ic_ball),
        Product(2, R.string.product_basketball, R.string.product_basketball_desc, 2190, Category.GAMES, R.drawable.ic_basketball),
        Product(3, R.string.product_racket, R.string.product_racket_desc, 3290, Category.GAMES, R.drawable.ic_racket),
        Product(4, R.string.product_dumbbell, R.string.product_dumbbell_desc, 2490, Category.FITNESS, R.drawable.ic_dumbbell),
        Product(5, R.string.product_mat, R.string.product_mat_desc, 1290, Category.FITNESS, R.drawable.ic_mat),
        Product(6, R.string.product_rope, R.string.product_rope_desc, 450, Category.FITNESS, R.drawable.ic_rope),
        Product(7, R.string.product_bottle, R.string.product_bottle_desc, 590, Category.ACCESSORIES, R.drawable.ic_bottle),
        Product(8, R.string.product_bag, R.string.product_bag_desc, 2790, Category.ACCESSORIES, R.drawable.ic_bag)
    )

    val cart = mutableListOf<CartItem>()
    val orders = mutableListOf<Order>()

    private var nextOrderId = 1001

    // ----- пользователи -----

    // Возвращает пользователя, если логин и пароль подошли, иначе null
    fun login(login: String, password: String): User? {
        return users.find { it.login.equals(login, ignoreCase = true) && it.password == password }
    }

    // Регистрация: false, если такой логин уже занят
    fun register(login: String, password: String): Boolean {
        val exists = users.any { it.login.equals(login, ignoreCase = true) }
        if (exists) return false
        users.add(User(login, password, false))
        return true
    }

    fun logout() {
        currentUser = null
        cart.clear()
    }

    // ----- корзина -----

    fun addToCart(product: Product) {
        val item = cart.find { it.product.id == product.id }
        if (item == null) {
            cart.add(CartItem(product, 1))
        } else {
            item.quantity++
        }
    }

    fun decrease(product: Product) {
        val item = cart.find { it.product.id == product.id } ?: return
        if (item.quantity > 1) {
            item.quantity--
        } else {
            cart.remove(item)
        }
    }

    fun removeFromCart(product: Product) {
        cart.removeAll { it.product.id == product.id }
    }

    fun quantityOf(product: Product): Int {
        return cart.find { it.product.id == product.id }?.quantity ?: 0
    }

    fun cartCount(): Int = cart.sumOf { it.quantity }

    fun cartTotal(): Int = cart.sumOf { it.sum }

    // ----- заказы -----

    fun makeOrder(address: String): Order {
        val user = currentUser!!
        // копируем товары, потому что корзина сейчас будет очищена
        val items = cart.map { CartItem(it.product, it.quantity) }
        val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru", "RU")).format(Date())
        val order = Order(nextOrderId, user.login, items, cartTotal(), address, date)
        nextOrderId++
        orders.add(order)
        cart.clear()
        return order
    }
}

// Красиво выводит цену: 1990 -> "1 990 ₽"
fun Context.formatPrice(price: Int): String {
    val number = "%,d".format(Locale("ru", "RU"), price)
    return getString(R.string.price_format, number)
}
