package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Subject
import com.example.data.model.chapterKey
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.TextInputDialog
import com.example.ui.theme.AppTheme
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.RoyalBlue
import com.example.viewmodel.AppSection
import com.example.viewmodel.MainUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: MainUiState,
    onOpenSection: (AppSection) -> Unit,
    onOpenSubject: (Subject) -> Unit,
) {
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Warm hero greeting banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = ForestGreen,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(ForestGreen, RoyalBlue)),
                    )
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Selamat datang, Bapak/Ibu Guru",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "${state.settings.sekolah}  ·  Kelas III / Fase B  ·  TA ${state.settings.ta}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                    Spacer(Modifier.height(6.dp))
                    val readyCount = state.subjects.sumOf { s ->
                        s.chapters.count { c -> state.contents.containsKey(chapterKey(s.id, c.id)) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroChip("${state.subjects.size} Mapel")
                        HeroChip("${state.totalChapters} Bab")
                        HeroChip("$readyCount Bab Siap")
                    }
                }
            }
        }

        // 3 Primary Menu Cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MenuHighlightCard(
                emoji = "📚",
                title = "Materi Pembelajaran",
                subtitle = "Slide presentasi interaktif per bab",
                tag = "menu_materi",
                onClick = { onOpenSection(AppSection.MATERI) },
            )
            MenuHighlightCard(
                emoji = "✏️",
                title = "LKPD",
                subtitle = "Lembar kerja yang bisa diisi, disimpan & cetak PDF",
                tag = "menu_lkpd",
                onClick = { onOpenSection(AppSection.LKPD) },
            )
            MenuHighlightCard(
                emoji = "📝",
                title = "Evaluasi",
                subtitle = "20 soal per bab dengan penilaian otomatis",
                tag = "menu_evaluasi",
                onClick = { onOpenSection(AppSection.EVALUASI) },
            )
        }

        Text(
            text = "Mata Pelajaran",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp),
        )

        // Responsive 2-col or flowing subject cards
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            maxItemsInEachRow = 2,
        ) {
            state.subjects.forEach { subj ->
                val filled = subj.chapters.count { state.contents.containsKey(chapterKey(subj.id, it.id)) }
                Card(
                    onClick = { onOpenSubject(subj) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("subject_home_card_${subj.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AppTheme.colors.border),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(subj.icon, fontSize = 32.sp)
                        Text(
                            text = subj.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                        )
                        Text(
                            text = "${subj.chapters.size} bab · $filled sudah berisi",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (filled > 0) AppTheme.colors.success else AppTheme.colors.muted,
                            fontWeight = if (filled > 0) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
            if (state.subjects.size % 2 == 1) {
                Spacer(Modifier.weight(1f))
            }
        }

        Text(
            text = "Seni Musik, Seni Tari, dan Seni Teater belum memiliki TP per bab pada dokumen TP, sehingga belum dibuatkan bab.",
            style = MaterialTheme.typography.bodySmall,
            color = AppTheme.colors.muted,
            modifier = Modifier.padding(vertical = 8.dp),
        )
    }
}

@Composable
private fun HeroChip(label: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.18f),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun MenuHighlightCard(
    emoji: String,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AppTheme.colors.border),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .height(82.dp)
                    .background(AppTheme.colors.accent),
            )
            Text(
                text = emoji,
                fontSize = 36.sp,
                modifier = Modifier.padding(start = 14.dp, end = 12.dp),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp, horizontal = 4.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.muted)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectPickerScreen(
    state: MainUiState,
    heading: String,
    onSelectSubject: (Subject) -> Unit,
    onAddSubject: (String) -> Unit,
    onRenameSubject: (String, String) -> Unit,
    onDeleteSubject: (String) -> Unit,
) {
    var showAdd by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Subject?>(null) }
    var deleteTarget by remember { mutableStateOf<Subject?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(heading, style = MaterialTheme.typography.headlineLarge)
        Text("Pilih mata pelajaran.", style = MaterialTheme.typography.bodyMedium, color = AppTheme.colors.muted)

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            maxItemsInEachRow = 2,
        ) {
            state.subjects.forEach { subj ->
                val filled = subj.chapters.count { state.contents.containsKey(chapterKey(subj.id, it.id)) }
                Card(
                    onClick = { onSelectSubject(subj) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pick_subject_${subj.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AppTheme.colors.border),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(subj.icon, fontSize = 36.sp)
                        Text(subj.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${subj.chapters.size} bab · $filled siap",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppTheme.colors.muted,
                        )
                    }
                }
            }
            if (state.subjects.size % 2 == 1) Spacer(Modifier.weight(1f))
        }

        if (state.guruMode) {
            Spacer(Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AppTheme.colors.border),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kelola Mata Pelajaran", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    state.subjects.forEach { subj ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${subj.icon} ${subj.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { renameTarget = subj }) {
                                Icon(Icons.Default.Edit, contentDescription = "Ubah nama mapel")
                            }
                            IconButton(onClick = { deleteTarget = subj }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus mapel", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    Button(
                        onClick = { showAdd = true },
                        modifier = Modifier.testTag("add_subject_button"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Tambah Mapel")
                    }
                }
            }
        }
    }

    if (showAdd) {
        TextInputDialog(
            title = "Tambah Mata Pelajaran",
            label = "Nama mata pelajaran",
            onConfirm = { onAddSubject(it); showAdd = false },
            onDismiss = { showAdd = false },
        )
    }
    renameTarget?.let { subj ->
        TextInputDialog(
            title = "Ubah Nama Mapel",
            label = "Nama mata pelajaran",
            initialValue = subj.name,
            onConfirm = { onRenameSubject(subj.id, it); renameTarget = null },
            onDismiss = { renameTarget = null },
        )
    }
    deleteTarget?.let { subj ->
        ConfirmDialog(
            title = "Hapus Mata Pelajaran",
            message = "Hapus \"${subj.name}\" beserta seluruh bab dan isinya?",
            confirmLabel = "Ya, hapus",
            onConfirm = { onDeleteSubject(subj.id); deleteTarget = null },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
fun ChapterPickerScreen(
    state: MainUiState,
    subject: Subject,
    onBackToSubjects: () -> Unit,
    onSelectChapter: (String) -> Unit,
    onAddChapter: (String) -> Unit,
    onRenameChapter: (String, String) -> Unit,
    onMoveChapter: (Int, Int) -> Unit,
    onDeleteChapter: (String) -> Unit,
) {
    var showAdd by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var deleteTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "${subject.icon} ${subject.name}",
            style = MaterialTheme.typography.bodyMedium,
            color = AppTheme.colors.muted,
        )
        Text("Pilih Bab", style = MaterialTheme.typography.headlineLarge)

        FilledTonalButton(
            onClick = onBackToSubjects,
            modifier = Modifier.testTag("back_to_subjects_btn"),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Daftar Mapel")
        }

        subject.chapters.forEachIndexed { idx, chapter ->
            val key = chapterKey(subject.id, chapter.id)
            val content = state.contents[key]
            val isReady = when (state.section) {
                AppSection.EVALUASI -> (content?.eval?.soal?.isNotEmpty() == true)
                AppSection.LKPD -> (content?.lkpds?.isNotEmpty() == true)
                else -> (content?.slides?.isNotEmpty() == true)
            }
            val enabled = isReady || state.guruMode

            Card(
                onClick = { if (enabled) onSelectChapter(chapter.id) },
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pick_chapter_${chapter.id}"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                ),
                border = BorderStroke(
                    1.dp,
                    if (isReady) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else AppTheme.colors.border,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isReady) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "Bab ${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isReady) MaterialTheme.colorScheme.onPrimaryContainer else AppTheme.colors.muted,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (enabled) MaterialTheme.colorScheme.onSurface else AppTheme.colors.muted,
                        )
                        Text(
                            text = if (isReady) "Siap dipakai" else "Konten belum diisi",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isReady) FontWeight.Bold else FontWeight.Normal,
                            color = if (isReady) AppTheme.colors.success else AppTheme.colors.muted,
                        )
                    }
                }
            }
        }

        if (state.guruMode) {
            Spacer(Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AppTheme.colors.border),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kelola Bab", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    subject.chapters.forEachIndexed { idx, chap ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${idx + 1}. ${chap.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { onMoveChapter(idx, -1) }, enabled = idx > 0) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "Naikkan bab")
                            }
                            IconButton(onClick = { onMoveChapter(idx, 1) }, enabled = idx < subject.chapters.lastIndex) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = "Turunkan bab")
                            }
                            IconButton(onClick = { renameTarget = chap.id to chap.title }) {
                                Icon(Icons.Default.Edit, contentDescription = "Ubah judul bab")
                            }
                            IconButton(onClick = { deleteTarget = chap.id to chap.title }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus bab", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    Button(
                        onClick = { showAdd = true },
                        modifier = Modifier.testTag("add_chapter_button"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Tambah Bab")
                    }
                }
            }
        }
    }

    if (showAdd) {
        TextInputDialog(
            title = "Tambah Bab Baru",
            label = "Judul bab",
            onConfirm = { onAddChapter(it); showAdd = false },
            onDismiss = { showAdd = false },
        )
    }
    renameTarget?.let { (id, title) ->
        TextInputDialog(
            title = "Ubah Judul Bab",
            label = "Judul bab",
            initialValue = title,
            onConfirm = { onRenameChapter(id, it); renameTarget = null },
            onDismiss = { renameTarget = null },
        )
    }
    deleteTarget?.let { (id, title) ->
        ConfirmDialog(
            title = "Hapus Bab",
            message = "Hapus bab \"$title\" beserta seluruh isinya?",
            confirmLabel = "Ya, hapus",
            onConfirm = { onDeleteChapter(id); deleteTarget = null },
            onDismiss = { deleteTarget = null },
        )
    }
}
