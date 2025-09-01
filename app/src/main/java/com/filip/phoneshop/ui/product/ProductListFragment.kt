package com.filip.phoneshop.ui.product

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.PopupMenu
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.filip.phoneshop.core.AdminGate
import com.filip.phoneshop.data.models.Product
import com.filip.phoneshop.databinding.DialogEditProductBinding
import com.filip.phoneshop.databinding.FragmentProductListBinding
import com.filip.phoneshop.di.ServiceLocator
import com.google.android.material.snackbar.Snackbar

// NEW imports for end-icon click & keyboard actions
import android.content.Context
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager

class ProductListFragment : Fragment() {

    private var _binding: FragmentProductListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductViewModel by viewModels {
        ProductViewModelFactory(ServiceLocator.productRepository)
    }

    private lateinit var adapter: ProductListAdapter
    private val isAdmin by lazy { AdminGate.isAdmin() }

    // Keep full list; we filter this locally
    private var allProducts: List<Product> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = ProductListAdapter(
            onClick = { product ->
                val action = ProductListFragmentDirections
                    .actionProductListToProductDetail(productId = product.id)
                findNavController().navigate(action)
            },
            onLongClick = if (isAdmin) { v, p -> showAdminMenu(v, p) } else null
        )

        binding.rvProducts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProducts.adapter = adapter

        binding.fabAdd.visibility = if (isAdmin) View.VISIBLE else View.GONE
        binding.fabAdd.setOnClickListener { showEditDialog(null) }

        // Search-as-you-type (keep this if you want live filtering)
        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            applyFilter(text?.toString().orEmpty())
        }

        // ✅ End-icon (check) click applies current query and hides keyboard
        binding.tilSearch.setEndIconOnClickListener {
            applyFilter(binding.etSearch.text?.toString().orEmpty())
            hideKeyboard()
        }

        // ✅ Keyboard search/done also applies the filter
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                applyFilter(binding.etSearch.text?.toString().orEmpty())
                hideKeyboard()
                true
            } else false
        }

        viewModel.products.observe(viewLifecycleOwner) {
            allProducts = it
            applyFilter(binding.etSearch.text?.toString().orEmpty())
        }
        viewModel.loading.observe(viewLifecycleOwner) {
            binding.progress.visibility = if (it) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(viewLifecycleOwner) { msg ->
            msg?.let { Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show() }
        }

        viewModel.load()
    }

    private fun applyFilter(query: String) {
        val q = query.trim()
        val filtered = if (q.isBlank()) {
            allProducts
        } else {
            allProducts.filter { it.name.contains(q, ignoreCase = true) }
        }
        adapter.submit(filtered)
    }

    private fun showAdminMenu(anchor: View, product: Product) {
        val menu = PopupMenu(requireContext(), anchor)
        menu.menu.add("Edit")
        menu.menu.add("Delete")
        menu.setOnMenuItemClickListener { item ->
            when (item.title) {
                "Edit" -> showEditDialog(product)
                "Delete" -> viewModel.deleteProduct(product.id)
            }
            true
        }
        menu.show()
    }

    // (unchanged) add/edit dialog
    private fun showEditDialog(existing: Product?) {
        val dialogBinding = DialogEditProductBinding.inflate(layoutInflater)
        val etName: EditText = dialogBinding.etName
        val etBrand: EditText = dialogBinding.etBrand
        val etPrice: EditText = dialogBinding.etPrice
        val etImageUrl: EditText = dialogBinding.etImageUrl
        val etDescription: EditText = dialogBinding.etDescription

        if (existing != null) {
            etName.setText(existing.name)
            etBrand.setText(existing.brand)
            etPrice.setText(existing.price.toString())
            etImageUrl.setText(existing.imageUrl)
            etDescription.setText(existing.specs["description"] ?: "")
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (existing == null) "Add product" else "Edit product")
            .setView(dialogBinding.root)
            .setPositiveButton(if (existing == null) "Add" else "Save") { d, _ ->
                val name = etName.text.toString().trim()
                val brand = etBrand.text.toString().trim()
                val price = etPrice.text.toString().toLongOrNull() ?: 0L
                val imageUrl = etImageUrl.text.toString().trim()
                val description = etDescription.text.toString().trim()

                if (existing == null) {
                    viewModel.addProduct(name, brand, price, imageUrl, description)
                } else {
                    val newSpecs = existing.specs.toMutableMap()
                    if (description.isNotBlank()) newSpecs["description"] = description
                    else newSpecs.remove("description")

                    viewModel.updateProduct(
                        existing.copy(
                            name = name,
                            brand = brand,
                            price = price,
                            imageUrl = imageUrl,
                            specs = newSpecs
                        )
                    )
                }
                d.dismiss()
            }
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .show()
    }

    // 👇 helper to hide keyboard after confirming search
    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
        binding.etSearch.clearFocus()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
