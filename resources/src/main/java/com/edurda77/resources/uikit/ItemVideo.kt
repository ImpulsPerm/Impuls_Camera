package com.edurda77.resources.uikit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edurda77.resources.theme.Typography

@Composable
fun ItemVideo(
    modifier: Modifier = Modifier,
    video: com.edurda77.domain.model.Video,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 10.dp
        ),
        colors = CardDefaults.cardColors(),
        border = BorderStroke(width = 2.dp, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(10.dp),
        ) {
            Text(
                modifier = modifier,
                text = video.time,
                color = MaterialTheme.colorScheme.onSurface,
                style = Typography.labelSmall,
            )
            Spacer(modifier = modifier.height(5.dp))
            Text(
                modifier = modifier,
                text = video.end,
                color = MaterialTheme.colorScheme.onSurface,
                style = Typography.labelSmall,
            )
        }
    }
}