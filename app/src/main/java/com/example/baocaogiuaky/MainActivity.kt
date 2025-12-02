package com.example.baocaogiuaky

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StopwatchScreen()
                }
            }
        }
    }
}

@Composable
fun StopwatchScreen() {
    var timeInMillis by remember { mutableStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }
    var wasRunningBeforePause by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current

    // Theo dõi lifecycle để tự động dừng/tiếp tục
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    wasRunningBeforePause = isRunning
                    isRunning = false
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (wasRunningBeforePause) {
                        isRunning = true
                    }
                }
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000L)
            timeInMillis += 1000L
        }
    }

    val hours = (timeInMillis / 3600000).toInt()
    val minutes = ((timeInMillis % 3600000) / 60000).toInt()
    val seconds = ((timeInMillis % 60000) / 1000).toInt()

    val timeText = "${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Bấm Giờ",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(48.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Text(
                text = timeText,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(32.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = {
                    isRunning = true
                    wasRunningBeforePause = true
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                enabled = !isRunning
            ) {
                Text(
                    text = "Bắt đầu",
                    fontSize = 16.sp
                )
            }

            Button(
                onClick = {
                    isRunning = false
                    wasRunningBeforePause = false
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                enabled = isRunning
            ) {
                Text(
                    text = "Dừng",
                    fontSize = 16.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = {
                    isRunning = true
                    wasRunningBeforePause = true
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary
                ),
                enabled = !isRunning && timeInMillis > 0
            ) {
                Text(
                    text = "Tiếp tục",
                    fontSize = 16.sp
                )
            }

            Button(
                onClick = {
                    isRunning = false
                    wasRunningBeforePause = false
                    timeInMillis = 0L
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(
                    text = "Đặt lại",
                    fontSize = 16.sp
                )
            }
        }
    }
}