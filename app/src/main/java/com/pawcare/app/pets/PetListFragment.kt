package com.pawcare.app.pets

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.pawcare.app.auth.AuthViewModel
import com.pawcare.app.auth.LoginActivity
import com.pawcare.app.databinding.FragmentPetListBinding
import kotlinx.coroutines.launch

class PetListFragment : Fragment() {

    private var _binding: FragmentPetListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PetViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var adapter: PetAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPetListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PetAdapter { pet ->
            val intent = Intent(requireContext(), PetDetailActivity::class.java)
            intent.putExtra("PET_ID", pet.id)
            startActivity(intent)
        }

        binding.rvPets.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPets.adapter = adapter

        binding.fabAddPet.setOnClickListener {
            startActivity(Intent(requireContext(), AddEditPetActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            lifecycleScope.launch {
                authViewModel.signOut()
                startActivity(Intent(requireContext(), LoginActivity::class.java))
                requireActivity().finishAffinity()
            }
        }

        binding.swipeRefresh.setOnRefreshListener { viewModel.loadPets() }

        viewModel.pets.observe(viewLifecycleOwner) { pets ->
            binding.swipeRefresh.isRefreshing = false
            binding.tvEmpty.visibility = if (pets.isEmpty()) View.VISIBLE else View.GONE
            binding.rvPets.visibility = if (pets.isEmpty()) View.GONE else View.VISIBLE
            binding.tvPetCount.text = if (pets.isEmpty()) "No pets yet" else "${pets.size} pet${if (pets.size > 1) "s" else ""}"
            adapter.submitList(pets)
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            if (loading) binding.swipeRefresh.isRefreshing = true
        }

        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }

        viewModel.loadPets()
    }

    override fun onResume() { super.onResume(); viewModel.loadPets() }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
