package com.expresspublishing.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

// Room Entity for favorite words
@Entity(tableName = "favorite_words")
data class FavoriteWord(
    @PrimaryKey
    val id: Int,
    val russian: String,
    val english: String,
    val dateAdded: Long = System.currentTimeMillis(),
    val isLearned: Boolean = false
)

// JSON data structures
@Serializable
data class UnitData(
    val id: Int,
    val name: String,
    val words: List<Word>
)

@Serializable
data class Word(
    val id: Int,
    val russian: String,
    val english: String
)

// Flat word structure for displaying
data class FlatWord(
    val id: Int,
    val russian: String,
    val english: String,
    val unitId: Int
)
