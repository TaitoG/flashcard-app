package com.expresspublishing.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.expresspublishing.app.data.FavoriteWord
import com.expresspublishing.app.viewmodel.DictionaryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryScreen(
    viewModel: DictionaryViewModel = viewModel()
) {
    val learningWords by viewModel.learningWords.collectAsStateWithLifecycle(initialValue = emptyList())
    val learnedWords by viewModel.learnedWords.collectAsStateWithLifecycle(initialValue = emptyList())
    
    var selectedTab by remember { mutableIntStateOf(0) }
    var showTraining by remember { mutableStateOf(false) }
    
    if (showTraining) {
        DictionaryTrainingScreen(
            trainingWords = learningWords.shuffled(),
            onDismiss = { showTraining = false },
            viewModel = viewModel
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Мой словарь") }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Изучаю (${learningWords.size})") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Выучил (${learnedWords.size})") }
                    )
                }
                
                when (selectedTab) {
                    0 -> {
                        if (learningWords.isEmpty()) {
                            EmptyState(
                                icon = Icons.Default.Book,
                                title = "Нет слов на изучении"
                            )
                        } else {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Button(
                                    onClick = { showTraining = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFF9800)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Запустить тренировку (${learningWords.size})",
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                                
                                WordList(
                                    words = learningWords,
                                    onToggleLearned = { viewModel.toggleLearnedStatus(it) },
                                    onDelete = { viewModel.deleteWord(it) }
                                )
                            }
                        }
                    }
                    
                    1 -> {
                        if (learnedWords.isEmpty()) {
                            EmptyState(
                                icon = Icons.Default.Star,
                                title = "Пока ничего не выучено"
                            )
                        } else {
                            WordList(
                                words = learnedWords,
                                onToggleLearned = { viewModel.toggleLearnedStatus(it) },
                                onDelete = { viewModel.deleteWord(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordList(
    words: List<FavoriteWord>,
    onToggleLearned: (FavoriteWord) -> Unit,
    onDelete: (FavoriteWord) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(
            items = words,
            key = { it.id }
        ) { word ->
            WordListItem(
                word = word,
                onToggleLearned = { onToggleLearned(word) },
                onDelete = { onDelete(word) }
            )
        }
    }
}

@Composable
private fun WordListItem(
    word: FavoriteWord,
    onToggleLearned: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = word.russian,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = word.english,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF2196F3)
                )
            }
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleLearned) {
                    Icon(
                        imageVector = if (word.isLearned) Icons.Default.Undo else Icons.Default.CheckCircle,
                        contentDescription = if (word.isLearned) "Вернуть в изучение" else "Пометить выученным",
                        tint = if (word.isLearned) Color(0xFFFF9800) else Color(0xFF4CAF50)
                    )
                }
                
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint = Color.Red
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
