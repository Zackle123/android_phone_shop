package com.filip.phoneshop.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.filip.phoneshop.R
import com.filip.phoneshop.databinding.FragmentRegisterBinding
import com.filip.phoneshop.di.ServiceLocator
import com.google.android.material.snackbar.Snackbar

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(ServiceLocator.authRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnRegister.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass  = binding.etPassword.text.toString().trim()
            viewModel.register(email, pass)  // ✅ only two args
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            msg?.let { Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show() }
        }
        viewModel.authUser.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                // Go to products tab after successful register
                findNavController().navigate(R.id.action_register_to_home)
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
