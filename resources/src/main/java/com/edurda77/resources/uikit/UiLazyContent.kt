package com.edurda77.resources.uikit

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> UiLazyContent(
    modifier: Modifier = Modifier,
    values: List<T>,
    configuration: Configuration,
    content: @Composable LazyItemScope.(index: Int, item: T) -> Unit,
    contentGrid: @Composable LazyGridItemScope.(index: Int, item: T) -> Unit,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    PullToRefreshBox(
        modifier = modifier,
        isRefreshing = isLoading,
        onRefresh = { onRefresh() }
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            when (configuration.orientation) {
                Configuration.ORIENTATION_LANDSCAPE -> {
                    LazyVerticalGrid(
                        modifier = Modifier
                            .fillMaxWidth(),
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(15.dp),
                        horizontalArrangement = Arrangement.spacedBy(15.dp),
                    ) {
                        itemsIndexed(values) { index, value ->
                            contentGrid(
                                index,
                                value,
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(15.dp),
                    ) {
                        itemsIndexed(values) {index,  value ->
                            content(
                                index,
                                value
                            )
                        }
                    }
                }
            }
        }
    }
}