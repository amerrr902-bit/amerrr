package com.example.print

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.data.model.AppSettings
import com.example.data.model.EvalAttempt
import com.example.data.model.EvalQuestion
import com.example.data.model.LkpdDoc
import com.example.data.model.PrintConfig
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.computeScore
import com.example.viewmodel.formatScore
import java.io.FileOutputStream

object PdfPrintHelper {
    // A4 portrait at 72 dpi
    private const val A4_W = 595
    private const val A4_H = 842

    private fun mmToPt(mm: Float): Float = mm * 72f / 25.4f

    fun printLkpd(
        context: Context,
        settings: AppSettings,
        subjectName: String,
        chapterNumber: Int,
        chapterTitle: String,
        doc: LkpdDoc,
        answers: Map<String, String>,
        config: PrintConfig,
    ) {
        val jobName = "LKPD_${doc.judul.take(24).replace(' ', '_')}"
        printCustomPdf(context, jobName) { pdf ->
            val marginL = mmToPt(config.marginLeftMm)
            val marginR = mmToPt(config.marginRightMm)
            val marginT = mmToPt(config.marginTopMm)
            val marginB = mmToPt(config.marginBottomMm)
            val contentW = A4_W - marginL - marginR

            var pageNum = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
            var canvas = page.canvas
            var y = marginT

            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = config.fontSizePt.toFloat()
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val boldPaint = Paint(bodyPaint).apply {
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val titlePaint = Paint(boldPaint).apply { textSize = (config.fontSizePt + 3).toFloat() }
            val lineH = bodyPaint.textSize * config.lineSpacing
            val soalGap = mmToPt(config.questionGapMm)
            val parGap = mmToPt(config.paragraphGapMm)

            fun ensureSpace(needed: Float) {
                if (y + needed > A4_H - marginB) {
                    pdf.finishPage(page)
                    pageNum++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                    canvas = page.canvas
                    y = marginT
                }
            }

            fun drawWrapped(text: String, paint: Paint, x: Float, maxW: Float) {
                wrapText(text, paint, maxW).forEach { line ->
                    ensureSpace(lineH)
                    canvas.drawText(line, x, y + paint.textSize, paint)
                    y += lineH
                }
            }

            // Kop
            drawWrapped("LKPD: ${doc.judul}", titlePaint, marginL, contentW)
            drawWrapped("${settings.sekolah}  ·  TA ${settings.ta}", bodyPaint, marginL, contentW)
            val nama = answers["nama"].orEmpty().ifBlank { "………………………………" }
            val kelas = answers["kelas"].orEmpty().ifBlank { "………" }
            val tgl = answers["tgl"].orEmpty().ifBlank { "………………" }
            drawWrapped("Nama: $nama   Kelas: $kelas   Tanggal: $tgl", bodyPaint, marginL, contentW)
            drawWrapped("Mata Pelajaran: $subjectName   Bab $chapterNumber: $chapterTitle", bodyPaint, marginL, contentW)
            y += parGap
            canvas.drawLine(marginL, y, A4_W - marginR, y, Paint().apply { strokeWidth = 1.5f; color = Color.BLACK })
            y += soalGap + 4f

            if (doc.tujuan.isNotBlank()) {
                drawWrapped("Tujuan:", boldPaint, marginL, contentW)
                drawWrapped(doc.tujuan, bodyPaint, marginL, contentW)
                y += parGap
            }
            if (doc.alat.isNotBlank()) {
                drawWrapped("Alat dan Bahan:", boldPaint, marginL, contentW)
                drawWrapped(doc.alat, bodyPaint, marginL, contentW)
                y += parGap
            }
            if (doc.langkah.isNotEmpty()) {
                drawWrapped("Langkah Kegiatan:", boldPaint, marginL, contentW)
                doc.langkah.forEachIndexed { idx, step ->
                    drawWrapped("${idx + 1}. $step", bodyPaint, marginL + 8f, contentW - 8f)
                }
                y += soalGap
            }

            var qNo = 0
            doc.blok.forEach { block ->
                when (block.type) {
                    "hal" -> {
                        pdf.finishPage(page)
                        pageNum++
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                        canvas = page.canvas
                        y = marginT
                    }
                    "grid" -> {
                        val cols = block.head.size.coerceAtLeast(1)
                        val colW = contentW / cols
                        val rowH = 22f
                        ensureSpace(rowH * (block.rows.size + 1) + 8f)
                        val border = Paint().apply {
                            color = Color.DKGRAY
                            style = Paint.Style.STROKE
                            strokeWidth = 0.8f
                        }
                        val fillHeader = Paint().apply { color = Color.rgb(228, 238, 250) }
                        canvas.drawRect(marginL, y, marginL + contentW, y + rowH, fillHeader)
                        block.head.forEachIndexed { ci, h ->
                            val rx = marginL + ci * colW
                            canvas.drawRect(rx, y, rx + colW, y + rowH, border)
                            canvas.drawText(h.take(20), rx + 4f, y + rowH - 7f, boldPaint)
                        }
                        y += rowH
                        block.rows.forEachIndexed { ri, rowLabel ->
                            ensureSpace(rowH)
                            block.head.indices.forEach { ci ->
                                val rx = marginL + ci * colW
                                canvas.drawRect(rx, y, rx + colW, y + rowH, border)
                                val cellText = if (ci == 0) rowLabel else answers["${block.id}${ri}$ci"].orEmpty()
                                canvas.drawText(cellText.take(22), rx + 4f, y + rowH - 7f, if (ci == 0) boldPaint else bodyPaint)
                            }
                            y += rowH
                        }
                        y += soalGap
                    }
                    "q" -> {
                        qNo++
                        drawWrapped("$qNo. ${block.label}", boldPaint, marginL, contentW)
                        val ans = answers[block.id].orEmpty()
                        drawWrapped("Jawaban: ${ans.ifBlank { "………………………………………………………………" }}", bodyPaint, marginL + 8f, contentW - 8f)
                        y += soalGap
                    }
                    "a" -> {
                        qNo++
                        drawWrapped("$qNo. ${block.label}", boldPaint, marginL, contentW)
                        val ans = answers[block.id].orEmpty()
                        if (ans.isNotBlank()) {
                            drawWrapped(ans, bodyPaint, marginL + 8f, contentW - 8f)
                        } else {
                            val rulePaint = Paint().apply { color = Color.GRAY; strokeWidth = 0.7f }
                            repeat(config.essayLines.coerceIn(1, 8)) {
                                ensureSpace(18f)
                                y += 16f
                                canvas.drawLine(marginL + 8f, y, A4_W - marginR, y, rulePaint)
                            }
                        }
                        y += soalGap
                    }
                    "pg" -> {
                        qNo++
                        drawWrapped("$qNo. ${block.label}", boldPaint, marginL, contentW)
                        val sel = answers[block.id]?.toIntOrNull()
                        block.options.forEachIndexed { oi, opt ->
                            val mark = if (sel == oi) "●" else "○"
                            drawWrapped("$mark ${"ABCDEFGHIJ".getOrElse(oi) { '?' }}. $opt", bodyPaint, marginL + 10f, contentW - 10f)
                        }
                        y += soalGap
                    }
                    "cocok" -> {
                        qNo++
                        drawWrapped("$qNo. ${block.label}", boldPaint, marginL, contentW)
                        block.kiri.forEachIndexed { ki, leftItem ->
                            val ans = answers["${block.id}_$ki"].orEmpty().ifBlank { "……………" }
                            drawWrapped("$leftItem  →  $ans", bodyPaint, marginL + 10f, contentW - 10f)
                        }
                        y += soalGap
                    }
                }
            }
            pdf.finishPage(page)
        }
    }

    fun printEvaluation(
        context: Context,
        settings: AppSettings,
        subjectName: String,
        chapterNumber: Int,
        chapterTitle: String,
        questions: List<EvalQuestion>,
        attempt: EvalAttempt?,
        mode: String, // "soal" | "lembar" | "hasil"
        config: PrintConfig,
    ) {
        val label = when (mode) {
            "hasil" -> "Hasil_Evaluasi"
            "lembar" -> "Lembar_Jawaban"
            else -> "Soal_Evaluasi"
        }
        printCustomPdf(context, "${label}_Bab$chapterNumber") { pdf ->
            val marginL = mmToPt(config.marginLeftMm)
            val marginR = mmToPt(config.marginRightMm)
            val marginT = mmToPt(config.marginTopMm)
            val marginB = mmToPt(config.marginBottomMm)
            val contentW = A4_W - marginL - marginR

            var pageNum = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
            var canvas = page.canvas
            var y = marginT

            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = config.fontSizePt.toFloat()
            }
            val boldPaint = Paint(bodyPaint).apply {
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val titlePaint = Paint(boldPaint).apply { textSize = (config.fontSizePt + 3).toFloat() }
            val lineH = bodyPaint.textSize * config.lineSpacing
            val soalGap = mmToPt(config.questionGapMm)

            fun ensureSpace(needed: Float) {
                if (y + needed > A4_H - marginB) {
                    pdf.finishPage(page)
                    pageNum++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                    canvas = page.canvas
                    y = marginT
                }
            }

            fun drawWrapped(text: String, paint: Paint, x: Float, maxW: Float) {
                wrapText(text, paint, maxW).forEach { line ->
                    ensureSpace(lineH)
                    canvas.drawText(line, x, y + paint.textSize, paint)
                    y += lineH
                }
            }

            val summary = if (mode == "hasil" && attempt != null) computeScore(attempt, questions) else null
            val heading = when {
                mode == "hasil" && summary != null -> "Hasil Evaluasi — Nilai: ${summary.percent}${if (summary.allGraded) "" else " (sementara)"}"
                mode == "lembar" -> "Lembar Jawaban Evaluasi"
                else -> "Evaluasi Pembelajaran"
            }
            drawWrapped(heading, titlePaint, marginL, contentW)
            drawWrapped("${settings.sekolah}  ·  TA ${settings.ta}", bodyPaint, marginL, contentW)
            val studentName = if (mode == "hasil") attempt?.nama.orEmpty() else "………………………………"
            val tgl = if (mode == "hasil") attempt?.tgl.orEmpty() else "………………"
            drawWrapped("Nama: $studentName   Tanggal: $tgl", bodyPaint, marginL, contentW)
            drawWrapped("Mata Pelajaran: $subjectName   Bab $chapterNumber: $chapterTitle", bodyPaint, marginL, contentW)
            y += 4f
            canvas.drawLine(marginL, y, A4_W - marginR, y, Paint().apply { strokeWidth = 1.5f; color = Color.BLACK })
            y += soalGap + 4f

            val rulePaint = Paint().apply { color = Color.GRAY; strokeWidth = 0.7f }
            questions.forEachIndexed { idx, q ->
                ensureSpace(lineH * 2.5f)
                if (mode == "lembar") {
                    if (q.type == "pg") {
                        drawWrapped("${idx + 1}.    Ⓐ     Ⓑ     Ⓒ     Ⓓ", boldPaint, marginL, contentW)
                    } else {
                        drawWrapped("${idx + 1}.", boldPaint, marginL, contentW)
                        val lines = if (q.type == "ur") config.essayLines else config.shortLines
                        repeat(lines.coerceIn(1, 6)) {
                            ensureSpace(16f)
                            y += 15f
                            canvas.drawLine(marginL + 14f, y, A4_W - marginR, y, rulePaint)
                        }
                    }
                    y += soalGap
                } else {
                    drawWrapped("${idx + 1}. ${q.q}", boldPaint, marginL, contentW)
                    if (mode == "hasil" && attempt != null && summary != null) {
                        val raw = attempt.answers[idx.toString()]
                        val displayAns = if (q.type == "pg") {
                            raw?.toIntOrNull()?.let { q.options.getOrNull(it) } ?: "-"
                        } else {
                            raw?.ifBlank { "-" } ?: "-"
                        }
                        drawWrapped("Jawaban: $displayAns   (Skor ${summary.perQuestion[idx]}/${q.weight})", bodyPaint, marginL + 12f, contentW - 12f)
                    } else if (q.type == "pg") {
                        q.options.forEachIndexed { oi, opt ->
                            drawWrapped("${"ABCD".getOrElse(oi) { '?' }}. $opt", bodyPaint, marginL + 14f, contentW - 14f)
                        }
                    } else {
                        val lines = if (q.type == "ur") config.essayLines else config.shortLines
                        repeat(lines.coerceIn(1, 6)) {
                            ensureSpace(16f)
                            y += 15f
                            canvas.drawLine(marginL + 14f, y, A4_W - marginR, y, rulePaint)
                        }
                    }
                    y += soalGap
                }
            }
            pdf.finishPage(page)
        }
    }

    fun printStudentCards(
        context: Context,
        settings: AppSettings,
        students: List<Student>,
        showGrades: Boolean,
        selectedSubjects: List<Subject>,
        selectedChapterIndices: List<Int>,
        gradeLookup: (studentId: String, subjectId: String, chapterId: String) -> Float?,
    ) {
        if (students.isEmpty()) return
        printCustomPdf(context, "Kartu_Identitas_Siswa") { pdf ->
            val cardW = if (showGrades) 250f else 170f
            val cardH = if (showGrades) 320f else 235f
            val gap = 16f
            val cols = if (showGrades) 2 else 3
            val margin = 24f

            var pageNum = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
            var canvas = page.canvas
            var col = 0
            var rowY = margin

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(29, 95, 168) }
            val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(242, 177, 52) }
            val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 9.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val bodyCenter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(23, 48, 42)
                textSize = 9f
                textAlign = Paint.Align.CENTER
            }
            val nameBold = Paint(bodyCenter).apply {
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val smallLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(23, 48, 42)
                textSize = 7.5f
            }
            val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(34, 51, 68)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }

            students.forEach { s ->
                if (rowY + cardH > A4_H - margin) {
                    pdf.finishPage(page)
                    pageNum++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                    canvas = page.canvas
                    col = 0
                    rowY = margin
                }
                val x = margin + col * (cardW + gap)
                val rect = RectF(x, rowY, x + cardW, rowY + cardH)
                canvas.drawRoundRect(rect, 12f, 12f, Paint().apply { color = Color.WHITE })
                canvas.drawRoundRect(rect, 12f, 12f, border)

                // Header band
                canvas.drawRoundRect(RectF(x, rowY, x + cardW, rowY + 48f), 12f, 12f, headerPaint)
                canvas.drawRect(x, rowY + 34f, x + cardW, rowY + 48f, headerPaint)
                canvas.drawRect(x, rowY + 48f, x + cardW, rowY + 52f, goldPaint)
                // Lanyard hole
                canvas.drawRoundRect(
                    RectF(x + cardW / 2f - 16f, rowY + 6f, x + cardW / 2f + 16f, rowY + 13f),
                    4f,
                    4f,
                    Paint().apply { color = Color.WHITE },
                )
                val cx = x + cardW / 2f
                canvas.drawText("KARTU IDENTITAS SISWA", cx, rowY + 25f, whiteBold)
                canvas.drawText(settings.sekolah.take(26), cx, rowY + 36f, Paint(whiteBold).apply { textSize = 7.5f })
                canvas.drawText("TA ${settings.ta}", cx, rowY + 45f, Paint(whiteBold).apply { textSize = 7f })

                // Photo placeholder
                val photoRect = RectF(cx - 28f, rowY + 62f, cx + 28f, rowY + 134f)
                canvas.drawRect(photoRect, Paint().apply { color = Color.rgb(228, 238, 250) })
                canvas.drawRect(photoRect, border)
                canvas.drawText("Foto", cx, photoRect.centerY() + 3f, bodyCenter)

                canvas.drawText(s.nama.take(24), cx, rowY + 152f, nameBold)
                canvas.drawText("Kelas ${s.kelas}  ·  No. Absen ${s.absen}", cx, rowY + 166f, bodyCenter)

                if (showGrades && selectedSubjects.isNotEmpty() && selectedChapterIndices.isNotEmpty()) {
                    var gy = rowY + 186f
                    canvas.drawLine(x + 10f, gy - 10f, x + cardW - 10f, gy - 10f, border)
                    val subjLabel = "Mapel"
                    canvas.drawText(subjLabel, x + 12f, gy, Paint(smallLeft).apply { typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) })
                    val colStart = x + 98f
                    val colStep = (cardW - 110f) / (selectedChapterIndices.size + 1).coerceAtLeast(1)
                    selectedChapterIndices.forEachIndexed { bi, chIdx ->
                        canvas.drawText("B${chIdx + 1}", colStart + bi * colStep, gy, Paint(smallLeft).apply { typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) })
                    }
                    canvas.drawText("Rata", colStart + selectedChapterIndices.size * colStep, gy, Paint(smallLeft).apply { typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) })
                    gy += 14f
                    selectedSubjects.take(8).forEach { subj ->
                        if (gy > rowY + cardH - 12f) return@forEach
                        canvas.drawText(subj.name.take(15), x + 12f, gy, smallLeft)
                        val scores = mutableListOf<Float>()
                        selectedChapterIndices.forEachIndexed { bi, chIdx ->
                            val chap = subj.chapters.getOrNull(chIdx)
                            val sc = chap?.let { gradeLookup(s.id, subj.id, it.id) }
                            if (sc != null) scores.add(sc)
                            canvas.drawText(formatScore(sc), colStart + bi * colStep, gy, smallLeft)
                        }
                        val avg = if (scores.isEmpty()) null else scores.average().toFloat()
                        canvas.drawText(formatScore(avg), colStart + selectedChapterIndices.size * colStep, gy, smallLeft)
                        gy += 13f
                    }
                }

                col++
                if (col >= cols) {
                    col = 0
                    rowY += cardH + gap
                }
            }
            pdf.finishPage(page)
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val result = mutableListOf<String>()
        text.split("\n").forEach { paragraph ->
            if (paragraph.isBlank()) {
                result.add("")
                return@forEach
            }
            val words = paragraph.split(" ")
            val current = StringBuilder()
            words.forEach { w ->
                val candidate = if (current.isEmpty()) w else "$current $w"
                if (paint.measureText(candidate) <= maxWidth) {
                    current.clear()
                    current.append(candidate)
                } else {
                    if (current.isNotEmpty()) result.add(current.toString())
                    current.clear()
                    current.append(w)
                }
            }
            if (current.isNotEmpty()) result.add(current.toString())
        }
        return result
    }

    private fun printCustomPdf(
        context: Context,
        jobName: String,
        draw: (PdfDocument) -> Unit,
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val adapter = object : PrintDocumentAdapter() {
            private var document: PdfDocument? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?,
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                document = PdfDocument()
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback,
            ) {
                val pdf = document ?: run {
                    callback.onWriteFailed("Dokumen gagal dibuat")
                    return
                }
                try {
                    draw(pdf)
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdf.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    pdf.close()
                    document = null
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .build()
        printManager.print(jobName, adapter, attrs)
    }
}
