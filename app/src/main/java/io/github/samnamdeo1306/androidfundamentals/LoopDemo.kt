package io.github.samnamdeo1306.androidfundamentals

import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

private const val TAG = "LoopDemo"
private const val TASK_DELAY_MS = 500L
private const val BLOCK_MS = 2_000L

/**
 * Posts the same delayed task to the main thread and to a background thread, then blocks the main thread.
 * Each task logs how long after the tap it ran: `adb logcat -s LoopDemo Choreographer`.
 */
@Composable
fun LoopDemoButton(modifier: Modifier = Modifier) {
    val main = remember { Handler(Looper.getMainLooper()) }
    val thread = remember { HandlerThread("loop-demo-worker").apply { start() } }
    val worker = remember { Handler(thread.looper) }
    DisposableEffect(Unit) { onDispose { thread.quitSafely() } }

    Button(
        onClick = {
            val start = SystemClock.uptimeMillis()
            fun log(name: String) = Log.d(TAG, "$name: ${SystemClock.uptimeMillis() - start} ms")

            main.postDelayed({ log("main") }, TASK_DELAY_MS)
            worker.postDelayed({ log("worker") }, TASK_DELAY_MS)
            // Blocks on purpose: the main task is due after 500 ms but can't run until this returns.
            Thread.sleep(BLOCK_MS)
        },
        modifier = modifier,
    ) {
        Text("Block main thread for 2 s")
    }
}
