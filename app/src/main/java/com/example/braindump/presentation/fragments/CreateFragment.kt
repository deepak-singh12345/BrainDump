package com.example.braindump.presentation.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.widget.AppCompatEditText
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.braindump.R
import com.example.braindump.domain.Note
import com.example.braindump.presentation.NoteViewModel
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [CreateFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class CreateFragment : Fragment() {

    private val viewModel: NoteViewModel by viewModels()
    private var noteId: Int? = null
    private var existingNote: Note? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        noteId = arguments?.getInt(ARG_NOTE_ID)
        if (noteId == 0) noteId == null
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_create, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val backBtn = view.findViewById<LinearLayout>(R.id.back_btn)
        val saveBtn = view.findViewById<MaterialButton>(R.id.btnSave)
        val titleEt = view.findViewById<AppCompatEditText>(R.id.etTitle)
        val contentEt = view.findViewById<EditText>(R.id.etNote)

        backBtn.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        noteId?.let {
            viewModel.loadNoteById(it)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.selectedNotes.collect { note ->
                    if (note != null) {
                        existingNote = note
                        titleEt.setText(note.title)
                        contentEt.setText(note.content)

                        saveBtn.text = "Update"
                    }
                }
            }
        }

        saveBtn.setOnClickListener {
            var title = titleEt.text.toString().trim()
            val content = contentEt.text.toString().trim()

            if (title.isEmpty() && content.isEmpty()) {
                Toast.makeText(requireContext(), "Note is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (title.isEmpty()) {
                val words = content.split("\\s+".toRegex())
                title = when {
                    words.size >= 2 -> "${words[0]} ${words[1]}"
                    words.size == 1 -> words[0]
                    else -> "Untitled"
                }
            }

            if (existingNote == null) {
                val newNote = Note(
                    title = title,
                    content = content
                )
                viewModel.addNote(newNote)
                Toast.makeText(requireContext(), "Note saved", Toast.LENGTH_SHORT).show()
            } else {
                if(
                    title == existingNote!!.title &&
                    content == existingNote!!.content
                ) {
                    parentFragmentManager.popBackStack()
                    return@setOnClickListener
                }
                val updatedNote = existingNote!!.copy(
                    title = title,
                    content = content,
                    updatedAt = System.currentTimeMillis()
                )
                viewModel.updateNote(updatedNote)
                Toast.makeText(requireContext(), "Note updated", Toast.LENGTH_SHORT).show()
            }
            parentFragmentManager.popBackStack()
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment CreateFragment.
         */
        // TODO: Rename and change types and number of parameters
//        @JvmStatic
//        fun newInstance(param1: String, param2: String) =
//            CreateFragment().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, param1)
//                    putString(ARG_PARAM2, param2)
//                }
//            }

        private const val ARG_NOTE_ID = "note_id"

        fun newInstance(noteId: Int? = null): CreateFragment {
            return CreateFragment().apply {
                arguments = Bundle().apply {
                    if (noteId != null) {
                        putInt(ARG_NOTE_ID, noteId)
                    }
                }
            }
        }
    }
}