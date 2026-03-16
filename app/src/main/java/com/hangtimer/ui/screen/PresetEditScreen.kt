package com.hangtimer.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hangtimer.data.model.GripType
import com.hangtimer.data.model.WorkoutPreset
import com.hangtimer.ui.viewmodel.PresetViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetEditScreen(
    presetId: Long,
    onNavigateBack: () -> Unit,
    viewModel: PresetViewModel = viewModel(factory = PresetViewModel.Factory)
) {
    val editingPreset by viewModel.editingPreset.collectAsState()
    val isEditMode = presetId > 0L
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var gripType by remember { mutableStateOf(GripType.HALF_CRIMP) }
    var gripDescription by remember { mutableStateOf("") }
    var hangTime by remember { mutableStateOf("7") }
    var restTime by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("6") }
    var sets by remember { mutableStateOf("3") }
    var setRestTime by remember { mutableStateOf("120") }
    var prepareTime by remember { mutableStateOf("10") }
    var edgeSize by remember { mutableStateOf("") }
    var addedWeight by remember { mutableStateOf("") }
    var gripDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(presetId) {
        if (isEditMode) viewModel.loadPreset(presetId)
    }

    LaunchedEffect(editingPreset) {
        editingPreset?.let { preset ->
            name = preset.name
            gripType = preset.gripType
            gripDescription = preset.gripDescription
            hangTime = preset.hangTime.toString()
            restTime = preset.restTime.toString()
            reps = preset.reps.toString()
            sets = preset.sets.toString()
            setRestTime = preset.setRestTime.toString()
            prepareTime = preset.prepareTime.toString()
            edgeSize = preset.edgeSize?.toString() ?: ""
            addedWeight = preset.addedWeight?.toString() ?: ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "프리셋 수정" else "프리셋 추가") },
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
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("프리셋 이름") },
                placeholder = { Text("예: 기본 행보드 루틴") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Grip type selector
            ExposedDropdownMenuBox(
                expanded = gripDropdownExpanded,
                onExpandedChange = { gripDropdownExpanded = !gripDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = gripType.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("그립 타입") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = gripDropdownExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = gripDropdownExpanded,
                    onDismissRequest = { gripDropdownExpanded = false }
                ) {
                    GripType.entries.forEach { type ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(type.displayName, style = MaterialTheme.typography.bodyLarge)
                                    Text(type.description, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            onClick = { gripType = type; gripDropdownExpanded = false }
                        )
                    }
                }
            }

            if (gripType == GripType.CUSTOM) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = gripDescription, onValueChange = { gripDescription = it },
                    label = { Text("그립 설명") },
                    placeholder = { Text("커스텀 그립에 대한 설명을 입력하세요") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("타이머 설정", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))

            NumberField("행 시간 (초)", hangTime) { hangTime = it }
            Spacer(modifier = Modifier.height(12.dp))
            NumberField("휴식 시간 (초)", restTime) { restTime = it }
            Spacer(modifier = Modifier.height(12.dp))
            NumberField("반복 횟수 (회)", reps) { reps = it }
            Spacer(modifier = Modifier.height(12.dp))
            NumberField("세트 수 (세트)", sets) { sets = it }
            Spacer(modifier = Modifier.height(12.dp))
            NumberField("세트 간 휴식 (초)", setRestTime) { setRestTime = it }
            Spacer(modifier = Modifier.height(12.dp))
            NumberField("준비 시간 (초)", prepareTime) { prepareTime = it }

            Spacer(modifier = Modifier.height(24.dp))
            Text("추가 정보 (선택)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))

            NumberField("에지 사이즈 (mm)", edgeSize) { edgeSize = it }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = addedWeight,
                onValueChange = { newValue -> addedWeight = newValue.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("추가 무게 (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (name.isBlank()) {
                        scope.launch { snackbarHostState.showSnackbar("프리셋 이름을 입력하세요") }
                        return@Button
                    }
                    val h = hangTime.toIntOrNull(); val r = restTime.toIntOrNull()
                    val rp = reps.toIntOrNull(); val s = sets.toIntOrNull()
                    val sr = setRestTime.toIntOrNull(); val p = prepareTime.toIntOrNull()
                    if (h == null || h <= 0 || r == null || r <= 0 || rp == null || rp <= 0 ||
                        s == null || s <= 0 || sr == null || sr <= 0 || p == null || p <= 0) {
                        scope.launch { snackbarHostState.showSnackbar("모든 시간과 횟수는 0보다 커야 합니다") }
                        return@Button
                    }
                    val preset = WorkoutPreset(
                        id = if (isEditMode) presetId else 0L,
                        name = name.trim(), gripType = gripType,
                        gripDescription = if (gripType == GripType.CUSTOM) gripDescription.trim() else gripType.description,
                        hangTime = h, restTime = r, reps = rp, sets = s,
                        setRestTime = sr, prepareTime = p,
                        edgeSize = edgeSize.toIntOrNull(), addedWeight = addedWeight.toFloatOrNull(),
                        createdAt = editingPreset?.createdAt ?: System.currentTimeMillis()
                    )
                    viewModel.savePreset(preset)
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditMode) "수정 완료" else "저장", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter { c -> c.isDigit() }) },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
