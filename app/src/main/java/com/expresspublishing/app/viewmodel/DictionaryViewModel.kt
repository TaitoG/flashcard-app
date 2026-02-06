package com.expresspublishing.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.expresspublishing.app.data.AppDatabase
import com.expresspublishing.app.data.FavoriteWord
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DictionaryViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val dao = database.favoriteWordDao()
    
    val allFavoriteWords: Flow<List<FavoriteWord>> = dao.getAllWords()
    val learningWords: Flow<List<FavoriteWord>> = dao.getLearningWords()
    val learnedWords: Flow<List<FavoriteWord>> = dao.getLearnedWords()
    
    fun toggleLearnedStatus(word: FavoriteWord) {
        viewModelScope.launch {
            val updatedWord = word.copy(isLearned = !word.isLearned)
            dao.update(updatedWord)
        }
    }
    
    fun deleteWord(word: FavoriteWord) {
        viewModelScope.launch {
            dao.delete(word)
        }
    }
    
    fun markAsLearned(word: FavoriteWord) {
        viewModelScope.launch {
            val updatedWord = word.copy(isLearned = true)
            dao.update(updatedWord)
        }
    }
}
