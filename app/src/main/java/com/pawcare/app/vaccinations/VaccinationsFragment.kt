package com.pawcare.app.vaccinations

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.pawcare.app.databinding.FragmentVaccinationsBinding

class VaccinationsFragment : Fragment() {

    private var _binding: FragmentVaccinationsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: VaccinationViewModel by viewModels()
    private lateinit var adapter: VaccinationAdapter
    private var petId: String = ""

    companion object {
        fun newInstance(petId: String) = VaccinationsFragment().apply {
            arguments = Bundle().apply { putString("PET_ID", petId) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVaccinationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        petId = arguments?.getString("PET_ID") ?: return

        adapter = VaccinationAdapter(
            onEdit = { vax ->
                val intent = Intent(requireContext(), AddEditVaccinationActivity::class.java)
                intent.putExtra("PET_ID", petId)
                intent.putExtra("VAX_ID", vax.id)
                startActivity(intent)
            },
            onDelete = { vax -> viewModel.deleteVaccination(vax.id) }
        )

        binding.rvVaccinations.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVaccinations.adapter = adapter

        binding.fabAddVaccination.setOnClickListener {
            val intent = Intent(requireContext(), AddEditVaccinationActivity::class.java)
            intent.putExtra("PET_ID", petId)
            startActivity(intent)
        }

        viewModel.vaccinations.observe(viewLifecycleOwner) {
            binding.tvEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(it)
        }
        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }
        viewModel.loadVaccinations(petId)
    }

    override fun onResume() { super.onResume(); viewModel.loadVaccinations(petId) }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
