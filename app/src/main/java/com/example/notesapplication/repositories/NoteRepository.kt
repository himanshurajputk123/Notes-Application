package com.example.notesapplication.repositories

import androidx.lifecycle.LiveData
import com.example.notesapplication.database.NoteDao
import com.example.notesapplication.models.Note
import com.example.notesapplication.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NoteRepository(
    private val dao: NoteDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    val allNotes: LiveData<List<Note>> = dao.getAllNotes()

    suspend fun saveNote(note: Note): Long {
        val id = dao.addNote(note)

        val updatedNote = note.copy(id = id.toInt())

        val userId = auth.currentUser?.uid ?: return id

        firestore.collection("users")
            .document(userId)
            .collection("notes")
            .document(updatedNote.id.toString())
            .set(updatedNote)

        return id
    }

    suspend fun deleteNote(note: Note) {
        dao.deleteNote(note)

        val userId = auth.currentUser?.uid ?: return

        firestore.collection("users").document(userId).collection("notes")
            .document(note.id.toString())
            .delete()

    }

    fun syncNotesFromFirestore() {
        val userId = auth.currentUser?.uid ?: return

        firestore.collection("users")
            .document(userId)
            .collection("notes")
            .addSnapshotListener { snapshot, _ ->

                snapshot ?: return@addSnapshotListener

                CoroutineScope(Dispatchers.IO).launch {

                    val notesList = snapshot.documents.mapNotNull {
                        it.toObject(Note::class.java)
                    }

                    dao.clearAllNotes()
                    notesList.forEach { note ->
                        dao.addNote(note)
                    }
                }
            }
    }

    fun searchNotes(query: String): LiveData<List<Note>> {
        return dao.searchNotes(query)
    }

    fun getUserDetails(onResult: (User?) -> Unit) {
        val userId = auth.currentUser?.uid ?: return

        firestore.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { documentSnapshot ->
                val user = documentSnapshot.toObject(User::class.java)
                onResult(user)
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    suspend fun clearLocalNotes() {
        dao.clearAllNotes()
    }

    val archiveNotes = dao.getArchivedNotes()

    suspend fun archiveNote(id: Int) {
        dao.archiveNote(id)
    }

    suspend fun unArchiveNote(id: Int){
        dao.unarchiveNote(id)
    }

    suspend fun moveToBin(id: Int){
        dao.moveToBin(id)
    }

    suspend fun restoreFromBin(id: Int){
        dao.restoreFromBin(id)
    }

    val deletedNotes = dao.getDeletedNotes()


    fun getNotesNewest(): LiveData<List<Note>> {
        return dao.getNotesNewest()
    }

    fun getNotesOldest(): LiveData<List<Note>> {
        return dao.getNotesOldest()
    }

    fun getNotesAToZ(): LiveData<List<Note>> {
        return dao.getNotesAToZ()
    }

    fun getNotesZToA(): LiveData<List<Note>> {
        return dao.getNotesZToA()
    }

}