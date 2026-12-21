package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.EvalConfig
import com.example.data.model.EvalQuestion
import com.example.data.model.LkpdBlock
import com.example.data.model.LkpdDoc
import com.example.data.model.SlideBlock
import com.example.data.model.SlideItem
import com.example.data.model.newUid
import com.example.ui.components.ModalHeaderBar
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlideEditorDialog(
    initialSlides: List<SlideItem>,
    initialIndex: Int,
    onPickImage: suspend (Uri) -> String?,
    onSave: (List<SlideItem>) -> Unit,
    onDismiss: () -> Unit,
) {
    val slides = remember {
        mutableStateListOf<SlideItem>().apply {
            addAll(initialSlides.ifEmpty { listOf(SlideItem(title = "Slide 1", blocks = listOf(SlideBlock(type = "text", text = "Tulis penjelasan di sini.")))) })
        }
    }
    var curIdx by remember { mutableIntStateOf(initialIndex.coerceIn(0, slides.lastIndex)) }
    var previewMode by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val imgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && curIdx in slides.indices) {
            scope.launch {
                val path = onPickImage(uri)
                if (path != null) {
                    val s = slides[curIdx]
                    slides[curIdx] = s.copy(blocks = s.blocks + SlideBlock(type = "image", mediaPath = path, widthPercent = 85))
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                ModalHeaderBar(
                    title = "Editor Materi (${slides.size} slide)",
                    onClose = onDismiss,
                    actions = {
                        IconButton(onClick = { previewMode = !previewMode }) {
                            Icon(Icons.Default.Visibility, contentDescription = "Pratinjau", tint = AppTheme.colors.sidebarText)
                        }
                        IconButton(onClick = { onSave(slides.toList()) }) {
                            Icon(Icons.Default.Save, contentDescription = "Simpan materi", tint = AppTheme.colors.accent)
                        }
                    },
                )

                val current = slides.getOrNull(curIdx)
                if (previewMode && current != null) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SlideCardContent(slide = current, isPresentation = false, modifier = Modifier.weight(1f))
                        Button(onClick = { previewMode = false }, modifier = Modifier.fillMaxWidth()) {
                            Text("Kembali Mengedit")
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Slide selector pills
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            slides.forEachIndexed { i, s ->
                                FilterChip(
                                    selected = i == curIdx,
                                    onClick = { curIdx = i },
                                    label = { Text("${i + 1}. ${s.title.take(14)}") },
                                )
                            }
                            FilledTonalButton(onClick = {
                                val insertAt = (curIdx + 1).coerceAtMost(slides.size)
                                slides.add(insertAt, SlideItem(title = "Slide Baru", blocks = listOf(SlideBlock(type = "text", text = "Tulis isi slide di sini."))))
                                curIdx = insertAt
                            }) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Slide")
                            }
                        }

                        if (current != null) {
                            OutlinedTextField(
                                value = current.title,
                                onValueChange = { slides[curIdx] = current.copy(title = it) },
                                label = { Text("Judul Slide") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(enabled = curIdx > 0, onClick = {
                                    val tmp = slides[curIdx]; slides[curIdx] = slides[curIdx - 1]; slides[curIdx - 1] = tmp; curIdx--
                                }) { Icon(Icons.Default.ArrowUpward, contentDescription = "Geser naik") }
                                OutlinedButton(enabled = curIdx < slides.lastIndex, onClick = {
                                    val tmp = slides[curIdx]; slides[curIdx] = slides[curIdx + 1]; slides[curIdx + 1] = tmp; curIdx++
                                }) { Icon(Icons.Default.ArrowDownward, contentDescription = "Geser turun") }
                                OutlinedButton(onClick = {
                                    val dup = current.copy(id = newUid("sl"))
                                    slides.add(curIdx + 1, dup)
                                    curIdx++
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Duplikat")
                                }
                                OutlinedButton(onClick = {
                                    slides.removeAt(curIdx)
                                    curIdx = (curIdx - 1).coerceAtLeast(0)
                                }, enabled = slides.size > 1) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus slide", tint = MaterialTheme.colorScheme.error)
                                }
                            }

                            current.blocks.forEachIndexed { bi, b ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, AppTheme.colors.border),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Blok ${bi + 1}: ${b.type.uppercase()}", fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                                            IconButton(onClick = {
                                                slides[curIdx] = current.copy(blocks = current.blocks.toMutableList().apply { removeAt(bi) })
                                            }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus blok", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                        when (b.type) {
                                            "callout", "reveal" -> {
                                                OutlinedTextField(
                                                    value = b.title,
                                                    onValueChange = { v ->
                                                        slides[curIdx] = current.copy(blocks = current.blocks.toMutableList().apply { set(bi, b.copy(title = v)) })
                                                    },
                                                    label = { Text(if (b.type == "reveal") "Pertanyaan / Ringkasan" else "Label") },
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                                OutlinedTextField(
                                                    value = b.text,
                                                    onValueChange = { v ->
                                                        slides[curIdx] = current.copy(blocks = current.blocks.toMutableList().apply { set(bi, b.copy(text = v)) })
                                                    },
                                                    label = { Text("Isi (**tebal**, *miring*)") },
                                                    minLines = 2,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                            "list" -> {
                                                OutlinedTextField(
                                                    value = b.items.joinToString("\n"),
                                                    onValueChange = { v ->
                                                        val lines = v.split("\n")
                                                        slides[curIdx] = current.copy(blocks = current.blocks.toMutableList().apply { set(bi, b.copy(items = lines)) })
                                                    },
                                                    label = { Text("Poin (satu per baris)") },
                                                    minLines = 3,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                            "video" -> {
                                                OutlinedTextField(
                                                    value = b.mediaUrl,
                                                    onValueChange = { v ->
                                                        slides[curIdx] = current.copy(blocks = current.blocks.toMutableList().apply { set(bi, b.copy(mediaUrl = v)) })
                                                    },
                                                    label = { Text("Tautan YouTube / .mp4") },
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                                OutlinedTextField(
                                                    value = b.text,
                                                    onValueChange = { v ->
                                                        slides[curIdx] = current.copy(blocks = current.blocks.toMutableList().apply { set(bi, b.copy(text = v)) })
                                                    },
                                                    label = { Text("Keterangan") },
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                            "image" -> {
                                                Text("Gambar terlampir: ${b.mediaPath.substringAfterLast('/')}", style = MaterialTheme.typography.bodySmall)
                                            }
                                            else -> {
                                                OutlinedTextField(
                                                    value = b.text,
                                                    onValueChange = { v ->
                                                        slides[curIdx] = current.copy(blocks = current.blocks.toMutableList().apply { set(bi, b.copy(text = v)) })
                                                    },
                                                    label = { Text("Teks (**tebal**, *miring*)") },
                                                    minLines = 2,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Text("Tambah Blok:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilledTonalButton(onClick = {
                                    slides[curIdx] = current.copy(blocks = current.blocks + SlideBlock(type = "text", text = ""))
                                }) { Text("+ Paragraf") }
                                FilledTonalButton(onClick = {
                                    slides[curIdx] = current.copy(blocks = current.blocks + SlideBlock(type = "list", ordered = false, items = listOf("Poin 1", "Poin 2")))
                                }) { Text("+ Poin") }
                                FilledTonalButton(onClick = {
                                    slides[curIdx] = current.copy(blocks = current.blocks + SlideBlock(type = "callout", title = "Penting", text = ""))
                                }) { Text("+ Penting") }
                                FilledTonalButton(onClick = {
                                    slides[curIdx] = current.copy(blocks = current.blocks + SlideBlock(type = "reveal", title = "Lihat jawaban", text = ""))
                                }) { Text("+ Jawaban") }
                                FilledTonalButton(onClick = {
                                    slides[curIdx] = current.copy(blocks = current.blocks + SlideBlock(type = "video", mediaUrl = "", text = "Buka Video"))
                                }) { Text("+ Video") }
                                FilledTonalButton(onClick = {
                                    imgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }) {
                                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Gambar")
                                }
                            }
                        }

                        Button(
                            onClick = { onSave(slides.toList()) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Simpan Materi")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LkpdEditorDialog(
    initialDoc: LkpdDoc,
    onPickImage: suspend (Uri) -> String?,
    onSave: (LkpdDoc) -> Unit,
    onDismiss: () -> Unit,
) {
    var judul by remember { mutableStateOf(initialDoc.judul) }
    var tujuan by remember { mutableStateOf(initialDoc.tujuan) }
    var alat by remember { mutableStateOf(initialDoc.alat) }
    var langkahText by remember { mutableStateOf(initialDoc.langkah.joinToString("\n")) }
    val blocks = remember { mutableStateListOf<LkpdBlock>().apply { addAll(initialDoc.blok) } }
    var pendingImgBlockIndex by remember { mutableIntStateOf(-1) }
    val scope = rememberCoroutineScope()

    val imgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val idx = pendingImgBlockIndex
        if (uri != null && idx in blocks.indices) {
            scope.launch {
                val path = onPickImage(uri)
                if (path != null) blocks[idx] = blocks[idx].copy(imgPath = path)
            }
        }
        pendingImgBlockIndex = -1
    }

    val buildDoc = {
        initialDoc.copy(
            judul = judul.trim().ifBlank { "LKPD" },
            tujuan = tujuan.trim(),
            alat = alat.trim(),
            langkah = langkahText.split("\n").map { it.trim() }.filter { it.isNotEmpty() },
            blok = blocks.toList(),
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                ModalHeaderBar(
                    title = "Editor LKPD",
                    onClose = onDismiss,
                    actions = {
                        IconButton(onClick = { onSave(buildDoc()) }) {
                            Icon(Icons.Default.Save, contentDescription = "Simpan LKPD", tint = AppTheme.colors.accent)
                        }
                    },
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(value = judul, onValueChange = { judul = it }, label = { Text("Judul LKPD") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tujuan, onValueChange = { tujuan = it }, label = { Text("Tujuan Pembelajaran") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = alat, onValueChange = { alat = it }, label = { Text("Alat dan Bahan") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = langkahText, onValueChange = { langkahText = it }, label = { Text("Langkah Kegiatan (1 per baris)") }, minLines = 3, modifier = Modifier.fillMaxWidth())

                    blocks.forEachIndexed { idx, b ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, AppTheme.colors.border),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${idx + 1}. ${lkpdTypeLabel(b.type)}", fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                                    IconButton(enabled = idx > 0, onClick = {
                                        val tmp = blocks[idx]; blocks[idx] = blocks[idx - 1]; blocks[idx - 1] = tmp
                                    }) { Icon(Icons.Default.ArrowUpward, contentDescription = "Naik") }
                                    IconButton(enabled = idx < blocks.lastIndex, onClick = {
                                        val tmp = blocks[idx]; blocks[idx] = blocks[idx + 1]; blocks[idx + 1] = tmp
                                    }) { Icon(Icons.Default.ArrowDownward, contentDescription = "Turun") }
                                    IconButton(onClick = { blocks.removeAt(idx) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                when (b.type) {
                                    "hal" -> Text("Pemisah halaman cetak", style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.muted)
                                    "grid" -> {
                                        OutlinedTextField(
                                            value = b.head.joinToString(" | "),
                                            onValueChange = { v -> blocks[idx] = b.copy(head = v.split("|").map { it.trim() }) },
                                            label = { Text("Judul Kolom (pisah dengan |)") },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        OutlinedTextField(
                                            value = b.rows.joinToString("\n"),
                                            onValueChange = { v -> blocks[idx] = b.copy(rows = v.split("\n")) },
                                            label = { Text("Baris (1 per baris)") },
                                            minLines = 3,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                    "img" -> {
                                        FilledTonalButton(onClick = {
                                            pendingImgBlockIndex = idx
                                            imgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        }) {
                                            Icon(Icons.Default.PhotoCamera, contentDescription = null)
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (b.imgPath.isBlank()) "Pilih Foto" else "Ganti Foto")
                                        }
                                    }
                                    "vid" -> {
                                        OutlinedTextField(value = b.label, onValueChange = { blocks[idx] = b.copy(label = it) }, label = { Text("Instruksi") }, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = b.videoUrl, onValueChange = { blocks[idx] = b.copy(videoUrl = it) }, label = { Text("Tautan Video") }, modifier = Modifier.fillMaxWidth())
                                    }
                                    "pg" -> {
                                        OutlinedTextField(value = b.label, onValueChange = { blocks[idx] = b.copy(label = it) }, label = { Text("Pertanyaan") }, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(
                                            value = b.options.joinToString("\n"),
                                            onValueChange = { v -> blocks[idx] = b.copy(options = v.split("\n")) },
                                            label = { Text("Pilihan (1 per baris)") },
                                            minLines = 3,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                    "cocok" -> {
                                        OutlinedTextField(value = b.label, onValueChange = { blocks[idx] = b.copy(label = it) }, label = { Text("Perintah") }, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = b.kiri.joinToString("\n"), onValueChange = { v -> blocks[idx] = b.copy(kiri = v.split("\n")) }, label = { Text("Kolom kiri (1 per baris)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = b.kanan.joinToString("\n"), onValueChange = { v -> blocks[idx] = b.copy(kanan = v.split("\n")) }, label = { Text("Pasangan kanan (1 per baris)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                    }
                                    else -> {
                                        OutlinedTextField(value = b.label, onValueChange = { blocks[idx] = b.copy(label = it) }, label = { Text("Pertanyaan") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                    }
                                }
                            }
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("q" to "+ Isian", "a" to "+ Uraian", "pg" to "+ PG", "grid" to "+ Tabel", "cocok" to "+ Cocok", "img" to "+ Foto", "vid" to "+ Video", "hal" to "+ Batas Hal").forEach { (type, label) ->
                            FilledTonalButton(onClick = {
                                blocks.add(
                                    when (type) {
                                        "grid" -> LkpdBlock(type = "grid", head = listOf("Kolom 1", "Kolom 2"), rows = listOf("Baris 1", "Baris 2"))
                                        "pg" -> LkpdBlock(type = "pg", label = "", options = listOf("A", "B", "C", "D"))
                                        "cocok" -> LkpdBlock(type = "cocok", label = "Pasangkan dengan tepat.", kiri = listOf(""), kanan = listOf(""))
                                        else -> LkpdBlock(type = type)
                                    },
                                )
                            }) { Text(label) }
                        }
                    }

                    Button(onClick = { onSave(buildDoc()) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Simpan LKPD")
                    }
                }
            }
        }
    }
}

private fun lkpdTypeLabel(type: String): String = when (type) {
    "pg" -> "Pilihan Ganda"
    "q" -> "Isian"
    "a" -> "Uraian"
    "grid" -> "Tabel Isian"
    "img" -> "Gambar"
    "cocok" -> "Mencocokkan"
    "vid" -> "Video"
    "hal" -> "Batas Halaman"
    else -> type
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EvalEditorDialog(
    initialEval: EvalConfig,
    onPickImage: suspend (Uri) -> String?,
    onSave: (EvalConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    var kkmText by remember { mutableStateOf(initialEval.kkm.toString()) }
    var menitText by remember { mutableStateOf(initialEval.menit.toString()) }
    var rubrik by remember { mutableStateOf(initialEval.rubrik) }
    val questions = remember { mutableStateListOf<EvalQuestion>().apply { addAll(initialEval.soal) } }
    var pendingImgQIdx by remember { mutableIntStateOf(-1) }
    val scope = rememberCoroutineScope()

    val imgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val idx = pendingImgQIdx
        if (uri != null && idx in questions.indices) {
            scope.launch {
                val path = onPickImage(uri)
                if (path != null) questions[idx] = questions[idx].copy(imgPath = path)
            }
        }
        pendingImgQIdx = -1
    }

    val buildEval = {
        EvalConfig(
            kkm = (kkmText.toIntOrNull() ?: 70).coerceIn(0, 100),
            menit = (menitText.toIntOrNull() ?: 0).coerceIn(0, 600),
            rubrik = rubrik.trim(),
            soal = questions.toList(),
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                ModalHeaderBar(
                    title = "Editor Evaluasi (${questions.size} soal)",
                    onClose = onDismiss,
                    actions = {
                        IconButton(onClick = { onSave(buildEval()) }) {
                            Icon(Icons.Default.Save, contentDescription = "Simpan evaluasi", tint = AppTheme.colors.accent)
                        }
                    },
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = kkmText,
                            onValueChange = { if (it.all(Char::isDigit)) kkmText = it },
                            label = { Text("KKM (0–100)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = menitText,
                            onValueChange = { if (it.all(Char::isDigit)) menitText = it },
                            label = { Text("Menit (0=bebas)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(value = rubrik, onValueChange = { rubrik = it }, label = { Text("Rubrik Uraian") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Text(
                        "Menyimpan perubahan akan mengosongkan jawaban siswa pada bab ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppTheme.colors.muted,
                    )

                    questions.forEachIndexed { idx, q ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, AppTheme.colors.border),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${idx + 1}. ${when (q.type) { "pg" -> "Pilihan Ganda"; "is" -> "Isian"; else -> "Uraian" }}",
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(enabled = idx > 0, onClick = {
                                        val tmp = questions[idx]; questions[idx] = questions[idx - 1]; questions[idx - 1] = tmp
                                    }) { Icon(Icons.Default.ArrowUpward, contentDescription = "Naik") }
                                    IconButton(enabled = idx < questions.lastIndex, onClick = {
                                        val tmp = questions[idx]; questions[idx] = questions[idx + 1]; questions[idx + 1] = tmp
                                    }) { Icon(Icons.Default.ArrowDownward, contentDescription = "Turun") }
                                    IconButton(onClick = { questions.removeAt(idx) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus soal", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                OutlinedTextField(value = q.q, onValueChange = { questions[idx] = q.copy(q = it) }, label = { Text("Pertanyaan") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(onClick = {
                                        pendingImgQIdx = idx
                                        imgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }) {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (q.imgPath.isBlank()) "Foto" else "Ganti Foto")
                                    }
                                    if (q.imgPath.isNotBlank()) {
                                        OutlinedButton(onClick = { questions[idx] = q.copy(imgPath = "") }) { Text("Hapus Foto") }
                                    }
                                }
                                when (q.type) {
                                    "pg" -> {
                                        val opts = q.options.ifEmpty { listOf("", "", "", "") }
                                        opts.forEachIndexed { oi, opt ->
                                            OutlinedTextField(
                                                value = opt,
                                                onValueChange = { v ->
                                                    val next = opts.toMutableList().apply { set(oi, v) }
                                                    questions[idx] = q.copy(options = next)
                                                },
                                                label = { Text("Pilihan ${"ABCD".getOrElse(oi) { '?' }}") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("Kunci:", modifier = Modifier.align(Alignment.CenterVertically), fontWeight = FontWeight.Bold)
                                            opts.indices.forEach { oi ->
                                                FilterChip(
                                                    selected = q.correctIndex == oi,
                                                    onClick = { questions[idx] = q.copy(correctIndex = oi) },
                                                    label = { Text("${"ABCD".getOrElse(oi) { '?' }}") },
                                                )
                                            }
                                        }
                                    }
                                    "is" -> {
                                        OutlinedTextField(
                                            value = q.correctTexts.joinToString("\n"),
                                            onValueChange = { v ->
                                                questions[idx] = q.copy(correctTexts = v.split("\n").map { it.trim() }.filter { it.isNotEmpty() })
                                            },
                                            label = { Text("Kunci (1 per baris; kosong = manual)") },
                                            minLines = 2,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                    else -> {
                                        OutlinedTextField(
                                            value = q.sampleAnswer,
                                            onValueChange = { questions[idx] = q.copy(sampleAnswer = it) },
                                            label = { Text("Contoh jawaban") },
                                            minLines = 2,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = q.explanation,
                                    onValueChange = { questions[idx] = q.copy(explanation = it) },
                                    label = { Text("Pembahasan (opsional)") },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = q.weight.toString(),
                                    onValueChange = { v ->
                                        if (v.all(Char::isDigit)) {
                                            questions[idx] = q.copy(weight = (v.toIntOrNull() ?: 1).coerceAtLeast(1))
                                        }
                                    },
                                    label = { Text("Bobot Poin") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.width(120.dp),
                                )
                            }
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = {
                            questions.add(EvalQuestion(type = "pg", options = listOf("", "", "", ""), weight = 1))
                        }) { Text("+ PG") }
                        FilledTonalButton(onClick = {
                            questions.add(EvalQuestion(type = "is", weight = 2))
                        }) { Text("+ Isian") }
                        FilledTonalButton(onClick = {
                            questions.add(EvalQuestion(type = "ur", weight = 4))
                        }) { Text("+ Uraian") }
                    }

                    Button(onClick = { onSave(buildEval()) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Simpan Evaluasi")
                    }
                }
            }
        }
    }
}
