package com.hangtimer.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hangtimer.ui.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailScreen(
    historyId: Long,
    onNavigateBack: () -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)
) {
    val historyFlow = remember(historyId) { viewModel.getHistoryById(historyId) }
    val history by historyFlow.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isEditingNotes by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("운동 상세") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "뒤로")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        history?.let { h ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                val dateFormat = remember { SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()) }
                val totalSeconds = h.totalDuration / 1000
                val minutes = totalSeconds / 60
                val seconds = totalSeconds % 60
                val formattedDuration = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

                // 기본 정보
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        DetailRow("날짜", dateFormat.format(Date(h.date)))
                        Divider()
                        DetailRow("프리셋", h.presetName)
                        Divider()

                        val gripText = if (h.gripDescription.isNotEmpty()) {
                            "${h.gripType.displayName} (${h.gripDescription})"
                        } else {
                            h.gripType.displayName
                        }
                        DetailRow("그립", gripText)
                        Divider()
                        DetailRow("총 운동 시간", formattedDuration)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 운동 설정
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            "운동 설정",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DetailRow("행 시간", "${h.hangTime}초")
                        Divider()
                        DetailRow("휴식 시간", "${h.restTime}초")
                        Divider()
                        DetailRow("반복", "${h.completedReps}/${h.reps} 회")
                        Divider()
                        DetailRow("세트", "${h.completedSets}/${h.sets} 세트")
                        Divider()
                        DetailRow("세트 간 휴식", "${h.setRestTime}초")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 추가 정보
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            "추가 정보",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DetailRow("에지 사이즈", if (h.edgeSize != null) "${h.edgeSize}mm" else "-")
                        Divider()
                        DetailRow("추가 무게", if (h.addedWeight != null) "${h.addedWeight}kg" else "-")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 메모
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            "메모",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (isEditingNotes) {
                            OutlinedTextField(
                                value = notesText,
                                onValueChange = { notesText = it },
                                placeholder = { Text("운동에 대한 메모를 입력하세요") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row {
                                TextButton(onClick = { isEditingNotes = false }) {
                                    Text("취소")
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Button(onClick = {
                                    viewModel.updateHistory(h.copy(notes = notesText))
                                    isEditingNotes = false
                                }) {
                                    Text("저장")
                                }
                            }
                        } else {
                            Text(
                                text = h.notes.ifEmpty { "메모 없음" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (h.notes.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
                                        else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = {
                                notesText = h.notes
                                isEditingNotes = true
                            }) {
                                Text(if (h.notes.isEmpty()) "메모 추가" else "메모 수정")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("기록 삭제")
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("기록 삭제") },
                    text = { Text("이 운동 기록을 삭제하시겠습니까?") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.deleteHistory(h)
                            showDeleteDialog = false
                            onNavigateBack()
                        }) { Text("삭제") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) { Text("취소") }
                    }
                )
            }
        }
    }
}

@Composable
private fun Divider() {
    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(2f)
        )
    }
}
