package com.example.notesapplication.fragments

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.notesapplication.models.Note
import com.example.notesapplication.R
import com.example.notesapplication.adaptor.NotesAdapter
import com.example.notesapplication.database.NoteDataBase
import com.example.notesapplication.repositories.NoteRepository
import com.example.notesapplication.viewModel.NoteViewModel
import com.example.notesapplication.viewModel.NoteViewModelFactory
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class NotesFragment : Fragment() {
    private lateinit var etSearchNotes: EditText
    private lateinit var notesRecyclerView: RecyclerView
    private lateinit var searchIcon: ImageView
    private lateinit var btnAddNote: ExtendedFloatingActionButton
    private lateinit var emptyStateLayout: View
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var notesAdapter: NotesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.notes_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etSearchNotes = view.findViewById(R.id.et_search_notes)
        notesRecyclerView = view.findViewById(R.id.notesRecyclerView)
        searchIcon = view.findViewById(R.id.iv_search)
        btnAddNote = view.findViewById(R.id.floating_action_button)

        emptyStateLayout = view.findViewById(R.id.empty_state_layout)

        val dao = NoteDataBase.getDatabase(requireContext()).getNoteDao()
        val repository =
            NoteRepository(dao, FirebaseFirestore.getInstance(), FirebaseAuth.getInstance())
        val repoFactory = NoteViewModelFactory(repository)

        noteViewModel = ViewModelProvider(this, repoFactory)[NoteViewModel::class.java]


        notesAdapter = NotesAdapter(emptyList()) { note ->
            openNote(note)
        }

        notesRecyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        notesRecyclerView.adapter = notesAdapter

        noteViewModel.sortedNotes.observe(viewLifecycleOwner) { notes ->
            notesAdapter.updateList(notes)
            updateEmptyStateVisibility(notes)
        }

        searchIcon.setOnClickListener {
            val notesTitle = etSearchNotes.text.toString()

            if (notesTitle.isEmpty()) {
                noteViewModel.notes.observe(viewLifecycleOwner) { notes ->
                    notesAdapter.updateList(notes)
                    updateEmptyStateVisibility(notes)
                }
            } else {
                noteViewModel.searchNotes(notesTitle).observe(viewLifecycleOwner) { notes ->
                    notesAdapter.updateList(notes)
                    updateEmptyStateVisibility(notes)
                }
            }
        }

        btnAddNote.setOnClickListener {
            findNavController().navigate(R.id.action_notesFragment_to_addNotesFragment)
        }

        // archive notes and Bin functionality
        val itemTouchHelper = ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

                val position = viewHolder.adapterPosition
                val note = notesAdapter.notesList[position]
                when (direction) {
                    ItemTouchHelper.LEFT -> {
                        noteViewModel.archiveNotes(note.id)

                        Snackbar.make(requireView(), "Archived", Snackbar.LENGTH_LONG)
                            .setAction("UNDO") {
                                noteViewModel.unArchiveNote(note.id)
                            }.show()
                    }

                    ItemTouchHelper.RIGHT -> {
                        noteViewModel.moveToBin(note.id)

                        Snackbar.make(requireView(), "Moved to Bin", Snackbar.LENGTH_LONG)
                            .setAction("UNDO") {

                                noteViewModel.restoreFromBin(note.id)

                            }.show()
                    }
                }

            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                val paint = Paint()

                val iconSize = (48 * resources.displayMetrics.density).toInt()
                val iconMargin = (itemView.height - iconSize) / 2

                val icon: Drawable?

                if (dX > 0) {
                    paint.color = Color.RED

                    c.drawRect(
                        itemView.left.toFloat(),
                        itemView.top.toFloat(),
                        itemView.left + dX,
                        itemView.bottom.toFloat(),
                        paint
                    )

                    icon = ContextCompat.getDrawable(requireContext(), R.drawable.bin_icon)

                    icon?.setBounds(
                        itemView.left + iconMargin,
                        itemView.top + iconMargin,
                        itemView.left + iconMargin + iconSize,
                        itemView.top + iconMargin + iconSize
                    )

                } else {
                    paint.color = Color.GREEN

                    c.drawRect(
                        itemView.right + dX,
                        itemView.top.toFloat(),
                        itemView.right.toFloat(),
                        itemView.bottom.toFloat(),
                        paint
                    )

                    icon = ContextCompat.getDrawable(requireContext(), R.drawable.archive_icon)

                    icon?.setBounds(
                        itemView.right - iconMargin - iconSize,
                        itemView.top + iconMargin,
                        itemView.right - iconMargin,
                        itemView.top + iconMargin + iconSize
                    )
                }

                icon?.draw(c)

                super.onChildDraw(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
            }
        })
        itemTouchHelper.attachToRecyclerView(notesRecyclerView)

    }

    private fun updateEmptyStateVisibility(notes: List<Note>) {
        if (notes.isEmpty()) {
            emptyStateLayout.visibility = View.VISIBLE
            notesRecyclerView.visibility = View.GONE
        } else {
            emptyStateLayout.visibility = View.GONE
            notesRecyclerView.visibility = View.VISIBLE
        }
    }

    private fun openNote(note: Note) {
        val bundle = Bundle().apply {
            putInt("noteId", note.id)
            putString("noteTitle", note.title)
            putString("noteContent", note.content)
            putLong("noteCreatedAt", note.createdAt)
            putLong("noteUpdatedAt", note.updatedAt)
        }
        findNavController().navigate(
            R.id.action_notesFragment_to_addNotesFragment,
            bundle
        )

    }

    fun applySort(type: String) {
        noteViewModel.setSortType(type)
    }

    fun showProfileBottomSheet() {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.bottom_sheet_layout,  requireView() as ViewGroup, false)

        val name = view.findViewById<TextView>(R.id.tv_user_name)
        val email = view.findViewById<TextView>(R.id.tv_user_email)

        val user = FirebaseAuth.getInstance().currentUser

        name.text = user?.displayName ?: "User"
        email.text = user?.email ?: "No Email"

        bottomSheetDialog.setContentView(view)
        bottomSheetDialog.show()

    }

}