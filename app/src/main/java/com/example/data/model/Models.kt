package com.example.data.model

import java.util.UUID

fun newUid(prefix: String = "x"): String =
    prefix + UUID.randomUUID().toString().replace("-", "").take(8)

fun normalizeAnswer(text: String?): String =
    (text ?: "").lowercase().replace(Regex("[\\s.]"), "")

data class AppSettings(
    val sekolah: String = "SD NEGERI 2 KALAPAGUNUNG",
    val ta: String = "2026/2027",
    val judul: String = "MEDIA PEMBELAJARAN KELAS III",
)

data class PinRecord(
    val saltHex: String = "",
    val hashHex: String = "",
    val alg: String = "PBKDF2WithHmacSHA256",
    val wrongCount: Int = 0,
    val lockedUntilMillis: Long = 0L,
)

data class ChapterMeta(
    val id: String,
    val title: String,
)

data class Subject(
    val id: String,
    val name: String,
    val icon: String,
    val chapters: List<ChapterMeta>,
)

fun chapterKey(subjectId: String, chapterId: String): String = "$subjectId-$chapterId"

data class ColoredBoxItem(
    val title: String,
    val subtitle: String = "",
    val colorKey: String = "sky", // coral, amber, mint, sky
)

/**
 * Flat serializable representation of slide content blocks so Moshi can serialize
 * without fragile polymorphic adapters.
 * Supported types:
 *  - "text": paragraph (lightweight **bold**, *italic*, \n supported)
 *  - "list": ordered=true/false, items
 *  - "callout": title, text (accent-left highlight box)
 *  - "table": headers, rows
 *  - "boxes": boxes (place value / concept map colored cards)
 *  - "reveal": title (summary), text (body) — interactive expandable answer
 *  - "emoji": text (big centered visual emoji badge)
 *  - "pre": text (monospace column arithmetic)
 *  - "diagram": diagramId, text (caption)
 *  - "image": mediaPath, widthPercent, alignment
 *  - "video": mediaUrl, text (caption)
 */
data class SlideBlock(
    val type: String = "text",
    val text: String = "",
    val title: String = "",
    val ordered: Boolean = false,
    val items: List<String> = emptyList(),
    val headers: List<String> = emptyList(),
    val rows: List<List<String>> = emptyList(),
    val boxes: List<ColoredBoxItem> = emptyList(),
    val diagramId: String = "",
    val mediaPath: String = "",
    val mediaUrl: String = "",
    val widthPercent: Int = 80,
    val alignment: String = "center", // left, center, right
)

data class SlideItem(
    val id: String = newUid("sl"),
    val title: String = "",
    val blocks: List<SlideBlock> = emptyList(),
)

/**
 * Supported LKPD block types:
 *  - "grid": head (column headers), rows (first column labels)
 *  - "q": short single-line input question
 *  - "a": multiline essay question
 *  - "pg": multiple choice radio options
 *  - "cocok": matching kiri -> kanan dropdown
 *  - "img": image from gallery
 *  - "vid": video link + instruction
 *  - "hal": manual page break
 */
data class LkpdBlock(
    val id: String = newUid("lk"),
    val type: String = "q",
    val label: String = "",
    val options: List<String> = emptyList(),
    val head: List<String> = emptyList(),
    val rows: List<String> = emptyList(),
    val kiri: List<String> = emptyList(),
    val kanan: List<String> = emptyList(),
    val imgPath: String = "",
    val widthPercent: Int = 70,
    val pos: String = "center",
    val videoUrl: String = "",
)

data class LkpdDoc(
    val id: String = newUid("doc"),
    val judul: String = "LKPD Baru",
    val tujuan: String = "",
    val alat: String = "",
    val langkah: List<String> = emptyList(),
    val blok: List<LkpdBlock> = emptyList(),
    val rubrik: List<String> = emptyList(),
)

/**
 * Evaluation question types: "pg" | "is" | "ur"
 */
data class EvalQuestion(
    val id: String = newUid("ev"),
    val type: String = "pg",
    val q: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val correctTexts: List<String> = emptyList(),
    val sampleAnswer: String = "",
    val explanation: String = "",
    val weight: Int = 1,
    val imgPath: String = "",
    val videoUrl: String = "",
)

data class EvalConfig(
    val kkm: Int = 70,
    val menit: Int = 0,
    val rubrik: String = DEFAULT_ESSAY_RUBRIC,
    val soal: List<EvalQuestion> = emptyList(),
)

const val DEFAULT_ESSAY_RUBRIC =
    "4 = tepat, lengkap, jelas | 3 = tepat tetapi kurang lengkap | 2 = sebagian benar | 1 = salah tetapi ada usaha | 0 = kosong"

data class ChapterContent(
    val tp: List<String> = emptyList(),
    val slides: List<SlideItem> = emptyList(),
    val lkpds: List<LkpdDoc> = emptyList(),
    val eval: EvalConfig = EvalConfig(),
)

data class EvalAttempt(
    val nama: String = "",
    val started: Boolean = false,
    val done: Boolean = false,
    val tgl: String = "",
    val endMillis: Long = 0L,
    val answers: Map<String, String> = emptyMap(),
    val teacherScores: Map<String, Int> = emptyMap(),
)

data class Student(
    val id: String = newUid("st"),
    val nama: String = "",
    val kelas: String = "III",
    val absen: Int = 1,
    val fotoPath: String = "",
)

data class GradeScore(
    val studentId: String,
    val subjectId: String,
    val chapterId: String,
    val score: Float,
)

data class PrintConfig(
    val fontSizePt: Int = 11,
    val lineSpacing: Float = 1.3f,
    val questionGapMm: Float = 2.5f,
    val paragraphGapMm: Float = 1.0f,
    val marginTopMm: Float = 12f,
    val marginBottomMm: Float = 12f,
    val marginLeftMm: Float = 14f,
    val marginRightMm: Float = 12f,
    val essayLines: Int = 3,
    val shortLines: Int = 1,
    val twoColumns: Boolean = false,
)

data class ScoreSummary(
    val perQuestion: List<Int>,
    val total: Int,
    val max: Int,
    val allGraded: Boolean,
    val percent: Int,
    val pgCorrect: Int,
    val pgTotal: Int,
    val isCorrect: Int,
    val isTotal: Int,
)

fun computeScore(attempt: EvalAttempt, questions: List<EvalQuestion>): ScoreSummary {
    var total = 0
    var max = 0
    var allGraded = true
    var pgCorrect = 0
    var pgTotal = 0
    var isCorrect = 0
    var isTotal = 0

    val perQ = questions.mapIndexed { index, q ->
        val key = index.toString()
        max += q.weight
        val raw = attempt.answers[key]
        val pts = when (q.type) {
            "pg" -> {
                pgTotal++
                val ok = raw?.toIntOrNull() == q.correctIndex
                if (ok) pgCorrect++
                if (ok) q.weight else 0
            }
            "is" -> {
                isTotal++
                val manual = attempt.teacherScores[key]
                when {
                    manual != null -> {
                        val clamped = manual.coerceIn(0, q.weight)
                        if (clamped >= q.weight) isCorrect++
                        clamped
                    }
                    q.correctTexts.isNotEmpty() -> {
                        val ok = q.correctTexts.map { normalizeAnswer(it) }.contains(normalizeAnswer(raw))
                        if (ok) isCorrect++
                        if (ok) q.weight else 0
                    }
                    else -> {
                        allGraded = false
                        0
                    }
                }
            }
            else -> {
                val manual = attempt.teacherScores[key]
                if (manual != null) {
                    manual.coerceIn(0, q.weight)
                } else {
                    allGraded = false
                    0
                }
            }
        }
        total += pts
        pts
    }

    val pct = if (max > 0) Math.round(total.toFloat() / max * 100f) else 0
    return ScoreSummary(perQ, total, max, allGraded, pct, pgCorrect, pgTotal, isCorrect, isTotal)
}

data class BackupPayload(
    val version: Int = 1,
    val settings: AppSettings = AppSettings(),
    val subjects: List<Subject> = emptyList(),
    val customContents: Map<String, ChapterContent> = emptyMap(),
    val students: List<Student> = emptyList(),
    val grades: List<GradeScore> = emptyMap<String, Float>().let { emptyList() },
    val lkpdAnswers: Map<String, Map<String, String>> = emptyMap(),
    val evalAttempts: Map<String, EvalAttempt> = emptyMap(),
    val printLkpd: PrintConfig = PrintConfig(),
    val printEval: PrintConfig = PrintConfig(fontSizePt = 10, essayLines = 2),
)
