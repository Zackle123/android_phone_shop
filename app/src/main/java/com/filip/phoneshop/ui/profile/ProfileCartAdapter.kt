package com.filip.phoneshop.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.filip.phoneshop.data.models.CartItem
import com.filip.phoneshop.databinding.ItemProductRowBinding
import java.text.NumberFormat

class ProfileCartAdapter : RecyclerView.Adapter<ProfileCartAdapter.VH>() {

    private val items = mutableListOf<CartItem>()

    fun submit(list: List<CartItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemProductRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    class VH(private val binding: ItemProductRowBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CartItem) {
            binding.tvName.text  = item.name
            binding.tvBrand.text = item.brand
            // ✅ formatted price + trailing $
            binding.tvPrice.text = NumberFormat.getInstance().format(item.price) + " $"

            binding.ivThumb.load(item.imageUrl.takeIf { it.isNotBlank() }) {
                crossfade(true)
                placeholder(android.R.drawable.ic_menu_report_image)
                error(android.R.drawable.ic_menu_report_image)
            }
        }
    }
}
