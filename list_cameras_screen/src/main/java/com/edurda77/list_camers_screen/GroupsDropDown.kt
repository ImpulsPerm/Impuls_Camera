package com.edurda77.list_camers_screen

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.edurda77.domain.utils.CLOSE_ALL
import com.edurda77.resources.R
import com.edurda77.resources.theme.ImpulsCameraTheme
import com.edurda77.resources.theme.Typography
import com.edurda77.resources.theme.orange
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun GroupsDropDown(
    modifier: Modifier = Modifier,
    groups: List<String>,
    nameLastGroup: String,
    expandedDropDown: Boolean,
    scope: CoroutineScope,
    pagerState: PagerState,
    orientation: Int,
    onClickItem: (Int) -> Unit,
    closeDropDown: () -> Unit,
    openDropDown: () -> Unit,
) {
    Column  (
        modifier = modifier
    ) {
        Text(
            modifier = modifier
                .width(200.dp)
                .clickable(
                    onClick = openDropDown
                ),
            text = if (nameLastGroup==CLOSE_ALL||nameLastGroup.isEmpty()) stringResource(R.string.choose_group) else nameLastGroup,
            style = Typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        val dropModifier = if (orientation == Configuration.ORIENTATION_LANDSCAPE) Modifier.fillMaxHeight(0.7f) else modifier
        DropdownMenu(
            modifier = dropModifier,
            expanded = expandedDropDown,
            offset = if (orientation == Configuration.ORIENTATION_LANDSCAPE) DpOffset(0.dp, 200.dp) else DpOffset(0.dp, 0.dp),
            onDismissRequest = closeDropDown,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        ) {
            groups.sortedBy { it }.forEach { group ->
                val index = groups.indexOf(group)
                DropdownMenuItem(
                    modifier = modifier.sizeIn(
                        maxHeight = 25.dp
                    ),
                    text = {
                        Text(
                            modifier = modifier,
                            text = if (group==CLOSE_ALL) stringResource(R.string.choose_group) else group,
                            style = Typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = if (group == nameLastGroup) orange else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    },
                    onClick = {
                        onClickItem(index)
                        scope.launch {
                            pagerState.scrollToPage(index)
                        }
                    }
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun GroupsDropDownView() {
    val groups = (1..10).map {
        "Group N $it"
    }
    ImpulsCameraTheme {
        GroupsDropDown(
            groups = groups,
            nameLastGroup = "Baza",
            expandedDropDown = true,
            scope = rememberCoroutineScope(),
            orientation = 2,
            pagerState =
                rememberPagerState(
                    pageCount = { groups.size },
                    initialPage = 0,
                ),
            onClickItem = {},
            closeDropDown = {},
            openDropDown = {}
        )
    }
}