package com.expresspublishing.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.expresspublishing.app.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class LearningViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val dao = database.favoriteWordDao()
    
    private val _flatWords = MutableStateFlow<List<FlatWord>>(emptyList())
    val flatWords: StateFlow<List<FlatWord>> = _flatWords.asStateFlow()

    private val _currentWord = MutableStateFlow<FlatWord?>(null)
    val currentWord: StateFlow<FlatWord?> = _currentWord.asStateFlow()
    
    private val _isShowingAnswer = MutableStateFlow(false)
    val isShowingAnswer: StateFlow<Boolean> = _isShowingAnswer.asStateFlow()
    
    private val _isRussianToEnglish = MutableStateFlow(false)
    val isRussianToEnglish: StateFlow<Boolean> = _isRussianToEnglish.asStateFlow()
    
    val favoriteWords: Flow<List<FavoriteWord>> = dao.getAllWords()
    val learningCount: Flow<Int> = dao.getLearningCount()
    val learnedCount: Flow<Int> = dao.getLearnedCount()
    
    val availableWords: StateFlow<List<FlatWord>> = combine(
        _flatWords,
        favoriteWords
    ) { flat, favorites ->
        flat.filter { word ->
            favorites.none { it.id == word.id }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    
    val remainingCount: StateFlow<Int> = availableWords.map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    init {
        loadWordsFromJson()

        viewModelScope.launch {
            availableWords
                .filter { it.isNotEmpty() }
                .take(1)
                .collect {
                    if (_currentWord.value == null) {
                        nextRandomWord()
                    }
                }
        }
    }
    
    private fun loadWordsFromJson() {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                
                val jsonString = context.assets.open("words.json")
                    .bufferedReader()
                    .use { it.readText() }
                
                println("JSON loaded, length: ${jsonString.length}")
                
                val json = Json { 
                    ignoreUnknownKeys = true
                    isLenient = true
                }
                val units = json.decodeFromString<List<UnitData>>(jsonString)
                
                println("Parsed ${units.size} units")
                
                val flattened = units.flatMap { unit ->
                    unit.words.map { word ->
                        FlatWord(
                            id = word.id,
                            russian = word.russian,
                            english = word.english,
                            unitId = unit.id
                        )
                    }
                }
                
                println("Total words: ${flattened.size}")
                
                _flatWords.value = flattened
                // nextRandomWord() will be called automatically by the observer
            } catch (e: Exception) {
                println("ERROR loading words: ${e.message}")
                e.printStackTrace()
                
                // Load sample data as fallback
                loadSampleWords()
            }
        }
    }
    
    private fun loadSampleWords() {
        val sampleWords = listOf(
            FlatWord(1, "привет", "hello", 1),
            FlatWord(2, "мир", "world", 1),
            FlatWord(3, "кот", "cat", 1),
            FlatWord(4, "собака", "dog", 1),
            FlatWord(5, "дом", "house", 1)
        )
        _flatWords.value = sampleWords
        println("Loaded ${sampleWords.size} sample words as fallback")
    }

    fun addToFavorites(asLearned: Boolean) {
        viewModelScope.launch {
            val current = _currentWord.value ?: return@launch

            dao.insert(
                FavoriteWord(
                    id = current.id,
                    russian = current.russian,
                    english = current.english,
                    isLearned = asLearned
                )
            )

            _isShowingAnswer.value = false

            // После добавления в избранное сразу берём следующее случайное
            nextRandomWord()
        }
    }

    fun nextRandomWord() {
        _isShowingAnswer.value = false

        val available = availableWords.value
        if (available.isEmpty()) {
            _currentWord.value = null
            return
        }

        // Берём случайное слово из актуального списка
        val randomWord = available.random()   // или available.shuffled().first()

        _currentWord.value = randomWord
        _isRussianToEnglish.value = kotlin.random.Random.nextBoolean()
    }
    
    fun toggleAnswer() {
        _isShowingAnswer.value = !_isShowingAnswer.value
    }
}
