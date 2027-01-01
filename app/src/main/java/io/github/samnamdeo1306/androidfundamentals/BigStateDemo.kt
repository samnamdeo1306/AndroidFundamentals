package io.github.samnamdeo1306.androidfundamentals

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private const val BYTES_PER_KB = 1024
private val PAYLOAD_SIZES_KB = listOf(50, 450, 500, 550, 2048)

/** Keeps the whole payload in saved state on purpose, to find out how much saved state can hold. */
@Composable
fun BigStateDemo(modifier: Modifier = Modifier) {
    var payload by rememberSaveable { mutableStateOf(ByteArray(0)) }

    PayloadSection(
        title = "Payload in saved state",
        status = "Holding ${payload.size / BYTES_PER_KB} KB",
        onSizeClick = { kb -> payload = ByteArray(kb * BYTES_PER_KB) },
        modifier = modifier,
    )
}

/** Keeps the payload in a file, and only the file's ID in saved state. */
@Composable
fun FileBackedStateDemo(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember(context) { PayloadStore(context) }
    val scope = rememberCoroutineScope()
    var payloadId by rememberSaveable { mutableStateOf<String?>(null) }
    var payload by remember { mutableStateOf<ByteArray?>(null) }

    // Runs for a new ID and for one restored after process death, so the data always comes from the file.
    LaunchedEffect(payloadId) { payload = payloadId?.let { store.read(it) } }

    val loaded = payload
    PayloadSection(
        title = "Payload in a file, ID in saved state",
        status = when {
            payloadId == null -> "Holding 0 KB"
            loaded == null -> "No data loaded for this ID"
            else -> "Holding ${loaded.size / BYTES_PER_KB} KB"
        },
        // The ID is set only after the write finishes, so saved state never points to a missing file.
        onSizeClick = { kb -> scope.launch { payloadId = store.write(ByteArray(kb * BYTES_PER_KB)) } },
        modifier = modifier,
    )
}

/** Stores payloads as files named by ID. Files are never deleted here; a real app would need to clean them up. */
private class PayloadStore(context: Context) {
    // noBackupFilesDir survives process death like filesDir, but is left out of cloud backup.
    private val directory = File(context.noBackupFilesDir, "payloads")

    suspend fun write(payload: ByteArray): String = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        directory.mkdirs()
        File(directory, id).writeBytes(payload)
        id
    }

    suspend fun read(id: String): ByteArray? = withContext(Dispatchers.IO) {
        File(directory, id).takeIf { it.exists() }?.readBytes()
    }
}

@Composable
private fun PayloadSection(
    title: String,
    status: String,
    onSizeClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(status)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PAYLOAD_SIZES_KB.forEach { kb ->
                Button(onClick = { onSizeClick(kb) }) { Text("$kb KB") }
            }
        }
    }
}
