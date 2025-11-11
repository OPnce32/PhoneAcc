package com.example.phoneacc.service.overlay

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun OverlayView(
    isListening: Boolean = false,
    modifier: Modifier = Modifier,
    onMicClicked: () -> Unit
) {
    val color by animateColorAsState(if (isListening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary)
    Surface(tonalElevation = 4.dp, shape = CircleShape) {
        Box(
            modifier = modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(color)
                .clickable(onClickLabel = "Start voice recognition", onClick = onMicClicked)
                .semantics { contentDescription = "Microphone overlay button" }
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(32.dp)
            )
        }
    }
}
