package com.soma.bookpin.book.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.soma.bookpin.book.domain.BookDetailPage as BookDetailRoute
import com.soma.bookpin.book.entity.BookSort
import com.soma.bookpin.book.entity.BookVO
import com.soma.bookpin.common.presentation.R as CommonR
import com.soma.bookpin.common.presentation.component.ArchiText
import com.soma.bookpin.common.presentation.jank.JankScrollWatcher
import com.soma.bookpin.common.presentation.ui.theme.DesignSystemThemeImpl
import kotlinx.collections.immutable.ImmutableList

@Composable
fun BookHomePage(viewModel: BookHomeViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BookHomePageContent(uiState = uiState, onIntent = viewModel::onIntent)
}

@Composable
fun BookBookmarksPage(viewModel: BookBookmarksViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BookBookmarksPageContent(uiState = uiState, onIntent = viewModel::onIntent)
}

@Composable
fun BookDetailPage(
    args: BookDetailRoute.Args,
    viewModel: BookDetailViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(args) {
        viewModel.onIntent(BookDetailIntent.Load(args))
    }
    BookDetailPageContent(uiState = uiState, onIntent = viewModel::onIntent)
}

@Composable
private fun BookHomePageContent(
    uiState: BookHomeUIState,
    onIntent: (BookHomeIntent) -> Unit,
) {
    if (uiState.hasSearched) {
        BookSearchResultsContent(uiState = uiState, onIntent = onIntent)
    } else {
        BookExploreContent(uiState = uiState, onIntent = onIntent)
    }
}

@Composable
private fun BookExploreContent(
    uiState: BookHomeUIState,
    onIntent: (BookHomeIntent) -> Unit,
) {
    val listState = rememberLazyListState()
    JankScrollWatcher(listState)

    Scaffold(
        containerColor = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel0,
        bottomBar = {
            BookBottomBar(
                selected = BookTab.EXPLORE,
                onExplore = {},
                onBookmarks = { onIntent(BookHomeIntent.OpenBookmarks) },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(DesignSystemThemeImpl.designSystemColor.bgDefaultLevel0)
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp),
        ) {
            item {
                BookTopBar(title = "BookPin", showMenu = true)
            }
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ArchiText(
                        text = "안녕하세요 👋",
                        style = DesignSystemThemeImpl.typeScale.textRegularL,
                        color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ArchiText(
                        text = "오늘은 어떤 책을 찾아볼까요?",
                        style = DesignSystemThemeImpl.typeScale.titleStrongL,
                        color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
                        maxLines = Int.MAX_VALUE,
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    BookSearchField(
                        query = uiState.query,
                        hint = "읽고 싶은 책을 검색해보세요",
                        onQueryChange = { onIntent(BookHomeIntent.QueryChanged(it)) },
                        onSearch = { onIntent(BookHomeIntent.Search(it)) },
                        onClear = { onIntent(BookHomeIntent.ClearSearch) },
                    )
                }
            }
            item {
                ChipSection(
                    title = "추천 검색어",
                    chips = uiState.recommendedQueries,
                    onClick = { onIntent(BookHomeIntent.SearchRecommended(it)) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            if (uiState.recentQueries.isNotEmpty()) {
                item {
                    ChipSection(
                        title = "최근 검색어",
                        trailingText = "모두 지우기",
                        chips = uiState.recentQueries,
                        filled = true,
                        onClick = { onIntent(BookHomeIntent.SearchRecommended(it)) },
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
            item {
                SectionHeader(
                    title = "북마크한 책",
                    trailingText = "더보기",
                    onTrailingClick = { onIntent(BookHomeIntent.OpenBookmarks) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (uiState.bookmarkedPreview.isEmpty()) {
                    EmptyInlineMessage(
                        text = stringResource(CommonR.string.book_bookmark_empty),
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(uiState.bookmarkedPreview, key = { it.id }) { item ->
                            BookmarkPreviewCard(
                                item = item,
                                onClick = { onIntent(BookHomeIntent.OpenDetail(item.id)) },
                                onBookmarkClick = { onIntent(BookHomeIntent.ToggleBookmark(item.id)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookSearchResultsContent(
    uiState: BookHomeUIState,
    onIntent: (BookHomeIntent) -> Unit,
) {
    val listState = rememberLazyListState()
    JankScrollWatcher(listState)

    Scaffold(
        containerColor = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel0,
        bottomBar = {
            BookBottomBar(
                selected = BookTab.EXPLORE,
                onExplore = { onIntent(BookHomeIntent.ClearSearch) },
                onBookmarks = { onIntent(BookHomeIntent.OpenBookmarks) },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(DesignSystemThemeImpl.designSystemColor.bgDefaultLevel0)
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 14.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BookIconButton(
                        iconRes = R.drawable.ic_menu_24,
                        contentDescription = "Menu",
                        tintAccent = true,
                        onClick = {},
                    )
                    BookSearchField(
                        query = uiState.query,
                        hint = "책 검색",
                        onQueryChange = { onIntent(BookHomeIntent.QueryChanged(it)) },
                        onSearch = { onIntent(BookHomeIntent.Search(it)) },
                        onClear = { onIntent(BookHomeIntent.ClearSearch) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    ArchiText(
                        text = "'${uiState.query}' 검색 결과",
                        style = DesignSystemThemeImpl.typeScale.textStrongL,
                        color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                    SortChip(
                        sort = uiState.sort,
                        onClick = {
                            onIntent(
                                BookHomeIntent.ToggleSort(
                                    if (uiState.sort == BookSort.ACCURACY) BookSort.LATEST else BookSort.ACCURACY
                                )
                            )
                        },
                    )
                }
            }
            when {
                uiState.isLoading && uiState.searchResults.isEmpty() -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = DesignSystemThemeImpl.designSystemColor.contentAccent)
                        }
                    }
                }

                uiState.searchResults.isEmpty() -> {
                    item {
                        EmptyInlineMessage(
                            text = "검색 결과가 없습니다.",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                else -> {
                    itemsIndexed(uiState.searchResults, key = { _, item -> item.id }) { index, item ->
                        BookResultCard(
                            item = item,
                            onClick = { onIntent(BookHomeIntent.OpenDetail(item.id)) },
                            onBookmarkClick = { onIntent(BookHomeIntent.ToggleBookmark(item.id)) },
                        )
                        if (index == uiState.searchResults.lastIndex && !uiState.isLoadingMore && !uiState.isLastPage) {
                            LaunchedEffect(uiState.searchResults.size) {
                                onIntent(BookHomeIntent.LoadNextPage)
                            }
                        }
                    }
                    if (uiState.isLoadingMore) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    color = DesignSystemThemeImpl.designSystemColor.contentAccent,
                                    modifier = Modifier.size(28.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                ArchiText(
                                    text = "결과를 더 불러오는 중...",
                                    style = DesignSystemThemeImpl.typeScale.textRegularM,
                                    color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookBookmarksPageContent(
    uiState: BookBookmarksUIState,
    onIntent: (BookBookmarksIntent) -> Unit,
) {
    val listState = rememberLazyListState()
    JankScrollWatcher(listState)

    Scaffold(
        containerColor = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel0,
        bottomBar = {
            BookBottomBar(
                selected = BookTab.BOOKMARKS,
                onExplore = { onIntent(BookBookmarksIntent.OpenExplore) },
                onBookmarks = {},
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(DesignSystemThemeImpl.designSystemColor.bgDefaultLevel0)
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                BookTopBar(title = "BookPin", showMenu = true)
            }
            item {
                Column {
                    ArchiText(
                        text = "북마크",
                        style = DesignSystemThemeImpl.typeScale.titleStrongL,
                        color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ArchiText(
                        text = "저장한 책 ${uiState.books.size}권",
                        style = DesignSystemThemeImpl.typeScale.textRegularL,
                        color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
                    )
                }
            }
            when {
                uiState.isLoading && uiState.books.isEmpty() -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = DesignSystemThemeImpl.designSystemColor.contentAccent)
                        }
                    }
                }

                uiState.books.isEmpty() -> {
                    item {
                        EmptyInlineMessage(
                            text = stringResource(CommonR.string.book_bookmark_empty),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                else -> {
                    items(uiState.books, key = { it.id }) { item ->
                        BookBookmarkListCard(
                            item = item,
                            onClick = { onIntent(BookBookmarksIntent.OpenDetail(item.id)) },
                            onBookmarkClick = { onIntent(BookBookmarksIntent.DeleteBookmark(item.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BookDetailPageContent(
    uiState: BookDetailUIState,
    onIntent: (BookDetailIntent) -> Unit,
) {
    val book = uiState.book
    val uriHandler = LocalUriHandler.current
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel0,
        bottomBar = {
            Surface(
                color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = { if (book.url.isNotBlank()) uriHandler.openUri(book.url) },
                    enabled = book.url.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DesignSystemThemeImpl.designSystemColor.contentAccent,
                        contentColor = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .fillMaxWidth(),
                ) {
                    ArchiText(
                        text = stringResource(CommonR.string.book_open_external),
                        style = DesignSystemThemeImpl.typeScale.textStrongL,
                        color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Image(
                        painter = painterResource(R.drawable.ic_external_24),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DesignSystemThemeImpl.designSystemColor.bgDefaultLevel0)
                .padding(innerPadding)
                .verticalScroll(scrollState),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BookIconButton(
                    iconRes = R.drawable.ic_arrow_back_24,
                    contentDescription = stringResource(CommonR.string.nav_back_button),
                    onClick = { onIntent(BookDetailIntent.Back) },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BookIconButton(
                        iconRes = if (uiState.isBookmarked) R.drawable.ic_bookmark_24 else R.drawable.ic_bookmark_border_24,
                        contentDescription = "Bookmark",
                        selected = uiState.isBookmarked,
                        onClick = { onIntent(BookDetailIntent.ToggleBookmark) },
                    )
                    BookIconButton(
                        iconRes = R.drawable.ic_share_24,
                        contentDescription = "Open",
                        onClick = { if (book.url.isNotBlank()) uriHandler.openUri(book.url) },
                    )
                }
            }
            BookCover(
                thumbnail = book.thumbnail,
                modifier = Modifier
                    .widthIn(max = 260.dp)
                    .fillMaxWidth(0.68f)
                    .aspectRatio(0.72f)
                    .align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(22.dp))
            StatusPill(
                text = book.status.ifBlank { "정보 없음" },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(10.dp))
            ArchiText(
                text = book.title.ifBlank { "제목 없음" },
                style = DesignSystemThemeImpl.typeScale.titleStrongL,
                color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = Int.MAX_VALUE,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            ArchiText(
                text = book.authors.toAuthorsText(),
                style = DesignSystemThemeImpl.typeScale.textRegularL,
                color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            )
            Spacer(modifier = Modifier.height(26.dp))
            DetailInfoGrid(book = book, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(28.dp))
            SectionTitle(text = "책 소개", modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                ArchiText(
                    text = book.contents.ifBlank { "책 소개가 없습니다." },
                    style = DesignSystemThemeImpl.typeScale.textRegularL,
                    color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel2,
                    maxLines = Int.MAX_VALUE,
                    modifier = Modifier.padding(22.dp),
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun BookTopBar(
    title: String,
    showMenu: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(72.dp)
            .background(DesignSystemThemeImpl.designSystemColor.bgDefaultLevel0)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (showMenu) {
            BookIconButton(
                iconRes = R.drawable.ic_menu_24,
                contentDescription = "Menu",
                tintAccent = true,
                onClick = {},
            )
        }
        ArchiText(
            text = title,
            style = DesignSystemThemeImpl.typeScale.titleStrongL,
            color = DesignSystemThemeImpl.designSystemColor.contentAccent,
            maxLines = 1,
        )
    }
    HorizontalDivider(
        thickness = 0.5.dp,
        color = DesignSystemThemeImpl.designSystemColor.borderDefaultLevel1,
    )
}

@Composable
private fun BookSearchField(
    query: String,
    hint: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DesignSystemThemeImpl.designSystemColor.borderDefaultLevel1),
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_search_24),
                contentDescription = null,
                colorFilter = ColorFilter.tint(DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3),
                modifier = Modifier.size(24.dp),
            )
            Box(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = DesignSystemThemeImpl.typeScale.textRegularL.copy(
                        color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
                    ),
                    cursorBrush = SolidColor(DesignSystemThemeImpl.designSystemColor.contentAccent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (query.isBlank()) {
                    ArchiText(
                        text = hint,
                        style = DesignSystemThemeImpl.typeScale.textRegularL,
                        color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
                        maxLines = 1,
                    )
                }
            }
            if (query.isNotBlank()) {
                BookIconButton(
                    iconRes = R.drawable.ic_close_24,
                    contentDescription = stringResource(CommonR.string.search_clear),
                    onClick = onClear,
                    compact = true,
                )
            }
        }
    }
}

@Composable
private fun ChipSection(
    title: String,
    chips: ImmutableList<String>,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    filled: Boolean = false,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = title, trailingText = trailingText)
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            chips.take(2).forEach { chip ->
                QueryChip(text = chip, filled = filled, onClick = { onClick(chip) })
            }
        }
        if (chips.size > 2) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                chips.drop(2).take(2).forEach { chip ->
                    QueryChip(text = chip, filled = filled, onClick = { onClick(chip) })
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    onTrailingClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ArchiText(
            text = title,
            style = DesignSystemThemeImpl.typeScale.textStrongL,
            color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
        )
        if (trailingText != null) {
            ArchiText(
                text = trailingText,
                style = DesignSystemThemeImpl.typeScale.textRegularM,
                color = DesignSystemThemeImpl.designSystemColor.contentAccent,
                modifier = Modifier.clickable(enabled = onTrailingClick != null) { onTrailingClick?.invoke() },
            )
        }
    }
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(DesignSystemThemeImpl.designSystemColor.contentAccent),
        )
        ArchiText(
            text = text,
            style = DesignSystemThemeImpl.typeScale.textStrongL,
            color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
        )
    }
}

@Composable
private fun QueryChip(
    text: String,
    filled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        color = if (filled) {
            DesignSystemThemeImpl.designSystemColor.bgDefaultLevel2
        } else {
            DesignSystemThemeImpl.designSystemColor.bgDefaultLevel0
        },
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, DesignSystemThemeImpl.designSystemColor.borderDefaultLevel1),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        ArchiText(
            text = text,
            style = DesignSystemThemeImpl.typeScale.textRegularL,
            color = DesignSystemThemeImpl.designSystemColor.contentAccent,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun SortChip(
    sort: BookSort,
    onClick: () -> Unit,
) {
    Surface(
        color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, DesignSystemThemeImpl.designSystemColor.borderDefaultLevel1),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        ArchiText(
            text = if (sort == BookSort.ACCURACY) "정확도순" else "발간일순",
            style = DesignSystemThemeImpl.typeScale.textRegularM,
            color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        )
    }
}

@Composable
private fun BookmarkPreviewCard(
    item: BookItemUiState,
    onClick: () -> Unit,
    onBookmarkClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onClick),
    ) {
        Box {
            BookCover(
                thumbnail = item.thumbnail,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.74f),
            )
            BookmarkButton(
                isBookmarked = item.isBookmarked,
                onClick = onBookmarkClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        ArchiText(
            text = item.title,
            style = DesignSystemThemeImpl.typeScale.textRegularL,
            color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        ArchiText(
            text = item.authorsText,
            style = DesignSystemThemeImpl.typeScale.textRegularM,
            color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BookResultCard(
    item: BookItemUiState,
    onClick: () -> Unit,
    onBookmarkClick: () -> Unit,
) {
    Surface(
        color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DesignSystemThemeImpl.designSystemColor.borderDefaultLevel1),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(
                thumbnail = item.thumbnail,
                modifier = Modifier
                    .width(98.dp)
                    .aspectRatio(0.72f),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 132.dp),
            ) {
                ArchiText(
                    text = item.title,
                    style = DesignSystemThemeImpl.typeScale.textStrongM,
                    color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                ArchiText(
                    text = "${item.authorsText} · ${item.publisherText}",
                    style = DesignSystemThemeImpl.typeScale.textRegularM,
                    color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.weight(1f))
                ArchiText(
                    text = item.priceText,
                    style = DesignSystemThemeImpl.typeScale.textStrongL,
                    color = DesignSystemThemeImpl.designSystemColor.contentAccent,
                    maxLines = 1,
                )
            }
            BookmarkButton(isBookmarked = item.isBookmarked, onClick = onBookmarkClick)
        }
    }
}

@Composable
private fun BookBookmarkListCard(
    item: BookItemUiState,
    onClick: () -> Unit,
    onBookmarkClick: () -> Unit,
) {
    Surface(
        color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DesignSystemThemeImpl.designSystemColor.borderDefaultLevel1),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BookCover(
                thumbnail = item.thumbnail,
                modifier = Modifier
                    .width(112.dp)
                    .aspectRatio(0.72f),
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    ArchiText(
                        text = item.title,
                        style = DesignSystemThemeImpl.typeScale.textStrongL,
                        color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    BookmarkButton(isBookmarked = true, onClick = onBookmarkClick)
                }
                Spacer(modifier = Modifier.height(8.dp))
                ArchiText(
                    text = item.authorsText,
                    style = DesignSystemThemeImpl.typeScale.textRegularL,
                    color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(12.dp))
                StatusPill(text = item.statusText)
                Spacer(modifier = Modifier.height(18.dp))
                ArchiText(
                    text = item.priceText,
                    style = DesignSystemThemeImpl.typeScale.textStrongM,
                    color = DesignSystemThemeImpl.designSystemColor.contentAccent,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun BookCover(
    thumbnail: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = DesignSystemThemeImpl.designSystemColor.borderDefaultLevel2,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DesignSystemThemeImpl.designSystemColor.borderDefaultLevel1),
        modifier = modifier,
    ) {
        if (thumbnail.isBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DesignSystemThemeImpl.designSystemColor.borderDefaultLevel2),
                contentAlignment = Alignment.Center,
            ) {
                ArchiText(
                    text = "BookPin",
                    style = DesignSystemThemeImpl.typeScale.textStrongM,
                    color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
                )
            }
        } else {
            AsyncImage(
                model = thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun BookmarkButton(
    isBookmarked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
        shape = RoundedCornerShape(50),
        shadowElevation = 1.dp,
        modifier = modifier.size(42.dp),
    ) {
        BookIconButton(
            iconRes = if (isBookmarked) R.drawable.ic_bookmark_24 else R.drawable.ic_bookmark_border_24,
            contentDescription = "Bookmark",
            selected = isBookmarked,
            compact = true,
            onClick = onClick,
        )
    }
}

@Composable
private fun DetailInfoGrid(
    book: BookVO,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            DetailInfoCard(label = "PUBLISHER", value = book.publisher.ifBlank { "정보 없음" }, modifier = Modifier.weight(1f))
            DetailInfoCard(label = "PUBLISHED DATE", value = book.datetime.toPublishedDateText(), modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            DetailInfoCard(label = "ISBN", value = book.isbn.ifBlank { "정보 없음" }, modifier = Modifier.weight(1f))
            DetailInfoCard(label = "PRICE", value = book.displayPrice.toPriceText(), accent = true, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun DetailInfoCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    Surface(
        color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DesignSystemThemeImpl.designSystemColor.borderDefaultLevel1),
        shadowElevation = 1.dp,
        modifier = modifier.heightIn(min = 96.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ArchiText(
                text = label,
                style = DesignSystemThemeImpl.typeScale.textRegularM,
                color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
                maxLines = 1,
            )
            ArchiText(
                text = value,
                style = DesignSystemThemeImpl.typeScale.textStrongM,
                color = if (accent) DesignSystemThemeImpl.designSystemColor.contentAccent else DesignSystemThemeImpl.designSystemColor.contentDefaultLevel0,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel2,
        shape = RoundedCornerShape(50),
        modifier = modifier,
    ) {
        ArchiText(
            text = text,
            style = DesignSystemThemeImpl.typeScale.textRegularM,
            color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel2,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun EmptyInlineMessage(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DesignSystemThemeImpl.designSystemColor.borderDefaultLevel1),
        modifier = modifier,
    ) {
        ArchiText(
            text = text,
            style = DesignSystemThemeImpl.typeScale.textRegularL,
            color = DesignSystemThemeImpl.designSystemColor.contentDefaultLevel3,
            maxLines = Int.MAX_VALUE,
            modifier = Modifier.padding(20.dp),
        )
    }
}

@Composable
private fun BookBottomBar(
    selected: BookTab,
    onExplore: () -> Unit,
    onBookmarks: () -> Unit,
) {
    Surface(
        color = DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 10.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomBarItem(
                label = "Explore",
                iconRes = R.drawable.ic_explore_24,
                selected = selected == BookTab.EXPLORE,
                onClick = onExplore,
            )
            BottomBarItem(
                label = "Bookmarks",
                iconRes = if (selected == BookTab.BOOKMARKS) R.drawable.ic_bookmark_24 else R.drawable.ic_bookmark_border_24,
                selected = selected == BookTab.BOOKMARKS,
                onClick = onBookmarks,
            )
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    @DrawableRes iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val color = if (selected) {
        DesignSystemThemeImpl.designSystemColor.contentAccent
    } else {
        DesignSystemThemeImpl.designSystemColor.contentDefaultLevel2
    }
    Surface(
        color = if (selected) {
            DesignSystemThemeImpl.designSystemColor.bgDefaultLevel2
        } else {
            DesignSystemThemeImpl.designSystemColor.bgDefaultLevel1
        },
        shape = RoundedCornerShape(50),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(color),
                modifier = Modifier.size(22.dp),
            )
            ArchiText(
                text = label,
                style = DesignSystemThemeImpl.typeScale.textRegularM,
                color = color,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun BookIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    tintAccent: Boolean = false,
    compact: Boolean = false,
) {
    val tint = when {
        selected || tintAccent -> DesignSystemThemeImpl.designSystemColor.contentAccent
        else -> DesignSystemThemeImpl.designSystemColor.contentDefaultLevel1
    }
    IconButton(
        onClick = onClick,
        modifier = modifier.size(if (compact) 32.dp else 44.dp),
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.size(if (compact) 20.dp else 26.dp),
        )
    }
}

private enum class BookTab {
    EXPLORE,
    BOOKMARKS,
}
