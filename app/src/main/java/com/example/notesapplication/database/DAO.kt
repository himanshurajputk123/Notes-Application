package com.example.notesapplication.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.notesapplication.models.Note

@Dao
interface NoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addNote(note: Note): Long

    @Query("DELETE FROM notes")
    suspend fun clearAllNotes()

    @Query("SELECT * FROM notes WHERE isArchived = 0 AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getAllNotes(): LiveData<List<Note>>

    @Query(
        """
    SELECT * FROM notes 
    WHERE (title LIKE '%' || :query || '%' 
    OR content LIKE '%' || :query || '%' )
    AND isDeleted = 0
    AND isArchived = 0
    ORDER BY updatedAt DESC
"""
    )
    fun searchNotes(query: String): LiveData<List<Note>>

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("SELECT * FROM notes WHERE isArchived = 1 AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getArchivedNotes(): LiveData<List<Note>>

    @Query("UPDATE notes SET isArchived = 1 WHERE id = :id")
    suspend fun archiveNote(id: Int)

    @Query("UPDATE notes SET isArchived = 0 WHERE id = :id")
    suspend fun unarchiveNote(id: Int)

    @Query("UPDATE notes SET isDeleted = 1 WHERE id = :id")
    suspend fun moveToBin(id: Int)

    @Query("UPDATE notes SET isDeleted = 0 WHERE id = :id")
    suspend fun restoreFromBin(id: Int)

    @Query("""
    SELECT * FROM notes 
    WHERE isDeleted = 1
    ORDER BY updatedAt DESC
""")
    fun getDeletedNotes(): LiveData<List<Note>>


    @Query("SELECT * FROM notes WHERE isArchived = 0 AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getNotesNewest(): LiveData<List<Note>>

    @Query("SELECT * FROM notes WHERE isArchived = 0 AND isDeleted = 0 ORDER BY updatedAt ASC")
    fun getNotesOldest(): LiveData<List<Note>>

    @Query("SELECT * FROM notes WHERE isArchived = 0 AND isDeleted = 0 ORDER BY title ASC")
    fun getNotesAToZ(): LiveData<List<Note>>

    @Query("SELECT * FROM notes WHERE isArchived = 0 AND isDeleted = 0 ORDER BY title DESC")
    fun getNotesZToA(): LiveData<List<Note>>
}