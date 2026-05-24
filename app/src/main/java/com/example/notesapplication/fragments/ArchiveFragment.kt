package com.example.notesapplication.fragments

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.notesapplication.R
import com.example.notesapplication.adaptor.NotesAdapter
import com.example.notesapplication.database.NoteDataBase
import com.example.notesapplication.repositories.NoteRepository
import com.example.notesapplication.viewModel.NoteViewModel
import com.example.notesapplication.viewModel.NoteViewModelFactory
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ArchiveFragment : Fragment() {
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var adapter: NotesAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyLayout: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.archive_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.rvArchiveNotes)
        emptyLayout = view.findViewById(R.id.emptyLayout)


        adapter = NotesAdapter(emptyList()) { note ->
            val bundle = Bundle().apply {
                putParcelable("note", note)
            }

            findNavController().navigate(
                R.id.action_archiveFragment_to_addNotesFragment,
                bundle
            )
        }


        recyclerView.adapter = adapter
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)


        val dao = NoteDataBase.getDatabase(requireContext()).getNoteDao()
        val repository =
            NoteRepository(dao, FirebaseFirestore.getInstance(), FirebaseAuth.getInstance())

        noteViewModel = ViewModelProvider(
            requireActivity(),
            NoteViewModelFactory(repository)
        )[NoteViewModel::class.java]


        noteViewModel.archivedNotes.observe(viewLifecycleOwner) { list ->

            adapter.notesList = list
            adapter.notifyDataSetChanged()

            if (list.isEmpty()) {
                recyclerView.visibility = View.GONE
                emptyLayout.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyLayout.visibility = View.GONE
            }

        }

        // handling the unarchive option inside archived Fragment

        val itemTouchHelper = ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

                val position = viewHolder.adapterPosition
                val note = adapter.notesList[position]

                when (direction) {

                    ItemTouchHelper.LEFT -> {
                        noteViewModel.unArchiveNote(note.id)
                        Snackbar.make(requireView(), "Unarchived", Snackbar.LENGTH_SHORT)
                            .show()
                    }

                    ItemTouchHelper.RIGHT -> {
                        noteViewModel.moveToBin(note.id)

                        Snackbar.make(requireView(), "Moved to bin", Snackbar.LENGTH_LONG)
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

                    icon = ContextCompat.getDrawable(requireContext(), R.drawable.unarchive)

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
        itemTouchHelper.attachToRecyclerView(recyclerView)

    }
}