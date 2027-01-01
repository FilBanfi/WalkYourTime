package com.filbanfi.walkyourtime.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ExpressiveCarousel(
    pageCount: Int,
    modifier: Modifier = Modifier,
    itemWidth: Dp = 280.dp,
    pageSpacing: Dp = 16.dp,
    content: @Composable (page: Int) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { pageCount })

    HorizontalPager(
        state = pagerState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = (itemWidth / 2) - 32.dp),
        pageSpacing = pageSpacing
    ) { page ->
        content(page)
    }
}
