package com.example.notesapplication.fragments


import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.notesapplication.R
import com.example.notesapplication.database.NoteDataBase
import com.example.notesapplication.models.Note
import com.example.notesapplication.repositories.NoteRepository
import com.example.notesapplication.viewModel.NoteViewModel
import com.example.notesapplication.viewModel.NoteViewModelFactory
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.transition.MaterialElevationScale
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AddNotesFragment : Fragment() {
    private lateinit var etTitleNotes: EditText
    private lateinit var etNotes: EditText
    private lateinit var tvUpdatedTimeDate: TextView
    private lateinit var noteViewModel: NoteViewModel
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var runnable: Runnable? = null
    private var noteId: Int? = null
    private var isInitialLoad = true
    private var lastSavedTitle: String = ""
    private var lastSavedContent: String = ""
    private var createdTime: Long? = null

    private lateinit var floatingActionButtonSizeColor: FloatingActionButton
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        exitTransition = MaterialElevationScale(false).apply {
            duration = 350
        }
        enterTransition = MaterialElevationScale(true).apply {
            duration = 350
        }

        return inflater.inflate(R.layout.add_notes_fragment, container, false)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etTitleNotes = view.findViewById(R.id.etTitle)
        etNotes = view.findViewById(R.id.etNote)

        tvUpdatedTimeDate = view.findViewById(R.id.tv_updated_date_time)

        floatingActionButtonSizeColor = view.findViewById(R.id.fab_options)

        val dao = NoteDataBase.getDatabase(requireContext()).getNoteDao()
        val repository = NoteRepository(
            dao,
            FirebaseFirestore.getInstance(),
            FirebaseAuth.getInstance()
        )
        val factory = NoteViewModelFactory(repository)

        noteViewModel = ViewModelProvider(requireActivity(), factory)[NoteViewModel::class.java]



        arguments?.let { bundle ->

            val receivedNoteId = bundle.getInt("noteId")
            noteId = if (receivedNoteId != 0) receivedNoteId else null

            etTitleNotes.setText(bundle.getString("noteTitle"))
            etNotes.setText(bundle.getString("noteContent"))

            val time = bundle.getLong("noteCreatedAt", -1L)
            if (time != -1L) {
                createdTime = time

                tvUpdatedTimeDate.text = "Created at: ${formatDate(time)}"

            }

            if (receivedNoteId != 0) {
                etTitleNotes.setSelection(etTitleNotes.text.length)
                etNotes.setSelection(etNotes.text.length)
            }
        }
        etNotes.requestFocus()

        isInitialLoad = false

        autoSaveNote(etTitleNotes, etNotes)

        floatingActionButtonSizeColor.setOnClickListener {
            showBottomSheetNotesStyleDialog()
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        runnable?.let { handler.removeCallbacks(it) }
    }

    private fun autoSaveNote(etTitle: EditText, etContent: EditText) {

        val textWatcher = object : TextWatcher {

            override fun afterTextChanged(s: Editable?) {

                runnable?.let {
                    handler.removeCallbacks(it)
                }

                runnable = Runnable {

                    if (isInitialLoad) return@Runnable

                    val title = etTitle.text.toString()
                    val content = etContent.text.toString()

                    if (title.isEmpty() && content.isEmpty()) return@Runnable

                    if (title == lastSavedTitle && content == lastSavedContent) return@Runnable

                    val currentTime = System.currentTimeMillis()

                    requireActivity().runOnUiThread{
                        tvUpdatedTimeDate.text = "Last Edited at: ${formatDate(currentTime)}"
                    }

                    if (createdTime == null) {
                        createdTime = currentTime
                    }

                    val note = if(noteId != null) {
                        Note(
                            id = noteId!!,
                            title = title,
                            content = content,
                            createdAt = createdTime!!,
                            updatedAt = currentTime
                        )
                    } else {
                        Note(
                            title = title,
                            content = content,
                            createdAt = createdTime!!,
                            updatedAt = currentTime
                        )
                    }
                    viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                        val savedId = noteViewModel.saveNote(note)

                        if(noteId == null) {
                            noteId = savedId.toInt()
                        }
                    }
                    lastSavedTitle = title
                    lastSavedContent = content

                }
                runnable?.let { handler.postDelayed(it, 500) }


            }

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {

            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {

            }

        }
        etTitle.addTextChangedListener(textWatcher)
        etContent.addTextChangedListener(textWatcher)
    }

    private fun formatDate(time: Long): String {
        val sdf = java.text.SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            java.util.Locale.getDefault()
        )
        return sdf.format(java.util.Date(time))
    }

    private fun showBottomSheetNotesStyleDialog(){
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.bottom_sheet_layout_notes,requireView() as ViewGroup, false)

        bottomSheetDialog.setContentView(view)
        bottomSheetDialog.show()
    }
}