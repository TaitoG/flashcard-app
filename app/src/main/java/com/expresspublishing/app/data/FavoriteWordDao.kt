package com.expresspublishing.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteWordDao {
    @Query("SELECT * FROM favorite_words ORDER BY dateAdded DESC")
    fun getAllWords(): Flow<List<FavoriteWord>>
    
    @Query("SELECT * FROM favorite_words WHERE isLearned = 0 ORDER BY dateAdded DESC")
    fun getLearningWords(): Flow<List<FavoriteWord>>
    
    @Query("SELECT * FROM favorite_words WHERE isLearned = 1 ORDER BY dateAdded DESC")
    fun getLearnedWords(): Flow<List<FavoriteWord>>
    
    @Query("SELECT COUNT(*) FROM favorite_words WHERE isLearned = 0")
    fun getLearningCount(): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM favorite_words WHERE isLearned = 1")
    fun getLearnedCount(): Flow<Int>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(word: FavoriteWord)
    
    @Update
    suspend fun update(word: FavoriteWord)
    
    @Delete
    suspend fun delete(word: FavoriteWord)
    
    @Query("SELECT * FROM favorite_words WHERE id = :wordId")
    suspend fun getWordById(wordId: Int): FavoriteWord?
}
