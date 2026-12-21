package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.AppRepository
import com.example.data.db.PinHasher
import com.example.data.model.AppSettings
import com.example.data.model.ChapterContent
import com.example.data.model.ChapterMeta
import com.example.data.model.EvalAttempt
import com.example.data.model.EvalConfig
import com.example.data.model.GradeScore
import com.example.data.model.LkpdDoc
import com.example.data.model.PinRecord
import com.example.data.model.PrintConfig
import com.example.data.model.SlideItem
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.chapterKey
import com.example.data.model.computeScore
import com.example.data.model.newUid
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppSection(val label: String) {
    HOME("Beranda"),
    MATERI("Materi"),
    LKPD("LKPD"),
    EVALUASI("Evaluasi"),
    NILAI("Nilai Harian"),
    SISWA("Data Siswa"),
    KARTU("Kartu Identitas"),
    PENGATURAN("Pengaturan"),
}

data class MainUiState(
    val isLoading: Boolean = true,
    val isLocked: Boolean = true,
    val hasPin: Boolean = false,
    val pinRecord: PinRecord? = null,
    val guruMode: Boolean = false,
    val presentationMode: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val subjects: List<Subject> = emptyList(),
    val contents: Map<String, ChapterContent> = emptyMap(),
    val customContentKeys: Set<String> = emptySet(),
    val students: List<Student> = emptyList(),
    val grades: List<GradeScore> = emptyList(),
    val lkpdAnswers: Map<String, Map<String, String>> = emptyMap(),
    val evalAttempts: Map<String, EvalAttempt> = emptyMap(),
    val section: AppSection = AppSection.HOME,
    val selectedSubjectId: String? = null,
    val selectedChapterId: String? = null,
    val slideIndex: Int = 0,
    val lkpdDocIndex: Int = 0,
    val lkpdPageIndex: Int = 0,
    val evalQuestionIndex: Int = 0,
    val selectedCardStudentId: String? = null,
) {
    val selectedSubject: Subject?
        get() = subjects.firstOrNull { it.id == selectedSubjectId }

    val selectedChapter: ChapterMeta?
        get() = selectedSubject?.chapters?.firstOrNull { it.id == selectedChapterId }

    val selectedChapterKey: String?
        get() {
            val s = selectedSubjectId ?: return null
            val c = selectedChapterId ?: return null
            return chapterKey(s, c)
        }

    val selectedContent: ChapterContent?
        get() = selectedChapterKey?.let { contents[it] }

    val selectedChapterNumber: Int
        get() = selectedSubject?.chapters?.indexOfFirst { it.id == selectedChapterId }?.plus(1) ?: 1

    val totalChapters: Int
        get() = subjects.sumOf { it.chapters.size }

    fun gradeFor(studentId: String, subjectId: String, chapterId: String): Float? =
        grades.firstOrNull { it.studentId == studentId && it.subjectId == subjectId && it.chapterId == chapterId }?.score

    fun averageFor(studentId: String, subjectId: String, chapterIds: List<String>): Float? {
        val vals = chapterIds.mapNotNull { cid -> gradeFor(studentId, subjectId, cid) }
        return if (vals.isEmpty()) null else vals.average().toFloat()
    }

    fun hasDefaultContent(key: String): Boolean = key in defaultKeys

    companion object {
        val defaultKeys = setOf("mat-1", "mat-2", "mat-3", "mat-4", "mat-5", "bin-1")
    }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val repository: AppRepository = AppRepository(
        application,
        AppDatabase.getInstance(application).appDao(),
    )

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.settingsFlow,
                repository.pinFlow,
                repository.subjectsFlow,
                repository.contentsFlow,
                repository.customContentKeysFlow,
            ) { settings, pin, subjects, contents, customKeys ->
                Tuple5(settings, pin, subjects, contents, customKeys)
            }.combine(
                combine(
                    repository.studentsFlow,
                    repository.gradesFlow,
                    repository.lkpdAnswersFlow,
                    repository.evalAttemptsFlow,
                ) { students, grades, lkpdAns, evalAtt ->
                    Tuple4(students, grades, lkpdAns, evalAtt)
                },
            ) { a, b ->
                a to b
            }.collect { (a, b) ->
                _uiState.update { cur ->
                    val validSubjId = if (a.third.any { it.id == cur.selectedSubjectId }) cur.selectedSubjectId else null
                    val validChapId = validSubjId?.let { sid ->
                        a.third.firstOrNull { it.id == sid }?.chapters
                            ?.firstOrNull { it.id == cur.selectedChapterId }?.id
                    }
                    cur.copy(
                        isLoading = false,
                        hasPin = a.second != null,
                        pinRecord = a.second,
                        settings = a.first,
                        subjects = a.third,
                        contents = a.fourth,
                        customContentKeys = a.fifth,
                        students = b.first,
                        grades = b.second,
                        lkpdAnswers = b.third,
                        evalAttempts = b.fourth,
                        selectedSubjectId = validSubjId,
                        selectedChapterId = validChapId,
                        selectedCardStudentId = cur.selectedCardStudentId?.takeIf { id ->
                            b.first.any { it.id == id }
                        } ?: b.first.firstOrNull()?.id,
                    )
                }
            }
        }
    }

    fun emitToast(msg: String) {
        _toast.tryEmit(msg)
    }

    // ---- PIN & Lock ----
    fun createInitialPin(pin: String, confirm: String, onError: (String) -> Unit) {
        if (!pin.matches(Regex("^\\d{6}$"))) {
            onError("PIN harus 6 digit angka.")
            return
        }
        if (pin != confirm) {
            onError("Kedua PIN tidak sama.")
            return
        }
        viewModelScope.launch {
            repository.createOrChangePin(pin)
            _uiState.update { it.copy(isLocked = false, guruMode = false) }
            emitToast("PIN guru berhasil dibuat")
        }
    }

    fun verifyPin(pin: String, onResult: (Boolean, String?) -> Unit) {
        val rec = _uiState.value.pinRecord
        if (rec == null) {
            onResult(false, "PIN belum dibuat.")
            return
        }
        if (!pin.matches(Regex("^\\d{6}$"))) {
            onResult(false, "PIN harus 6 digit angka.")
            return
        }
        val now = System.currentTimeMillis()
        if (rec.lockedUntilMillis > now) {
            val sec = ((rec.lockedUntilMillis - now) / 1000L).coerceAtLeast(1L)
            onResult(false, "Terkunci. Coba lagi dalam $sec detik.")
            return
        }
        viewModelScope.launch {
            val hash = PinHasher.hashPin(pin, rec.saltHex, rec.alg)
            if (PinHasher.constantTimeEquals(hash, rec.hashHex)) {
                repository.savePin(rec.copy(wrongCount = 0, lockedUntilMillis = 0L))
                onResult(true, null)
            } else {
                val wrongs = rec.wrongCount + 1
                val level = wrongs / 5
                val lockMs = if (wrongs % 5 == 0 && level >= 1) {
                    val waitSec = 30L * (1L shl (level - 1).coerceAtMost(4))
                    now + waitSec * 1000L
                } else 0L
                repository.savePin(rec.copy(wrongCount = wrongs, lockedUntilMillis = lockMs))
                val msg = if (wrongs % 5 == 0) {
                    val waitSec = 30L * (1L shl (level - 1).coerceAtMost(4))
                    "Terlalu banyak salah. Tunggu $waitSec detik."
                } else {
                    "PIN salah. Sisa ${5 - wrongs % 5} percobaan."
                }
                onResult(false, msg)
            }
        }
    }

    fun unlockWithPin(pin: String, onError: (String) -> Unit) {
        verifyPin(pin) { ok, err ->
            if (ok) {
                _uiState.update { it.copy(isLocked = false) }
            } else if (err != null) {
                onError(err)
            }
        }
    }

    fun lockApp() {
        _uiState.update { it.copy(isLocked = true, guruMode = false, presentationMode = false) }
    }

    fun setGuruMode(enabled: Boolean) {
        _uiState.update {
            val nextSection = if (!enabled && it.section in setOf(
                    AppSection.NILAI, AppSection.SISWA, AppSection.KARTU, AppSection.PENGATURAN,
                )
            ) AppSection.HOME else it.section
            it.copy(guruMode = enabled, section = nextSection)
        }
    }

    fun changePin(oldPin: String, newPin: String, confirmPin: String, onResult: (Boolean, String) -> Unit) {
        verifyPin(oldPin) { ok, err ->
            if (!ok) {
                onResult(false, err ?: "PIN lama salah.")
                return@verifyPin
            }
            if (!newPin.matches(Regex("^\\d{6}$")) || newPin != confirmPin) {
                onResult(false, "PIN baru harus 6 digit angka dan sama.")
                return@verifyPin
            }
            viewModelScope.launch {
                repository.createOrChangePin(newPin)
                onResult(true, "PIN berhasil diubah.")
            }
        }
    }

    // ---- Navigation ----
    fun navigate(section: AppSection, resetSelection: Boolean = true) {
        _uiState.update { cur ->
            val restricted = section in setOf(
                AppSection.NILAI, AppSection.SISWA, AppSection.KARTU, AppSection.PENGATURAN,
            )
            if (restricted && !cur.guruMode) return@update cur
            cur.copy(
                section = section,
                selectedSubjectId = if (resetSelection && section in setOf(AppSection.HOME, AppSection.MATERI, AppSection.LKPD, AppSection.EVALUASI)) null else cur.selectedSubjectId,
                selectedChapterId = if (resetSelection && section in setOf(AppSection.HOME, AppSection.MATERI, AppSection.LKPD, AppSection.EVALUASI)) null else cur.selectedChapterId,
                slideIndex = 0,
                lkpdDocIndex = 0,
                lkpdPageIndex = 0,
                evalQuestionIndex = 0,
                presentationMode = false,
            )
        }
    }

    fun selectSubject(subjectId: String) {
        _uiState.update { it.copy(selectedSubjectId = subjectId, selectedChapterId = null) }
    }

    fun selectChapter(chapterId: String) {
        _uiState.update {
            it.copy(
                selectedChapterId = chapterId,
                slideIndex = 0,
                lkpdDocIndex = 0,
                lkpdPageIndex = 0,
                evalQuestionIndex = 0,
                presentationMode = false,
            )
        }
    }

    fun switchChapterTab(section: AppSection) {
        if (section !in setOf(AppSection.MATERI, AppSection.LKPD, AppSection.EVALUASI)) return
        _uiState.update {
            it.copy(
                section = section,
                slideIndex = 0,
                lkpdDocIndex = 0,
                lkpdPageIndex = 0,
                evalQuestionIndex = 0,
                presentationMode = false,
            )
        }
    }

    fun backOneLevel() {
        _uiState.update { cur ->
            when {
                cur.presentationMode -> cur.copy(presentationMode = false)
                cur.selectedChapterId != null -> cur.copy(selectedChapterId = null, slideIndex = 0, lkpdPageIndex = 0, evalQuestionIndex = 0)
                cur.selectedSubjectId != null -> cur.copy(selectedSubjectId = null)
                cur.section != AppSection.HOME -> cur.copy(section = AppSection.HOME)
                else -> cur
            }
        }
    }

    fun setSlideIndex(idx: Int) {
        val count = _uiState.value.selectedContent?.slides?.size ?: 0
        if (count == 0) return
        _uiState.update { it.copy(slideIndex = idx.coerceIn(0, count - 1)) }
    }

    fun setPresentationMode(enabled: Boolean) {
        _uiState.update { it.copy(presentationMode = enabled) }
    }

    fun setLkpdDocIndex(idx: Int) {
        val count = _uiState.value.selectedContent?.lkpds?.size ?: 0
        if (count == 0) return
        _uiState.update { it.copy(lkpdDocIndex = idx.coerceIn(0, count - 1), lkpdPageIndex = 0) }
    }

    fun setLkpdPageIndex(idx: Int) {
        _uiState.update { it.copy(lkpdPageIndex = idx.coerceAtLeast(0)) }
    }

    fun setEvalQuestionIndex(idx: Int) {
        val count = _uiState.value.selectedContent?.eval?.soal?.size ?: 0
        if (count == 0) return
        _uiState.update { it.copy(evalQuestionIndex = idx.coerceIn(0, count - 1)) }
    }

    // ---- Subject & Chapter Management ----
    fun addSubject(name: String, icon: String = "📘") {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val next = _uiState.value.subjects + Subject(newUid("s"), clean, icon, emptyList())
            repository.saveSubjects(next)
            emitToast("Mata pelajaran ditambahkan")
        }
    }

    fun renameSubject(subjectId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val next = _uiState.value.subjects.map {
                if (it.id == subjectId) it.copy(name = clean) else it
            }
            repository.saveSubjects(next)
            emitToast("Nama mapel diperbarui")
        }
    }

    fun deleteSubject(subjectId: String) {
        viewModelScope.launch {
            val subj = _uiState.value.subjects.firstOrNull { it.id == subjectId } ?: return@launch
            subj.chapters.forEach { repository.deleteChapterContent(chapterKey(subj.id, it.id)) }
            repository.saveSubjects(_uiState.value.subjects.filterNot { it.id == subjectId })
            if (_uiState.value.selectedSubjectId == subjectId) {
                _uiState.update { it.copy(selectedSubjectId = null, selectedChapterId = null) }
            }
            emitToast("Mata pelajaran dihapus")
        }
    }

    fun addChapter(subjectId: String, title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val next = _uiState.value.subjects.map { s ->
                if (s.id == subjectId) s.copy(chapters = s.chapters + ChapterMeta(newUid("b"), clean)) else s
            }
            repository.saveSubjects(next)
            emitToast("Bab baru ditambahkan")
        }
    }

    fun renameChapter(subjectId: String, chapterId: String, newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val next = _uiState.value.subjects.map { s ->
                if (s.id == subjectId) {
                    s.copy(chapters = s.chapters.map { c -> if (c.id == chapterId) c.copy(title = clean) else c })
                } else s
            }
            repository.saveSubjects(next)
            emitToast("Judul bab diperbarui")
        }
    }

    fun moveChapter(subjectId: String, index: Int, delta: Int) {
        viewModelScope.launch {
            val next = _uiState.value.subjects.map { s ->
                if (s.id != subjectId) return@map s
                val j = index + delta
                if (j !in s.chapters.indices) return@map s
                val list = s.chapters.toMutableList()
                val tmp = list[index]
                list[index] = list[j]
                list[j] = tmp
                s.copy(chapters = list)
            }
            repository.saveSubjects(next)
        }
    }

    fun deleteChapter(subjectId: String, chapterId: String) {
        viewModelScope.launch {
            repository.deleteChapterContent(chapterKey(subjectId, chapterId))
            val next = _uiState.value.subjects.map { s ->
                if (s.id == subjectId) s.copy(chapters = s.chapters.filterNot { it.id == chapterId }) else s
            }
            repository.saveSubjects(next)
            if (_uiState.value.selectedChapterId == chapterId) {
                _uiState.update { it.copy(selectedChapterId = null) }
            }
            emitToast("Bab dihapus")
        }
    }

    // ---- Content Editors ----
    fun saveSlides(key: String, slides: List<SlideItem>) {
        viewModelScope.launch {
            val base = _uiState.value.contents[key] ?: ChapterContent()
            repository.saveChapterContent(key, base.copy(slides = slides))
            emitToast("Materi tersimpan di perangkat ini")
        }
    }

    fun restoreDefaultChapter(key: String) {
        viewModelScope.launch {
            repository.restoreDefaultChapterContent(key)
            _uiState.update { it.copy(slideIndex = 0) }
            emitToast("Materi asli dikembalikan")
        }
    }

    fun saveLkpds(key: String, lkpds: List<LkpdDoc>) {
        viewModelScope.launch {
            val base = _uiState.value.contents[key] ?: ChapterContent()
            repository.saveChapterContent(key, base.copy(lkpds = lkpds))
            emitToast("LKPD tersimpan")
        }
    }

    fun saveEval(key: String, eval: EvalConfig) {
        viewModelScope.launch {
            val base = _uiState.value.contents[key] ?: ChapterContent()
            repository.saveChapterContent(key, base.copy(eval = eval))
            repository.clearEvalAttempt(key)
            _uiState.update { it.copy(evalQuestionIndex = 0) }
            emitToast("Evaluasi tersimpan (jawaban lama dikosongkan)")
        }
    }

    // ---- LKPD Answers ----
    fun lkpdAnswerKey(chapterKey: String, docId: String): String =
        if (docId == "asli") chapterKey else "$chapterKey:$docId"

    fun updateLkpdField(chapterKey: String, docId: String, fieldId: String, value: String) {
        val ansKey = lkpdAnswerKey(chapterKey, docId)
        val cur = _uiState.value.lkpdAnswers[ansKey].orEmpty().toMutableMap()
        cur[fieldId] = value
        // Auto-fill kelas when student name matches
        if (fieldId == "nama") {
            val matched = _uiState.value.students.firstOrNull {
                it.nama.equals(value.trim(), ignoreCase = true)
            }
            if (matched != null) {
                cur["kelas"] = matched.kelas
            }
        }
        viewModelScope.launch { repository.saveLkpdAnswer(ansKey, cur) }
    }

    fun clearLkpdForNextStudent(chapterKey: String, docId: String) {
        val ansKey = lkpdAnswerKey(chapterKey, docId)
        viewModelScope.launch {
            repository.clearLkpdAnswer(ansKey)
            _uiState.update { it.copy(lkpdPageIndex = 0) }
            emitToast("LKPD dikosongkan untuk siswa berikutnya")
        }
    }

    // ---- Evaluation Attempts ----
    fun startEval(chapterKey: String, studentName: String) {
        val clean = studentName.trim()
        if (clean.isEmpty()) {
            emitToast("Isi nama siswa dulu")
            return
        }
        val evalCfg = _uiState.value.contents[chapterKey]?.eval ?: return
        val endMillis = if (evalCfg.menit > 0) System.currentTimeMillis() + evalCfg.menit * 60_000L else 0L
        val attempt = EvalAttempt(
            nama = clean,
            started = true,
            done = false,
            endMillis = endMillis,
            answers = emptyMap(),
            teacherScores = emptyMap(),
        )
        viewModelScope.launch {
            repository.saveEvalAttempt(chapterKey, attempt)
            _uiState.update { it.copy(evalQuestionIndex = 0) }
        }
    }

    fun setEvalAnswer(chapterKey: String, qIndex: Int, value: String) {
        val cur = _uiState.value.evalAttempts[chapterKey] ?: return
        val nextAns = cur.answers.toMutableMap().apply { put(qIndex.toString(), value) }
        viewModelScope.launch { repository.saveEvalAttempt(chapterKey, cur.copy(answers = nextAns)) }
    }

    fun finishEval(chapterKey: String) {
        val cur = _uiState.value.evalAttempts[chapterKey] ?: return
        val tgl = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.forLanguageTag("id-ID"))
            .format(java.util.Date())
        val finished = cur.copy(done = true, tgl = tgl)
        viewModelScope.launch {
            repository.saveEvalAttempt(chapterKey, finished)
            autoSyncScoreIfPossible(chapterKey, finished)
        }
    }

    fun setTeacherEssayScore(chapterKey: String, qIndex: Int, score: Int?) {
        val cur = _uiState.value.evalAttempts[chapterKey] ?: return
        val nextScores = cur.teacherScores.toMutableMap()
        if (score == null) nextScores.remove(qIndex.toString()) else nextScores[qIndex.toString()] = score
        val updated = cur.copy(teacherScores = nextScores)
        viewModelScope.launch { repository.saveEvalAttempt(chapterKey, updated) }
    }

    fun sendEvalScoreToGrades(chapterKey: String) {
        val st = _uiState.value
        val attempt = st.evalAttempts[chapterKey] ?: return
        val questions = st.contents[chapterKey]?.eval?.soal ?: return
        val student = st.students.firstOrNull { it.nama.equals(attempt.nama.trim(), ignoreCase = true) }
        if (student == null) {
            emitToast("Nama siswa belum ada di Data Siswa")
            return
        }
        val summary = computeScore(attempt, questions)
        if (!summary.allGraded) {
            emitToast("Nilai semua soal uraian terlebih dahulu")
            return
        }
        val parts = chapterKey.split("-", limit = 2)
        if (parts.size != 2) return
        viewModelScope.launch {
            repository.setGrade(student.id, parts[0], parts[1], summary.percent.toFloat())
            emitToast("Nilai ${summary.percent} dikirim ke Nilai Harian")
        }
    }

    private suspend fun autoSyncScoreIfPossible(chapterKey: String, attempt: EvalAttempt) {
        val st = _uiState.value
        val questions = st.contents[chapterKey]?.eval?.soal ?: return
        val student = st.students.firstOrNull { it.nama.equals(attempt.nama.trim(), ignoreCase = true) } ?: return
        val summary = computeScore(attempt, questions)
        if (!summary.allGraded) return
        val parts = chapterKey.split("-", limit = 2)
        if (parts.size != 2) return
        if (st.gradeFor(student.id, parts[0], parts[1]) == null) {
            repository.setGrade(student.id, parts[0], parts[1], summary.percent.toFloat())
        }
    }

    fun resetEval(chapterKey: String) {
        viewModelScope.launch {
            repository.clearEvalAttempt(chapterKey)
            _uiState.update { it.copy(evalQuestionIndex = 0) }
        }
    }

    // ---- Students & Grades ----
    fun addStudent(nama: String, kelas: String = "III", absen: Int = _uiState.value.students.size + 1) {
        val clean = nama.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.upsertStudent(Student(newUid("st"), clean, kelas.ifBlank { "III" }, absen))
            emitToast("Siswa ditambahkan")
        }
    }

    fun updateStudent(student: Student) {
        viewModelScope.launch { repository.upsertStudent(student) }
    }

    fun removeStudent(studentId: String) {
        viewModelScope.launch {
            repository.deleteStudent(studentId)
            emitToast("Siswa dihapus")
        }
    }

    fun setStudentPhotoFromUri(student: Student, uri: Uri) {
        viewModelScope.launch {
            val path = repository.copyImageToAppStorage(uri)
            if (path != null) {
                repository.upsertStudent(student.copy(fotoPath = path))
                emitToast("Foto siswa tersimpan")
            } else {
                emitToast("Foto tidak bisa dibaca")
            }
        }
    }

    fun clearStudentPhoto(student: Student) {
        viewModelScope.launch {
            repository.upsertStudent(student.copy(fotoPath = ""))
            emitToast("Foto dihapus")
        }
    }

    suspend fun copyPickedImage(uri: Uri): String? = repository.copyImageToAppStorage(uri)

    fun setGrade(studentId: String, subjectId: String, chapterId: String, score: Float?) {
        viewModelScope.launch { repository.setGrade(studentId, subjectId, chapterId, score) }
    }

    fun selectCardStudent(studentId: String) {
        _uiState.update { it.copy(selectedCardStudentId = studentId) }
    }

    // ---- Settings & Backup ----
    fun saveSettings(settings: AppSettings) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            emitToast("Identitas sekolah tersimpan")
        }
    }

    fun clearAllAnswers() {
        viewModelScope.launch {
            repository.clearAllAnswers()
            emitToast("Semua jawaban dihapus")
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllDataKeepPin()
            _uiState.update {
                it.copy(
                    section = AppSection.HOME,
                    selectedSubjectId = null,
                    selectedChapterId = null,
                )
            }
            emitToast("Seluruh data direset (PIN tetap)")
        }
    }

    suspend fun savePrintConfig(isLkpd: Boolean, config: PrintConfig) =
        repository.savePrintConfig(isLkpd, config)

    suspend fun getPrintConfig(isLkpd: Boolean): PrintConfig =
        repository.getPrintConfig(isLkpd)

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val ok = repository.importBackupJson(json)
            emitToast(if (ok) "Data berhasil dipulihkan" else "File backup tidak valid")
        }
    }

    fun exportStudentsCsvText(): String {
        val sb = StringBuilder("\uFEFF")
        sb.appendLine("\"Nama\";\"Kelas\";\"Absen\"")
        _uiState.value.students.forEach { s ->
            val safeName = csvSafe(s.nama)
            val safeKelas = csvSafe(s.kelas)
            sb.appendLine("\"$safeName\";\"$safeKelas\";\"${s.absen}\"")
        }
        return sb.toString()
    }

    fun exportGradesCsvText(subject: Subject): String {
        val st = _uiState.value
        val sb = StringBuilder("\uFEFF")
        val header = buildList {
            add("Nama")
            add("Kelas")
            subject.chapters.forEachIndexed { idx, _ -> add("Bab ${idx + 1}") }
            add("Rata-rata")
        }
        sb.appendLine(header.joinToString(";") { "\"${csvSafe(it)}\"" })
        st.students.forEach { s ->
            val row = buildList {
                add(s.nama)
                add(s.kelas)
                subject.chapters.forEach { c ->
                    val g = st.gradeFor(s.id, subject.id, c.id)
                    add(g?.let { formatScore(it) } ?: "-")
                }
                val avg = st.averageFor(s.id, subject.id, subject.chapters.map { it.id })
                add(avg?.let { formatScore(it) } ?: "-")
            }
            sb.appendLine(row.joinToString(";") { "\"${csvSafe(it)}\"" })
        }
        return sb.toString()
    }

    fun importStudentsCsv(text: String) {
        viewModelScope.launch {
            val count = repository.importStudentsCsv(text, _uiState.value.students)
            emitToast("$count siswa berhasil diimpor")
        }
    }

    private fun csvSafe(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return if (escaped.isNotEmpty() && escaped[0] in listOf('=', '+', '-', '@')) "'$escaped" else escaped
    }
}

fun formatScore(score: Float?): String {
    if (score == null) return "-"
    val rounded = Math.round(score * 100f) / 100f
    return if (rounded == rounded.toInt().toFloat()) rounded.toInt().toString()
    else rounded.toString().replace('.', ',')
}

private data class Tuple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
private data class Tuple5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)
