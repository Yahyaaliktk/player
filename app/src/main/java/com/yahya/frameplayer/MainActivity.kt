package com.yahya.frameplayer

import android.os.Bundle
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yahya.frameplayer.core.navigation.AppDestination
import com.yahya.frameplayer.ui.library.LibraryScreen
import com.yahya.frameplayer.ui.player.LocalVideoPlayerScreen
import com.yahya.frameplayer.ui.player.OfflineShortsScreen
import com.yahya.frameplayer.ui.online.OnlineDestinationsScreen
import com.yahya.frameplayer.ui.theme.FramePlayerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FramePlayerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF090B10)
                ) {
                    FramePlayerApp()
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun FramePlayerApp() {
    var destination by rememberSaveable { mutableStateOf(AppDestination.initial().name) }
    var playingUri by rememberSaveable { mutableStateOf<String?>(null) }
    var playingTitle by rememberSaveable { mutableStateOf("") }
    val selected = AppDestination.valueOf(destination)

    if (playingUri != null) {
        LocalVideoPlayerScreen(
            uri = Uri.parse(playingUri),
            title = playingTitle,
            onBack = { playingUri = null }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF090B10))
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selected) {
                    AppDestination.Home -> HomeScreen(
                        onOpenShorts = { destination = AppDestination.Shorts.name },
                        onOpenLibrary = { destination = AppDestination.Library.name },
                        onOpenOnline = { destination = AppDestination.Online.name }
                    )
                    AppDestination.Shorts -> OfflineShortsScreen()
                    AppDestination.Library -> LibraryScreen(onVideoSelected = { uri, title ->
                        playingUri = uri.toString()
                        playingTitle = title
                    })
                    AppDestination.Online -> OnlineDestinationsScreen()
                }
            }
            BottomNavigation(
                selected = selected,
                onSelect = { destination = it.name }
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun HomeScreen(onOpenShorts: () -> Unit, onOpenLibrary: () -> Unit, onOpenOnline: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("FRAME", color = Color(0xFF8D9AFF), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                Text("Your screen.\nYour cinema.", color = Color.White, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF202638)),
                contentAlignment = Alignment.Center
            ) { Text("F", color = Color(0xFF9BA8FF), fontSize = 23.sp, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(2.dp))
        Text("PICK UP WHERE YOU LEFT OFF", color = Color(0xFF9298A8), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
        FeatureCard(
            title = "Offline Shorts",
            subtitle = "A vertical feed from videos already on your phone.",
            action = "OPEN SHORTS FEED",
            onClick = onOpenShorts,
            accent = Color(0xFF8E9CFF)
        )
        FeatureCard(
            title = "Watch locally",
            subtitle = "A full-screen player for films and long videos.",
            action = "OPEN VIDEO LIBRARY",
            onClick = onOpenLibrary,
            accent = Color(0xFF67D7C0)
        )
        FeatureCard(
            title = "Online destinations",
            subtitle = "YouTube, TikTok and Instagram stay in their official players.",
            action = "OPEN ONLINE DESTINATIONS",
            onClick = onOpenOnline,
            accent = Color(0xFFFFB86B)
        )
    }
}

@androidx.compose.runtime.Composable
private fun FeatureCard(
    title: String,
    subtitle: String,
    action: String,
    onClick: () -> Unit,
    accent: Color
) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFF151A25)).clickable(onClick = onClick).padding(19.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(30.dp, 3.dp).clip(RoundedCornerShape(4.dp)).background(accent))
        Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Color(0xFFADB4C4), fontSize = 13.sp, lineHeight = 19.sp)
        Text(action, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
    }
}

@androidx.compose.runtime.Composable
private fun BottomNavigation(selected: AppDestination, onSelect: (AppDestination) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF10141D)).padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppDestination.primaryDestinations.forEach { item ->
            val active = item == selected
            Column(
                modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { onSelect(item) }.padding(horizontal = 15.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(item.symbol, color = if (active) Color(0xFF9BA8FF) else Color(0xFF7D8494), fontSize = 18.sp)
                Text(item.label, color = if (active) Color.White else Color(0xFF7D8494), fontSize = 10.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}
