package com.edurda77.resources.uikit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.edurda77.domain.model.Monitor
import com.edurda77.domain.model.MonitorStatus
import com.edurda77.domain.utils.BASE_URL
import com.edurda77.domain.utils.ICON
import com.edurda77.resources.R
import com.edurda77.resources.theme.Typography
import com.edurda77.resources.theme.green
import com.edurda77.resources.theme.orange

@Composable
fun ItemMonitor(
    modifier: Modifier = Modifier,
    monitor: Monitor,
    orientation: Int,
    cellsCount: Int,
    authToken: String,
    onClick: () -> Unit,
) {
    val urlImage = "$BASE_URL${authToken}/$ICON/${monitor.ke}/${monitor.mid}"
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 10.dp
        ),
        colors = CardDefaults.cardColors(),
        border = BorderStroke(width = 2.dp, color = MaterialTheme.colorScheme.inverseSurface)
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
        ) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
            ) {
                val md = if (cellsCount == 1) modifier
                    .fillMaxWidth()
                    .aspectRatio(1f / 0.8f)
                else modifier
                    .fillMaxWidth()
                    .aspectRatio(1f / 1)

                AsyncImage(
                    modifier =  md,
                    model = urlImage,
                    contentScale = ContentScale.FillBounds,
                    error = painterResource(R.drawable.no_camera),
                    placeholder = painterResource(R.drawable.no_camera),
                    contentDescription = ""
                )
                val textSize = when (cellsCount) {
                    1 -> 13.sp
                    in 2..3 -> 12.sp
                    else -> 11.sp
                }
                Text(
                    modifier = modifier
                        .padding(horizontal = 5.dp)
                        .fillMaxWidth()
                        .basicMarquee(),
                    text = monitor.name,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = Typography.labelSmall.copy(
                        fontSize = textSize
                    ),
                    textAlign = TextAlign.Center,
                )
            }
            when (monitor.status) {
                MonitorStatus.RECORD, MonitorStatus.NOT_RECORD -> Icon(
                    modifier = modifier.align(alignment = Alignment.TopEnd),
                    imageVector = ImageVector.vectorResource(R.drawable.ok_24),
                    contentDescription = "",
                    tint = green
                )
                MonitorStatus.START, MonitorStatus.RESTART -> {
                    Icon(
                        modifier = modifier.align(alignment = Alignment.TopEnd),
                        imageVector = ImageVector.vectorResource(R.drawable.error_24),
                        contentDescription = "",
                        tint = MaterialTheme.colorScheme.errorContainer
                    )
                }
                MonitorStatus.OFFLINE -> {
                    Icon(
                        modifier = modifier.align(alignment = Alignment.TopEnd),
                        imageVector = ImageVector.vectorResource(R.drawable.time_24),
                        contentDescription = "",
                        tint = orange
                    )
                }

                MonitorStatus.STOP, MonitorStatus.STOP_IDL -> {
                    Icon(
                        modifier = modifier.align(alignment = Alignment.TopEnd),
                        imageVector = ImageVector.vectorResource(R.drawable.close_24),
                        contentDescription = "",
                        tint = orange
                    )
                }
            }
        }
    }
}