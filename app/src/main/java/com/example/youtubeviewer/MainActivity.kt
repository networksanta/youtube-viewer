package com.example.youtubeviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    YouTubePlayerScreen()
                }
            }
        }
    }
}

@Composable
fun YouTubePlayerScreen() {
    var inputUrl by remember { mutableStateOf("https://www.youtube.com/watch?v=dQw4w9WgXcQ") }
    var activeVideoId by remember { mutableStateOf("dQw4w9WgXcQ") }
    var playerRef by remember { mutableStateOf<YouTubePlayer?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = inputUrl,
            onValueChange = { inputUrl = it },
            label = { Text("YouTube URL or Video ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val id = extractVideoId(inputUrl)
                if (id.isNotBlank()) {
                    activeVideoId = id
                    playerRef?.loadVideo(id, 0f)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Watch Video")
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            factory = { context ->
                YouTubePlayerView(context).apply {
                    lifecycleOwner.lifecycle.addObserver(this)
                    addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                        override fun onReady(youTubePlayer: YouTubePlayer) {
                            playerRef = youTubePlayer
                            youTubePlayer.loadVideo(activeVideoId, 0f)
                        }
                    })
                }
            }
        )
    }
}

private fun extractVideoId(input: String): String {
    val trimmed = input.trim()
    return when {
        trimmed.contains("v=") -> trimmed.substringAfter("v=").substringBefore("&")
        trimmed.contains("youtu.be/") -> trimmed.substringAfter("youtu.be/").substringBefore("?")
        trimmed.contains("shorts/") -> trimmed.substringAfter("shorts/").substringBefore("?")
        else -> trimmed
    }
}
