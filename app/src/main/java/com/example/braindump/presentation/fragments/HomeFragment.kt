package com.example.braindump.presentation.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.replace
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.braindump.R
import com.example.braindump.domain.Note
import com.example.braindump.presentation.NoteViewModel
import kotlinx.coroutines.launch
import com.google.android.material.button.MaterialButton
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.braindump.presentation.NoteFilter
import com.example.braindump.presentation.utils.GridSpacingItemDecoration

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HomeFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class HomeFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private val viewModel: NoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    private fun updateButtonSelection(
        selected: MaterialButton,
        selectedColor: Int,
        vararg others: MaterialButton
    ) {

        selected.setBackgroundColor(requireContext().getColor(selectedColor))
        selected.setTextColor(requireContext().getColor(R.color.white))

        others.forEach {
            it.setBackgroundColor(requireContext().getColor(android.R.color.white))
            it.setTextColor(requireContext().getColor(R.color.txt))
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.notes_recycler)

        val btnAllNotes = view.findViewById<MaterialButton>(R.id.btn_top_left)
        val btnFavourites = view.findViewById<MaterialButton>(R.id.btn_top_right)
        val btnHidden = view.findViewById<MaterialButton>(R.id.btn_bottom_left)
        val btnTrash = view.findViewById<MaterialButton>(R.id.btn_bottom_right)
        val heading = view.findViewById<TextView>(R.id.heading)

//        val adapter = NoteAdapter { clickedNote ->
//            parentFragmentManager.beginTransaction()
//                .replace(R.id.fragment_container, CreateFragment.newInstance(clickedNote.id))
//                .addToBackStack(null)
//                .commit()
//        }

        val adapter = NoteAdapter(
            onNoteClick = { clickedNote ->
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, CreateFragment.newInstance(clickedNote.id))
                    .addToBackStack(null)
                    .commit()
            },
            onNoteLongClick = { clickedNote ->
                val options = arrayOf(
                    if (clickedNote.isFavourite) "Remove from Favourite" else "Add to Favourite",
                    if (clickedNote.isHidden) "Unhide" else "Hide",
                    "Move to Trash"
                )
                AlertDialog.Builder(requireContext())
                    .setTitle("Choose Action")
                    .setItems(options) { _, which ->
                        val updatedNote = when (which) {
                            0 -> clickedNote.copy(
                                isFavourite = !clickedNote.isFavourite,
                                updatedAt = System.currentTimeMillis()
                            )
                            1 -> clickedNote.copy(
                                isHidden = !clickedNote.isHidden,
                                updatedAt = System.currentTimeMillis()
                            )
                            2-> clickedNote.copy(
                                isTrash = true,
                                updatedAt = System.currentTimeMillis()
                            )
                            else -> clickedNote
                        }
                        viewModel.updateNote(updatedNote)
                    }
                    .show()
            }
        )


        viewModel.setFilter(NoteFilter.ALL)
        adapter.updateFilter(NoteFilter.ALL)
        heading.text = "Recent Notes"


        updateButtonSelection(
            btnAllNotes,
            R.color.all,
            btnFavourites,
            btnHidden,
            btnTrash
        )

        btnAllNotes.setOnClickListener {
            viewModel.setFilter(NoteFilter.ALL)
            adapter.updateFilter(NoteFilter.ALL)
            heading.text ="Recent Notes"

            updateButtonSelection(
                btnAllNotes,
                R.color.all,
                btnFavourites,
                btnHidden,
                btnTrash
            )
        }

        btnFavourites.setOnClickListener {
            viewModel.setFilter(NoteFilter.FAVOURITES)
            adapter.updateFilter(NoteFilter.FAVOURITES)
            heading.text = "Favourite Notes"


            updateButtonSelection(
                btnFavourites,
                R.color.favourite,
                btnAllNotes,
                btnHidden,
                btnTrash
            )        }
        btnHidden.setOnClickListener {
            viewModel.setFilter(NoteFilter.HIDDEN)
            adapter.updateFilter(NoteFilter.HIDDEN)
            heading.text = "Hidden Notes"


            updateButtonSelection(
                btnHidden,
                R.color.hidden,
                btnFavourites,
                btnAllNotes,
                btnTrash
            )
        }
        btnTrash.setOnClickListener {
            viewModel.setFilter(NoteFilter.TRASH)
            adapter.updateFilter(NoteFilter.TRASH)
            heading.text = "Trashed Notes"


            updateButtonSelection(
                btnTrash,
                R.color.trash,
                btnFavourites,
                btnHidden,
                btnAllNotes
            )
        }




//        recyclerView.layoutManager = LinearLayoutManager(requireContext())
//        recyclerView.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)

        val gridLayoutManager = GridLayoutManager(requireContext(), 2)

        gridLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return when (position % 4) {
                    0, 1, -> 1
                    2,3 -> 2
                    else -> 2
                }
            }
        }
        recyclerView.layoutManager = gridLayoutManager

        recyclerView.addItemDecoration(
            GridSpacingItemDecoration(
                spanCount = 2,
                spacing = 24,
                includeEdge = false
            )
        )

        recyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED){
                viewModel.notes.collect{ notesList ->
                    adapter.submitList(notesList)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    companion object {
//        /**
//         * Use this factory method to create a new instance of
//         * this fragment using the provided parameters.
//         *
//         * @param param1 Parameter 1.
//         * @param param2 Parameter 2.
//         * @return A new instance of fragment HomeFragment.
//         */
//        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HomeFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
//        private const val ARG_NOTE_ID = "note_id"
//
//        fun newInstance(noteId: Int? = null): CreateFragment{
//            return CreateFragment().apply {
//                arguments = Bundle().apply {
//                    if (noteId != null) {
//                        putInt(ARG_NOTE_ID, noteId)
//                    }
//                }
//            }
//        }
    }
}