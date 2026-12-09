package com.yahya.frameplayer.ui.online

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yahya.frameplayer.core.online.OnlineProvider
import com.yahya.frameplayer.core.online.OfficialPlatformLinkParser

@Composable
fun OnlineDestinationsScreen() {
    var input by remember { mutableStateOf("") }
    var launchError by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val link = remember(input) { OfficialPlatformLinkParser.parse(input) }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF090B10)).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("ONLINE DESTINATIONS", color = Color(0xFF8E9CFF), style = MaterialTheme.typography.labelLarge)
        Text("Official players. No downloads.", color = Color.White, style = MaterialTheme.typography.headlineSmall)
        Text(
            "Paste a public video link. Frame detects its platform and opens it in that platform's official app or browser player.",
            color = Color(0xFFADB4C4), style = MaterialTheme.typography.bodyMedium
        )
        ProviderRow("YouTube Shorts", "Shorts, watch and youtu.be links", OnlineProvider.YOUTUBE)
        ProviderRow("TikTok", "Public creator video links", OnlineProvider.TIKTOK)
        ProviderRow("Instagram Reels", "Public Reel, post and IGTV links", OnlineProvider.INSTAGRAM)
        Spacer(Modifier.height(2.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it; launchError = false },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Paste a public video URL") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        val detected = when (link?.provider) {
            OnlineProvider.YOUTUBE -> "YouTube link recognised"
            OnlineProvider.TIKTOK -> "TikTok link recognised"
            OnlineProvider.INSTAGRAM -> "Instagram link recognised"
            null -> if (input.isBlank()) "HTTPS links from supported platforms only" else "Unsupported or invalid link"
        }
        Text(detected, color = if (link != null) Color(0xFF67D7C0) else Color(0xFFADB4C4), style = MaterialTheme.typography.labelMedium)
        Button(
            onClick = {
                val target = link ?: return@Button
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(target.uri.toString())))
                } catch (_: ActivityNotFoundException) {
                    launchError = true
                }
            },
            enabled = link != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("OPEN OFFICIAL PLAYER") }
        if (launchError) Text("No app could open this link. Install the platform app or try again with a browser.", color = Color(0xFFFFB86B))
        Text(
            "Playback, recommendations, comments and account features remain controlled by the platform. Online media is never passed to Frame Player or Media3.",
            color = Color(0xFF7F8798), style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ProviderRow(title: String, subtitle: String, provider: OnlineProvider) {
    val accent = when (provider) {
        OnlineProvider.YOUTUBE -> Color(0xFFFF7777)
        OnlineProvider.TIKTOK -> Color(0xFF67D7C0)
        OnlineProvider.INSTAGRAM -> Color(0xFFB79AFF)
    }
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF151A25), RoundedCornerShape(14.dp)).padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = Color(0xFFADB4C4), style = MaterialTheme.typography.bodySmall)
        }
        Text("OFFICIAL", color = accent, style = MaterialTheme.typography.labelSmall)
    }
}
