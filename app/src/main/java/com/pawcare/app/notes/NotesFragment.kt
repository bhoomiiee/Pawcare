package com.pawcare.app.notes

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.pawcare.app.databinding.FragmentNotesBinding

class NotesFragment : Fragment() {

    private var _binding: FragmentNotesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NotesViewModel by viewModels()
    private lateinit var adapter: NotesAdapter
    private var petId: String = ""

    companion object {
        fun newInstance(petId: String) = NotesFragment().apply {
            arguments = Bundle().apply { putString("PET_ID", petId) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        petId = arguments?.getString("PET_ID") ?: return

        adapter = NotesAdapter(
            onEdit = { note ->
                val intent = Intent(requireContext(), AddEditNoteActivity::class.java)
                intent.putExtra("PET_ID", petId)
                intent.putExtra("NOTE_ID", note.id)
                startActivity(intent)
            },
            onDelete = { note -> viewModel.deleteNote(note.id) }
        )

        binding.rvNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNotes.adapter = adapter

        binding.fabAddNote.setOnClickListener {
            val intent = Intent(requireContext(), AddEditNoteActivity::class.java)
            intent.putExtra("PET_ID", petId)
            startActivity(intent)
        }

        viewModel.notes.observe(viewLifecycleOwner) {
            binding.tvEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(it)
        }
        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }
        viewModel.loadNotes(petId)
    }

    override fun onResume() { super.onResume(); viewModel.loadNotes(petId) }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
