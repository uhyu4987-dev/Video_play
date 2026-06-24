package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.Video

// Navigation states
sealed class Screen {
    object List : Screen()
    data class Detail(val video: Video) : Screen()
    object Admin : Screen()
}

// Elegant Dark design palette
val CinemaDark = Color(0xFF1A1C1E)
val CinemaSurface = Color(0xFF2E3033)
val CinemaSurfaceVariant = Color(0xFF45474A)
val CinemaAccentRed = Color(0xFFD0BCFF)
val CinemaAccentGold = Color(0xFFD0BCFF)
val TextPrimary = Color(0xFFE2E2E6)
val TextSecondary = Color(0xFF909094)
val DeepPurple = Color(0xFF381E72)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: VideoViewModel) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.List) }
    val context = LocalContext.current

    // Handle back button on android devices
    BackHandler(enabled = currentScreen != Screen.List) {
        currentScreen = Screen.List
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CinemaDark
    ) {
        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
            when (screen) {
                is Screen.List -> {
                    VideoListScreen(
                        viewModel = viewModel,
                        onVideoClick = { video ->
                            currentScreen = Screen.Detail(video)
                        },
                        onNavigateToAdmin = {
                            currentScreen = Screen.Admin
                        }
                    )
                }
                is Screen.Detail -> {
                    VideoDetailScreen(
                        video = screen.video,
                        onBack = { currentScreen = Screen.List },
                        onPlayClick = { videoUrl ->
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Could not open link: ${e.localizedMessage}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }
                is Screen.Admin -> {
                    AdminPanelScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = Screen.List }
                    )
                }
            }
        }
    }
}

@Composable
fun VideoListScreen(
    viewModel: VideoViewModel,
    onVideoClick: (Video) -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
    val paginatedVideos by viewModel.paginatedVideos.collectAsStateWithLifecycle()
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()
    val totalPages by viewModel.totalPages.collectAsStateWithLifecycle()

    // Filtering categories locally for interactive exploration!
    val categories = remember(allVideos) {
        listOf("All") + allVideos.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("All") }

    // Filtered list based on search and category
    val filteredVideos = remember(allVideos, selectedCategory) {
        if (selectedCategory == "All") {
            allVideos
        } else {
            allVideos.filter { it.category == selectedCategory }
        }
    }

    // Recalculate pagination for the filtered list
    val videosPerPage = viewModel.videosPerPage
    val filteredTotalPages = remember(filteredVideos) {
        if (filteredVideos.isEmpty()) 1 else kotlin.math.ceil(filteredVideos.size.toDouble() / videosPerPage).toInt()
    }

    // Local page state to reset when category changes
    var localPage by remember { mutableStateOf(1) }
    LaunchedEffect(selectedCategory) {
        localPage = 1
    }

    val displayList = remember(filteredVideos, localPage) {
        val startIndex = (localPage - 1) * videosPerPage
        if (startIndex >= filteredVideos.size) {
            emptyList()
        } else {
            val endIndex = (startIndex + videosPerPage).coerceAtMost(filteredVideos.size)
            filteredVideos.subList(startIndex, endIndex)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CinemaDark,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(CinemaDark, Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "CineStream",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp
                            ),
                            color = CinemaAccentRed
                        )
                        Text(
                            text = "LATEST UPLOADS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = TextSecondary
                        )
                    }

                    // Administrative Panel Entry Trigger Button
                    IconButton(
                        onClick = onNavigateToAdmin,
                        modifier = Modifier
                            .size(48.dp)
                            .background(CinemaSurface, CircleShape)
                            .testTag("admin_button"),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = CinemaAccentRed)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Manage Videos",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            // Category Chips Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = category == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CinemaSurface,
                            selectedContainerColor = CinemaAccentRed,
                            labelColor = TextSecondary,
                            selectedLabelColor = DeepPurple
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = CinemaSurfaceVariant,
                            selectedBorderColor = CinemaAccentRed
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            // Content Video Listing (exactly 7 per page max)
            if (displayList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MovieFilter,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No videos available in this category.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(displayList) { index, video ->
                        if (index == 0 && localPage == 1) {
                            FeaturedVideoCard(
                                video = video,
                                onClick = { onVideoClick(video) }
                            )
                        } else {
                            VideoCard(
                                video = video,
                                onClick = { onVideoClick(video) }
                            )
                        }
                    }
                    // Bottom padding inside scrollable area
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }

            // Bottom Pagination Controller (1, 2, 3, etc.)
            PaginationControl(
                currentPage = localPage,
                totalPages = filteredTotalPages,
                onPageChange = { page ->
                    localPage = page
                },
                onAdminClick = onNavigateToAdmin
            )
        }
    }
}

@Composable
fun FeaturedVideoCard(
    video: Video,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .testTag("featured_video_card_${video.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = CinemaSurface
        ),
        border = BorderStroke(1.dp, CinemaSurfaceVariant)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = video.imageUrl,
                contentDescription = "Cover for ${video.title}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Translucent gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.3f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            // Badge top right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = video.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = TextPrimary
                )
            }

            // Text content bottom left
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "FEATURED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    ),
                    color = CinemaAccentRed
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = video.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun VideoCard(
    video: Video,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("video_card_${video.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = CinemaSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, CinemaSurfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Clickable Image/Cover
            Box(
                modifier = Modifier
                    .size(width = 120.dp, height = 80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = video.imageUrl,
                    contentDescription = "Thumbnail for ${video.title}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Small Category Tag floating on Image
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = video.category,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = CinemaAccentGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Title & Description Text
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = video.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Arrow Indicator
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
fun PaginationControl(
    currentPage: Int,
    totalPages: Int,
    onPageChange: (Int) -> Unit,
    onAdminClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = CinemaDark,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous button
                IconButton(
                    onClick = { if (currentPage > 1) onPageChange(currentPage - 1) },
                    enabled = currentPage > 1,
                    modifier = Modifier
                        .background(
                            if (currentPage > 1) CinemaSurface else Color.Transparent,
                            CircleShape
                        )
                        .testTag("pagination_prev")
                ) {
                    Icon(
                        imageVector = Icons.Default.NavigateBefore,
                        contentDescription = "Previous Page",
                        tint = if (currentPage > 1) TextPrimary else TextSecondary.copy(alpha = 0.4f)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Numerical Indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (p in 1..totalPages) {
                        val isActive = p == currentPage
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) CinemaAccentRed else CinemaSurface
                                )
                                .clickable { onPageChange(p) }
                                .testTag("pagination_page_$p"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = p.toString(),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold
                                ),
                                color = if (isActive) DeepPurple else TextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Next button
                IconButton(
                    onClick = { if (currentPage < totalPages) onPageChange(currentPage + 1) },
                    enabled = currentPage < totalPages,
                    modifier = Modifier
                        .background(
                            if (currentPage < totalPages) CinemaSurface else Color.Transparent,
                            CircleShape
                        )
                        .testTag("pagination_next")
                ) {
                    Icon(
                        imageVector = Icons.Default.NavigateNext,
                        contentDescription = "Next Page",
                        tint = if (currentPage < totalPages) TextPrimary else TextSecondary.copy(alpha = 0.4f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Elegant Admin Access Portal indicator matching Design HTML
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = onAdminClick != null) { onAdminClick?.invoke() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(CinemaAccentRed, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ADMIN ACCESS PORTAL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp
                    ),
                    color = TextSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDetailScreen(
    video: Video,
    onBack: () -> Unit,
    onPlayClick: (String) -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CinemaDark,
        topBar = {
            TopAppBar(
                title = { Text("TRAILER VIEWER", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to List"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CinemaDark,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(16.dp)
        ) {
            // Large Hero cover card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black)
                    .border(1.dp, CinemaSurfaceVariant, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Background image
                AsyncImage(
                    model = video.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Translucent dimming overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                )

                // High-fidelity play player logo
                PlayButtonCustom(
                    onClick = { onPlayClick(video.videoUrl) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Category tag & release label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SuggestionChip(
                    onClick = {},
                    label = { Text(video.category) },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = CinemaAccentRed.copy(alpha = 0.15f),
                        labelColor = CinemaAccentRed
                    ),
                    border = BorderStroke(1.dp, CinemaAccentRed.copy(alpha = 0.3f))
                )

                Text(
                    text = "Streaming Now",
                    style = MaterialTheme.typography.labelMedium,
                    color = CinemaAccentGold,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Text(
                text = video.title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold
                ),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Description
            Text(
                text = video.description,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                lineHeight = 26.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Link info card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CinemaSurface),
                border = BorderStroke(1.dp, CinemaSurfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = null,
                            tint = CinemaAccentGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "External Stream Details",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Source URL:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = video.videoUrl,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                        color = CinemaAccentGold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onPlayClick(video.videoUrl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("direct_play_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaAccentRed,
                            contentColor = DeepPurple
                        )
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open External Video")
                    }
                }
            }
        }
    }
}

// Beautiful glassmorphic styled play logo
@Composable
fun PlayButtonCustom(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .size(72.dp)
            .clickable(onClick = onClick)
            .testTag("play_logo_button"),
        shape = CircleShape,
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.25f)
        ),
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.6f))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play Video",
                tint = Color.White,
                modifier = Modifier.size(42.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: VideoViewModel,
    onBack: () -> Unit
) {
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
    var isAddOpen by remember { mutableStateOf(false) }
    var videoToEdit by remember { mutableStateOf<Video?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CinemaDark,
        topBar = {
            TopAppBar(
                title = { Text("ADMIN PANEL", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to list"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            // Quick button to reload defaults if list becomes empty
                            if (allVideos.isEmpty()) {
                                viewModel.addVideo(
                                    "Big Buck Bunny",
                                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg",
                                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                                    "A large rabbit deals with three mischievous rodents.",
                                    "Animation"
                                )
                            }
                        },
                        enabled = allVideos.isEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Restore Default",
                            tint = if (allVideos.isEmpty()) CinemaAccentGold else TextSecondary.copy(alpha = 0.3f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CinemaDark,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { isAddOpen = true },
                containerColor = CinemaAccentRed,
                contentColor = DeepPurple,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Video") },
                modifier = Modifier.testTag("add_video_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Content Management",
                style = MaterialTheme.typography.titleMedium,
                color = CinemaAccentGold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Text(
                text = "Manage existing links, cover images, and streams safely. Newly added videos appear on Page 1.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (allVideos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Database is empty. Click Restore or the FAB to populate.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allVideos) { video ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_item_${video.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CinemaSurface),
                            border = BorderStroke(1.dp, CinemaSurfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Mini Image
                                Box(
                                    modifier = Modifier
                                        .size(60.dp, 40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black)
                                ) {
                                    AsyncImage(
                                        model = video.imageUrl,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Video Information details
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = video.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = video.category,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CinemaAccentGold
                                    )
                                }

                                // Actions
                                Row {
                                    IconButton(
                                        onClick = { videoToEdit = video },
                                        modifier = Modifier.testTag("edit_video_button_${video.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Video",
                                            tint = TextPrimary
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteVideo(video.id) },
                                        modifier = Modifier.testTag("delete_video_button_${video.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Video",
                                            tint = CinemaAccentRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal forms for adding/editing items
    if (isAddOpen) {
        AddEditVideoDialog(
            titleText = "Add Video Link",
            onDismiss = { isAddOpen = false },
            onConfirm = { title, imageUrl, videoUrl, desc, category ->
                viewModel.addVideo(title, imageUrl, videoUrl, desc, category)
                isAddOpen = false
            }
        )
    }

    videoToEdit?.let { video ->
        AddEditVideoDialog(
            titleText = "Edit Video Link",
            initialVideo = video,
            onDismiss = { videoToEdit = null },
            onConfirm = { title, imageUrl, videoUrl, desc, category ->
                viewModel.editVideo(video.id, title, imageUrl, videoUrl, desc, category)
                videoToEdit = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditVideoDialog(
    titleText: String,
    initialVideo: Video? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(initialVideo?.title ?: "") }
    var imageUrl by remember { mutableStateOf(initialVideo?.imageUrl ?: "") }
    var videoUrl by remember { mutableStateOf(initialVideo?.videoUrl ?: "") }
    var description by remember { mutableStateOf(initialVideo?.description ?: "") }
    var category by remember { mutableStateOf(initialVideo?.category ?: "Movie") }

    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight()
                .padding(16.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, CinemaSurfaceVariant, RoundedCornerShape(24.dp)),
            color = CinemaSurface
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = CinemaAccentGold
                )

                // Presets Helper Row for testing
                Column {
                    Text("Presets for Cover/Thumbnail URLs:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Bunny", "Sintel", "Steel").forEach { presetName ->
                            val url = when (presetName) {
                                "Bunny" -> "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg"
                                "Sintel" -> "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg"
                                else -> "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg"
                            }
                            AssistChip(
                                onClick = { imageUrl = url },
                                label = { Text(presetName) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = CinemaSurfaceVariant,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                    }
                }

                // Presets Helper for Stream Video URLs
                Column {
                    Text("Presets for playable Stream URLs:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Bunny MP4", "Sintel MP4").forEach { presetName ->
                            val url = when (presetName) {
                                "Bunny MP4" -> "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
                                else -> "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
                            }
                            AssistChip(
                                onClick = { videoUrl = url },
                                label = { Text(presetName) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = CinemaSurfaceVariant,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = CinemaSurfaceVariant)

                // Input field for Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Video Title") },
                    modifier = Modifier.fillMaxWidth().testTag("input_title"),
                    singleLine = true
                )

                // Input field for Category
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Action, Demo)") },
                    modifier = Modifier.fillMaxWidth().testTag("input_category"),
                    singleLine = true
                )

                // Input field for Cover Image URL
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Cover Image URL") },
                    modifier = Modifier.fillMaxWidth().testTag("input_image_url"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                )

                // Input field for Playable Video URL
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("Stream Playable Link (Video URL)") },
                    modifier = Modifier.fillMaxWidth().testTag("input_video_url"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                )

                // Input field for description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Description") },
                    modifier = Modifier.fillMaxWidth().testTag("input_description"),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Actions buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.testTag("dialog_cancel")) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isBlank() || imageUrl.isBlank() || videoUrl.isBlank() || description.isBlank()) {
                                Toast.makeText(context, "Please fill in all details", Toast.LENGTH_SHORT).show()
                            } else if (!imageUrl.startsWith("http") || !videoUrl.startsWith("http")) {
                                Toast.makeText(context, "URLs must start with http or https", Toast.LENGTH_SHORT).show()
                            } else {
                                onConfirm(title, imageUrl, videoUrl, description, category)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaAccentRed),
                        modifier = Modifier.testTag("dialog_confirm")
                    ) {
                        Text("Save Details")
                    }
                }
            }
        }
    }
}
