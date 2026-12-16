package com.example.sportshop

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sportshop.databinding.ItemProductBinding

// Адаптер каталога товаров
class ProductAdapter(
    private var products: List<Product>,
    private val onAddClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun getItemCount(): Int = products.size

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        val context = holder.itemView.context

        with(holder.binding) {
            ivProduct.setImageResource(product.iconRes)
            tvName.setText(product.nameRes)
            tvDescription.setText(product.descRes)
            tvPrice.text = context.formatPrice(product.price)

            // Если товар уже в корзине - кнопка меняет текст и цвет
            val quantity = Shop.quantityOf(product)
            if (quantity > 0) {
                btnAdd.text = context.getString(R.string.in_cart_format, quantity)
                btnAdd.setBackgroundResource(R.drawable.bg_button_added)
            } else {
                btnAdd.setText(R.string.add_to_cart)
                btnAdd.setBackgroundResource(R.drawable.bg_button_small)
            }

            btnAdd.setOnClickListener {
                onAddClick(product)
                val pos = holder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    notifyItemChanged(pos)
                }
            }
        }
    }

    // Обновить список после выбора категории
    fun setProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}
