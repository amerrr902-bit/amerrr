package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SlideBlock
import com.example.data.model.SlideItem
import com.example.ui.components.ChapterSectionTabs
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.LocalPhotoImage
import com.example.ui.components.SlideDiagram
import com.example.ui.components.parseRichText
import com.example.ui.theme.AppTheme
import com.example.ui.theme.DiagramDarkInk
import com.example.ui.theme.PastelAmber
import com.example.ui.theme.PastelCoral
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelSky
import com.example.viewmodel.AppSection
import com.example.viewmodel.MainUiState
import kotlinx.coroutines.launch

@Composable
fun SlideViewerScreen(
    state: MainUiState,
    onBackToChapters: () -> Unit,
    onSwitchTab: (AppSection) -> Unit,
    onSlideChanged: (Int) -> Unit,
    onTogglePresentation: (Boolean) -> Unit,
    onOpenEditor: () -> Unit,
    onRestoreDefault: () -> Unit,
) {
    val subject = state.selectedSubject ?: return
    val chapter = state.selectedChapter ?: return
    val chapterKey = state.selectedChapterKey ?: return
    val slides = state.selectedContent?.slides.orEmpty()
    var showJumpMenu by remember { mutableStateOf(false) }
    var showRestoreConfirm by remember { mutableStateOf(false) }

    val canRestore = state.guruMode &&
        state.customContentKeys.contains(chapterKey) &&
        state.hasDefaultContent(chapterKey)

    if (state.presentationMode && slides.isNotEmpty()) {
        PresentationOverlay(
            slides = slides,
            initialIndex = state.slideIndex,
            onIndexChange = onSlideChanged,
            onExit = { onTogglePresentation(false) },
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ChapterSectionTabs(
            activeSection = AppSection.MATERI,
            subject = subject,
            chapterNumber = state.selectedChapterNumber,
            chapterTitle = chapter.title,
            onSwitchTab = onSwitchTab,
        )

        if (state.guruMode) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenEditor,
                    modifier = Modifier.testTag("edit_slides_button"),
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Edit Materi")
                }
                if (canRestore) {
                    OutlinedButton(onClick = { showRestoreConfirm = true }) {
                        Icon(Icons.Default.Restore, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Asli")
                    }
                }
            }
        }

        if (slides.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AppTheme.colors.border),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("📑", fontSize = 48.sp)
                    Text("Materi belum diisi", style = MaterialTheme.typography.titleLarge)
                    Text(
                        if (state.guruMode) "Tekan Edit Materi untuk menambahkan slide pertama."
                        else "Aktifkan Mode Guru untuk menambahkan materi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppTheme.colors.muted,
                        textAlign = TextAlign.Center,
                    )
                    FilledTonalButton(onClick = onBackToChapters) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Daftar Bab")
                    }
                }
            }
            return
        }

        val pagerState = rememberPagerState(
            initialPage = state.slideIndex.coerceIn(0, slides.lastIndex),
            pageCount = { slides.size },
        )
        val scope = rememberCoroutineScope()

        LaunchedEffect(pagerState.currentPage) {
            onSlideChanged(pagerState.currentPage)
        }
        LaunchedEffect(state.slideIndex) {
            if (state.slideIndex in slides.indices && pagerState.currentPage != state.slideIndex) {
                pagerState.animateScrollToPage(state.slideIndex)
            }
        }

        // Top controls bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalButton(
                onClick = onBackToChapters,
                modifier = Modifier.testTag("slides_back_chapters"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Bab", maxLines = 1)
            }
            Button(
                onClick = { onTogglePresentation(true) },
                modifier = Modifier.testTag("start_presentation_button"),
            ) {
                Icon(Icons.Default.OpenInFull, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Presentasi", maxLines = 1)
            }
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { showJumpMenu = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jump_slide_button"),
                ) {
                    Text(
                        "${pagerState.currentPage + 1}. ${slides[pagerState.currentPage].title}",
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(Icons.Default.ExpandMore, contentDescription = "Pilih slide")
                }
                DropdownMenu(
                    expanded = showJumpMenu,
                    onDismissRequest = { showJumpMenu = false },
                ) {
                    slides.forEachIndexed { idx, s ->
                        DropdownMenuItem(
                            text = { Text("${idx + 1}. ${s.title}") },
                            onClick = {
                                showJumpMenu = false
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            },
                        )
                    }
                }
            }
        }

        // Swipeable Slide Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { pageIdx ->
            SlideCardContent(
                slide = slides[pageIdx],
                isPresentation = false,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Bottom Prev / Progress / Next bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(
                onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
                enabled = pagerState.currentPage > 0,
                modifier = Modifier.testTag("slide_prev_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Slide sebelumnya")
                Spacer(Modifier.width(4.dp))
                Text("Sebelum")
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LinearProgressIndicator(
                    progress = { (pagerState.currentPage + 1).toFloat() / slides.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = AppTheme.colors.accent,
                    trackColor = AppTheme.colors.border,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${pagerState.currentPage + 1} / ${slides.size}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Button(
                onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                enabled = pagerState.currentPage < slides.lastIndex,
                modifier = Modifier.testTag("slide_next_button"),
            ) {
                Text("Berikut")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Slide berikutnya")
            }
        }
    }

    if (showRestoreConfirm) {
        ConfirmDialog(
            title = "Kembalikan Materi Asli",
            message = "Semua perubahan slide pada bab ini akan diganti kembali ke materi asli.",
            confirmLabel = "Kembalikan",
            onConfirm = {
                onRestoreDefault()
                showRestoreConfirm = false
            },
            onDismiss = { showRestoreConfirm = false },
        )
    }
}

@Composable
private fun PresentationOverlay(
    slides: List<SlideItem>,
    initialIndex: Int,
    onIndexChange: (Int) -> Unit,
    onExit: () -> Unit,
) {
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, slides.lastIndex),
        pageCount = { slides.size },
    )
    val scope = rememberCoroutineScope()
    LaunchedEffect(pagerState.currentPage) { onIndexChange(pagerState.currentPage) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Mode Presentasi · ${pagerState.currentPage + 1} / ${slides.size}",
                style = MaterialTheme.typography.titleMedium,
                color = AppTheme.colors.muted,
            )
            IconButton(
                onClick = onExit,
                modifier = Modifier.testTag("exit_presentation_button"),
            ) {
                Icon(Icons.Default.CloseFullscreen, contentDescription = "Keluar presentasi")
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { idx ->
            SlideCardContent(
                slide = slides[idx],
                isPresentation = true,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalButton(
                onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
                enabled = pagerState.currentPage > 0,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Sebelumnya")
                Spacer(Modifier.width(4.dp))
                Text("Sebelumnya")
            }
            LinearProgressIndicator(
                progress = { (pagerState.currentPage + 1).toFloat() / slides.size },
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = AppTheme.colors.accent,
                trackColor = AppTheme.colors.border,
            )
            Button(
                onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                enabled = pagerState.currentPage < slides.lastIndex,
            ) {
                Text("Berikutnya")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Berikutnya")
            }
        }
    }
}

@Composable
fun SlideCardContent(
    slide: SlideItem,
    isPresentation: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bodySize = if (isPresentation) 21.sp else 18.sp
    val bodyLine = if (isPresentation) 30.sp else 27.sp
    val titleSize = if (isPresentation) 28.sp else 24.sp

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AppTheme.colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isPresentation) 28.dp else 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = slide.title,
                fontSize = titleSize,
                lineHeight = titleSize * 1.2f,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )

            slide.blocks.forEach { block ->
                RenderSlideBlock(block, bodySize, bodyLine, context)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RenderSlideBlock(
    block: SlideBlock,
    bodySize: androidx.compose.ui.unit.TextUnit,
    bodyLine: androidx.compose.ui.unit.TextUnit,
    context: android.content.Context,
) {
    when (block.type) {
        "text" -> {
            Text(
                text = parseRichText(block.text),
                fontSize = bodySize,
                lineHeight = bodyLine,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        "list" -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                block.items.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (block.ordered) "${idx + 1}." else "•",
                            fontSize = bodySize,
                            lineHeight = bodyLine,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = parseRichText(item),
                            fontSize = bodySize,
                            lineHeight = bodyLine,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        "callout" -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height(64.dp)
                            .background(AppTheme.colors.accent),
                    )
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (block.title.isNotBlank()) {
                            Text(
                                text = block.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = parseRichText(block.text),
                            fontSize = bodySize * 0.94f,
                            lineHeight = bodyLine * 0.94f,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        "table" -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                Column(
                    modifier = Modifier.border(1.dp, AppTheme.colors.border, RoundedCornerShape(8.dp)),
                ) {
                    if (block.headers.isNotEmpty()) {
                        Row(modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer)) {
                            block.headers.forEach { h ->
                                Text(
                                    text = parseRichText(h),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .width(126.dp)
                                        .border(0.5.dp, AppTheme.colors.border)
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                    block.rows.forEach { row ->
                        Row {
                            row.forEach { cell ->
                                Text(
                                    text = parseRichText(cell),
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .width(126.dp)
                                        .border(0.5.dp, AppTheme.colors.border)
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        "boxes" -> {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 3,
            ) {
                block.boxes.forEach { boxItem ->
                    val bg: Color = when (boxItem.colorKey) {
                        "coral" -> PastelCoral
                        "amber" -> PastelAmber
                        "mint" -> PastelMint
                        else -> PastelSky
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = boxItem.title,
                                fontSize = if (boxItem.subtitle.isNotBlank()) 26.sp else 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DiagramDarkInk,
                                textAlign = TextAlign.Center,
                            )
                            if (boxItem.subtitle.isNotBlank()) {
                                Text(
                                    text = boxItem.subtitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DiagramDarkInk,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }

        "reveal" -> {
            var expanded by remember(block.title, block.text) { mutableStateOf(false) }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { expanded = !expanded },
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = block.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) "Tutup jawaban" else "Lihat jawaban",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Text(
                            text = parseRichText(block.text),
                            fontSize = bodySize * 0.94f,
                            lineHeight = bodyLine * 0.94f,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }

        "emoji" -> {
            Text(
                text = block.text,
                fontSize = 64.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
        }

        "pre" -> {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = block.text,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                )
            }
        }

        "diagram" -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SlideDiagram(
                        diagramId = block.diagramId,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                if (block.text.isNotBlank()) {
                    Text(
                        text = parseRichText(block.text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppTheme.colors.muted,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        "image" -> {
            if (block.mediaPath.isNotBlank()) {
                val align = when (block.alignment) {
                    "left" -> Alignment.Start
                    "right" -> Alignment.End
                    else -> Alignment.CenterHorizontally
                }
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                    LocalPhotoImage(
                        path = block.mediaPath,
                        contentDescription = block.title.ifBlank { "Gambar materi" },
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(block.widthPercent.coerceIn(20, 100) / 100f)
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                }
            }
        }

        "video" -> {
            if (block.mediaUrl.isNotBlank()) {
                FilledTonalButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(block.mediaUrl))
                            context.startActivity(intent)
                        }
                    },
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(block.text.ifBlank { "Buka Video" })
                }
            }
        }
    }
}
