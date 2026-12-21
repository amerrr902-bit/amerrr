package com.example.data.db

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.model.AppSettings
import com.example.data.model.BackupPayload
import com.example.data.model.ChapterContent
import com.example.data.model.EvalAttempt
import com.example.data.model.GradeScore
import com.example.data.model.PinRecord
import com.example.data.model.PrintConfig
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.newUid
import com.example.data.seed.CurriculumSeed
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class AppRepository(
    private val context: Context,
    private val dao: AppDao,
) {
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val settingsAdapter = moshi.adapter(AppSettings::class.java)
    private val pinAdapter = moshi.adapter(PinRecord::class.java)
    private val subjectsAdapter = moshi.adapter<List<Subject>>(
        Types.newParameterizedType(List::class.java, Subject::class.java),
    )
    private val chapterContentAdapter = moshi.adapter(ChapterContent::class.java)
    private val stringMapAdapter = moshi.adapter<Map<String, String>>(
        Types.newParameterizedType(Map::class.java, String::class.java, String::class.java),
    )
    private val evalAttemptAdapter = moshi.adapter(EvalAttempt::class.java)
    private val printConfigAdapter = moshi.adapter(PrintConfig::class.java)
    private val backupAdapter = moshi.adapter(BackupPayload::class.java)

    val defaultContents: Map<String, ChapterContent> by lazy {
        CurriculumSeed.defaultContents()
    }

    val allMetaFlow: Flow<List<AppMetaEntity>> = dao.observeAllMeta()

    val settingsFlow: Flow<AppSettings> = dao.observeMeta(KEY_SETTINGS).map { entity ->
        entity?.valueJson?.let { runCatching { settingsAdapter.fromJson(it) }.getOrNull() }
            ?: AppSettings()
    }

    val pinFlow: Flow<PinRecord?> = dao.observeMeta(KEY_PIN).map { entity ->
        entity?.valueJson?.let { runCatching { pinAdapter.fromJson(it) }.getOrNull() }
    }

    val subjectsFlow: Flow<List<Subject>> = dao.observeMeta(KEY_SUBJECTS).map { entity ->
        entity?.valueJson?.let { runCatching { subjectsAdapter.fromJson(it) }.getOrNull() }
            ?: CurriculumSeed.defaultSubjects()
    }

    val contentsFlow: Flow<Map<String, ChapterContent>> = dao.observeAllContents().map { rows ->
        val merged = LinkedHashMap<String, ChapterContent>(defaultContents)
        rows.forEach { row ->
            runCatching { chapterContentAdapter.fromJson(row.contentJson) }
                .getOrNull()
                ?.let { merged[row.chapterKey] = it }
        }
        merged
    }

    val customContentKeysFlow: Flow<Set<String>> = dao.observeAllContents().map { rows ->
        rows.filter { it.isCustom }.map { it.chapterKey }.toSet()
    }

    val studentsFlow: Flow<List<Student>> = dao.observeStudents().map { list ->
        list.map { Student(it.id, it.nama, it.kelas, it.absen, it.fotoPath) }
    }

    val gradesFlow: Flow<List<GradeScore>> = dao.observeGrades().map { list ->
        list.map { GradeScore(it.studentId, it.subjectId, it.chapterId, it.score) }
    }

    val lkpdAnswersFlow: Flow<Map<String, Map<String, String>>> = dao.observeAllMeta().map { rows ->
        rows.filter { it.key.startsWith(PREFIX_LKPD) }.associate { row ->
            row.key.removePrefix(PREFIX_LKPD) to (
                runCatching { stringMapAdapter.fromJson(row.valueJson) }.getOrNull() ?: emptyMap()
                )
        }
    }

    val evalAttemptsFlow: Flow<Map<String, EvalAttempt>> = dao.observeAllMeta().map { rows ->
        rows.filter { it.key.startsWith(PREFIX_EVAL) }.mapNotNull { row ->
            runCatching { evalAttemptAdapter.fromJson(row.valueJson) }.getOrNull()?.let {
                row.key.removePrefix(PREFIX_EVAL) to it
            }
        }.toMap()
    }

    suspend fun saveSettings(settings: AppSettings) = withContext(Dispatchers.IO) {
        dao.putMeta(AppMetaEntity(KEY_SETTINGS, settingsAdapter.toJson(settings)))
    }

    suspend fun savePin(pinRecord: PinRecord) = withContext(Dispatchers.IO) {
        dao.putMeta(AppMetaEntity(KEY_PIN, pinAdapter.toJson(pinRecord)))
    }

    suspend fun createOrChangePin(pin: String): PinRecord = withContext(Dispatchers.IO) {
        val salt = PinHasher.randomSaltHex()
        val alg = PinHasher.preferredAlgorithm()
        val hash = PinHasher.hashPin(pin, salt, alg)
        val record = PinRecord(saltHex = salt, hashHex = hash, alg = alg, wrongCount = 0, lockedUntilMillis = 0L)
        savePin(record)
        record
    }

    suspend fun saveSubjects(subjects: List<Subject>) = withContext(Dispatchers.IO) {
        dao.putMeta(AppMetaEntity(KEY_SUBJECTS, subjectsAdapter.toJson(subjects)))
    }

    suspend fun saveChapterContent(chapterKey: String, content: ChapterContent) =
        withContext(Dispatchers.IO) {
            dao.putContent(
                ChapterContentEntity(
                    chapterKey = chapterKey,
                    contentJson = chapterContentAdapter.toJson(content),
                    isCustom = true,
                ),
            )
        }

    suspend fun restoreDefaultChapterContent(chapterKey: String) = withContext(Dispatchers.IO) {
        dao.deleteContent(chapterKey)
    }

    suspend fun deleteChapterContent(chapterKey: String) = withContext(Dispatchers.IO) {
        dao.deleteContent(chapterKey)
        dao.deleteMetaByPrefix("$PREFIX_LKPD$chapterKey%")
        dao.deleteMeta("$PREFIX_EVAL$chapterKey")
    }

    suspend fun saveLkpdAnswer(answerKey: String, values: Map<String, String>) =
        withContext(Dispatchers.IO) {
            dao.putMeta(AppMetaEntity("$PREFIX_LKPD$answerKey", stringMapAdapter.toJson(values)))
        }

    suspend fun clearLkpdAnswer(answerKey: String) = withContext(Dispatchers.IO) {
        dao.deleteMeta("$PREFIX_LKPD$answerKey")
    }

    suspend fun saveEvalAttempt(chapterKey: String, attempt: EvalAttempt) =
        withContext(Dispatchers.IO) {
            dao.putMeta(AppMetaEntity("$PREFIX_EVAL$chapterKey", evalAttemptAdapter.toJson(attempt)))
        }

    suspend fun clearEvalAttempt(chapterKey: String) = withContext(Dispatchers.IO) {
        dao.deleteMeta("$PREFIX_EVAL$chapterKey")
    }

    suspend fun upsertStudent(student: Student) = withContext(Dispatchers.IO) {
        dao.upsertStudent(StudentEntity(student.id, student.nama, student.kelas, student.absen, student.fotoPath))
    }

    suspend fun deleteStudent(studentId: String) = withContext(Dispatchers.IO) {
        dao.deleteStudent(studentId)
        dao.deleteGradesForStudent(studentId)
    }

    suspend fun setGrade(studentId: String, subjectId: String, chapterId: String, score: Float?) =
        withContext(Dispatchers.IO) {
            if (score == null) {
                dao.deleteGrade(studentId, subjectId, chapterId)
            } else {
                dao.upsertGrade(
                    GradeEntity(
                        studentId = studentId,
                        subjectId = subjectId,
                        chapterId = chapterId,
                        score = score.coerceIn(0f, 100f),
                    ),
                )
            }
        }

    suspend fun getPrintConfig(isLkpd: Boolean): PrintConfig = withContext(Dispatchers.IO) {
        val key = if (isLkpd) KEY_PRINT_LKPD else KEY_PRINT_EVAL
        dao.getMeta(key)?.valueJson?.let {
            runCatching { printConfigAdapter.fromJson(it) }.getOrNull()
        } ?: if (isLkpd) PrintConfig() else PrintConfig(fontSizePt = 10, essayLines = 2)
    }

    suspend fun savePrintConfig(isLkpd: Boolean, config: PrintConfig) = withContext(Dispatchers.IO) {
        val key = if (isLkpd) KEY_PRINT_LKPD else KEY_PRINT_EVAL
        dao.putMeta(AppMetaEntity(key, printConfigAdapter.toJson(config)))
    }

    suspend fun clearAllAnswers() = withContext(Dispatchers.IO) {
        dao.deleteMetaByPrefix("$PREFIX_LKPD%")
        dao.deleteMetaByPrefix("$PREFIX_EVAL%")
    }

    suspend fun resetAllDataKeepPin() = withContext(Dispatchers.IO) {
        dao.clearAllContents()
        dao.clearAllStudents()
        dao.clearAllGrades()
        dao.deleteMetaByPrefix("$PREFIX_LKPD%")
        dao.deleteMetaByPrefix("$PREFIX_EVAL%")
        dao.deleteMeta(KEY_SUBJECTS)
        dao.deleteMeta(KEY_SETTINGS)
        dao.deleteMeta(KEY_PRINT_LKPD)
        dao.deleteMeta(KEY_PRINT_EVAL)
    }

    suspend fun copyImageToAppStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
            val input = context.contentResolver.openInputStream(uri) ?: return@runCatching null
            val raw = input.use { BitmapFactory.decodeStream(it) } ?: return@runCatching null
            val maxDim = 960
            val scale = minOf(1f, maxDim.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1))
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * scale).toInt().coerceAtLeast(1),
                    (raw.height * scale).toInt().coerceAtLeast(1),
                    true,
                )
            } else raw
            val file = File(photosDir, "${newUid("img")}.jpg")
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            if (scaled !== raw) scaled.recycle()
            raw.recycle()
            file.absolutePath
        }.getOrNull()
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val metaMap = dao.getAllMeta().associateBy { it.key }
        val settings = metaMap[KEY_SETTINGS]?.valueJson
            ?.let { runCatching { settingsAdapter.fromJson(it) }.getOrNull() } ?: AppSettings()
        val subjects = metaMap[KEY_SUBJECTS]?.valueJson
            ?.let { runCatching { subjectsAdapter.fromJson(it) }.getOrNull() } ?: CurriculumSeed.defaultSubjects()
        val customContents = dao.getAllContents().mapNotNull { row ->
            runCatching { chapterContentAdapter.fromJson(row.contentJson) }.getOrNull()?.let { row.chapterKey to it }
        }.toMap()
        val students = dao.getAllStudents().map { Student(it.id, it.nama, it.kelas, it.absen, it.fotoPath) }
        val grades = dao.getAllGrades().map { GradeScore(it.studentId, it.subjectId, it.chapterId, it.score) }
        val lkpdAns = metaMap.filterKeys { it.startsWith(PREFIX_LKPD) }.map { (k, v) ->
            k.removePrefix(PREFIX_LKPD) to (runCatching { stringMapAdapter.fromJson(v.valueJson) }.getOrNull() ?: emptyMap())
        }.toMap()
        val evalAtt = metaMap.filterKeys { it.startsWith(PREFIX_EVAL) }.mapNotNull { (k, v) ->
            runCatching { evalAttemptAdapter.fromJson(v.valueJson) }.getOrNull()?.let { k.removePrefix(PREFIX_EVAL) to it }
        }.toMap()
        val printLkpd = getPrintConfig(true)
        val printEval = getPrintConfig(false)
        backupAdapter.toJson(
            BackupPayload(
                version = 1,
                settings = settings,
                subjects = subjects,
                customContents = customContents,
                students = students,
                grades = grades,
                lkpdAnswers = lkpdAns,
                evalAttempts = evalAtt,
                printLkpd = printLkpd,
                printEval = printEval,
            ),
        )
    }

    suspend fun importBackupJson(json: String): Boolean = withContext(Dispatchers.IO) {
        val payload = runCatching { backupAdapter.fromJson(json) }.getOrNull() ?: return@withContext false
        saveSettings(payload.settings)
        if (payload.subjects.isNotEmpty()) saveSubjects(payload.subjects)
        payload.customContents.forEach { (k, v) -> saveChapterContent(k, v) }
        payload.students.forEach { upsertStudent(it) }
        payload.grades.forEach { setGrade(it.studentId, it.subjectId, it.chapterId, it.score) }
        payload.lkpdAnswers.forEach { (k, v) -> saveLkpdAnswer(k, v) }
        payload.evalAttempts.forEach { (k, v) -> saveEvalAttempt(k, v) }
        savePrintConfig(true, payload.printLkpd)
        savePrintConfig(false, payload.printEval)
        true
    }

    suspend fun exportStudentsCsv(students: List<Student>): String {
        val sb = StringBuilder("\uFEFF")
        sb.appendLine("\"Nama\";\"Kelas\";\"Absen\"")
        students.forEach { s ->
            sb.appendLine("\"${csvSafe(s.nama)}\";\"${csvSafe(s.kelas)}\";\"${s.absen}\"")
        }
        return sb.toString()
    }

    suspend fun importStudentsCsv(text: String, existing: List<Student>): Int =
        withContext(Dispatchers.IO) {
            val clean = text.removePrefix("\uFEFF")
            val lines = clean.split(Regex("\\r?\\n")).filter { it.isNotBlank() }
            if (lines.isEmpty()) return@withContext 0
            val sep = if (lines.first().contains(';')) ';' else ','
            val names = existing.map { it.nama.lowercase() }.toMutableSet()
            var added = 0
            var nextAbsen = existing.size + 1
            for (line in lines) {
                val parts = line.split(sep).map { it.trim().trim('"').replace("<", "").replace(">", "") }
                val nama = parts.getOrNull(0)?.trim().orEmpty()
                if (nama.isEmpty() || nama.equals("nama", ignoreCase = true) || names.contains(nama.lowercase())) continue
                val kelas = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: "III"
                val absen = parts.getOrNull(2)?.toIntOrNull() ?: nextAbsen
                upsertStudent(Student(id = newUid("st"), nama = nama, kelas = kelas, absen = absen))
                names.add(nama.lowercase())
                nextAbsen++
                added++
            }
            added
        }

    private fun csvSafe(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return if (escaped.isNotEmpty() && escaped[0] in listOf('=', '+', '-', '@')) "'$escaped" else escaped
    }

    companion object {
        const val KEY_SETTINGS = "_set"
        const val KEY_PIN = "_pin"
        const val KEY_SUBJECTS = "_subj"
        const val KEY_PRINT_LKPD = "_cetak_lkpd"
        const val KEY_PRINT_EVAL = "_cetak_ev"
        const val PREFIX_LKPD = "_lk:"
        const val PREFIX_EVAL = "_ev:"
    }
}
