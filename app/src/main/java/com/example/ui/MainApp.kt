package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EvalConfig
import com.example.data.model.LkpdDoc
import com.example.data.model.newUid
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.GuruPinDialog
import com.example.ui.screens.ChapterPickerScreen
import com.example.ui.screens.EvalEditorDialog
import com.example.ui.screens.EvaluationScreen
import com.example.ui.screens.GradesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LkpdEditorDialog
import com.example.ui.screens.LkpdScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SlideEditorDialog
import com.example.ui.screens.SlideViewerScreen
import com.example.ui.screens.StudentCardsScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.SubjectPickerScreen
import com.example.ui.theme.AppTheme
import com.example.viewmodel.AppSection
import com.example.viewmodel.MainUiState
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showGuruPinDialog by remember { mutableStateOf(false) }
    var showResetAnswersConfirm by remember { mutableStateOf(false) }
    var showSlideEditor by remember { mutableStateOf(false) }
    var editingLkpdDoc by remember { mutableStateOf<LkpdDoc?>(null) }
    var showLkpdEditor by remember { mutableStateOf(false) }
    var showEvalEditor by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toast.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (state.isLocked) {
        PinLockScreen(
            settings = state.settings,
            hasPin = state.hasPin,
            onCreatePin = viewModel::createInitialPin,
            onUnlock = viewModel::unlockWithPin,
        )
        return
    }

    // Back handler for secondary screens / nested navigation
    val canGoBack = state.presentationMode ||
        state.selectedChapterId != null ||
        state.selectedSubjectId != null ||
        state.section != AppSection.HOME
    BackHandler(enabled = canGoBack) {
        viewModel.backOneLevel()
    }

    val toggleGuru = {
        if (state.guruMode) {
            viewModel.setGuruMode(false)
            viewModel.emitToast("Mode Guru dinonaktifkan")
        } else {
            showGuruPinDialog = true
        }
    }

    if (state.presentationMode) {
        val slides = state.selectedContent?.slides.orEmpty()
        if (slides.isNotEmpty()) {
            SlideViewerScreen(
                state = state,
                onBackToChapters = { viewModel.setPresentationMode(false) },
                onSwitchTab = viewModel::switchChapterTab,
                onSlideChanged = viewModel::setSlideIndex,
                onTogglePresentation = viewModel::setPresentationMode,
                onOpenEditor = { showSlideEditor = true },
                onRestoreDefault = { state.selectedChapterKey?.let(viewModel::restoreDefaultChapter) },
            )
            return
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 820.dp

        val mainContent: @Composable () -> Unit = {
            MainContentArea(
                state = state,
                viewModel = viewModel,
                onOpenSlideEditor = { showSlideEditor = true },
                onOpenLkpdEditor = { doc ->
                    editingLkpdDoc = doc ?: LkpdDoc(id = newUid("doc"), judul = "LKPD Baru")
                    showLkpdEditor = true
                },
                onOpenEvalEditor = { showEvalEditor = true },
            )
        }

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                SidebarContent(
                    state = state,
                    modifier = Modifier
                        .width(264.dp)
                        .fillMaxHeight(),
                    onNavigate = { viewModel.navigate(it) },
                    onToggleGuru = toggleGuru,
                    onLock = viewModel::lockApp,
                    onResetAnswers = { showResetAnswersConfirm = true },
                )
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    modifier = Modifier.weight(1f),
                ) { inner ->
                    Box(modifier = Modifier.fillMaxSize().padding(inner)) {
                        mainContent()
                    }
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = AppTheme.colors.sidebar,
                        drawerContentColor = AppTheme.colors.sidebarText,
                        modifier = Modifier.width(288.dp),
                    ) {
                        SidebarContent(
                            state = state,
                            modifier = Modifier.fillMaxSize(),
                            onNavigate = {
                                viewModel.navigate(it)
                                scope.launch { drawerState.close() }
                            },
                            onToggleGuru = {
                                scope.launch { drawerState.close() }
                                toggleGuru()
                            },
                            onLock = {
                                scope.launch { drawerState.close() }
                                viewModel.lockApp()
                            },
                            onResetAnswers = {
                                scope.launch { drawerState.close() }
                                showResetAnswersConfirm = true
                            },
                        )
                    }
                },
            ) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = state.settings.judul,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = state.settings.sekolah + if (state.guruMode) " · MODE GURU" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.guruMode) AppTheme.colors.accent else AppTheme.colors.sidebarText.copy(alpha = 0.8f),
                                        maxLines = 1,
                                    )
                                }
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_drawer_btn"),
                                ) {
                                    Icon(Icons.Default.Menu, contentDescription = "Buka menu")
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = toggleGuru,
                                    modifier = Modifier.testTag("topbar_guru_toggle"),
                                ) {
                                    Icon(
                                        if (state.guruMode) Icons.Default.LockOpen else Icons.Default.EditNote,
                                        contentDescription = if (state.guruMode) "Mode Guru aktif" else "Masuk Mode Guru",
                                        tint = if (state.guruMode) AppTheme.colors.accent else AppTheme.colors.sidebarText,
                                    )
                                }
                                IconButton(
                                    onClick = viewModel::lockApp,
                                    modifier = Modifier.testTag("topbar_lock_btn"),
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = "Kunci aplikasi")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = AppTheme.colors.sidebar,
                                titleContentColor = AppTheme.colors.sidebarText,
                                navigationIconContentColor = AppTheme.colors.sidebarText,
                                actionIconContentColor = AppTheme.colors.sidebarText,
                            ),
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp,
                        ) {
                            val navItems = listOf(
                                Triple(AppSection.HOME, "Beranda", Icons.Default.Home),
                                Triple(AppSection.MATERI, "Materi", Icons.AutoMirrored.Filled.MenuBook),
                                Triple(AppSection.LKPD, "LKPD", Icons.Default.EditNote),
                                Triple(AppSection.EVALUASI, "Evaluasi", Icons.Default.Quiz),
                            )
                            navItems.forEach { (sec, label, icon) ->
                                NavigationBarItem(
                                    selected = state.section == sec,
                                    onClick = { viewModel.navigate(sec) },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("bottom_nav_${sec.name.lowercase()}"),
                                )
                            }
                        }
                    },
                ) { inner ->
                    Box(modifier = Modifier.fillMaxSize().padding(inner)) {
                        mainContent()
                    }
                }
            }
        }
    }

    if (showGuruPinDialog) {
        GuruPinDialog(
            onVerify = viewModel::verifyPin,
            onSuccess = {
                showGuruPinDialog = false
                viewModel.setGuruMode(true)
                viewModel.emitToast("Mode Guru aktif")
            },
            onDismiss = { showGuruPinDialog = false },
        )
    }

    if (showResetAnswersConfirm) {
        ConfirmDialog(
            title = "Reset Semua Jawaban",
            message = "Hapus semua jawaban LKPD dan hasil evaluasi di perangkat ini?",
            confirmLabel = "Ya, hapus",
            onConfirm = {
                viewModel.clearAllAnswers()
                showResetAnswersConfirm = false
            },
            onDismiss = { showResetAnswersConfirm = false },
        )
    }

    if (showSlideEditor) {
        val key = state.selectedChapterKey
        if (key != null) {
            SlideEditorDialog(
                initialSlides = state.selectedContent?.slides.orEmpty(),
                initialIndex = state.slideIndex,
                onPickImage = viewModel::copyPickedImage,
                onSave = { updated ->
                    viewModel.saveSlides(key, updated)
                    showSlideEditor = false
                },
                onDismiss = { showSlideEditor = false },
            )
        }
    }

    if (showLkpdEditor) {
        val key = state.selectedChapterKey
        val editing = editingLkpdDoc
        if (key != null && editing != null) {
            LkpdEditorDialog(
                initialDoc = editing,
                onPickImage = viewModel::copyPickedImage,
                onSave = { saved ->
                    val existing = state.selectedContent?.lkpds.orEmpty().toMutableList()
                    val idx = existing.indexOfFirst { it.id == saved.id }
                    if (idx >= 0) existing[idx] = saved else existing.add(saved)
                    viewModel.saveLkpds(key, existing)
                    viewModel.setLkpdDocIndex(if (idx >= 0) idx else existing.lastIndex)
                    showLkpdEditor = false
                },
                onDismiss = { showLkpdEditor = false },
            )
        }
    }

    if (showEvalEditor) {
        val key = state.selectedChapterKey
        if (key != null) {
            EvalEditorDialog(
                initialEval = state.selectedContent?.eval ?: EvalConfig(),
                onPickImage = viewModel::copyPickedImage,
                onSave = { updated ->
                    viewModel.saveEval(key, updated)
                    showEvalEditor = false
                },
                onDismiss = { showEvalEditor = false },
            )
        }
    }
}

@Composable
private fun SidebarContent(
    state: MainUiState,
    modifier: Modifier = Modifier,
    onNavigate: (AppSection) -> Unit,
    onToggleGuru: () -> Unit,
    onLock: () -> Unit,
    onResetAnswers: () -> Unit,
) {
    Column(
        modifier = modifier
            .background(AppTheme.colors.sidebar)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = state.settings.judul,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = AppTheme.colors.sidebarText,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Text(
            text = "${state.settings.sekolah}\nTA ${state.settings.ta}",
            style = MaterialTheme.typography.bodySmall,
            color = AppTheme.colors.sidebarText.copy(alpha = 0.78f),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
        Spacer(Modifier.height(8.dp))

        SidebarItem(Icons.Default.Home, "Beranda", state.section == AppSection.HOME) { onNavigate(AppSection.HOME) }
        SidebarItem(Icons.AutoMirrored.Filled.MenuBook, "Materi Pembelajaran", state.section == AppSection.MATERI) { onNavigate(AppSection.MATERI) }
        SidebarItem(Icons.Default.EditNote, "LKPD", state.section == AppSection.LKPD) { onNavigate(AppSection.LKPD) }
        SidebarItem(Icons.Default.Quiz, "Evaluasi", state.section == AppSection.EVALUASI) { onNavigate(AppSection.EVALUASI) }

        if (state.guruMode) {
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(vertical = 6.dp))
            SidebarItem(Icons.Default.BarChart, "Nilai Harian Siswa", state.section == AppSection.NILAI) { onNavigate(AppSection.NILAI) }
            SidebarItem(Icons.Default.People, "Data Siswa", state.section == AppSection.SISWA) { onNavigate(AppSection.SISWA) }
            SidebarItem(Icons.Default.Badge, "Kartu Identitas Siswa", state.section == AppSection.KARTU) { onNavigate(AppSection.KARTU) }
            SidebarItem(Icons.Default.Settings, "Pengaturan", state.section == AppSection.PENGATURAN) { onNavigate(AppSection.PENGATURAN) }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(vertical = 6.dp))
        SidebarItem(
            icon = if (state.guruMode) Icons.Default.LockOpen else Icons.Default.EditNote,
            label = if (state.guruMode) "Mode Guru: Aktif" else "Mode Guru / Edit Konten",
            selected = state.guruMode,
            onClick = onToggleGuru,
        )
        SidebarItem(Icons.Default.Lock, "Kunci Aplikasi", false, onLock)
        SidebarItem(Icons.Default.DeleteSweep, "Reset Jawaban", false, onResetAnswers)

        Spacer(Modifier.height(16.dp))
        Text(
            text = "Jawaban dan nilai tersimpan lokal di perangkat ini saja, tidak dikirim ke server.",
            style = MaterialTheme.typography.labelSmall,
            color = AppTheme.colors.sidebarText.copy(alpha = 0.65f),
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun SidebarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (selected) Color.White.copy(alpha = 0.16f) else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(AppTheme.colors.accent),
            )
            Spacer(Modifier.width(8.dp))
        }
        Icon(icon, contentDescription = null, tint = AppTheme.colors.sidebarText, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = AppTheme.colors.sidebarText,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
        )
    }
}

@Composable
private fun MainContentArea(
    state: MainUiState,
    viewModel: MainViewModel,
    onOpenSlideEditor: () -> Unit,
    onOpenLkpdEditor: (LkpdDoc?) -> Unit,
    onOpenEvalEditor: () -> Unit,
) {
    when (state.section) {
        AppSection.HOME -> HomeScreen(
            state = state,
            onOpenSection = { viewModel.navigate(it) },
            onOpenSubject = { subj ->
                viewModel.navigate(AppSection.MATERI)
                viewModel.selectSubject(subj.id)
            },
        )

        AppSection.NILAI -> GradesScreen(
            state = state,
            onSetGrade = viewModel::setGrade,
            onAddChapter = viewModel::addChapter,
            exportGradesCsv = viewModel::exportGradesCsvText,
            onToast = viewModel::emitToast,
        )

        AppSection.SISWA -> StudentsScreen(
            state = state,
            onAddStudent = viewModel::addStudent,
            onUpdateStudent = viewModel::updateStudent,
            onDeleteStudent = viewModel::removeStudent,
            onPickPhoto = viewModel::setStudentPhotoFromUri,
            onClearPhoto = viewModel::clearStudentPhoto,
            onOpenCard = { sid ->
                viewModel.selectCardStudent(sid)
                viewModel.navigate(AppSection.KARTU)
            },
            exportCsvText = viewModel::exportStudentsCsvText,
            onImportCsv = viewModel::importStudentsCsv,
            onToast = viewModel::emitToast,
        )

        AppSection.KARTU -> StudentCardsScreen(
            state = state,
            onSelectStudent = viewModel::selectCardStudent,
            onOpenStudents = { viewModel.navigate(AppSection.SISWA) },
        )

        AppSection.PENGATURAN -> SettingsScreen(
            state = state,
            onSaveSettings = viewModel::saveSettings,
            onChangePin = viewModel::changePin,
            onLockApp = viewModel::lockApp,
            exportBackupJson = viewModel::exportBackupJson,
            onImportBackupJson = viewModel::importBackupJson,
            onResetAllData = viewModel::resetAllData,
            onToast = viewModel::emitToast,
        )

        AppSection.MATERI, AppSection.LKPD, AppSection.EVALUASI -> {
            val subject = state.selectedSubject
            val chapter = state.selectedChapter
            val key = state.selectedChapterKey
            when {
                subject == null -> SubjectPickerScreen(
                    state = state,
                    heading = when (state.section) {
                        AppSection.MATERI -> "Materi Pembelajaran"
                        AppSection.LKPD -> "LKPD"
                        else -> "Evaluasi Pembelajaran"
                    },
                    onSelectSubject = { viewModel.selectSubject(it.id) },
                    onAddSubject = viewModel::addSubject,
                    onRenameSubject = viewModel::renameSubject,
                    onDeleteSubject = viewModel::deleteSubject,
                )

                chapter == null || key == null -> ChapterPickerScreen(
                    state = state,
                    subject = subject,
                    onBackToSubjects = { viewModel.navigate(state.section, resetSelection = true) },
                    onSelectChapter = viewModel::selectChapter,
                    onAddChapter = { viewModel.addChapter(subject.id, it) },
                    onRenameChapter = { cid, title -> viewModel.renameChapter(subject.id, cid, title) },
                    onMoveChapter = { idx, delta -> viewModel.moveChapter(subject.id, idx, delta) },
                    onDeleteChapter = { cid -> viewModel.deleteChapter(subject.id, cid) },
                )

                state.section == AppSection.MATERI -> SlideViewerScreen(
                    state = state,
                    onBackToChapters = { viewModel.selectSubject(subject.id) },
                    onSwitchTab = viewModel::switchChapterTab,
                    onSlideChanged = viewModel::setSlideIndex,
                    onTogglePresentation = viewModel::setPresentationMode,
                    onOpenEditor = onOpenSlideEditor,
                    onRestoreDefault = { viewModel.restoreDefaultChapter(key) },
                )

                state.section == AppSection.LKPD -> LkpdScreen(
                    state = state,
                    answerKeyFor = viewModel::lkpdAnswerKey,
                    onBackToChapters = { viewModel.selectSubject(subject.id) },
                    onSwitchTab = viewModel::switchChapterTab,
                    onSelectDoc = viewModel::setLkpdDocIndex,
                    onPageChange = viewModel::setLkpdPageIndex,
                    onFieldChange = { docId, fieldId, v -> viewModel.updateLkpdField(key, docId, fieldId, v) },
                    onClearForNext = { docId -> viewModel.clearLkpdForNextStudent(key, docId) },
                    onDuplicateDoc = { doc ->
                        val next = state.selectedContent?.lkpds.orEmpty() + doc.copy(id = newUid("doc"), judul = "${doc.judul} (salinan)")
                        viewModel.saveLkpds(key, next)
                        viewModel.setLkpdDocIndex(next.lastIndex)
                    },
                    onDeleteDoc = { idx ->
                        val next = state.selectedContent?.lkpds.orEmpty().toMutableList().apply {
                            if (idx in indices) removeAt(idx)
                        }
                        viewModel.saveLkpds(key, next)
                        viewModel.setLkpdDocIndex((idx - 1).coerceAtLeast(0))
                    },
                    onOpenEditor = onOpenLkpdEditor,
                    onToast = viewModel::emitToast,
                    loadPrintConfig = { viewModel.getPrintConfig(true) },
                    savePrintConfig = { viewModel.savePrintConfig(true, it) },
                )

                else -> EvaluationScreen(
                    state = state,
                    onBackToChapters = { viewModel.selectSubject(subject.id) },
                    onSwitchTab = viewModel::switchChapterTab,
                    onStart = { name -> viewModel.startEval(key, name) },
                    onSetAnswer = { qi, v -> viewModel.setEvalAnswer(key, qi, v) },
                    onSelectQuestion = viewModel::setEvalQuestionIndex,
                    onFinish = { viewModel.finishEval(key) },
                    onSetTeacherScore = { qi, sc -> viewModel.setTeacherEssayScore(key, qi, sc) },
                    onSendScoreToGrades = { viewModel.sendEvalScoreToGrades(key) },
                    onReset = { viewModel.resetEval(key) },
                    onOpenEditor = onOpenEvalEditor,
                    loadPrintConfig = { viewModel.getPrintConfig(false) },
                    savePrintConfig = { viewModel.savePrintConfig(false, it) },
                )
            }
        }
    }
}
