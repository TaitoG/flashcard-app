package com.expresspublishing.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expresspublishing.app.data.Word
import com.expresspublishing.app.utils.SpeechManager

@Composable
fun CardView(
    word: Word,
    showAnswer: Boolean,
    isRuToEn: Boolean,
    onCardClick: () -> Unit
) {
    val context = LocalContext.current
    val speechManager = SpeechManager.getInstance(context)
    
    val isCurrentlyRussian = if (isRuToEn) !showAnswer else showAnswer
    val currentText = if (isCurrentlyRussian) word.russian else word.english
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp)
            .padding(horizontal = 30.dp)
            .clickable { onCardClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (showAnswer) 
                Color(0xFF4CAF50).copy(alpha = 0.1f) 
            else 
                Color(0xFF2196F3).copy(alpha = 0.05f)
        ),
        border = BorderStroke(
            width = 2.dp,
            color = if (showAnswer) Color(0xFF4CAF50) else Color(0xFF2196F3)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = Color.Gray.copy(alpha = 0.1f),
                shape = RoundedCornerShape(5.dp)
            ) {
                Text(
                    text = if (isRuToEn) "RU ➔ EN" else "EN ➔ RU",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(25.dp))
            
            Text(
                text = currentText,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(25.dp))
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        val lang = if (isCurrentlyRussian) "ru-RU" else "en-US"
                        speechManager.speak(currentText, lang)
                    },
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Speak",
                        tint = if (isCurrentlyRussian) Color(0xFF2196F3) else Color(0xFFFF9800),
                        modifier = Modifier.size(50.dp)
                    )
                }
                
                Text(
                    text = "Послушать",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isCurrentlyRussian) Color(0xFF2196F3) else Color(0xFFFF9800)
                )
            }
        }
    }
}
