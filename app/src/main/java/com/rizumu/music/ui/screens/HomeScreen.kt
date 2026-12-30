package com.rizumu.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rizumu.music.BuildConfig
import com.rizumu.music.data.charts.ChartEntry
import com.rizumu.music.data.charts.ChartRegion
import com.rizumu.music.data.charts.ChartRepository
import com.rizumu.music.data.local.UserLibrary
import com.rizumu.music.data.yt.YoutubeTrack
import com.rizumu.music.playback.EqualizerController
import com.rizumu.music.playback.PlaybackManager
import com.rizumu.music.ui.components.ArtworkCard
import com.rizumu.music.ui.components.BouncyEntrance
import com.rizumu.music.ui.components.bouncyClick
import com.rizumu.music.ui.components.EmptyState
import com.rizumu.music.ui.components.EqualizerSheet
import com.rizumu.music.ui.components.ErrorState
import com.rizumu.music.ui.components.GlassIconButton
import com.rizumu.music.ui.components.GlassSheet
import com.rizumu.music.ui.components.LocalSheetDismiss
import com.rizumu.music.ui.components.GlassSurface
import com.rizumu.music.ui.components.LocalBottomContentPadding
import com.rizumu.music.ui.components.NowPlayingBars
import com.rizumu.music.ui.components.SectionHeader
import com.rizumu.music.ui.components.SkeletonBox
import com.rizumu.music.ui.components.SkeletonCardColumn
import com.rizumu.music.ui.components.SkeletonTrackRow
import com.rizumu.music.ui.components.TrackArtwork
import com.rizumu.music.ui.components.TrackRow
import com.rizumu.music.ui.components.SongActionSheet
import com.rizumu.music.ui.home.HomeViewModel
import com.rizumu.music.ui.artwork.ArtworkProfile
import com.rizumu.music.ui.theme.FtxAccent
import com.rizumu.music.ui.theme.FtxBlack
import com.rizumu.music.ui.theme.FtxRadius
import com.rizumu.music.ui.theme.FtxText
import com.rizumu.music.ui.theme.FtxTextMuted
import com.rizumu.music.ui.theme.FtxWarning
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val HomeSectionGap = 28.dp

private data class GenreItem(
    val label: String,
    val query: String,
    val tagline: String,
    val icon: ImageVector,
)

private val GENRES = listOf(
    GenreItem("Lofi", "lofi", "Santai & fokus", Icons.Rounded.Bedtime),
    GenreItem("Pop Indonesia", "pop indonesia", "Hits lokal", Icons.Rounded.MusicNote),
    GenreItem("Rock", "rock", "Energi tinggi", Icons.Rounded.Bolt),
    GenreItem("Jazz", "jazz", "Malam santai", Icons.Rounded.Piano),
    GenreItem("Dangdut", "dangdut", "Pesta & koplo", Icons.Rounded.Celebration),
    GenreItem("Acoustic", "acoustic", "Hangat & akustik", Icons.Rounded.GraphicEq),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    playback: PlaybackManager,
    charts: ChartRepository,
    equalizer: EqualizerController,
    checkingUpdate: Boolean,
    onCheckUpdate: () -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenCategory: (label: String, query: String) -> Unit,
    onOpenPlayer: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
) {
    val viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            initializer { HomeViewModel(playback.youtube, charts) }
        },
    )
    val ui by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.refreshOnOpen()
    }
    val playerState by playback.state.collectAsStateWithLifecycle()
    val library by UserLibrary.state.collectAsStateWithLifecycle()
    var showInfo by remember { mutableStateOf(false) }
    var showEqualizer by remember { mutableStateOf(false) }
    var showRegionPicker by remember { mutableStateOf(false) }
    var showAllTrending by remember { mutableStateOf(false) }
    var optionsTrack by remember { mutableStateOf<YoutubeTrack?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }
    val bottomContentPadding = LocalBottomContentPadding.current
    val recentTracks = library.recent
    val recentGridTracks = recentTracks.take(4)
    val recentGridIds = recentGridTracks.map { it.videoId }.toSet()
    val recommendedTracks = ui.recommended.items
        .filterNot { it.videoId in recentGridIds }
        .distinctBy { it.videoId }
    val recentSeed = recentTracks.firstOrNull()?.videoId
    val recommendationSource = recentTracks.firstOrNull()?.let { it.artist.ifBlank { it.title } }

    LaunchedEffect(recentSeed) {
        viewModel.ensureRecommended()
    }

    Box(Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp + bottomContentPadding),
    ) {
        item {
            HomeHeader(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                onInfo = { showInfo = true },
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                shape = RoundedCornerShape(FtxRadius.pill),
                fillAlpha = 0.8f,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                onClick = { onOpenSearch("") },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = FtxTextMuted,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.size(10.dp))
                    Text(
                        text = "Cari lagu, artis, atau playlist",
                        style = MaterialTheme.typography.bodyLarge,
                        color = FtxTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (recentGridTracks.isNotEmpty()) {
            item {
                Spacer(Modifier.height(HomeSectionGap))
                SectionHeader(
                    title = "Baru diputar",
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    recentGridTracks.chunked(2).forEachIndexed { rowIndex, rowTracks ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowTracks.forEachIndexed { columnIndex, track ->
                                val index = rowIndex * 2 + columnIndex
                                BouncyEntrance(
                                    index = index,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    RecentTrackCard(
                                        track = track,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = { playback.playTracks(recentGridTracks, index) },
                                        onLongClick = { optionsTrack = track },
                                    )
                                }
                            }
                            if (rowTracks.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(HomeSectionGap))
            SectionHeader(
                title = "Rekomendasi untukmu",
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            if (recommendationSource != null) {
                Text(
                    text = "Berdasarkan ${recommendationSource}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FtxTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(horizontal = 19.dp)
                        .padding(top = 2.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            when {
                ui.recommended.loading && recommendedTracks.isEmpty() -> {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        repeat(2) { SkeletonCardColumn() }
                    }
                }
                ui.recommended.error != null && recommendedTracks.isEmpty() -> {
                    ErrorState(
                        message = ui.recommended.error!!,
                        onRetry = viewModel::retryRecommended,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )
                }
                recommendedTracks.isEmpty() -> {
                    RecommendationPrompt(onOpenSearch = { onOpenSearch("") })
                }
                else -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(recommendedTracks, key = { _, track -> track.videoId }) { index, track ->
                            BouncyEntrance(index = index) {
                                ArtworkCard(
                                    track = track,
                                    cardSize = 148.dp,
                                    onClick = {
                                        playback.playTracks(recommendedTracks, index)
                                    },
                                    onLongClick = { optionsTrack = track },
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(HomeSectionGap))
            SectionHeader(
                title = "Trending di ${ui.region.label}",
                modifier = Modifier.padding(horizontal = 18.dp),
                actionIcon = Icons.Rounded.Refresh,
                actionDescription = "Perbarui tangga lagu",
                onAction = viewModel::refreshTrending,
            )
            Spacer(Modifier.height(4.dp))
            ChartMetaRow(
                modifier = Modifier.padding(horizontal = 18.dp),
                cached = ui.trending.cached,
                loading = ui.trending.loading,
                fetchedAt = ui.trending.fetchedAt,
                source = ui.trending.source,
                regionLabel = ui.region.label,
                onRegionClick = { showRegionPicker = true },
            )
            if (ui.trending.error != null && ui.trending.entries.isNotEmpty()) {
                InlineChartError(
                    message = ui.trending.error!!,
                    onRetry = viewModel::retryTrending,
                )
            }
            Spacer(Modifier.height(8.dp))
            when {
                ui.trending.loading && ui.trending.entries.isEmpty() -> {
                    GlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        shape = RoundedCornerShape(FtxRadius.lg),
                        fillAlpha = 0.30f,
                        tintAlpha = 0.040f,
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 4.dp),
                    ) {
                        Column {
                            repeat(3) { SkeletonTrackRow() }
                        }
                    }
                }
                ui.trending.error != null && ui.trending.entries.isEmpty() -> {
                    ErrorState(
                        message = ui.trending.error!!,
                        onRetry = viewModel::retryTrending,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                }
                ui.trending.entries.isEmpty() -> {
                    EmptyState(
                        title = "Tangga lagu kosong",
                        message = "Sumber tidak menyediakan tangga lagu untuk wilayah ini.",
                        actionLabel = "Pilih wilayah",
                        onAction = { showRegionPicker = true },
                    )
                }
                else -> {
                    val tracks = ui.trending.entries.map { it.toTrack() }
                    TrendingChartCard(
                        entries = ui.trending.entries,
                        mediaId = playerState.mediaId,
                        isPlaying = playerState.isPlaying,
                        isBuffering = playerState.isBuffering,
                        onPlay = { index -> playback.playTracks(tracks, index) },
                        onOptions = { optionsTrack = it },
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = { showAllTrending = true }) {
                            Text(
                                text = "Lihat semua",
                                style = MaterialTheme.typography.labelLarge,
                                color = FtxAccent,
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(HomeSectionGap))
            SectionHeader(
                title = "Tangga Global",
                modifier = Modifier.padding(horizontal = 18.dp),
                actionIcon = Icons.Rounded.Refresh,
                actionDescription = "Perbarui tangga lagu",
                onAction = viewModel::refreshGlobal,
            )
            Spacer(Modifier.height(4.dp))
            ChartMetaRow(
                modifier = Modifier.padding(horizontal = 18.dp),
                cached = ui.global.cached,
                loading = ui.global.loading,
                fetchedAt = ui.global.fetchedAt,
                source = ui.global.source,
            )
            if (ui.global.error != null && ui.global.entries.isNotEmpty()) {
                InlineChartError(
                    message = ui.global.error!!,
                    onRetry = viewModel::retryGlobal,
                )
            }
            Spacer(Modifier.height(8.dp))
            when {
                ui.global.loading && ui.global.entries.isEmpty() -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(2) { SkeletonVideoCard() }
                    }
                }
                ui.global.error != null && ui.global.entries.isEmpty() -> {
                    ErrorState(
                        message = ui.global.error!!,
                        onRetry = viewModel::retryGlobal,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                }
                ui.global.entries.isEmpty() -> {
                    Text(
                        text = "Tangga lagu global sedang kosong.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FtxTextMuted,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    )
                }
                else -> {
                    val tracks = ui.global.entries.map { it.toTrack() }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(ui.global.entries, key = { _, entry -> entry.videoId }) { index, entry ->
                            BouncyEntrance(index = index) {
                                GlobalVideoCard(
                                    entry = entry,
                                    onClick = { playback.playTracks(tracks, index) },
                                    onLongClick = { optionsTrack = entry.toTrack() },
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(HomeSectionGap))
            SectionHeader(
                title = "Jelajahi Genre",
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(GENRES, key = { _, genre -> genre.label }) { index, genre ->
                    BouncyEntrance(index = index) {
                        GenreCard(
                            genre = genre,
                            onClick = { onOpenCategory(genre.label, genre.query) },
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(HomeSectionGap))
            Text(
                text = "Untuk penggunaan pribadi.",
                style = MaterialTheme.typography.labelMedium,
                color = FtxTextMuted,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
        }
    }

    optionsTrack?.let { track ->
        SongActionSheet(
            playback = playback,
            track = track,
            onDismiss = { optionsTrack = null },
            onOpenArtist = { artist -> onOpenSearch(artist) },
        )
    }

    if (showRegionPicker) {
        GlassSheet(
            onDismiss = { showRegionPicker = false },
            maxHeightFraction = 0.78f,
            contentPadding = PaddingValues(horizontal = 20.dp),
        ) {
            Text(
                text = "Wilayah tangga lagu",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "Sumber: tangga lagu eksternal.",
                style = MaterialTheme.typography.bodyMedium,
                color = FtxTextMuted,
            )
            Text(
                text = "Berlaku juga untuk pencarian.",
                style = MaterialTheme.typography.bodyMedium,
                color = FtxTextMuted,
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                items(ChartRegion.SELECTABLE, key = { it.code }) { region ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.selectRegion(region)
                                showRegionPicker = false
                            }
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = region.label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = region.code,
                            style = MaterialTheme.typography.labelMedium,
                            color = FtxTextMuted,
                        )
                        if (region.code == ui.region.code) {
                            Spacer(Modifier.size(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Dipilih",
                                tint = FtxAccent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAllTrending) {
        GlassSheet(
            onDismiss = { showAllTrending = false },
            maxHeightFraction = 0.86f,
            contentPadding = PaddingValues(horizontal = 14.dp),
        ) {
            val entries = ui.trending.entries
            val tracks = entries.map { it.toTrack() }
            Column(Modifier.padding(horizontal = 6.dp)) {
                Text(
                    text = "Trending di ${ui.region.label}",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = chartStatusText(
                        cached = ui.trending.cached,
                        fetchedAt = ui.trending.fetchedAt,
                        source = ui.trending.source,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = FtxTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 540.dp),
            ) {
                itemsIndexed(entries, key = { _, entry -> entry.videoId }) { index, entry ->
                    val track = entry.toTrack()
                    TrackRow(
                        track = track,
                        rank = entry.rank,
                        isCurrent = playerState.mediaId == entry.videoId,
                        isPlaying = playerState.isPlaying,
                        isBuffering = playerState.isBuffering,
                        showDuration = false,
                        onClick = {
                            playback.playTracks(tracks, index)
                            showAllTrending = false
                        },
                        onMoreClick = {
                            showAllTrending = false
                            optionsTrack = track
                        },
                    )
                }
            }
        }
    }

    if (showInfo) {
        GlassSheet(
            onDismiss = { showInfo = false },
            maxHeightFraction = 0.92f,
            contentPadding = PaddingValues(horizontal = 22.dp),
        ) {
            val dismissSheet = LocalSheetDismiss.current ?: { showInfo = false }
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "Rizumu",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Versi ${BuildConfig.VERSION_NAME} • Native Android",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FtxTextMuted,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Sumber audio dan data: YouTube. Gunakan untuk keperluan pribadi; " +
                        "streaming di luar aplikasi resmi dapat melanggar ketentuan layanan sumber.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FtxTextMuted,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Tangga lagu berasal dari sumber eksternal. " +
                        "Peringkat ditampilkan sesuai urutan sumber; data disimpan sementara " +
                        "dan dapat ditampilkan dari cache saat offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FtxTextMuted,
                )
                Spacer(Modifier.height(18.dp))
                InfoActionRow(
                    icon = Icons.Rounded.Tune,
                    label = "Equalizer",
                    supporting = "Pratinjau kontrol audio",
                    onClick = {
                        showInfo = false
                        showEqualizer = true
                    },
                )
                Spacer(Modifier.height(8.dp))
                InfoActionRow(
                    icon = Icons.Rounded.Refresh,
                    label = "Cek pembaruan",
                    supporting = if (checkingUpdate) "Memeriksa GitHub Releases..." else "Versi ${BuildConfig.VERSION_NAME}",
                    loading = checkingUpdate,
                    onClick = {
                        showInfo = false
                        onCheckUpdate()
                    },
                )
                Spacer(Modifier.height(8.dp))
                InfoActionRow(
                    icon = Icons.Rounded.Upload,
                    label = "Ekspor backup",
                    supporting = "Simpan playlist, suka, dan riwayat sebagai JSON",
                    onClick = {
                        showInfo = false
                        onExportBackup()
                    },
                )
                Spacer(Modifier.height(8.dp))
                InfoActionRow(
                    icon = Icons.Rounded.Download,
                    label = "Impor backup",
                    supporting = "Gabungkan data dari file JSON",
                    onClick = {
                        showInfo = false
                        onImportBackup()
                    },
                )
                Spacer(Modifier.height(18.dp))
                InfoActionRow(
                    icon = Icons.Rounded.DeleteSweep,
                    label = "Bersihkan data lokal",
                    supporting = "Hapus suka dan riwayat mendengarkan",
                    tint = FtxWarning,
                    onClick = { showClearConfirm = true },
                )
                Spacer(Modifier.height(16.dp))
                GlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyClick(onClick = dismissSheet),
                    shape = RoundedCornerShape(FtxRadius.md),
                    fillAlpha = 0.55f,
                    blur = false,
                    shadowElevation = 0.dp,
                    contentPadding = PaddingValues(vertical = 13.dp),
                ) {
                    Text(
                        text = "Tutup",
                        style = MaterialTheme.typography.labelLarge,
                        color = FtxText,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Bersihkan data lokal?") },
            text = {
                Text(
                    "Favorit dan riwayat mendengarkan akan dihapus dari perangkat. " +
                        "Playlist, unduhan, dan file audio tidak terhapus.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        UserLibrary.clearAll()
                        showClearConfirm = false
                        showInfo = false
                    },
                ) {
                    Text("Bersihkan", color = FtxWarning)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Batal", color = FtxTextMuted)
                }
            },
        )
    }

    if (showEqualizer) {
        EqualizerSheet(
            controller = equalizer,
            onDismiss = { showEqualizer = false },
        )
    }
    }
}

@Composable
private fun InfoActionRow(
    icon: ImageVector,
    label: String,
    supporting: String,
    onClick: () -> Unit,
    loading: Boolean = false,
    tint: androidx.compose.ui.graphics.Color = FtxText,
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(FtxRadius.md),
        fillAlpha = 0.80f,
        blur = false,
        shadowElevation = 0.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = tint,
                )
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.labelMedium,
                    color = FtxTextMuted,
                )
            }
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 1.5.dp,
                    color = FtxTextMuted,
                )
            }
        }
    }
}

@Composable
private fun ChartMetaRow(
    cached: Boolean,
    loading: Boolean,
    fetchedAt: Long?,
    source: String?,
    modifier: Modifier = Modifier,
    regionLabel: String? = null,
    onRegionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (regionLabel != null && onRegionClick != null) {
            GlassSurface(
                shape = RoundedCornerShape(FtxRadius.pill),
                fillAlpha = 0.7f,
                blur = false,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                onClick = onRegionClick,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = FtxAccent,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = regionLabel,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(Modifier.size(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = "Pilih wilayah",
                        tint = FtxTextMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Spacer(Modifier.size(10.dp))
        } else {
            Icon(
                imageVector = if (cached) Icons.Rounded.CloudOff else Icons.Rounded.Public,
                contentDescription = null,
                tint = FtxTextMuted,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.size(6.dp))
        }
        Text(
            text = chartStatusText(cached, fetchedAt, source),
            style = MaterialTheme.typography.labelSmall,
            color = FtxTextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (loading) {
            Spacer(Modifier.size(8.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(12.dp),
                strokeWidth = 1.5.dp,
                color = FtxAccent,
            )
        }
    }
}

@Composable
private fun InlineChartError(message: String, onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Gagal memperbarui: $message",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.error,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRetry) {
            Text("Coba lagi", style = MaterialTheme.typography.labelMedium, color = FtxAccent)
        }
    }
}

private fun chartStatusText(
    cached: Boolean,
    fetchedAt: Long?,
    source: String?,
): String {
    val label = source?.takeIf { it.isNotBlank() } ?: "Tangga lagu"
    val prefix = if (cached) "Cache · $label" else label
    val time = fetchedAt?.let {
        SimpleDateFormat("d MMM, HH.mm", Locale.forLanguageTag("id-ID")).format(Date(it))
    }
    return if (time == null) prefix else "$prefix · $time"
}

@Composable
private fun HomeHeader(
    modifier: Modifier = Modifier,
    onInfo: () -> Unit,
) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 4..10 -> "Selamat pagi"
            in 11..14 -> "Selamat siang"
            in 15..18 -> "Selamat sore"
            else -> "Selamat malam"
        }
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Rizumu",
            style = MaterialTheme.typography.headlineSmall,
            color = FtxText,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = greeting,
            style = MaterialTheme.typography.labelMedium,
            color = FtxTextMuted,
            maxLines = 1,
        )
        Spacer(Modifier.size(8.dp))
        GlassIconButton(
            icon = Icons.Rounded.Info,
            contentDescription = "Tentang Rizumu",
            onClick = onInfo,
            buttonSize = 36.dp,
            iconSize = 17.dp,
        )
    }
}

@Composable
private fun RecentTrackCard(
    track: YoutubeTrack,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    GlassSurface(
        modifier = modifier.bouncyClick(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(FtxRadius.lg),
        fillAlpha = 0.58f,
        blur = false,
        shadowElevation = 0.dp,
        contentPadding = PaddingValues(9.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TrackArtwork(
                url = track.thumbnailUrl,
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(11.dp),
                iconSize = 18.dp,
                videoId = track.videoId,
                profile = ArtworkProfile.MINI,
            )
            Spacer(Modifier.size(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = FtxText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = track.artist.ifBlank { "Unknown artist" },
                    style = MaterialTheme.typography.labelMedium,
                    color = FtxTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TrendingChartCard(
    entries: List<ChartEntry>,
    mediaId: String?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onPlay: (Int) -> Unit,
    onOptions: (YoutubeTrack) -> Unit,
) {
    val shown = entries.take(5)
    if (shown.isEmpty()) return
    val top = shown.first()
    val topTrack = top.toTrack()
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        shape = RoundedCornerShape(FtxRadius.lg),
        fillAlpha = 0.30f,
        tintAlpha = 0.040f,
        contentPadding = PaddingValues(vertical = 6.dp, horizontal = 6.dp),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(FtxRadius.md))
                    .bouncyClick(
                        onClick = { onPlay(0) },
                        onLongClick = { onOptions(topTrack) },
                    )
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    TrackArtwork(
                        url = topTrack.thumbnailUrl,
                        modifier = Modifier.size(84.dp),
                        shape = RoundedCornerShape(14.dp),
                        iconSize = 28.dp,
                        videoId = topTrack.videoId,
                        profile = ArtworkProfile.RECENT,
                    )
                    Box(
                        modifier = Modifier
                            .padding(7.dp)
                            .size(24.dp)
                            .background(FtxAccent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = top.rank.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = FtxBlack,
                        )
                    }
                }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = topTrack.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = FtxText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = topTrack.artist.ifBlank { "Unknown artist" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = FtxTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.size(8.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (mediaId == top.videoId) {
                        NowPlayingBars(
                            isPlaying = isPlaying,
                            isBuffering = isBuffering,
                            size = 18.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = FtxText,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            shown.drop(1).forEachIndexed { index, entry ->
                val rowIndex = index + 1
                val track = entry.toTrack()
                TrendingCompactRow(
                    entry = entry,
                    track = track,
                    isCurrent = mediaId == entry.videoId,
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    onClick = { onPlay(rowIndex) },
                    onLongClick = { onOptions(track) },
                    onMoreClick = { onOptions(track) },
                )
            }
        }
    }
}

@Composable
private fun TrendingCompactRow(
    entry: ChartEntry,
    track: YoutubeTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMoreClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .bouncyClick(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = entry.rank.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (entry.rank <= 3) FtxAccent else FtxTextMuted,
                modifier = Modifier.width(20.dp),
            )
            TrackArtwork(
                url = track.thumbnailUrl,
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(10.dp),
                iconSize = 18.dp,
                videoId = track.videoId,
                profile = ArtworkProfile.LIST,
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = FtxText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist.ifBlank { "Unknown artist" },
                    style = MaterialTheme.typography.labelMedium,
                    color = FtxTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (isCurrent) {
            NowPlayingBars(
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                modifier = Modifier.padding(start = 4.dp),
                size = 16.dp,
            )
        }
        IconButton(
            onClick = onMoreClick,
            modifier = Modifier.size(30.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "Opsi lain",
                tint = FtxTextMuted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun GlobalVideoCard(
    entry: ChartEntry,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val track = entry.toTrack()
    Column(
        modifier = Modifier
            .width(208.dp)
            .bouncyClick(onClick = onClick, onLongClick = onLongClick),
    ) {
        Box {
            TrackArtwork(
                url = track.thumbnailUrl,
                modifier = Modifier
                    .width(208.dp)
                    .height(117.dp),
                shape = RoundedCornerShape(FtxRadius.md),
                iconSize = 28.dp,
                videoId = track.videoId,
                profile = ArtworkProfile.CARD,
            )
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .size(24.dp)
                    .background(
                        if (entry.rank <= 3) FtxAccent else FtxBlack.copy(alpha = 0.72f),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = entry.rank.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (entry.rank <= 3) FtxBlack else FtxText,
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        Text(
            text = track.title,
            style = MaterialTheme.typography.titleSmall,
            color = FtxText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = track.artist.ifBlank { "Unknown artist" },
            style = MaterialTheme.typography.bodyMedium,
            color = FtxTextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SkeletonVideoCard() {
    Column(Modifier.width(208.dp)) {
        SkeletonBox(
            modifier = Modifier
                .width(208.dp)
                .height(117.dp),
            shape = RoundedCornerShape(FtxRadius.md),
        )
        Spacer(Modifier.height(10.dp))
        SkeletonBox(Modifier.fillMaxWidth(0.82f).height(12.dp))
        Spacer(Modifier.height(6.dp))
        SkeletonBox(Modifier.fillMaxWidth(0.55f).height(10.dp))
    }
}

@Composable
private fun GenreCard(
    genre: GenreItem,
    onClick: () -> Unit,
) {
    GlassSurface(
        modifier = Modifier
            .width(146.dp)
            .height(96.dp)
            .bouncyClick(pressHighlight = true, onClick = onClick),
        shape = RoundedCornerShape(FtxRadius.lg),
        fillAlpha = 0.58f,
        blur = false,
        shadowElevation = 0.dp,
        contentPadding = PaddingValues(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(FtxAccent.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = genre.icon,
                    contentDescription = null,
                    tint = FtxAccent,
                    modifier = Modifier.size(16.dp),
                )
            }
            Column {
                Text(
                    text = genre.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = FtxText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = genre.tagline,
                    style = MaterialTheme.typography.labelSmall,
                    color = FtxTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun RecommendationPrompt(
    onOpenSearch: () -> Unit,
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        shape = RoundedCornerShape(FtxRadius.lg),
        fillAlpha = 0.58f,
        blur = false,
        shadowElevation = 0.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(FtxAccent.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = FtxAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Belum ada rekomendasi",
                    style = MaterialTheme.typography.titleSmall,
                    color = FtxText,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Putar satu lagu dulu, lalu rekomendasi akan muncul di sini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FtxTextMuted,
                )
            }
            Spacer(Modifier.size(6.dp))
            TextButton(onClick = onOpenSearch) {
                Text(
                    text = "Cari",
                    style = MaterialTheme.typography.labelLarge,
                    color = FtxAccent,
                )
            }
        }
    }
}
