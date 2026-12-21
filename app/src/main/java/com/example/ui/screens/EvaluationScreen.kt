package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EvalAttempt
import com.example.data.model.EvalConfig
import com.example.data.model.EvalQuestion
import com.example.data.model.PrintConfig
import com.example.data.model.computeScore
import com.example.data.model.normalizeAnswer
import com.example.print.PdfPrintHelper
import com.example.ui.components.ChapterSectionTabs
import com.example.ui.components.LocalPhotoImage
import com.example.ui.theme.AppTheme
import com.example.viewmodel.AppSection
import com.example.viewmodel.MainUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EvaluationScreen(
    state: MainUiState,
    onBackToChapters: () -> Unit,
    onSwitchTab: (AppSection) -> Unit,
    onStart: (String) -> Unit,
    onSetAnswer: (Int, String) -> Unit,
    onSelectQuestion: (Int) -> Unit,
    onFinish: () -> Unit,
    onSetTeacherScore: (Int, Int?) -> Unit,
    onSendScoreToGrades: () -> Unit,
    onReset: () -> Unit,
    onOpenEditor: () -> Unit,
    loadPrintConfig: suspend () -> PrintConfig,
    savePrintConfig: suspend (PrintConfig) -> Unit,
) {
    val subject = state.selectedSubject ?: return
    val chapter = state.selectedChapter ?: return
    val chapterKey = state.selectedChapterKey ?: return
    val evalCfg = state.selectedContent?.eval ?: EvalConfig()
    val questions = evalCfg.soal
    val attempt = state.evalAttempts[chapterKey] ?: EvalAttempt()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showReview by remember { mutableStateOf(false) }
    var printMode by remember { mutableStateOf<String?>(null) }

    // Live timer when active
    var remainingSec by remember(attempt.endMillis, attempt.done) { mutableLongStateOf(0L) }
    LaunchedEffect(attempt.started, attempt.done, attempt.endMillis) {
        if (attempt.started && !attempt.done && attempt.endMillis > 0L) {
            while (true) {
                val left = ((attempt.endMillis - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
                remainingSec = left
                if (left <= 0L) {
                    onFinish()
                    break
                }
                delay(500L)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ChapterSectionTabs(
            activeSection = AppSection.EVALUASI,
            subject = subject,
            chapterNumber = state.selectedChapterNumber,
            chapterTitle = chapter.title,
            onSwitchTab = onSwitchTab,
        )

        if (state.guruMode) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenEditor, modifier = Modifier.testTag("edit_eval_button")) {
                    Icon(if (questions.isEmpty()) Icons.Default.Add else Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (questions.isEmpty()) "Buat Evaluasi" else "Edit Evaluasi")
                }
                if (questions.isNotEmpty()) {
                    OutlinedButton(onClick = { printMode = "soal" }) {
                        Icon(Icons.Default.Print, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Cetak Soal")
                    }
                    OutlinedButton(onClick = { printMode = "lembar" }) {
                        Text("Lembar Jawaban")
                    }
                }
            }
        }

        if (questions.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Belum ada soal evaluasi untuk bab ini.", style = MaterialTheme.typography.titleMedium)
                    FilledTonalButton(onClick = onBackToChapters) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Daftar Bab")
                    }
                }
            }
            return
        }

        when {
            !attempt.started && !attempt.done -> {
                EvalStartCard(
                    chapterTitle = chapter.title,
                    questionCount = questions.size,
                    evalCfg = evalCfg,
                    initialName = attempt.nama,
                    students = state.students.map { it.nama },
                    onStart = onStart,
                    onBack = onBackToChapters,
                )
                if (state.guruMode) {
                    GuruAnswerKeySection(questions = questions, rubric = evalCfg.rubrik)
                }
            }

            attempt.done -> {
                EvalResultView(
                    attempt = attempt,
                    questions = questions,
                    evalCfg = evalCfg,
                    guruMode = state.guruMode,
                    onSetTeacherScore = onSetTeacherScore,
                    onSendToGrades = onSendScoreToGrades,
                    onPrintResult = { printMode = "hasil" },
                    onBack = onBackToChapters,
                    onRedo = onReset,
                )
            }

            else -> {
                val qIdx = state.evalQuestionIndex.coerceIn(0, questions.lastIndex)
                val q = questions[qIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Siswa: ${attempt.nama}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppTheme.colors.muted,
                        fontWeight = FontWeight.Bold,
                    )
                    if (attempt.endMillis > 0L) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (remainingSec < 60) AppTheme.colors.dangerSoft else AppTheme.colors.accentSoft,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "%d:%02d".format(remainingSec / 60, remainingSec % 60),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (remainingSec < 60) AppTheme.colors.danger else AppTheme.colors.onAccent,
                                )
                            }
                        }
                    }
                }

                // Numbered jump grid
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    questions.forEachIndexed { idx, _ ->
                        val answered = !attempt.answers[idx.toString()].isNullOrBlank()
                        val isCur = idx == qIdx
                        val bg = when {
                            answered -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val fg = if (answered) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .border(
                                    width = if (isCur) 3.dp else 1.5.dp,
                                    color = if (isCur) AppTheme.colors.accent else if (answered) MaterialTheme.colorScheme.primary else AppTheme.colors.border,
                                    shape = RoundedCornerShape(8.dp),
                                )
                                .clickable { onSelectQuestion(idx) }
                                .testTag("eval_q_chip_${idx + 1}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("${idx + 1}", fontWeight = FontWeight.ExtraBold, color = fg)
                        }
                    }
                }

                // Active Question Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AppTheme.colors.border),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val typeLabel = when (q.type) {
                            "pg" -> "Pilihan Ganda"
                            "is" -> "Isian Singkat"
                            else -> "Uraian"
                        }
                        Text(
                            "Soal ${qIdx + 1} dari ${questions.size}  ·  $typeLabel (${q.weight} poin)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (q.imgPath.isNotBlank()) {
                            LocalPhotoImage(
                                path = q.imgPath,
                                contentDescription = "Gambar soal",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                        }
                        if (q.videoUrl.isNotBlank()) {
                            FilledTonalButton(onClick = {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(q.videoUrl))) }
                            }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Buka Video Soal")
                            }
                        }
                        Text(
                            text = q.q,
                            style = MaterialTheme.typography.titleMedium,
                            lineHeight = 26.sp,
                        )

                        val curVal = attempt.answers[qIdx.toString()].orEmpty()
                        when (q.type) {
                            "pg" -> {
                                q.options.forEachIndexed { oi, opt ->
                                    val selected = curVal == oi.toString()
                                    Surface(
                                        onClick = { onSetAnswer(qIdx, oi.toString()) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("eval_opt_$oi"),
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else AppTheme.colors.border,
                                        ),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                "${"ABCD".getOrElse(oi) { '?' }}. ",
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                            if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                            "is" -> {
                                OutlinedTextField(
                                    value = curVal,
                                    onValueChange = { onSetAnswer(qIdx, it) },
                                    singleLine = true,
                                    label = { Text("Jawaban isian singkat") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("eval_short_input"),
                                )
                            }
                            else -> {
                                OutlinedTextField(
                                    value = curVal,
                                    onValueChange = { onSetAnswer(qIdx, it) },
                                    minLines = 4,
                                    label = { Text("Jawaban uraian") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("eval_essay_input"),
                                )
                            }
                        }
                    }
                }

                val answeredCount = attempt.answers.values.count { it.isNotBlank() }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = { onSelectQuestion(qIdx - 1) },
                        enabled = qIdx > 0,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Sebelum")
                    }
                    FilledTonalButton(
                        onClick = { onSelectQuestion(qIdx + 1) },
                        enabled = qIdx < questions.lastIndex,
                    ) {
                        Text("Berikut")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                    Button(
                        onClick = { showReview = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("eval_finish_button"),
                    ) {
                        Text("Selesai ($answeredCount/${questions.size})")
                    }
                }
            }
        }
    }

    if (showReview) {
        AlertDialog(
            onDismissRequest = { showReview = false },
            title = { Text("Periksa Jawabanmu", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    questions.forEachIndexed { idx, q ->
                        val raw = attempt.answers[idx.toString()]
                        val display = when {
                            raw.isNullOrBlank() -> "Belum dijawab"
                            q.type == "pg" -> raw.toIntOrNull()?.let { q.options.getOrNull(it) } ?: raw
                            else -> raw
                        }
                        Text(
                            "${idx + 1}. $display",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (raw.isNullOrBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (raw.isNullOrBlank()) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showReview = false
                        onFinish()
                    },
                    modifier = Modifier.testTag("eval_confirm_submit"),
                ) { Text("Kumpulkan") }
            },
            dismissButton = {
                TextButton(onClick = { showReview = false }) { Text("Kembali") }
            },
        )
    }

    printMode?.let { mode ->
        PrintConfigDialog(
            title = "Pengaturan Cetak Evaluasi",
            loadInitial = loadPrintConfig,
            onPrint = { cfg ->
                scope.launch {
                    savePrintConfig(cfg)
                    PdfPrintHelper.printEvaluation(
                        context = context,
                        settings = state.settings,
                        subjectName = subject.name,
                        chapterNumber = state.selectedChapterNumber,
                        chapterTitle = chapter.title,
                        questions = questions,
                        attempt = attempt.takeIf { it.done },
                        mode = mode,
                        config = cfg,
                    )
                }
                printMode = null
            },
            onDismiss = { printMode = null },
        )
    }
}

@Composable
private fun EvalStartCard(
    chapterTitle: String,
    questionCount: Int,
    evalCfg: EvalConfig,
    initialName: String,
    students: List<String>,
    onStart: (String) -> Unit,
    onBack: () -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var showPick by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AppTheme.colors.border),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Evaluasi: $chapterTitle", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(
                "$questionCount soal  ·  Batas nilai (KKM) ${evalCfg.kkm}" +
                    if (evalCfg.menit > 0) "  ·  Waktu ${evalCfg.menit} menit" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = AppTheme.colors.muted,
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Siswa") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("eval_student_name_input"),
                    trailingIcon = if (students.isNotEmpty()) {
                        {
                            TextButton(onClick = { showPick = true }) { Text("Pilih") }
                        }
                    } else null,
                )
                DropdownMenu(expanded = showPick, onDismissRequest = { showPick = false }) {
                    students.forEach { s ->
                        DropdownMenuItem(text = { Text(s) }, onClick = { name = s; showPick = false })
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onStart(name) },
                    modifier = Modifier.testTag("eval_start_button"),
                ) {
                    Text("Mulai Evaluasi", fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(onClick = onBack) { Text("Daftar Bab") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EvalResultView(
    attempt: EvalAttempt,
    questions: List<EvalQuestion>,
    evalCfg: EvalConfig,
    guruMode: Boolean,
    onSetTeacherScore: (Int, Int?) -> Unit,
    onSendToGrades: () -> Unit,
    onPrintResult: () -> Unit,
    onBack: () -> Unit,
    onRedo: () -> Unit,
) {
    val summary = computeScore(attempt, questions)
    val passed = summary.percent >= evalCfg.kkm

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AppTheme.colors.border),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Hasil Evaluasi", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(attempt.nama, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${summary.percent}",
                fontSize = 56.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            val statusText = when {
                !summary.allGraded -> "Nilai sementara (uraian belum dinilai guru)"
                passed -> "Tuntas (KKM ${evalCfg.kkm})"
                else -> "Belum tuntas (KKM ${evalCfg.kkm})"
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (!summary.allGraded) AppTheme.colors.accentSoft else if (passed) AppTheme.colors.successSoft else AppTheme.colors.dangerSoft,
            ) {
                Text(
                    statusText,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (!summary.allGraded) AppTheme.colors.onAccent else if (passed) AppTheme.colors.success else AppTheme.colors.danger,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            Text(
                "Skor ${summary.total} dari ${summary.max}  ·  PG benar ${summary.pgCorrect}/${summary.pgTotal}  ·  Isian benar ${summary.isCorrect}/${summary.isTotal}",
                style = MaterialTheme.typography.bodyMedium,
                color = AppTheme.colors.muted,
            )
        }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onPrintResult) {
            Icon(Icons.Default.Print, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Simpan Hasil PDF")
        }
        if (guruMode) {
            Button(onClick = onSendToGrades) {
                Icon(Icons.Default.Send, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Kirim ke Nilai Harian")
            }
        }
        FilledTonalButton(onClick = onBack) { Text("Daftar Bab") }
        OutlinedButton(
            onClick = onRedo,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Ulangi")
        }
    }

    Text("Pembahasan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)

    questions.forEachIndexed { idx, q ->
        val raw = attempt.answers[idx.toString()]
        val pts = summary.perQuestion[idx]
        val ok = pts >= q.weight
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, AppTheme.colors.border),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${idx + 1}. ${q.q}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                val studentAns = when {
                    raw.isNullOrBlank() -> "(kosong)"
                    q.type == "pg" -> raw.toIntOrNull()?.let { q.options.getOrNull(it) } ?: raw
                    else -> raw
                }
                Text("Jawabanmu: $studentAns", style = MaterialTheme.typography.bodyMedium)
                if (q.type != "ur") {
                    val keyText = if (q.type == "pg") q.options.getOrNull(q.correctIndex).orEmpty() else q.correctTexts.joinToString(" / ")
                    Text("Kunci: $keyText", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    if (q.explanation.isNotBlank()) {
                        Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.muted)
                    }
                }
                Text(
                    "Skor $pts / ${q.weight}",
                    fontWeight = FontWeight.ExtraBold,
                    color = if (ok) AppTheme.colors.success else if (q.type == "ur" && attempt.teacherScores[idx.toString()] == null) AppTheme.colors.muted else AppTheme.colors.danger,
                )
                if (guruMode && q.type != "pg") {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (q.type == "ur") {
                                Text("Contoh jawaban: ${q.sampleAnswer}", style = MaterialTheme.typography.bodySmall)
                                Text(evalCfg.rubrik, style = MaterialTheme.typography.labelSmall, color = AppTheme.colors.muted)
                            }
                            var scoreText by remember(attempt.teacherScores[idx.toString()]) {
                                mutableStateOf(attempt.teacherScores[idx.toString()]?.toString().orEmpty())
                            }
                            OutlinedTextField(
                                value = scoreText,
                                onValueChange = { v ->
                                    if (v.isEmpty() || v.all(Char::isDigit)) {
                                        scoreText = v
                                        val parsed = v.toIntOrNull()?.coerceIn(0, q.weight)
                                        onSetTeacherScore(idx, parsed)
                                    }
                                },
                                label = { Text("Nilai guru (0–${q.weight})") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(180.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuruAnswerKeySection(
    questions: List<EvalQuestion>,
    rubric: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Kunci Jawaban & Rubrik (Guru)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            questions.forEachIndexed { idx, q ->
                val text = when (q.type) {
                    "pg" -> "Kunci ${"ABCD".getOrElse(q.correctIndex) { '?' }}: ${q.options.getOrNull(q.correctIndex).orEmpty()}. ${q.explanation}"
                    "is" -> "Kunci: ${q.correctTexts.joinToString(" / ")}. ${q.explanation}"
                    else -> "Contoh: ${q.sampleAnswer}"
                }
                Text("${idx + 1}. $text", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(4.dp))
            Text("Uraian: $rubric", style = MaterialTheme.typography.labelSmall, color = AppTheme.colors.muted)
        }
    }
}
