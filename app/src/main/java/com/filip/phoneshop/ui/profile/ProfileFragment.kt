package com.filip.phoneshop.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import androidx.navigation.NavOptions
import com.filip.phoneshop.R
import com.filip.phoneshop.core.CartManager
import com.filip.phoneshop.databinding.FragmentProfileBinding
import com.filip.phoneshop.di.ServiceLocator

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ProfileCartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Username from email prefix
        val email = ServiceLocator.authRepository.currentUser()?.email.orEmpty()
        val username = email.substringBefore('@').ifBlank { "User" }
        binding.tvUserName.text = username

        // Logout -> clear session and navigate to Login, clearing back stack
        binding.btnLogout.setOnClickListener {
            ServiceLocator.authRepository.logout()

            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(navController.graph.startDestinationId, /* inclusive = */ true)
                .build()
            navController.navigate(R.id.loginFragment, null, navOptions)
        }

        // Cart list styled like main list
        adapter = ProfileCartAdapter()
        binding.rvProfileCart.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProfileCart.adapter = adapter

        // Observe cart and render
        CartManager.items.observe(viewLifecycleOwner) { list ->
            adapter.submit(list)
            binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
