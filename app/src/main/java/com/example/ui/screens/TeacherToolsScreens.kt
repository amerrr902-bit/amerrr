package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppSettings
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.print.PdfPrintHelper
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.LocalPhotoImage
import com.example.ui.components.TextInputDialog
import com.example.ui.theme.AppTheme
import com.example.ui.theme.DiagramDarkInk
import com.example.ui.theme.RoyalBlue
import com.example.viewmodel.MainUiState
import com.example.viewmodel.formatScore
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentsScreen(
    state: MainUiState,
    onAddStudent: (String) -> Unit,
    onUpdateStudent: (Student) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onPickPhoto: (Student, android.net.Uri) -> Unit,
    onClearPhoto: (Student) -> Unit,
    onOpenCard: (String) -> Unit,
    exportCsvText: () -> String,
    onImportCsv: (String) -> Unit,
    onToast: (String) -> Unit,
) {
    val context = LocalContext.current
    var showAdd by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Student?>(null) }
    var photoTarget by remember { mutableStateOf<Student?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val st = photoTarget
        if (uri != null && st != null) onPickPhoto(st, uri)
        photoTarget = null
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(exportCsvText().toByteArray(Charsets.UTF_8))
                }
                onToast("CSV data siswa berhasil disimpan")
            }.onFailure { onToast("Gagal menyimpan CSV") }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)?.use {
                    it.readBytes().toString(Charsets.UTF_8)
                }.orEmpty()
                onImportCsv(text)
            }.onFailure { onToast("File CSV tidak bisa dibaca") }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Data Siswa", style = MaterialTheme.typography.headlineLarge)

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showAdd = true }, modifier = Modifier.testTag("add_student_btn")) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Tambah Siswa")
            }
            OutlinedButton(onClick = { exportLauncher.launch("data-siswa.csv") }) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Ekspor CSV")
            }
            OutlinedButton(onClick = { importLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "*/*")) }) {
                Icon(Icons.Default.Upload, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Impor CSV")
            }
        }

        if (state.students.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Text(
                    "Belum ada data siswa. Tekan 'Tambah Siswa' atau impor dari file CSV (kolom: Nama;Kelas;Absen).",
                    modifier = Modifier.padding(20.dp),
                    color = AppTheme.colors.muted,
                )
            }
        }

        state.students.forEach { student ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AppTheme.colors.border),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LocalPhotoImage(
                            path = student.fotoPath,
                            contentDescription = "Foto ${student.nama}",
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            var name by remember(student.id, student.nama) { mutableStateOf(student.nama) }
                            OutlinedTextField(
                                value = name,
                                onValueChange = {
                                    name = it
                                    onUpdateStudent(student.copy(nama = it))
                                },
                                label = { Text("Nama") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                var kelas by remember(student.id, student.kelas) { mutableStateOf(student.kelas) }
                                var absen by remember(student.id, student.absen) { mutableStateOf(student.absen.toString()) }
                                OutlinedTextField(
                                    value = kelas,
                                    onValueChange = {
                                        kelas = it
                                        onUpdateStudent(student.copy(kelas = it))
                                    },
                                    label = { Text("Kelas") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = absen,
                                    onValueChange = { v ->
                                        if (v.all(Char::isDigit)) {
                                            absen = v
                                            onUpdateStudent(student.copy(absen = v.toIntOrNull() ?: 0))
                                        }
                                    },
                                    label = { Text("Absen") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(onClick = {
                            photoTarget = student
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Foto")
                        }
                        if (student.fotoPath.isNotBlank()) {
                            OutlinedButton(onClick = { onClearPhoto(student) }) { Text("Hapus Foto") }
                        }
                        OutlinedButton(onClick = { onOpenCard(student.id) }) {
                            Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kartu")
                        }
                        IconButton(onClick = { deleteTarget = student }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus siswa", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        TextInputDialog(
            title = "Tambah Siswa",
            label = "Nama lengkap siswa",
            onConfirm = { onAddStudent(it); showAdd = false },
            onDismiss = { showAdd = false },
        )
    }
    deleteTarget?.let { st ->
        ConfirmDialog(
            title = "Hapus Siswa",
            message = "Hapus \"${st.nama}\" beserta semua nilainya?",
            confirmLabel = "Ya, hapus",
            onConfirm = { onDeleteStudent(st.id); deleteTarget = null },
            onDismiss = { deleteTarget = null },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GradesScreen(
    state: MainUiState,
    onSetGrade: (studentId: String, subjectId: String, chapterId: String, score: Float?) -> Unit,
    onAddChapter: (subjectId: String, title: String) -> Unit,
    exportGradesCsv: (Subject) -> String,
    onToast: (String) -> Unit,
) {
    val context = LocalContext.current
    var subjectIdx by remember { mutableIntStateOf(0) }
    var classFilter by remember { mutableStateOf("") }
    var chapterFilterId by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var showAddBab by remember { mutableStateOf(false) }

    val subject = state.subjects.getOrNull(subjectIdx) ?: state.subjects.firstOrNull() ?: return
    val allClasses = remember(state.students) { state.students.map { it.kelas }.distinct().sorted() }
    val filteredStudents = remember(state.students, classFilter, search) {
        state.students.filter {
            (classFilter.isEmpty() || it.kelas == classFilter) &&
                it.nama.contains(search, ignoreCase = true)
        }
    }
    val visibleChapters = remember(subject, chapterFilterId) {
        if (chapterFilterId == null) subject.chapters else subject.chapters.filter { it.id == chapterFilterId }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(exportGradesCsv(subject).toByteArray(Charsets.UTF_8))
                }
                onToast("CSV nilai berhasil disimpan")
            }.onFailure { onToast("Gagal menyimpan CSV") }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Nilai Harian Siswa", style = MaterialTheme.typography.headlineLarge)

        var showSubjMenu by remember { mutableStateOf(false) }
        var showClassMenu by remember { mutableStateOf(false) }
        var showBabMenu by remember { mutableStateOf(false) }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                OutlinedButton(onClick = { showSubjMenu = true }) { Text("${subject.icon} ${subject.name}") }
                DropdownMenu(expanded = showSubjMenu, onDismissRequest = { showSubjMenu = false }) {
                    state.subjects.forEachIndexed { idx, s ->
                        DropdownMenuItem(text = { Text("${s.icon} ${s.name}") }, onClick = {
                            subjectIdx = idx; chapterFilterId = null; showSubjMenu = false
                        })
                    }
                }
            }
            Box {
                OutlinedButton(onClick = { showClassMenu = true }) {
                    Text(if (classFilter.isEmpty()) "Semua kelas" else "Kelas $classFilter")
                }
                DropdownMenu(expanded = showClassMenu, onDismissRequest = { showClassMenu = false }) {
                    DropdownMenuItem(text = { Text("Semua kelas") }, onClick = { classFilter = ""; showClassMenu = false })
                    allClasses.forEach { k ->
                        DropdownMenuItem(text = { Text("Kelas $k") }, onClick = { classFilter = k; showClassMenu = false })
                    }
                }
            }
            Box {
                val activeBabLabel = chapterFilterId?.let { id ->
                    "Bab ${subject.chapters.indexOfFirst { it.id == id } + 1}"
                } ?: "Semua bab"
                OutlinedButton(onClick = { showBabMenu = true }) { Text(activeBabLabel) }
                DropdownMenu(expanded = showBabMenu, onDismissRequest = { showBabMenu = false }) {
                    DropdownMenuItem(text = { Text("Semua bab") }, onClick = { chapterFilterId = null; showBabMenu = false })
                    subject.chapters.forEachIndexed { idx, c ->
                        DropdownMenuItem(text = { Text("Bab ${idx + 1}: ${c.title}") }, onClick = {
                            chapterFilterId = c.id; showBabMenu = false
                        })
                    }
                }
            }
            FilledTonalButton(onClick = { showAddBab = true }) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Bab")
            }
            OutlinedButton(onClick = { exportLauncher.launch("nilai-${subject.id}.csv") }) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("CSV")
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Cari nama siswa") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        if (filteredStudents.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Text(
                    "Tambahkan siswa dulu di menu Data Siswa.",
                    modifier = Modifier.padding(20.dp),
                    color = AppTheme.colors.muted,
                )
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AppTheme.colors.border),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Header row
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("No", fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(34.dp), textAlign = TextAlign.Center)
                            Text("Nama Siswa", fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(160.dp))
                            visibleChapters.forEach { chap ->
                                val num = subject.chapters.indexOfFirst { it.id == chap.id } + 1
                                Text("Bab $num", fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(78.dp), textAlign = TextAlign.Center)
                            }
                            Text("Rata-rata", fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(82.dp), textAlign = TextAlign.Center)
                        }
                        HorizontalDivider()
                        filteredStudents.forEachIndexed { idx, s ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${idx + 1}", modifier = Modifier.width(34.dp), textAlign = TextAlign.Center)
                                Text(s.nama, fontWeight = FontWeight.Bold, modifier = Modifier.width(160.dp), maxLines = 1)
                                visibleChapters.forEach { chap ->
                                    val existing = state.gradeFor(s.id, subject.id, chap.id)
                                    var textVal by remember(s.id, subject.id, chap.id, existing) {
                                        mutableStateOf(existing?.let { formatScore(it).replace(',', '.') }.orEmpty())
                                    }
                                    OutlinedTextField(
                                        value = textVal,
                                        onValueChange = { v ->
                                            if (v.isEmpty() || v.matches(Regex("^\\d{0,3}(\\.\\d{0,2})?$"))) {
                                                textVal = v
                                                val parsed = v.toFloatOrNull()?.coerceIn(0f, 100f)
                                                onSetGrade(s.id, subject.id, chap.id, parsed)
                                            }
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.width(78.dp),
                                    )
                                }
                                val avg = state.averageFor(s.id, subject.id, visibleChapters.map { it.id })
                                Text(
                                    formatScore(avg),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.width(82.dp),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddBab) {
        TextInputDialog(
            title = "Tambah Bab (${subject.name})",
            label = "Judul bab baru",
            onConfirm = { onAddChapter(subject.id, it); showAddBab = false },
            onDismiss = { showAddBab = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentCardsScreen(
    state: MainUiState,
    onSelectStudent: (String) -> Unit,
    onOpenStudents: () -> Unit,
) {
    val context = LocalContext.current
    var showGrades by remember { mutableStateOf(false) }
    val selectedSubjectIds = remember {
        mutableStateListOf<String>().apply { state.subjects.firstOrNull()?.id?.let(::add) }
    }
    val selectedChapterIndices = remember { mutableStateListOf(0, 1, 2) }
    var showPickMenu by remember { mutableStateOf(false) }

    val student = state.students.firstOrNull { it.id == state.selectedCardStudentId } ?: state.students.firstOrNull()
    val maxBabs = state.subjects.maxOfOrNull { it.chapters.size } ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Kartu Identitas Siswa", style = MaterialTheme.typography.headlineLarge)

        if (student == null) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tambahkan siswa dulu di menu Data Siswa.", color = AppTheme.colors.muted)
                    Button(onClick = onOpenStudents) { Text("Buka Data Siswa") }
                }
            }
            return
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                OutlinedButton(onClick = { showPickMenu = true }) { Text(student.nama) }
                DropdownMenu(expanded = showPickMenu, onDismissRequest = { showPickMenu = false }) {
                    state.students.forEach { s ->
                        DropdownMenuItem(text = { Text("${s.nama} (${s.kelas})") }, onClick = {
                            onSelectStudent(s.id); showPickMenu = false
                        })
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = showGrades, onCheckedChange = { showGrades = it })
                Text("Tampilkan nilai harian")
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                PdfPrintHelper.printStudentCards(
                    context = context,
                    settings = state.settings,
                    students = listOf(student),
                    showGrades = showGrades,
                    selectedSubjects = state.subjects.filter { it.id in selectedSubjectIds },
                    selectedChapterIndices = selectedChapterIndices.sorted(),
                    gradeLookup = { sid, m, b -> state.gradeFor(sid, m, b) },
                )
            }) {
                Icon(Icons.Default.Print, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Cetak Kartu Ini")
            }
            FilledTonalButton(onClick = {
                PdfPrintHelper.printStudentCards(
                    context = context,
                    settings = state.settings,
                    students = state.students,
                    showGrades = showGrades,
                    selectedSubjects = state.subjects.filter { it.id in selectedSubjectIds },
                    selectedChapterIndices = selectedChapterIndices.sorted(),
                    gradeLookup = { sid, m, b -> state.gradeFor(sid, m, b) },
                )
            }) {
                Text("Cetak Semua (A4)")
            }
            OutlinedButton(onClick = onOpenStudents) { Text("Edit Data & Foto") }
        }

        if (showGrades) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.subjects.forEach { subj ->
                    val checked = subj.id in selectedSubjectIds
                    FilterChip(
                        selected = checked,
                        onClick = {
                            if (checked) selectedSubjectIds.remove(subj.id) else selectedSubjectIds.add(subj.id)
                        },
                        label = { Text(subj.name) },
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0 until maxBabs) {
                    val checked = i in selectedChapterIndices
                    FilterChip(
                        selected = checked,
                        onClick = {
                            if (checked) selectedChapterIndices.remove(i) else selectedChapterIndices.add(i)
                        },
                        label = { Text("Bab ${i + 1}") },
                    )
                }
            }
        }

        // Visual ID Card Preview
        Surface(
            modifier = Modifier
                .width(if (showGrades) 320.dp else 230.dp)
                .border(1.5.dp, Color(0xFF223344), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 4.dp,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RoyalBlue)
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("KARTU IDENTITAS SISWA", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(state.settings.sekolah, fontSize = 10.sp, color = Color.White, textAlign = TextAlign.Center)
                    Text("TA ${state.settings.ta}", fontSize = 9.sp, color = Color.White.copy(alpha = 0.9f))
                }
                Box(modifier = Modifier.fillMaxWidth().height(5.dp).background(AppTheme.colors.accent))
                Spacer(Modifier.height(12.dp))
                LocalPhotoImage(
                    path = student.fotoPath,
                    contentDescription = "Foto ${student.nama}",
                    modifier = Modifier
                        .size(width = 86.dp, height = 108.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFF223344), RoundedCornerShape(8.dp)),
                )
                Spacer(Modifier.height(8.dp))
                Text(student.nama, fontWeight = FontWeight.ExtraBold, color = DiagramDarkInk, fontSize = 16.sp)
                Text("Kelas ${student.kelas}  ·  No. Absen ${student.absen}", color = DiagramDarkInk, fontSize = 12.sp)

                if (showGrades && selectedSubjectIds.isNotEmpty() && selectedChapterIndices.isNotEmpty()) {
                    val sortedBabs = selectedChapterIndices.sorted()
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 10.dp))
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Mapel", fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, color = DiagramDarkInk, modifier = Modifier.weight(2f))
                            sortedBabs.forEach { bi ->
                                Text("B${bi + 1}", fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, color = DiagramDarkInk, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            }
                            Text("Rata", fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, color = DiagramDarkInk, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        }
                        state.subjects.filter { it.id in selectedSubjectIds }.forEach { subj ->
                            val vals = sortedBabs.mapNotNull { bi ->
                                subj.chapters.getOrNull(bi)?.let { state.gradeFor(student.id, subj.id, it.id) }
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(subj.name, fontSize = 10.sp, color = DiagramDarkInk, maxLines = 1, modifier = Modifier.weight(2f))
                                sortedBabs.forEach { bi ->
                                    val sc = subj.chapters.getOrNull(bi)?.let { state.gradeFor(student.id, subj.id, it.id) }
                                    Text(formatScore(sc), fontSize = 10.sp, color = DiagramDarkInk, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                                }
                                val avg = if (vals.isEmpty()) null else vals.average().toFloat()
                                Text(formatScore(avg), fontWeight = FontWeight.Bold, fontSize = 10.sp, color = RoyalBlue, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    onSaveSettings: (AppSettings) -> Unit,
    onChangePin: (String, String, String, (Boolean, String) -> Unit) -> Unit,
    onLockApp: () -> Unit,
    exportBackupJson: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onResetAllData: () -> Unit,
    onToast: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sekolah by remember(state.settings.sekolah) { mutableStateOf(state.settings.sekolah) }
    var ta by remember(state.settings.ta) { mutableStateOf(state.settings.ta) }
    var judul by remember(state.settings.judul) { mutableStateOf(state.settings.judul) }

    var oldPin by remember { mutableStateOf("") }
    var newPin1 by remember { mutableStateOf("") }
    var newPin2 by remember { mutableStateOf("") }

    var showResetConfirm by remember { mutableStateOf(false) }

    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                    onToast("Backup JSON tersimpan")
                }.onFailure { onToast("Gagal membuat backup") }
            }
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val json = context.contentResolver.openInputStream(uri)?.use {
                    it.readBytes().toString(Charsets.UTF_8)
                }.orEmpty()
                onImportBackupJson(json)
            }.onFailure { onToast("File backup tidak bisa dibaca") }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Pengaturan", style = MaterialTheme.typography.headlineLarge)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, AppTheme.colors.border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Identitas Sekolah", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(value = sekolah, onValueChange = { sekolah = it }, label = { Text("Nama Sekolah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ta, onValueChange = { ta = it }, label = { Text("Tahun Ajaran") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = judul, onValueChange = { judul = it }, label = { Text("Nama Aplikasi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { onSaveSettings(AppSettings(sekolah.trim(), ta.trim(), judul.trim())) }) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Simpan Identitas")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, AppTheme.colors.border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Ubah PIN Guru", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(
                    value = oldPin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) oldPin = it },
                    label = { Text("PIN Lama") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newPin1,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) newPin1 = it },
                    label = { Text("PIN Baru (6 angka)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newPin2,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) newPin2 = it },
                    label = { Text("Ulangi PIN Baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        onChangePin(oldPin, newPin1, newPin2) { ok, msg ->
                            onToast(msg)
                            if (ok) { oldPin = ""; newPin1 = ""; newPin2 = "" }
                        }
                    }) { Text("Ubah PIN") }
                    OutlinedButton(onClick = onLockApp) {
                        Icon(Icons.Default.Lock, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Kunci Aplikasi")
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, AppTheme.colors.border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Penyimpanan Data (Lokal)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Semua data tersimpan di database lokal perangkat ini. Lakukan backup JSON secara rutin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTheme.colors.muted,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { backupLauncher.launch("backup-kelas3.json") }) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Backup JSON")
                    }
                    FilledTonalButton(onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) }) {
                        Icon(Icons.Default.Restore, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Restore Backup")
                    }
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Hapus Seluruh Data")
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        ConfirmDialog(
            title = "Hapus Seluruh Data",
            message = "Hapus semua hasil edit, mapel/bab buatan, data siswa, nilai, dan jawaban? PIN tetap. Tidak bisa dibatalkan.",
            confirmLabel = "Ya, hapus",
            onConfirm = {
                onResetAllData()
                showResetConfirm = false
            },
            onDismiss = { showResetConfirm = false },
        )
    }
}
