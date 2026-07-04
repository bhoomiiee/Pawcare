package com.pawcare.app.feeding

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.pawcare.app.databinding.FragmentFeedingBinding

class FeedingFragment : Fragment() {

    private var _binding: FragmentFeedingBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FeedingViewModel by viewModels()
    private lateinit var adapter: FeedingAdapter
    private var petId: String = ""

    companion object {
        fun newInstance(petId: String) = FeedingFragment().apply {
            arguments = Bundle().apply { putString("PET_ID", petId) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFeedingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        petId = arguments?.getString("PET_ID") ?: return

        adapter = FeedingAdapter(
            onEdit = { feeding ->
                val intent = Intent(requireContext(), AddEditFeedingActivity::class.java)
                intent.putExtra("PET_ID", petId)
                intent.putExtra("FEEDING_ID", feeding.id)
                startActivity(intent)
            },
            onDelete = { feeding -> viewModel.deleteFeeding(feeding.id) }
        )

        binding.rvFeeding.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFeeding.adapter = adapter

        binding.fabAddFeeding.setOnClickListener {
            val intent = Intent(requireContext(), AddEditFeedingActivity::class.java)
            intent.putExtra("PET_ID", petId)
            startActivity(intent)
        }

        viewModel.feedings.observe(viewLifecycleOwner) {
            binding.tvEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(it)
        }
        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }
        viewModel.loadFeedings(petId)
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadFeedings(petId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
