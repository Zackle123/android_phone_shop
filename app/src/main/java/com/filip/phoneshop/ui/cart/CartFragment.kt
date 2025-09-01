package com.filip.phoneshop.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.filip.phoneshop.core.CartManager
import com.filip.phoneshop.databinding.FragmentCartBinding
import com.google.android.material.snackbar.Snackbar
import java.text.NumberFormat

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = CartAdapter(onRemove = { item ->
            CartManager.remove(item.productId)
        })

        binding.rvCart.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCart.adapter = adapter

        // Buy button clears the cart
        binding.btnBuy.setOnClickListener {
            val hadItems = (CartManager.items.value?.isNotEmpty() == true)
            CartManager.clear()
            if (hadItems) {
                Snackbar.make(binding.root, "Purchase complete. Thank you!", Snackbar.LENGTH_LONG).show()
            }
        }

        CartManager.items.observe(viewLifecycleOwner) { list ->
            adapter.submit(list)

            binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.btnBuy.isEnabled = list.isNotEmpty()

            val total = NumberFormat.getInstance().format(
                list.sumOf { it.price * it.qty }
            )
            binding.tvTotal.text = "Total: $total"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
