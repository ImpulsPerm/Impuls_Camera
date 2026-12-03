package com.edurda77.camera_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import com.edurda77.domain.model.SizeScreen
import com.edurda77.domain.utils.toSizeScreen
import com.edurda77.resources.R
import com.edurda77.resources.theme.Typography

@Composable
fun SettingsSizeScreen(
    modifier: Modifier = Modifier,
    sizeScreen: SizeScreen,
    onClick: (SizeScreen) -> Unit,
) {
    val context = LocalContext.current
    val sizes = context.resources.getStringArray(R.array.settings_screen)
        .toList()
    val expanded = remember {
        mutableStateOf(false)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = modifier.clickable {
                expanded.value = !expanded.value
            },
            text = sizes[sizeScreen.number],
            color = MaterialTheme.colorScheme.onSurface,
            style = Typography.labelSmall,
        )
        DropdownMenu(
            modifier = modifier,
            expanded = expanded.value,
            onDismissRequest = {
                expanded.value = false
            }) {
            sizes.forEachIndexed { index, currentSize ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = currentSize,
                            style = Typography.labelSmall,
                        )
                    }, onClick = {
                        expanded.value = false
                        onClick(index.toSizeScreen())
                    })
            }
        }
        IconButton(onClick = {
            expanded.value = !expanded.value
        }) {
            Icon(
                imageVector = ImageVector.vectorResource(id = R.drawable.baseline_arrow_drop_down_24),
                contentDescription = "",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview
@Composable
private fun SettingsSizeScreenView() {
    Box(
        modifier = Modifier.background(Color.White)
    ) {
        SettingsSizeScreen(
            sizeScreen = SizeScreen.ASPECT43,
            onClick = {}
        )
    }
}