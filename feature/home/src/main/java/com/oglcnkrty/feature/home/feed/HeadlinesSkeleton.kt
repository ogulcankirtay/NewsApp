package com.oglcnkrty.feature.home.feed

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Same layout as the loaded list, so nothing jumps when the news arrive. */
@Composable
internal fun HeadlinesSkeleton() {
    val pulse by rememberInfiniteTransition().animateFloat(
        initialValue = 1f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse)
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
            .verticalScroll(rememberScrollState(), enabled = false),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .readableWidth()
                .graphicsLayer { alpha = pulse }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Bone(Modifier.fillMaxWidth().aspectRatio(16f / 9f))
            Bone(Modifier.fillMaxWidth().height(24.dp))
            Bone(Modifier.fillMaxWidth(0.6f).height(24.dp))
            Bone(Modifier.fillMaxWidth(0.3f).height(12.dp))
            repeat(4) {
                Row(
                    modifier = Modifier.padding(top = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Bone(Modifier.fillMaxWidth().height(18.dp))
                        Bone(Modifier.fillMaxWidth(0.7f).height(18.dp))
                        Bone(Modifier.fillMaxWidth(0.4f).height(12.dp))
                    }
                    Bone(Modifier.size(96.dp))
                }
            }
        }
    }
}

@Composable
private fun Bone(modifier: Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(8.dp)))
}
