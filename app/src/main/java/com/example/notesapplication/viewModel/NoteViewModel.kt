package com.example.notesapplication.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapplication.models.Note
import com.example.notesapplication.models.User
import com.example.notesapplication.repositories.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    val notes: LiveData<List<Note>> = repository.allNotes

    init{
        repository.syncNotesFromFirestore()
    }

    suspend fun saveNote(note: Note): Long{
            return repository.saveNote(note)
    }

    fun searchNotes(query: String): LiveData<List<Note>> {
        return repository.searchNotes(query)
    }
    fun getUserDetails(onResult: (User?) -> Unit) {
        repository.getUserDetails(onResult)
    }
    fun clearAllNotes(){
        viewModelScope.launch {
            repository.clearLocalNotes()
        }
    }
    val archivedNotes = repository.archiveNotes

    fun archiveNotes(id: Int) = viewModelScope.launch {
        repository.archiveNote(id)
    }
    fun unArchiveNote(id: Int) = viewModelScope.launch {
        repository.unArchiveNote(id)
    }

    fun moveToBin(id: Int) = viewModelScope.launch {
        repository.moveToBin(id)
    }

    fun restoreFromBin(id: Int) = viewModelScope.launch {
        repository.restoreFromBin(id)
    }

    val deletedNotes = repository.deletedNotes
    fun deleteNote(note: Note) = viewModelScope.launch {
        repository.deleteNote(note)
    }


    private val sortType = MutableLiveData("NEW")

    val sortedNotes = sortType.switchMap { type ->
        when (type) {
            "NEW" -> repository.getNotesNewest()
            "OLD" -> repository.getNotesOldest()
            "A-Z" -> repository.getNotesAToZ()
            "Z-A" -> repository.getNotesZToA()
            else -> repository.getNotesNewest()
        }
    }

    fun setSortType(type: String) {
        sortType.value = type
    }
}