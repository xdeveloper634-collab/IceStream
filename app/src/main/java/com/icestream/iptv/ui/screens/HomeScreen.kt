package com.icestream.iptv.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.icestream.iptv.data.Channel
import com.icestream.iptv.data.PlaylistSources
import com.icestream.iptv.ui.ChannelUiState
import com.icestream.iptv.ui.MainViewModel
import com.icestream.iptv.ui.components.AnimatedIceBackground
import com.icestream.iptv.ui.components.FrostSpinner
import com.icestream.iptv.ui.components.FrostTitle
import com.icestream.iptv.ui.components.IceCard
import com.icestream.iptv.ui.components.IceChip
import com.icestream.iptv.ui.components.ShimmerChannelCard
import com.icestream.iptv.ui.components.StaggeredAppear
import com.icestream.iptv.ui.theme.Frost
import com.icestream.iptv.ui.theme.FrostDim
import com.icestream.iptv.ui.theme.GlassBorder
import com.icestream.iptv.ui.theme.GlassStrong
import com.icestream.iptv.ui.theme.GlassWhite
import com.icestream.iptv.ui.theme.IceBright
import com.icestream.iptv.ui.theme.IceCyan
import com.icestream.iptv.ui.theme.IceDark
import com.icestream.iptv.ui.theme.IceDeep
import com.icestream.iptv.ui.theme.IceMid

fun Int.toPersianDigits(): String {
    val fa = mapOf(
        '0' to '۰', '1' to '۱', '2' to '۲', '3' to '۳', '4' to '۴',
        '5' to '۵', '6' to '۶', '7' to '۷', '8' to '۸', '9' to '۹'
    )
    return toString().map { fa[it] ?: it }.joinToString("")
}

@Composable
fun HomeScreen(viewModel: MainViewModel, onPlay: (Channel) -> Unit) {
    val state by viewModel.state.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    var query by remember { mutableStateOf("") }
    var showFavorites by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    AnimatedIceBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 18.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                FrostTitle(text = "IceStream", fontSize = 32.sp)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { showAbout = true }) {
                    Icon(Icons.Rounded.Info, contentDescription = "درباره", tint = FrostDim)
                }
            }
            Text(
                text = "پخش زنده IPTV با گرافیک یخی",
                color = FrostDim,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(GlassWhite)
                    .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                    .padding(4.dp)
            ) {
                TabButton(
                    text = "شبکه‌های زنده",
                    selected = !showFavorites,
                    modifier = Modifier.weight(1f)
                ) { showFavorites = false }
                TabButton(
                    text = "علاقه‌مندی‌ها (${favorites.size.toPersianDigits()})",
                    selected = showFavorites,
                    modifier = Modifier.weight(1f)
                ) { showFavorites = true }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(text = "جستجوی شبکه...", color = FrostDim, fontSize = 14.sp)
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = IceBright)
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = GlassStrong,
                    unfocusedContainerColor = GlassWhite,
                    focusedBorderColor = IceCyan,
                    unfocusedBorderColor = GlassBorder,
                    cursorColor = IceCyan,
                    focusedTextColor = Frost,
                    unfocusedTextColor = Frost
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = showFavorites,
                transitionSpec = {
                    val forward = targetState
                    (fadeIn(tween(280)) + slideInHorizontally(tween(280)) {
                        if (forward) it / 5 else -it / 5
                    }) togetherWith (fadeOut(tween(280)) + slideOutHorizontally(tween(280)) {
                        if (forward) -it / 5 else it / 5
                    })
                },
                label = "homeTabs"
            ) { favMode ->
                if (favMode) {
                    FavoritesGrid(
                        favorites = favorites,
                        viewModel = viewModel,
                        onPlay = onPlay
                    )
                } else {
                    ChannelsPane(state = state, query = query, viewModel = viewModel, onPlay = onPlay)
                }
            }
        }
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text(text = "باشه", color = IceBright)
                }
            },
            title = {
                Text(text = "درباره IceStream", color = Frost, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "IceStream یک پخش‌کننده مدرن IPTV با تم یخی و انیمیشن است. " +
                        "شبکه‌ها از پروژه متن‌باز iptv-org روی گیت‌هاب دریافت می‌شوند و " +
                        "این اپلیکیشن هیچ کانالی را خودش میزبانی نمی‌کند.",
                    color = FrostDim,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            },
            containerColor = IceDark
        )
    }
}

@Composable
fun TabButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val progress = remember { Animatable(if (selected) 1f else 0f) }
    LaunchedEffect(selected) {
        progress.animateTo(if (selected) 1f else 0f, spring(dampingRatio = 0.7f, stiffness = 300f))
    }
    Box(
        modifier = modifier
            .graphicsLayer {
                val s = 0.96f + 0.04f * progress.value
                scaleX = s
                scaleY = s
            }
            .clip(RoundedCornerShape(14.dp))
            .background(lerp(Color.Transparent, IceBright.copy(alpha = 0.92f), progress.value))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = lerp(FrostDim, IceDeep, progress.value),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun ChannelsPane(
    state: ChannelUiState,
    query: String,
    viewModel: MainViewModel,
    onPlay: (Channel) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                IceChip(text = "همه", selected = state.source?.id == "global") {
                    viewModel.load(PlaylistSources.global)
                }
            }
            items(PlaylistSources.categories) { source ->
                IceChip(text = source.title, selected = state.source?.id == source.id) {
                    viewModel.load(source)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                IceChip(text = "فارسی", selected = state.source?.id == "fas") {
                    viewModel.load(PlaylistSources.persian)
                }
            }
            items(PlaylistSources.countries) { source ->
                IceChip(text = source.title, selected = state.source?.id == source.id) {
                    viewModel.load(source)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val filtered = remember(query, state.channels) {
            if (query.isBlank()) {
                state.channels
            } else {
                state.channels.filter {
                    it.name.contains(query, ignoreCase = true) ||
                        (it.group?.contains(query, ignoreCase = true) ?: false)
                }
            }
        }

        when {
            state.isLoading -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    FrostSpinner(size = 22.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "در حال دریافت شبکه‌ها از سرور...",
                        color = FrostDim,
                        fontSize = 13.sp
                    )
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(9) { ShimmerChannelCard() }
                }
            }

            state.error != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    IceCard(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.AcUnit,
                            contentDescription = null,
                            tint = IceMid,
                            modifier = Modifier.size(46.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "دریافت لیست ناموفق بود",
                            color = Frost,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.error,
                            color = FrostDim,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        IceChip(text = "تلاش دوباره", selected = true) {
                            viewModel.retry()
                        }
                    }
                }
            }

            else -> {
                Text(
                    text = "${filtered.size.toPersianDigits()} شبکه",
                    color = FrostDim,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "شبکه‌ای با این نام پیدا نشد",
                            color = FrostDim,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 150.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(filtered) { index, channel ->
                            StaggeredAppear(index = index) {
                                ChannelCard(
                                    channel = channel,
                                    isFavorite = viewModel.isFavorite(channel.url),
                                    onToggleFavorite = { viewModel.toggleFavorite(channel) },
                                    onClick = { onPlay(channel) }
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
fun FavoritesGrid(
    favorites: List<Channel>,
    viewModel: MainViewModel,
    onPlay: (Channel) -> Unit
) {
    if (favorites.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Rounded.AcUnit,
                    contentDescription = null,
                    tint = IceMid,
                    modifier = Modifier.size(60.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "هنوز شبکه‌ای به علاقه‌مندی‌ها اضافه نشده",
                    color = FrostDim,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "با زدن ستاره روی هر شبکه آن را ذخیره کن",
                    color = IceMid,
                    fontSize = 12.sp
                )
            }
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(favorites) { index, channel ->
                StaggeredAppear(index = index) {
                    ChannelCard(
                        channel = channel,
                        isFavorite = true,
                        onToggleFavorite = { viewModel.toggleFavorite(channel) },
                        onClick = { onPlay(channel) }
                    )
                }
            }
        }
    }
}

@Composable
fun ChannelCard(
    channel: Channel,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    IceCard(modifier = Modifier.fillMaxWidth().height(160.dp), onClick = onClick) {
        Box(modifier = Modifier.fillMaxWidth().height(86.dp)) {
            Icon(
                Icons.Rounded.Tv,
                contentDescription = null,
                tint = IceMid,
                modifier = Modifier.align(Alignment.Center).size(46.dp)
            )
            channel.logoUrl?.let { logo ->
                AsyncImage(
                    model = logo,
                    contentDescription = channel.name,
                    modifier = Modifier.align(Alignment.Center).size(62.dp),
                    contentScale = ContentScale.Fit
                )
            }
            val starScale by animateFloatAsState(
                targetValue = if (isFavorite) 1.15f else 1f,
                animationSpec = spring(dampingRatio = 0.35f, stiffness = 700f),
                label = "star"
            )
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "علاقه‌مندی",
                    tint = if (isFavorite) Color(0xFFFFD54F) else FrostDim,
                    modifier = Modifier.scale(starScale)
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 10.dp)) {
            Text(
                text = channel.name,
                color = Frost,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            channel.group?.let {
                Text(
                    text = it,
                    color = FrostDim,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
