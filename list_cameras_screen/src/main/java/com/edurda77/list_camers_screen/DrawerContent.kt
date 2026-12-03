package com.edurda77.list_camers_screen

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.edurda77.resources.R
import com.edurda77.resources.theme.ImpulsCameraTheme
import com.edurda77.resources.theme.Typography
import com.edurda77.resources.uikit.UiIconButton

private const val WIDTH_BUTTON = 1f

@Composable
fun DrawerContent(
    modifier: Modifier = Modifier,
    email: String,
    enableUpdate: Boolean,
    currentVersion: String?,
    releaseVersion: Double?,
    isUpdating: Boolean,
    percentUpdate: Int,
    isRowGroup: Boolean,
    showRowGroup: () -> Unit,
    showDropDownGroup: () -> Unit,
    orientation: Int,
    updateApp: () -> Unit,
    logout: () -> Unit,
    closeDrawer: () -> Unit,
) {
    val ratio = if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
        2
    } else 1
    Column(
        modifier = modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .clip(RoundedCornerShape(topEnd = 15.dp, bottomEnd = 15.dp))
            .fillMaxHeight()
            .background(color = MaterialTheme.colorScheme.primaryContainer)
            .padding(10.dp)
            .verticalScroll(
                state = rememberScrollState(),
                enabled = orientation == Configuration.ORIENTATION_LANDSCAPE
            ),
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth(WIDTH_BUTTON / ratio),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                modifier = modifier,
                text = stringResource(R.string.menu),
                style = Typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            UiIconButton(
                modifier = modifier
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(5.dp)
                    ),
                icon = ImageVector.vectorResource(R.drawable.close_24),
                onClick = closeDrawer
            )
        }
        Spacer(modifier = modifier.height(10.dp))
        Row(
            modifier = modifier
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(5.dp)
                )
                .fillMaxWidth(WIDTH_BUTTON / ratio)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = modifier.size(48.dp),
                imageVector = ImageVector.vectorResource(R.drawable.outline_account_circle_24),
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                contentDescription = ""
            )
            Spacer(modifier = modifier.width(5.dp))
            Text(
                modifier = modifier,
                text = email,
                style = Typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
        if (enableUpdate) {
            Spacer(modifier = modifier.height(10.dp))
            Text(
                modifier = modifier.fillMaxWidth(WIDTH_BUTTON / ratio),
                text = "${stringResource(R.string.access_update)}: $releaseVersion",
                style = Typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = modifier.height(5.dp))
            OutlinedButton(
                modifier = modifier.fillMaxWidth(WIDTH_BUTTON / ratio),
                shape = RoundedCornerShape(5.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                onClick = updateApp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.outline_update_24),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        contentDescription = ""
                    )
                    Spacer(modifier = modifier.width(5.dp))
                    if (isUpdating) {
                        Text(
                            modifier = modifier,
                            text = "$percentUpdate%",
                            style = Typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    } else {
                        Text(
                            modifier = modifier,
                            text = stringResource(R.string.is_update),
                            style = Typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            Spacer(modifier = modifier.height(14.dp))
            HorizontalDivider(
                modifier = modifier.fillMaxWidth(WIDTH_BUTTON / ratio),
                thickness = 1.5.dp,
                color = MaterialTheme.colorScheme.outline
            )
        }
        Spacer(modifier = modifier.height(14.dp))
        OutlinedButton(
            modifier = modifier.fillMaxWidth(WIDTH_BUTTON / ratio),
            shape = RoundedCornerShape(5.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isRowGroup) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
            ),
            contentPadding = PaddingValues(vertical = 12.dp),
            onClick = { showDropDownGroup() }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.outline_dropdown_24),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    contentDescription = ""
                )
                Spacer(modifier = modifier.width(5.dp))
                Text(
                    modifier = modifier,
                    text = stringResource(R.string.left_menu),
                    style = Typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Spacer(modifier = modifier.height(8.dp))
        OutlinedButton(
            modifier = modifier.fillMaxWidth(WIDTH_BUTTON / ratio),
            shape = RoundedCornerShape(5.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (!isRowGroup) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
            ),
            contentPadding = PaddingValues(vertical = 12.dp),
            onClick = { showRowGroup() }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.outline_position_top_right_24),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    contentDescription = ""
                )
                Spacer(modifier = modifier.width(5.dp))
                Text(
                    modifier = modifier,
                    text = stringResource(R.string.top_menu),
                    style = Typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        if (orientation != Configuration.ORIENTATION_LANDSCAPE) {
            Spacer(modifier = modifier.weight(1f))
        }
        OutlinedButton(
            modifier = modifier.fillMaxWidth(WIDTH_BUTTON / ratio),
            shape = RoundedCornerShape(5.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            onClick = logout
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.outline_exit_to_app_24),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    contentDescription = ""
                )
                Spacer(modifier = modifier.width(5.dp))
                Text(
                    modifier = modifier,
                    text = stringResource(R.string.exit_from_account),
                    style = Typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Spacer(modifier = modifier.height(10.dp))
        currentVersion?.let {
            Text(
                modifier = modifier.fillMaxWidth(WIDTH_BUTTON / ratio),
                text = "${stringResource(R.string.current_version)}: $it",
                style = Typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = modifier.height(10.dp))
        }
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun DrawerContentView1() {
    ImpulsCameraTheme {
        DrawerContent(
            email = "lab@npocodit.ru",
            enableUpdate = false,
            currentVersion = "1.0",
            releaseVersion = 1.7,
            isUpdating = false,
            percentUpdate = 0,
            isRowGroup = true,
            updateApp = {},
            showRowGroup = {},
            logout = {},
            closeDrawer = {},
            showDropDownGroup = {},
            orientation = 1,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DrawerContentView2() {
    ImpulsCameraTheme {
        DrawerContent(
            email = "lab@npocodit.ru",
            enableUpdate = true,
            currentVersion = "1.0",
            releaseVersion = 1.7,
            isUpdating = false,
            percentUpdate = 0,
            isRowGroup = true,
            updateApp = {},
            showRowGroup = {},
            logout = {},
            closeDrawer = {},
            showDropDownGroup = {},
            orientation = 1,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DrawerContentView3() {
    ImpulsCameraTheme {
        DrawerContent(
            email = "lab@npocodit.ru",
            enableUpdate = true,
            currentVersion = "1.0",
            releaseVersion = 1.7,
            isUpdating = true,
            percentUpdate = 45,
            isRowGroup = true,
            updateApp = {},
            showRowGroup = {},
            logout = {},
            closeDrawer = {},
            showDropDownGroup = {},
            orientation = 1,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DrawerContentView4() {
    ImpulsCameraTheme {
        DrawerContent(
            email = "lab@npocodit.ru",
            enableUpdate = false,
            currentVersion = "1.0",
            releaseVersion = 1.7,
            isUpdating = false,
            percentUpdate = 0,
            isRowGroup = false,
            updateApp = {},
            showRowGroup = {},
            logout = {},
            closeDrawer = {},
            showDropDownGroup = {},
            orientation = 1,
        )
    }
}

@Preview(
    showSystemUi = true,
    device = "spec:width=1920dp,height=1024dp,dpi=420,isRound=false,chinSize=0dp,orientation=landscape"
)
@Composable
fun DrawerContentView5() {
    ImpulsCameraTheme {
        DrawerContent(
            email = "lab@npocodit.ru",
            enableUpdate = true,
            currentVersion = "1.0",
            releaseVersion = 1.7,
            isUpdating = false,
            percentUpdate = 0,
            isRowGroup = false,
            updateApp = {},
            showRowGroup = {},
            logout = {},
            closeDrawer = {},
            showDropDownGroup = {},
            orientation = 2,
        )
    }
}