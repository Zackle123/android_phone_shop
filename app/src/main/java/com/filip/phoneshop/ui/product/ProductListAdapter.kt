package com.filip.phoneshop.ui.product

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.filip.phoneshop.R
import com.filip.phoneshop.data.models.Product
import com.filip.phoneshop.databinding.ItemProductRowBinding
import java.text.NumberFormat   // ✅ added

class ProductListAdapter(
    private val onClick: (Product) -> Unit,
    private val onLongClick: ((View, Product) -> Unit)? = null
) : RecyclerView.Adapter<ProductListAdapter.VH>() {

    private val items = mutableListOf<Product>()
    fun submit(list: List<Product>) { items.clear(); items.addAll(list); notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemProductRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b, onClick, onLongClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    override fun getItemCount(): Int = items.size

    class VH(
        private val binding: ItemProductRowBinding,
        private val onClick: (Product) -> Unit,
        private val onLongClick: ((View, Product) -> Unit)?
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(p: Product) {
            binding.tvName.text = p.name
            binding.tvBrand.text = p.brand

            // ✅ formatted price + trailing $
            val priceText = NumberFormat.getInstance().format(p.price) + " $"
            binding.tvPrice.text = priceText

            val url = p.imageUrl.takeIf { it.isNotBlank() }
            binding.ivThumb.load(url) {
                crossfade(true)
                placeholder(R.drawable.ic_image_24)
                error(R.drawable.ic_broken_image_24)
            }

            binding.root.setOnClickListener { onClick(p) }
            binding.root.setOnLongClickListener {
                onLongClick?.invoke(binding.root, p)
                onLongClick != null
            }
        }
    }
}
