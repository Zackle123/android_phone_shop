package com.filip.phoneshop.ui.product

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import coil.load
import com.filip.phoneshop.R
import com.filip.phoneshop.core.CartManager
import com.filip.phoneshop.databinding.FragmentProductDetailBinding
import com.filip.phoneshop.di.ServiceLocator
import com.google.android.material.snackbar.Snackbar
import java.text.NumberFormat

class ProductDetailFragment : Fragment() {

    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!

    private val args: ProductDetailFragmentArgs by navArgs()

    private val viewModel: ProductDetailViewModel by viewModels {
        ProductDetailViewModelFactory(ServiceLocator.productRepository, args.productId)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel.product.observe(viewLifecycleOwner) { p ->
            if (p == null) return@observe

            binding.tvName.text = p.name.ifBlank { "Product" }

            if (p.brand.isBlank()) {
                binding.tvBrand.visibility = View.GONE
            } else {
                binding.tvBrand.visibility = View.VISIBLE
                binding.tvBrand.text = p.brand
            }

            // ✅ formatted price + trailing $
            binding.tvPrice.text = NumberFormat.getInstance().format(p.price) + " $"

            val desc = p.specs["description"].orEmpty()
            binding.tvDescription.text = desc
            binding.tvDescriptionLabel.visibility = if (desc.isBlank()) View.GONE else View.VISIBLE

            binding.ivImage.load(p.imageUrl.takeIf { it.isNotBlank() }) {
                crossfade(true)
                placeholder(android.R.drawable.ic_menu_report_image)
                error(android.R.drawable.ic_menu_report_image)
            }

            // Add to cart
            binding.btnAddToCart.setOnClickListener {
                CartManager.add(p, 1)
                Snackbar.make(binding.root, "Added to cart", Snackbar.LENGTH_LONG)
                    .setAction("View cart") {
                        findNavController().navigate(R.id.action_productDetail_to_cart)
                    }
                    .show()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            msg?.let { Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show() }
        }

        viewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
