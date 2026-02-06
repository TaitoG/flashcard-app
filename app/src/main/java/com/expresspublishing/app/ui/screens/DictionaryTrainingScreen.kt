package com.expresspublishing.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expresspublishing.app.data.FavoriteWord
import com.expresspublishing.app.data.Word
import com.expresspublishing.app.ui.components.CardView
import com.expresspublishing.app.viewmodel.DictionaryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryTrainingScreen(
    trainingWords: List<FavoriteWord>,
    onDismiss: () -> Unit,
    viewModel: DictionaryViewModel
) {
    var currentWords by remember { mutableStateOf(trainingWords) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var isShowingAnswer by remember { mutableStateOf(false) }
    var isRussianToEnglish by remember { mutableStateOf(kotlin.random.Random.nextBoolean()) }
    
    LaunchedEffect(currentWords.isEmpty()) {
        if (currentWords.isEmpty()) {
            onDismiss()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (currentWords.isNotEmpty()) {
                        Text("${currentIndex + 1} из ${currentWords.size}")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Закрыть",
                            tint = Color.Red
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (currentWords.isNotEmpty() && currentIndex in currentWords.indices) {
            val currentWord = currentWords[currentIndex]
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.weight(1f))
                
                CardView(
                    word = Word(
                        id = currentWord.id,
                        russian = currentWord.russian,
                        english = currentWord.english
                    ),
                    showAnswer = isShowingAnswer,
                    isRuToEn = isRussianToEnglish,
                    onCardClick = { isShowingAnswer = !isShowingAnswer }
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.markAsLearned(currentWord)
                            currentWords = currentWords.toMutableList().apply {
                                removeAt(currentIndex)
                            }
                            if (currentWords.isEmpty()) {
                                onDismiss()
                            } else {
                                if (currentIndex >= currentWords.size) {
                                    currentIndex = 0
                                }
                                isShowingAnswer = false
                                isRussianToEnglish = kotlin.random.Random.nextBoolean()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Выучено",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    
                    Button(
                        onClick = {
                            isShowingAnswer = false
                            isRussianToEnglish = kotlin.random.Random.nextBoolean()
                            currentIndex = (currentIndex + 1) % currentWords.size
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF9800)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "Следующее слово",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
