package com.pawcare.app.vet

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.pawcare.app.databinding.FragmentVetBinding

class VetFragment : Fragment() {

    private var _binding: FragmentVetBinding? = null
    private val binding get() = _binding!!
    private val viewModel: VetViewModel by viewModels()
    private lateinit var adapter: VetAdapter
    private var petId: String = ""

    companion object {
        fun newInstance(petId: String) = VetFragment().apply {
            arguments = Bundle().apply { putString("PET_ID", petId) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        petId = arguments?.getString("PET_ID") ?: return

        adapter = VetAdapter(
            onEdit = { appt ->
                val intent = Intent(requireContext(), AddEditVetActivity::class.java)
                intent.putExtra("PET_ID", petId)
                intent.putExtra("APPT_ID", appt.id)
                startActivity(intent)
            },
            onDelete = { appt -> viewModel.deleteAppointment(appt.id) }
        )

        binding.rvVet.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVet.adapter = adapter

        binding.fabAddVet.setOnClickListener {
            val intent = Intent(requireContext(), AddEditVetActivity::class.java)
            intent.putExtra("PET_ID", petId)
            startActivity(intent)
        }

        viewModel.appointments.observe(viewLifecycleOwner) {
            binding.tvEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(it)
        }
        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }
        viewModel.loadAppointments(petId)
    }

    override fun onResume() { super.onResume(); viewModel.loadAppointments(petId) }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
