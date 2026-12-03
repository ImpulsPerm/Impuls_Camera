package com.edurda77.list_camers_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.edurda77.resources.theme.ImpulsCameraTheme
import com.edurda77.resources.theme.Typography
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsTabTow(
    modifier: Modifier = Modifier,
    groups: List<String>,
    nameLastGroup: String,
    cellWidthDp: Dp,
    scope: CoroutineScope,
    pagerState: PagerState,
    onClickItem: (Int) -> Unit
) {
    PrimaryScrollableTabRow(
        modifier = modifier,
        selectedTabIndex = pagerState.currentPage,
    ) {
        groups.forEachIndexed { index, group ->
            Box(
                modifier = modifier
                    .padding(horizontal = 2.dp)
                    .shadow(elevation = if (group == nameLastGroup) 10.dp else 0.dp)
                    .width(cellWidthDp)
                    .border(
                        width = 1.dp,
                        shape = RoundedCornerShape(3.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    )
                    .clip(shape = RoundedCornerShape(3.dp))
                    .background(
                        color = if (group == nameLastGroup) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondaryContainer.copy(
                            alpha = 0.3f
                        )
                    )
                    .clickable {
                        onClickItem(index)
                        scope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    }
                    .padding(vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    modifier = modifier
                        .basicMarquee(),
                    text = group,
                    style = Typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.inverseSurface
                )
            }
        }
    }
}

@Preview
@Composable
private fun GroupsTabTowView() {

    val groups = (1..10).map {
        "Group N $it"
    }
    ImpulsCameraTheme {
        GroupsTabTow(
            groups = groups,
            nameLastGroup = "Group N 1",
            scope = rememberCoroutineScope(),
            pagerState =
                rememberPagerState(
                    pageCount = { groups.size },
                    initialPage = 0,
                ),
            onClickItem = {},
            cellWidthDp = 100.dp
        )
    }
}