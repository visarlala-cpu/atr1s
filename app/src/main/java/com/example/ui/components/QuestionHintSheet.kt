package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.SmartTutorRepository
import com.example.audio.rememberTextToSpeechHelper
import kotlinx.coroutines.CancellationException

private sealed interface HintUiState {
    data object Loading : HintUiState
    data class Streaming(val text: String) : HintUiState
    data class Success(val text: String) : HintUiState
    data class Error(val message: String) : HintUiState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionHintSheet(
    subjectName: String,
    questionText: String,
    options: List<String>,
    wrongChoiceText: String?,
    correctAnswerText: String,
    tutorRepository: SmartTutorRepository,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val tts = rememberTextToSpeechHelper()
    var state by remember { mutableStateOf<HintUiState>(HintUiState.Loading) }
    var retryCounter by remember { mutableIntStateOf(0) }

    LaunchedEffect(questionText, wrongChoiceText, retryCounter) {
        state = HintUiState.Loading
        try {
            val fullText = tutorRepository.streamQuestionHint(
                subjectName = subjectName,
                questionText = questionText,
                options = options,
                wrongChoiceText = wrongChoiceText,
                correctAnswerText = correctAnswerText,
                onPartialUpdate = { partial ->
                    state = HintUiState.Streaming(partial)
                }
            )
            state = HintUiState.Success(fullText)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            state = HintUiState.Error(
                e.localizedMessage ?: "Nuk u lidh dot me Ndihmësin e zgjuar. Kontrollo internetin."
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            tts.stop()
            onDismiss()
        },
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "🤖 Ndihmësi i Mësimit",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                val speakable = when (val s = state) {
                    is HintUiState.Success -> s.text
                    is HintUiState.Streaming -> s.text
                    else -> null
                }
                if (!speakable.isNullOrBlank()) {
                    IconButton(
                        onClick = { tts.speakOrStop(speakable) },
                        modifier = Modifier.testTag("hint_tts_button")
                    ) {
                        Icon(
                            imageVector = if (tts.isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Dëgjo shpjegimin"
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = questionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }

            when (val current = state) {
                is HintUiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Po mendoj shpjegimin hap pas hapi...")
                    }
                }

                is HintUiState.Streaming, is HintUiState.Success -> {
                    val bodyText = if (current is HintUiState.Streaming) current.text else (current as HintUiState.Success).text
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = bodyText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                is HintUiState.Error -> {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = current.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            OutlinedButton(
                                onClick = { retryCounter++ },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Provo përsëri")
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    tts.stop()
                    onDismiss()
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("hint_sheet_close_button")
            ) {
                Text("E kuptova!")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
