package com.example.sportshop

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sportshop.databinding.ItemCartBinding

// Адаптер списка товаров в корзине
class CartAdapter(
    private val onChanged: () -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun getItemCount(): Int = Shop.cart.size

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = Shop.cart[position]
        val context = holder.itemView.context

        with(holder.binding) {
            ivProduct.setImageResource(item.product.iconRes)
            tvName.setText(item.product.nameRes)
            tvUnitPrice.text = context.getString(
                R.string.unit_price_format,
                context.formatPrice(item.product.price)
            )
            tvQuantity.text = item.quantity.toString()
            tvSum.text = context.formatPrice(item.sum)

            btnPlus.setOnClickListener {
                Shop.addToCart(item.product)
                notifyDataSetChanged()
                onChanged()
            }
            btnMinus.setOnClickListener {
                Shop.decrease(item.product)
                notifyDataSetChanged()
                onChanged()
            }
            btnDelete.setOnClickListener {
                Shop.removeFromCart(item.product)
                notifyDataSetChanged()
                onChanged()
            }
        }
    }
}
