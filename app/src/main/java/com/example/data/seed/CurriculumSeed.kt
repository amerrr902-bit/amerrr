package com.example.data.seed

import com.example.data.model.ChapterContent
import com.example.data.model.ChapterMeta
import com.example.data.model.ColoredBoxItem
import com.example.data.model.EvalQuestion
import com.example.data.model.SlideBlock
import com.example.data.model.Subject

internal fun text(s: String) = SlideBlock(type = "text", text = s)
internal fun list(ordered: Boolean, vararg items: String) =
    SlideBlock(type = "list", ordered = ordered, items = items.toList())
internal fun callout(title: String, body: String) =
    SlideBlock(type = "callout", title = title, text = body)
internal fun table(headers: List<String>, rows: List<List<String>>) =
    SlideBlock(type = "table", headers = headers, rows = rows)
internal fun boxes(vararg items: ColoredBoxItem) =
    SlideBlock(type = "boxes", boxes = items.toList())
internal fun reveal(summary: String, body: String) =
    SlideBlock(type = "reveal", title = summary, text = body)
internal fun emoji(e: String) = SlideBlock(type = "emoji", text = e)
internal fun pre(t: String) = SlideBlock(type = "pre", text = t)
internal fun diagram(id: String, caption: String = "") =
    SlideBlock(type = "diagram", diagramId = id, text = caption)

internal fun pgQ(
    q: String,
    options: List<String>,
    correct: Int,
    explanation: String,
) = EvalQuestion(
    type = "pg",
    q = q,
    options = options,
    correctIndex = correct,
    explanation = explanation,
    weight = 1,
)

internal fun isQ(
    q: String,
    answers: List<String>,
    explanation: String,
) = EvalQuestion(
    type = "is",
    q = q,
    correctTexts = answers,
    explanation = explanation,
    weight = 2,
)

internal fun urQ(
    q: String,
    sampleAnswer: String,
) = EvalQuestion(
    type = "ur",
    q = q,
    sampleAnswer = sampleAnswer,
    weight = 4,
)

object CurriculumSeed {
    fun defaultSubjects(): List<Subject> = listOf(
        Subject(
            id = "bin",
            name = "Bahasa Indonesia",
            icon = "📖",
            chapters = listOf(
                ChapterMeta("1", "Kawan Seiring"),
                ChapterMeta("2", "Yuk, Berpendapat!"),
                ChapterMeta("3", "Pribadi yang Hebat"),
                ChapterMeta("4", "Menyelamatkan Lingkungan"),
            ),
        ),
        Subject(
            id = "big",
            name = "Bahasa Inggris",
            icon = "🔤",
            chapters = listOf(
                ChapterMeta("1", "My Self"),
                ChapterMeta("2", "My Family"),
                ChapterMeta("3", "My Family Time"),
                ChapterMeta("4", "My School"),
                ChapterMeta("5", "My Classroom"),
                ChapterMeta("6", "My Teachers"),
            ),
        ),
        Subject(
            id = "ipas",
            name = "IPAS",
            icon = "🔬",
            chapters = listOf(
                ChapterMeta("1", "Mari Kenali Hewan di Sekitar Kita"),
                ChapterMeta("2", "Ayo, Mengenal Siklus pada Makhluk Hidup"),
                ChapterMeta("3", "Hidup Bersama Alam"),
                ChapterMeta("4", "Berkenalan dengan Energi"),
                ChapterMeta("5", "Aku dan Lingkungan Sekitarku"),
                ChapterMeta("6", "Aku Bagian dari Masyarakat"),
                ChapterMeta("7", "Cerita dari Kampung Halaman"),
                ChapterMeta("8", "Bentang Alam Indonesia"),
            ),
        ),
        Subject(
            id = "mat",
            name = "Matematika",
            icon = "🧮",
            chapters = listOf(
                ChapterMeta("1", "Bilangan Cacah sampai 1.000"),
                ChapterMeta("2", "Kalimat Matematika"),
                ChapterMeta("3", "Pengukuran Panjang dan Berat"),
                ChapterMeta("4", "Unsur-Unsur Bangun Datar"),
                ChapterMeta("5", "Penyajian Data dalam Tabel"),
            ),
        ),
        Subject(
            id = "pjok",
            name = "PJOK",
            icon = "🏃",
            chapters = listOf(
                ChapterMeta("1", "Gerak lokomotor, non-lokomotor, dan manipulatif dasar"),
                ChapterMeta("2", "Aturan keselamatan saat aktivitas fisik"),
                ChapterMeta("3", "Pembiasaan hidup bersih dan sehat"),
            ),
        ),
        Subject(
            id = "pai",
            name = "Pendidikan Agama Islam",
            icon = "🕌",
            chapters = listOf(
                ChapterMeta("1", "Doa harian dan pembiasaan ibadah sesuai keyakinan"),
                ChapterMeta("2", "Adab terhadap orang tua, guru, dan teman"),
                ChapterMeta("3", "Nilai jujur, disiplin, dan tanggung jawab"),
                ChapterMeta("4", "Kisah teladan tokoh agama untuk penguatan karakter"),
            ),
        ),
        Subject(
            id = "pnc",
            name = "Pendidikan Pancasila",
            icon = "🦅",
            chapters = listOf(
                ChapterMeta("1", "Aku Anak Indonesia"),
                ChapterMeta("2", "Aku Patuh Aturan"),
                ChapterMeta("3", "Berbeda itu Indah"),
                ChapterMeta("4", "Ayo Mengenal Pancasila"),
            ),
        ),
        Subject(
            id = "srp",
            name = "Seni Rupa",
            icon = "🎨",
            chapters = listOf(
                ChapterMeta("1", "Seni Rupa di Sekitarku"),
                ChapterMeta("2", "Bicara Tentang Karya"),
                ChapterMeta("3", "Berkreasi dengan Warna"),
                ChapterMeta("4", "Kisah Gunting dan Tempel"),
                ChapterMeta("5", "Eksplorasi Membuat Bentuk 3 Dimensi: Hewan di Sekitarku"),
            ),
        ),
    )

    fun defaultContents(): Map<String, ChapterContent> = mapOf(
        "mat-1" to mat1Content(),
        "mat-2" to mat2Content(),
        "mat-3" to mat3Content(),
        "mat-4" to mat4Content(),
        "mat-5" to mat5Content(),
        "bin-1" to bin1Content(),
    )
}
