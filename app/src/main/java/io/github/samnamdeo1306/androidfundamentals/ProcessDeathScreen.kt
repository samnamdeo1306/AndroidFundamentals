package io.github.samnamdeo1306.androidfundamentals

import android.os.Process
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Keeps the count in memory only, so it lives as long as this ViewModel object. */
class PlainCounterViewModel : ViewModel() {
    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count.asStateFlow()

    fun increment() = _count.update { it + 1 }
}

/** Keeps the count in [SavedStateHandle], which is written to the activity's saved state when it stops. */
class SavedCounterViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    val count: StateFlow<Int> = savedStateHandle.getStateFlow(COUNT_KEY, 0)

    fun increment() {
        savedStateHandle[COUNT_KEY] = count.value + 1
    }

    private companion object {
        const val COUNT_KEY = "count"
    }
}

/** Shows the same counter held in four places, to compare what each one survives. */
@Composable
fun ProcessDeathScreen(
    modifier: Modifier = Modifier,
    plainViewModel: PlainCounterViewModel = viewModel(),
    savedViewModel: SavedCounterViewModel = viewModel(),
) {
    var rememberCount by remember { mutableIntStateOf(0) }
    var saveableCount by rememberSaveable { mutableIntStateOf(0) }
    val plainCount by plainViewModel.count.collectAsStateWithLifecycle()
    val savedCount by savedViewModel.count.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // A new process ID after returning to the app proves the old process died.
        Text("Process ID: ${Process.myPid()}", style = MaterialTheme.typography.titleLarge)
        CounterRow("remember", rememberCount, onIncrement = { rememberCount++ })
        CounterRow("rememberSaveable", saveableCount, onIncrement = { saveableCount++ })
        CounterRow("ViewModel", plainCount, onIncrement = plainViewModel::increment)
        CounterRow("SavedStateHandle", savedCount, onIncrement = savedViewModel::increment)
        LoopDemoButton()
        BigStateDemo()
        FileBackedStateDemo()
    }
}

@Composable
private fun CounterRow(label: String, count: Int, onIncrement: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Text("$count", style = MaterialTheme.typography.headlineSmall)
        Button(onClick = onIncrement) { Text("+1") }
    }
}
