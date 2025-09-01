package com.filip.phoneshop.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.filip.phoneshop.data.models.CartItem
import com.filip.phoneshop.databinding.ItemCartRowBinding
import java.text.NumberFormat

class CartAdapter(
    private val onRemove: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.VH>() {

    private val items = mutableListOf<CartItem>()

    fun submit(list: List<CartItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCartRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding, onRemove)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    class VH(
        private val binding: ItemCartRowBinding,
        private val onRemove: (CartItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItem) {
            binding.tvName.text = item.name
            binding.tvBrand.text = item.brand

            // ✅ formatted price + trailing $
            val priceText = NumberFormat.getInstance().format(item.price) + " $"
            binding.tvPrice.text = priceText

            binding.tvQty.text = "Qty: ${item.qty}"

            binding.ivThumb.load(item.imageUrl.takeIf { it.isNotBlank() }) {
                crossfade(true)
                placeholder(android.R.drawable.ic_menu_report_image)
                error(android.R.drawable.ic_menu_report_image)
            }

            binding.btnRemoveIcon.setOnClickListener { onRemove(item) }
        }
    }
}
