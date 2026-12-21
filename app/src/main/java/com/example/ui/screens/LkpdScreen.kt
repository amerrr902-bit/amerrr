package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LkpdBlock
import com.example.data.model.LkpdDoc
import com.example.data.model.PrintConfig
import com.example.data.model.newUid
import com.example.print.PdfPrintHelper
import com.example.ui.components.ChapterSectionTabs
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.LocalPhotoImage
import com.example.ui.theme.AppTheme
import com.example.viewmodel.AppSection
import com.example.viewmodel.MainUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LkpdScreen(
    state: MainUiState,
    answerKeyFor: (String, String) -> String,
    onBackToChapters: () -> Unit,
    onSwitchTab: (AppSection) -> Unit,
    onSelectDoc: (Int) -> Unit,
    onPageChange: (Int) -> Unit,
    onFieldChange: (docId: String, fieldId: String, value: String) -> Unit,
    onClearForNext: (docId: String) -> Unit,
    onDuplicateDoc: (LkpdDoc) -> Unit,
    onDeleteDoc: (Int) -> Unit,
    onOpenEditor: (LkpdDoc?) -> Unit,
    onToast: (String) -> Unit,
    loadPrintConfig: suspend () -> PrintConfig,
    savePrintConfig: suspend (PrintConfig) -> Unit,
) {
    val subject = state.selectedSubject ?: return
    val chapter = state.selectedChapter ?: return
    val chapterKey = state.selectedChapterKey ?: return
    val docs = state.selectedContent?.lkpds.orEmpty()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showClearConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showPrintDialog by remember { mutableStateOf(false) }
    var showNameSuggest by remember { mutableStateOf(false) }

    val activeIdx = state.lkpdDocIndex.coerceIn(0, (docs.size - 1).coerceAtLeast(0))
    val doc = docs.getOrNull(activeIdx)
    val answers = doc?.let { state.lkpdAnswers[answerKeyFor(chapterKey, it.id)].orEmpty() }.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ChapterSectionTabs(
            activeSection = AppSection.LKPD,
            subject = subject,
            chapterNumber = state.selectedChapterNumber,
            chapterTitle = chapter.title,
            onSwitchTab = onSwitchTab,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(onClick = onBackToChapters) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Daftar Bab")
            }
            if (doc != null) {
                Button(
                    onClick = { onToast("Jawaban tersimpan di perangkat ini") },
                    modifier = Modifier.testTag("lkpd_save_btn"),
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Simpan")
                }
                OutlinedButton(
                    onClick = { showPrintDialog = true },
                    modifier = Modifier.testTag("lkpd_print_btn"),
                ) {
                    Icon(Icons.Default.Print, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Cetak / PDF")
                }
            }
            if (state.guruMode) {
                Button(
                    onClick = { onOpenEditor(null) },
                    modifier = Modifier.testTag("lkpd_add_btn"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("LKPD Baru")
                }
                if (doc != null) {
                    OutlinedButton(onClick = { onOpenEditor(doc) }) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Edit")
                    }
                    OutlinedButton(onClick = { onDuplicateDoc(doc) }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Duplikat")
                    }
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Hapus")
                    }
                }
            }
        }

        if (docs.size > 1) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                docs.forEachIndexed { idx, d ->
                    FilterChip(
                        selected = idx == activeIdx,
                        onClick = { onSelectDoc(idx) },
                        label = { Text(d.judul, maxLines = 1) },
                    )
                }
            }
        }

        if (doc == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Text(
                    text = if (state.guruMode) "Belum ada LKPD. Tekan 'LKPD Baru' untuk membuat." else "Belum ada LKPD untuk bab ini.",
                    modifier = Modifier.padding(24.dp),
                    color = AppTheme.colors.muted,
                )
            }
            return
        }

        Text("LKPD: ${doc.judul}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)

        // Student identity card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, AppTheme.colors.border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = answers["nama"].orEmpty(),
                        onValueChange = { onFieldChange(doc.id, "nama", it) },
                        label = { Text("Nama Siswa") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lkpd_nama_input"),
                        trailingIcon = if (state.students.isNotEmpty()) {
                            {
                                TextButton(onClick = { showNameSuggest = true }) {
                                    Text("Pilih")
                                }
                            }
                        } else null,
                    )
                    DropdownMenu(expanded = showNameSuggest, onDismissRequest = { showNameSuggest = false }) {
                        state.students.forEach { st ->
                            DropdownMenuItem(
                                text = { Text("${st.nama} (${st.kelas})") },
                                onClick = {
                                    showNameSuggest = false
                                    onFieldChange(doc.id, "nama", st.nama)
                                },
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = answers["kelas"].orEmpty(),
                        onValueChange = { onFieldChange(doc.id, "kelas", it) },
                        label = { Text("Kelas") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = answers["tgl"].orEmpty(),
                        onValueChange = { onFieldChange(doc.id, "tgl", it) },
                        label = { Text("Tanggal") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    "Mata pelajaran: ${subject.name}  ·  Bab ${state.selectedChapterNumber}: ${chapter.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTheme.colors.muted,
                )
            }
        }

        // Paginate blocks (page 0 = Tujuan/Alat/Langkah; subsequent pages grouped by manual "hal" or 1 per page)
        val pages = remember(doc) {
            buildLkpdPages(doc.blok)
        }
        val curPage = state.lkpdPageIndex.coerceIn(0, pages.size)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, AppTheme.colors.border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (curPage == 0) {
                    if (doc.tujuan.isNotBlank()) {
                        Text("Tujuan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(doc.tujuan, style = MaterialTheme.typography.bodyLarge)
                    }
                    if (doc.alat.isNotBlank()) {
                        Text("Alat dan Bahan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(doc.alat, style = MaterialTheme.typography.bodyLarge)
                    }
                    if (doc.langkah.isNotEmpty()) {
                        Text("Langkah Kegiatan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        doc.langkah.forEachIndexed { idx, step ->
                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                } else {
                    val blockList = pages[curPage - 1]
                    var qCounter = pages.take(curPage - 1).flatten().count { it.type in setOf("q", "a", "pg", "cocok") }
                    blockList.forEach { block ->
                        when (block.type) {
                            "img" -> {
                                if (block.imgPath.isNotBlank()) {
                                    LocalPhotoImage(
                                        path = block.imgPath,
                                        contentDescription = "Gambar pendukung LKPD",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth(block.widthPercent.coerceIn(20, 100) / 100f)
                                            .height(200.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                    )
                                }
                            }
                            "vid" -> {
                                Text(block.label, style = MaterialTheme.typography.bodyLarge)
                                if (block.videoUrl.isNotBlank()) {
                                    FilledTonalButton(onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(block.videoUrl)))
                                        }
                                    }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Buka Video")
                                    }
                                }
                            }
                            "grid" -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        block.head.forEach { h ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.width(124.dp),
                                            ) {
                                                Text(
                                                    h,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(8.dp),
                                                    style = MaterialTheme.typography.labelLarge,
                                                )
                                            }
                                        }
                                    }
                                    block.rows.forEachIndexed { ri, rowLabel ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                rowLabel,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.width(124.dp).padding(4.dp),
                                            )
                                            block.head.drop(1).forEachIndexed { ci, _ ->
                                                val cellKey = "${block.id}${ri}${ci + 1}"
                                                OutlinedTextField(
                                                    value = answers[cellKey].orEmpty(),
                                                    onValueChange = { onFieldChange(doc.id, cellKey, it) },
                                                    singleLine = true,
                                                    modifier = Modifier.width(124.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            "q" -> {
                                qCounter++
                                Text("$qCounter. ${block.label}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = answers[block.id].orEmpty(),
                                    onValueChange = { onFieldChange(doc.id, block.id, it) },
                                    singleLine = true,
                                    label = { Text("Jawaban singkat") },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            "a" -> {
                                qCounter++
                                Text("$qCounter. ${block.label}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = answers[block.id].orEmpty(),
                                    onValueChange = { onFieldChange(doc.id, block.id, it) },
                                    minLines = 3,
                                    label = { Text("Tulis jawabanmu") },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            "pg" -> {
                                qCounter++
                                Text("$qCounter. ${block.label}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                block.options.forEachIndexed { oi, opt ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        RadioButton(
                                            selected = answers[block.id] == oi.toString(),
                                            onClick = { onFieldChange(doc.id, block.id, oi.toString()) },
                                        )
                                        Text("${"ABCDEFGHIJ".getOrElse(oi) { '?' }}. $opt")
                                    }
                                }
                            }
                            "cocok" -> {
                                qCounter++
                                Text("$qCounter. ${block.label}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                val sortedRight = remember(block.kanan) { block.kanan.sorted() }
                                block.kiri.forEachIndexed { ki, leftItem ->
                                    var expanded by remember { mutableStateOf(false) }
                                    val matchKey = "${block.id}_$ki"
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text("$leftItem →", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                                        Box {
                                            OutlinedButton(onClick = { expanded = true }) {
                                                Text(answers[matchKey].orEmpty().ifBlank { "Pilih..." })
                                            }
                                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                                sortedRight.forEach { opt ->
                                                    DropdownMenuItem(
                                                        text = { Text(opt) },
                                                        onClick = {
                                                            expanded = false
                                                            onFieldChange(doc.id, matchKey, opt)
                                                        },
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
            }
        }

        // Page navigation
        val totalPages = pages.size + 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            FilledTonalButton(
                onClick = { onPageChange(curPage - 1) },
                enabled = curPage > 0,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Sebelum")
            }
            Text(
                "Halaman ${curPage + 1} dari $totalPages",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
            )
            Button(
                onClick = { onPageChange(curPage + 1) },
                enabled = curPage < totalPages - 1,
            ) {
                Text("Lanjut")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    if (answers["nama"].isNullOrBlank()) {
                        onToast("Isi nama siswa dulu")
                    } else {
                        onToast("LKPD selesai dan tersimpan. Serahkan kepada guru.")
                    }
                },
                modifier = Modifier.testTag("lkpd_finish_btn"),
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Selesaikan LKPD")
            }
            OutlinedButton(onClick = { showClearConfirm = true }) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Kosongkan untuk siswa berikutnya")
            }
        }

        if (state.guruMode && doc.rubrik.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Rubrik Penilaian (Guru)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    doc.rubrik.forEach { crit ->
                        Text("• $crit  (1 Kurang · 2 Cukup · 3 Baik · 4 Sangat baik)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    if (showClearConfirm && doc != null) {
        ConfirmDialog(
            title = "Kosongkan LKPD",
            message = "Hapus jawaban LKPD ini untuk siswa berikutnya?",
            confirmLabel = "Ya, hapus",
            onConfirm = {
                onClearForNext(doc.id)
                showClearConfirm = false
            },
            onDismiss = { showClearConfirm = false },
        )
    }
    if (showDeleteConfirm && doc != null) {
        ConfirmDialog(
            title = "Hapus LKPD",
            message = "Hapus \"${doc.judul}\" dari bab ini?",
            confirmLabel = "Ya, hapus",
            onConfirm = {
                onDeleteDoc(activeIdx)
                showDeleteConfirm = false
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
    if (showPrintDialog && doc != null) {
        PrintConfigDialog(
            title = "Pengaturan Cetak LKPD (A4)",
            loadInitial = loadPrintConfig,
            onPrint = { cfg ->
                scope.launch {
                    savePrintConfig(cfg)
                    PdfPrintHelper.printLkpd(
                        context = context,
                        settings = state.settings,
                        subjectName = subject.name,
                        chapterNumber = state.selectedChapterNumber,
                        chapterTitle = chapter.title,
                        doc = doc,
                        answers = answers,
                        config = cfg,
                    )
                }
                showPrintDialog = false
            },
            onDismiss = { showPrintDialog = false },
        )
    }
}

private fun buildLkpdPages(blocks: List<LkpdBlock>): List<List<LkpdBlock>> {
    val hasManual = blocks.any { it.type == "hal" }
    val pages = mutableListOf<List<LkpdBlock>>()
    var current = mutableListOf<LkpdBlock>()
    blocks.forEach { b ->
        if (b.type == "hal") {
            if (current.isNotEmpty()) {
                pages.add(current)
                current = mutableListOf()
            }
        } else {
            current.add(b)
            if (!hasManual && b.type !in setOf("img", "vid")) {
                pages.add(current)
                current = mutableListOf()
            }
        }
    }
    if (current.isNotEmpty()) pages.add(current)
    return pages
}

@Composable
fun PrintConfigDialog(
    title: String,
    loadInitial: suspend () -> PrintConfig,
    onPrint: (PrintConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    var cfg by remember { mutableStateOf(PrintConfig()) }
    LaunchedEffect(Unit) { cfg = loadInitial() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Ukuran huruf: ${cfg.fontSizePt} pt", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = cfg.fontSizePt.toFloat(),
                    onValueChange = { cfg = cfg.copy(fontSizePt = it.toInt()) },
                    valueRange = 9f..16f,
                    steps = 6,
                )
                Text("Jarak antarbaris: ${"%.2f".format(cfg.lineSpacing)}", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = cfg.lineSpacing,
                    onValueChange = { cfg = cfg.copy(lineSpacing = it) },
                    valueRange = 1.0f..2.0f,
                )
                Text("Baris jawaban uraian: ${cfg.essayLines}", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = cfg.essayLines.toFloat(),
                    onValueChange = { cfg = cfg.copy(essayLines = it.toInt()) },
                    valueRange = 1f..7f,
                    steps = 5,
                )
                Text("Margin halaman: ${cfg.marginLeftMm.toInt()} mm", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = cfg.marginLeftMm,
                    onValueChange = {
                        cfg = cfg.copy(marginLeftMm = it, marginRightMm = it, marginTopMm = it, marginBottomMm = it)
                    },
                    valueRange = 6f..24f,
                )
                OutlinedButton(
                    onClick = {
                        cfg = cfg.copy(
                            fontSizePt = 10,
                            lineSpacing = 1.15f,
                            questionGapMm = 1.5f,
                            marginTopMm = 9f,
                            marginBottomMm = 9f,
                            marginLeftMm = 9f,
                            marginRightMm = 9f,
                            essayLines = 2,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Paskan 1 Lembar (Rapat)")
                }
            }
        },
        confirmButton = {
            Button(onClick = { onPrint(cfg) }, modifier = Modifier.testTag("print_dialog_confirm")) {
                Icon(Icons.Default.Print, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Cetak / PDF")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
    )
}
