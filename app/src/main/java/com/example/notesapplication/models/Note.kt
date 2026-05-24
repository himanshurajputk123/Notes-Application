package com.example.notesapplication.models

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,
    var title: String = "",
    var content: String = "",
    var createdAt: Long = 0L,
    var updatedAt: Long = 0L,
    var isArchived: Boolean = false,
    var isDeleted: Boolean = false
) : Parcelable