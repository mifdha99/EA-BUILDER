package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiConnectionStatus
import com.example.data.ai.JarvisAiRepository
import com.example.data.local.AppDatabase
import com.example.data.local.AppSettings
import com.example.data.local.EaProjectEntity
import com.example.data.local.EaProjectRepository
import com.example.data.local.EaRevisionEntity
import com.example.data.local.SettingsDataStore
import com.example.domain.engine.DeterministicMql5Generator
import com.example.domain.engine.Mql5StaticAnalyzer
import com.example.domain.engine.StaticAuditResult
import com.example.domain.model.StrategyBlueprint
import com.example.utils.Mq5FileExporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data class Loading(val statusMessage: String) : AiTaskState
    data class Streaming(val partialCode: String) : AiTaskState
    data class Success(val message: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

data class JarvisUiState(
    val activeProjectId: Long? = null,
    val naturalLanguagePrompt: String = "",
    val advancedInstructions: String = "",
    val blueprint: StrategyBlueprint = StrategyBlueprint(),
    val blueprintApproved: Boolean = false,
    val hasAnalyzedBlueprint: Boolean = false,
    val sourceCode: String = DeterministicMql5Generator.generate(StrategyBlueprint()),
    val undoStack: List<String> = emptyList(),
    val redoStack: List<String> = emptyList(),
    val staticAudit: StaticAuditResult = Mql5StaticAnalyzer.analyze(
        DeterministicMql5Generator.generate(StrategyBlueprint())
    ),
    val aiQaReport: String = "",
    val aiExplainOutput: String = "",
    val aiTaskState: AiTaskState = AiTaskState.Idle,
    val aiConnectionStatus: AiConnectionStatus = AiConnectionStatus.Checking,
    val toastMessage: String? = null
)

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = EaProjectRepository(db.eaProjectDao())
    private val settingsStore = SettingsDataStore(application)
    private val aiRepository = JarvisAiRepository()

    val settings: StateFlow<AppSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val projects: StateFlow<List<EaProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(JarvisUiState())
    val uiState: StateFlow<JarvisUiState> = _uiState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRevisions: StateFlow<List<EaRevisionEntity>> = _uiState
        .flatMapLatest { state ->
            val id = state.activeProjectId
            if (id != null && id > 0) repository.observeRevisions(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        checkAiConnection()
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun clearAiTaskState() {
        _uiState.update { it.copy(aiTaskState = AiTaskState.Idle) }
    }

    fun checkAiConnection() {
        viewModelScope.launch {
            _uiState.update { it.copy(aiConnectionStatus = AiConnectionStatus.Checking) }
            val status = aiRepository.testConnection(settings.value.selectedAiModel)
            _uiState.update { it.copy(aiConnectionStatus = status) }
        }
    }

    fun updatePrompt(prompt: String) {
        _uiState.update { it.copy(naturalLanguagePrompt = prompt) }
    }

    fun updateAdvancedInstructions(notes: String) {
        _uiState.update { it.copy(advancedInstructions = notes) }
    }

    fun updateBlueprint(blueprint: StrategyBlueprint, markApproved: Boolean = false) {
        _uiState.update {
            it.copy(
                blueprint = blueprint,
                hasAnalyzedBlueprint = true,
                blueprintApproved = markApproved
            )
        }
    }

    fun startNewEaWorkspace() {
        val fresh = StrategyBlueprint()
        val code = DeterministicMql5Generator.generate(fresh)
        _uiState.update {
            JarvisUiState(
                activeProjectId = null,
                blueprint = fresh,
                sourceCode = code,
                staticAudit = Mql5StaticAnalyzer.analyze(code),
                aiConnectionStatus = it.aiConnectionStatus
            )
        }
    }

    fun analyzeStrategyWithAi() {
        val prompt = _uiState.value.naturalLanguagePrompt.trim()
        if (prompt.isBlank()) {
            showToast("Masukkan instruksi strategi terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    aiTaskState = AiTaskState.Loading("Menganalisis strategi (7-Stage Blueprint & Risk Audit)..."),
                    blueprintApproved = false
                )
            }
            val result = aiRepository.analyzeStrategyToBlueprint(
                userPrompt = prompt,
                modelName = settings.value.selectedAiModel,
                language = settings.value.language
            )
            result.onSuccess { bp ->
                _uiState.update {
                    it.copy(
                        blueprint = bp,
                        hasAnalyzedBlueprint = true,
                        blueprintApproved = false,
                        aiTaskState = AiTaskState.Success("Blueprint strategi siap! Silakan tinjau & setujui sebelum generate MQL5.")
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        aiTaskState = AiTaskState.Error(err.localizedMessage ?: "Gagal menganalisis strategi.")
                    )
                }
            }
        }
    }

    fun approveBlueprintAndGenerateMql5(useAiStreaming: Boolean = true, strategyMode: String = "AI_DESIGNER") {
        val bp = _uiState.value.blueprint
        _uiState.update { it.copy(blueprintApproved = true) }

        if (!useAiStreaming) {
            val code = DeterministicMql5Generator.generate(bp)
            val audit = Mql5StaticAnalyzer.analyze(code)
            _uiState.update {
                it.copy(
                    sourceCode = code,
                    staticAudit = audit,
                    aiTaskState = AiTaskState.Success("Kode MQL5 deterministik berhasil dibuat & divalidasi secara statis.")
                )
            }
            saveCurrentProjectInternal(strategyMode, "Generated via Deterministic MQL5 Engine")
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(aiTaskState = AiTaskState.Loading("Multi-Agent MQL5 Programmer sedang menulis kode..."))
            }
            try {
                var latestCode = ""
                aiRepository.generateMql5FromBlueprintStream(
                    blueprint = bp,
                    extraInstructions = _uiState.value.advancedInstructions,
                    modelName = settings.value.selectedAiModel
                ).collect { partial ->
                    latestCode = partial
                    _uiState.update {
                        it.copy(
                            sourceCode = partial,
                            aiTaskState = AiTaskState.Streaming(partial)
                        )
                    }
                }
                if (latestCode.isBlank()) {
                    latestCode = aiRepository.generateDeterministicFallback(bp)
                }
                val audit = Mql5StaticAnalyzer.analyze(latestCode)
                _uiState.update {
                    it.copy(
                        sourceCode = latestCode,
                        staticAudit = audit,
                        aiTaskState = AiTaskState.Success("EA MQL5 selesai dibuat! ${audit.compilationStatus}")
                    )
                }
                saveCurrentProjectInternal(strategyMode, "AI Multi-Agent Generated v1")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val fallback = aiRepository.generateDeterministicFallback(bp)
                val audit = Mql5StaticAnalyzer.analyze(fallback)
                _uiState.update {
                    it.copy(
                        sourceCode = fallback,
                        staticAudit = audit,
                        aiTaskState = AiTaskState.Error(
                            "AI error (${e.localizedMessage}). Kode fallback deterministik tetap dihasilkan & siap diekspor."
                        )
                    )
                }
            }
        }
    }

    fun updateSourceCodeManual(newCode: String) {
        val prev = _uiState.value.sourceCode
        if (prev == newCode) return
        _uiState.update { state ->
            val newUndo = (state.undoStack + prev).takeLast(30)
            state.copy(
                sourceCode = newCode,
                undoStack = newUndo,
                redoStack = emptyList(),
                staticAudit = Mql5StaticAnalyzer.analyze(newCode)
            )
        }
    }

    fun undoCodeEdit() {
        _uiState.update { state ->
            val last = state.undoStack.lastOrNull() ?: return@update state
            state.copy(
                sourceCode = last,
                undoStack = state.undoStack.dropLast(1),
                redoStack = state.redoStack + state.sourceCode,
                staticAudit = Mql5StaticAnalyzer.analyze(last)
            )
        }
    }

    fun redoCodeEdit() {
        _uiState.update { state ->
            val next = state.redoStack.lastOrNull() ?: return@update state
            state.copy(
                sourceCode = next,
                undoStack = state.undoStack + state.sourceCode,
                redoStack = state.redoStack.dropLast(1),
                staticAudit = Mql5StaticAnalyzer.analyze(next)
            )
        }
    }

    fun runStaticAnalysis() {
        val audit = Mql5StaticAnalyzer.analyze(_uiState.value.sourceCode)
        _uiState.update {
            it.copy(
                staticAudit = audit,
                toastMessage = "${audit.compilationStatus} (Skor ${audit.score}/100)"
            )
        }
    }

    fun runAiCodeAction(action: String) {
        val currentCode = _uiState.value.sourceCode
        if (currentCode.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Menjalankan AI $action...")) }
            val auditText = _uiState.value.staticAudit.toMarkdownReport(_uiState.value.blueprint.eaName)
            val result = aiRepository.aiCodeAction(
                action = action,
                currentCode = currentCode,
                auditFindings = auditText,
                modelName = settings.value.selectedAiModel,
                language = settings.value.language
            )
            result.onSuccess { output ->
                if (action == "EXPLAIN") {
                    _uiState.update {
                        it.copy(
                            aiExplainOutput = output,
                            aiTaskState = AiTaskState.Success("Penjelasan kode AI siap.")
                        )
                    }
                } else {
                    val audit = Mql5StaticAnalyzer.analyze(output)
                    _uiState.update { state ->
                        state.copy(
                            undoStack = (state.undoStack + state.sourceCode).takeLast(30),
                            sourceCode = output,
                            staticAudit = audit,
                            aiTaskState = AiTaskState.Success("AI $action selesai diterapkan!")
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(aiTaskState = AiTaskState.Error(err.localizedMessage ?: "AI action gagal."))
                }
            }
        }
    }

    fun runMultiAgentQaAudit() {
        viewModelScope.launch {
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("7-Agent QA Council sedang mengaudit kode & risiko...")) }
            val res = aiRepository.runFullMultiAgentQa(
                blueprint = _uiState.value.blueprint,
                code = _uiState.value.sourceCode,
                modelName = settings.value.selectedAiModel,
                language = settings.value.language
            )
            res.onSuccess { report ->
                _uiState.update {
                    it.copy(
                        aiQaReport = report,
                        aiTaskState = AiTaskState.Success("Audit Multi-Agent selesai.")
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(aiTaskState = AiTaskState.Error(err.localizedMessage ?: "Audit AI gagal."))
                }
            }
        }
    }

    fun saveCurrentProject(changeNote: String = "Manual save") {
        saveCurrentProjectInternal("EDITOR", changeNote)
        showToast("Proyek & versi revisi tersimpan permanen.")
    }

    private fun saveCurrentProjectInternal(strategyMode: String, changeNote: String) {
        val state = _uiState.value
        val bp = state.blueprint
        val audit = Mql5StaticAnalyzer.analyze(state.sourceCode)
        viewModelScope.launch {
            val savedId = repository.saveProject(
                existingId = state.activeProjectId,
                eaName = bp.eaName,
                description = state.naturalLanguagePrompt.ifBlank { bp.primaryStrategy },
                instrument = bp.instrument,
                timeframe = bp.timeframe,
                strategyMode = strategyMode,
                blueprintJson = bp.toJson(),
                sourceCode = state.sourceCode,
                validationStatus = audit.compilationStatus,
                auditReport = state.aiQaReport.ifBlank { audit.toMarkdownReport(bp.eaName) },
                changeNote = changeNote
            )
            _uiState.update { it.copy(activeProjectId = savedId, staticAudit = audit) }
        }
    }

    fun openProject(project: EaProjectEntity) {
        val bp = StrategyBlueprint.fromJson(project.blueprintJson)
        val audit = Mql5StaticAnalyzer.analyze(project.sourceCode)
        _uiState.update {
            it.copy(
                activeProjectId = project.id,
                naturalLanguagePrompt = project.description,
                blueprint = bp,
                hasAnalyzedBlueprint = true,
                blueprintApproved = true,
                sourceCode = project.sourceCode,
                undoStack = emptyList(),
                redoStack = emptyList(),
                staticAudit = audit,
                aiQaReport = project.auditReport,
                toastMessage = "Membuka proyek ${project.eaName}"
            )
        }
    }

    fun duplicateProject(projectId: Long) {
        viewModelScope.launch {
            repository.duplicateProject(projectId)
            showToast("Proyek berhasil diduplikasi.")
        }
    }

    fun renameProject(projectId: Long, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.renameProject(projectId, newName)
            if (_uiState.value.activeProjectId == projectId) {
                _uiState.update {
                    it.copy(blueprint = it.blueprint.copy(eaName = newName.trim().replace(" ", "_")))
                }
            }
            showToast("Nama proyek diperbarui.")
        }
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            if (_uiState.value.activeProjectId == projectId) {
                _uiState.update { it.copy(activeProjectId = null) }
            }
            showToast("Proyek dihapus.")
        }
    }

    fun restoreRevision(revision: EaRevisionEntity) {
        val projectId = _uiState.value.activeProjectId ?: return
        viewModelScope.launch {
            repository.restoreRevision(projectId, revision)
            val bp = StrategyBlueprint.fromJson(revision.blueprintJson)
            val audit = Mql5StaticAnalyzer.analyze(revision.sourceCode)
            _uiState.update {
                it.copy(
                    blueprint = bp,
                    sourceCode = revision.sourceCode,
                    staticAudit = audit,
                    toastMessage = "Dipulihkan ke versi v${revision.versionNumber}"
                )
            }
        }
    }

    fun exportMq5ToDownloads(context: Context) {
        val state = _uiState.value
        val fileName = Mq5FileExporter.sanitizeFileName(state.blueprint.eaName, ".mq5")
        Mq5FileExporter.saveInternalBackup(context, fileName, state.sourceCode)
        val result = Mq5FileExporter.saveToDownloads(context, fileName, state.sourceCode)
        result.onSuccess { path ->
            showToast("Berhasil disimpan: $path")
        }.onFailure { err ->
            showToast("Gagal ekspor: ${err.localizedMessage}")
        }
    }

    fun exportMq5ToUri(context: Context, uri: Uri) {
        val state = _uiState.value
        val res = Mq5FileExporter.writeUtf8ToUri(context, uri, state.sourceCode)
        res.onSuccess {
            showToast("File .mq5 berhasil disimpan!")
        }.onFailure { err ->
            showToast("Gagal menyimpan file: ${err.localizedMessage}")
        }
    }

    fun shareMq5(context: Context) {
        val state = _uiState.value
        val fileName = Mq5FileExporter.sanitizeFileName(state.blueprint.eaName, ".mq5")
        Mq5FileExporter.shareFile(context, fileName, state.sourceCode, "Share MQL5 EA: $fileName")
    }

    fun shareStrategyReport(context: Context) {
        val state = _uiState.value
        val fileName = Mq5FileExporter.sanitizeFileName("${state.blueprint.eaName}_STRATEGY_REPORT", ".md")
        Mq5FileExporter.shareFile(context, fileName, state.blueprint.toMarkdownReport(), "Strategy Report: ${state.blueprint.eaName}")
    }

    fun shareAuditReport(context: Context) {
        val state = _uiState.value
        val fileName = Mq5FileExporter.sanitizeFileName("${state.blueprint.eaName}_AUDIT_REPORT", ".md")
        val content = state.aiQaReport.ifBlank { state.staticAudit.toMarkdownReport(state.blueprint.eaName) }
        Mq5FileExporter.shareFile(context, fileName, content, "Code Audit Report: ${state.blueprint.eaName}")
    }

    // Settings mutations
    fun setLanguage(lang: String) = viewModelScope.launch { settingsStore.setLanguage(lang) }
    fun setDarkMode(dark: Boolean) = viewModelScope.launch { settingsStore.setDarkMode(dark) }
    fun setAiModel(model: String) {
        viewModelScope.launch {
            settingsStore.setAiModel(model)
            checkAiConnection()
        }
    }
    fun setAutoAnalyzeCode(enabled: Boolean) = viewModelScope.launch { settingsStore.setAutoAnalyzeCode(enabled) }
    fun setOfflineDocsEnabled(enabled: Boolean) = viewModelScope.launch { settingsStore.setOfflineDocsEnabled(enabled) }
}
