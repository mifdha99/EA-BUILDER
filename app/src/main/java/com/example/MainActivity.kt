package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Schema
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.configureAppCheck
import com.example.ui.components.L
import com.example.ui.screens.AdvancedEaBuilderScreen
import com.example.ui.screens.AiStrategyDesignerScreen
import com.example.ui.screens.CodeAnalyzerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DocumentationCenterScreen
import com.example.ui.screens.Mql5CodeEditorScreen
import com.example.ui.screens.ProjectHistoryScreen
import com.example.ui.screens.RiskManagementScreen
import com.example.ui.screens.Routes
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StrategyLibraryScreen
import com.example.ui.screens.VisualStrategyBuilderScreen
import com.example.ui.theme.JarvisTheme
import com.example.ui.viewmodel.JarvisViewModel
import com.example.utils.Mq5FileExporter
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check configuration with launch intent BEFORE UI/ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Edge-to-edge Compose UI
        enableEdgeToEdge()
        setContent {
            JarvisAppRoot()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JarvisAppRoot(viewModel: JarvisViewModel = viewModel()) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val activeRevisions by viewModel.activeRevisions.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.DASHBOARD

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            viewModel.exportMq5ToUri(context, uri)
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    fun navigateTo(route: String) {
        if (currentRoute != route) {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
        scope.launch { drawerState.close() }
    }

    val lang = settings.language
    val primaryNavItems = listOf(
        Triple(Routes.DASHBOARD, L("Dashboard", "Dashboard", lang), Icons.Default.Dashboard),
        Triple(Routes.AI_DESIGNER, L("AI EA", "AI EA", lang), Icons.Default.AutoAwesome),
        Triple(Routes.CODE_EDITOR, L("Editor", "Editor", lang), Icons.Default.Code),
        Triple(Routes.CODE_ANALYZER, L("Analyzer", "Analyzer", lang), Icons.Default.VerifiedUser),
        Triple(Routes.PROJECT_HISTORY, L("Proyek", "Projects", lang), Icons.Default.FolderCopy)
    )

    val allDrawerItems = listOf(
        Triple(Routes.DASHBOARD, "Dashboard", Icons.Default.Dashboard),
        Triple("CREATE_NEW", "1. Create New EA", Icons.Default.AddCircle),
        Triple(Routes.AI_DESIGNER, "2. AI Strategy Designer", Icons.Default.AutoAwesome),
        Triple(Routes.ADVANCED_BUILDER, "3. Advanced EA Builder", Icons.Default.Build),
        Triple(Routes.VISUAL_BUILDER, "4. Visual Strategy Builder", Icons.Default.Schema),
        Triple(Routes.CODE_EDITOR, "5. MQL5 Code Editor", Icons.Default.Code),
        Triple(Routes.CODE_ANALYZER, "6. Code Analyzer", Icons.Default.VerifiedUser),
        Triple(Routes.STRATEGY_LIBRARY, "7. Strategy Library", Icons.AutoMirrored.Filled.LibraryBooks),
        Triple(Routes.RISK_MANAGEMENT, "8. Risk Management", Icons.Default.Security),
        Triple(Routes.PROJECT_HISTORY, "9. Project History", Icons.Default.FolderCopy),
        Triple(Routes.DOCS_CENTER, "10. Documentation Center", Icons.AutoMirrored.Filled.MenuBook),
        Triple(Routes.SETTINGS, "11. Settings", Icons.Default.Settings)
    )

    JarvisTheme(darkTheme = settings.isDarkMode) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = "JARVIS AI EA BUILDER",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        Text(
                            text = "MetaTrader 5 Native .MQ5 Studio",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        allDrawerItems.forEach { (route, label, icon) ->
                            NavigationDrawerItem(
                                icon = { Icon(icon, contentDescription = null) },
                                label = { Text(label) },
                                selected = currentRoute == route,
                                onClick = {
                                    if (route == "CREATE_NEW") {
                                        viewModel.startNewEaWorkspace()
                                        navigateTo(Routes.AI_DESIGNER)
                                    } else {
                                        navigateTo(route)
                                    }
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                }
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 720.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = routeTitle(currentRoute, lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            navigationIcon = {
                                if (currentRoute != Routes.DASHBOARD) {
                                    IconButton(onClick = { navController.popBackStack() }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                    }
                                } else {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("drawer_menu_button")
                                    ) {
                                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                                    }
                                }
                            },
                            actions = {
                                if (currentRoute != Routes.DASHBOARD) {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("drawer_menu_button_sub")
                                    ) {
                                        Icon(Icons.Default.Menu, contentDescription = "All Modules")
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    },
                    bottomBar = {
                        if (!isWideScreen) {
                            NavigationBar(
                                modifier = Modifier.navigationBarsPadding(),
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                primaryNavItems.forEach { (route, label, icon) ->
                                    NavigationBarItem(
                                        selected = currentRoute == route,
                                        onClick = { navigateTo(route) },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isWideScreen) {
                            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                primaryNavItems.forEach { (route, label, icon) ->
                                    NavigationRailItem(
                                        selected = currentRoute == route,
                                        onClick = { navigateTo(route) },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            NavHost(
                                navController = navController,
                                startDestination = Routes.DASHBOARD
                            ) {
                                composable(Routes.DASHBOARD) {
                                    DashboardScreen(
                                        uiState = uiState,
                                        projects = projects,
                                        lang = lang,
                                        onNavigate = { navigateTo(it) },
                                        onCreateNewEa = {
                                            viewModel.startNewEaWorkspace()
                                            navigateTo(Routes.AI_DESIGNER)
                                        },
                                        onRetryAiCheck = { viewModel.checkAiConnection() },
                                        onOpenLatestProject = { viewModel.openProject(it) }
                                    )
                                }
                                composable(Routes.AI_DESIGNER) {
                                    AiStrategyDesignerScreen(
                                        uiState = uiState,
                                        lang = lang,
                                        onPromptChange = viewModel::updatePrompt,
                                        onAnalyzeStrategy = viewModel::analyzeStrategyWithAi,
                                        onApproveAndGenerate = { useAi ->
                                            viewModel.approveBlueprintAndGenerateMql5(useAi, "AI_DESIGNER")
                                        },
                                        onDismissTask = viewModel::clearAiTaskState,
                                        onOpenEditor = { navigateTo(Routes.CODE_EDITOR) }
                                    )
                                }
                                composable(Routes.VISUAL_BUILDER) {
                                    VisualStrategyBuilderScreen(
                                        uiState = uiState,
                                        lang = lang,
                                        onUpdateBlueprint = { viewModel.updateBlueprint(it, markApproved = true) },
                                        onGenerateCode = { useAi ->
                                            viewModel.approveBlueprintAndGenerateMql5(useAi, "VISUAL_BUILDER")
                                        },
                                        onOpenEditor = { navigateTo(Routes.CODE_EDITOR) }
                                    )
                                }
                                composable(Routes.ADVANCED_BUILDER) {
                                    AdvancedEaBuilderScreen(
                                        uiState = uiState,
                                        lang = lang,
                                        onUpdateBlueprint = { viewModel.updateBlueprint(it, markApproved = true) },
                                        onExtraNotesChange = viewModel::updateAdvancedInstructions,
                                        onGenerateCode = { useAi ->
                                            viewModel.approveBlueprintAndGenerateMql5(useAi, "ADVANCED_BUILDER")
                                        },
                                        onOpenEditor = { navigateTo(Routes.CODE_EDITOR) }
                                    )
                                }
                                composable(Routes.CODE_EDITOR) {
                                    Mql5CodeEditorScreen(
                                        uiState = uiState,
                                        isDarkMode = settings.isDarkMode,
                                        lang = lang,
                                        onCodeChange = viewModel::updateSourceCodeManual,
                                        onUndo = viewModel::undoCodeEdit,
                                        onRedo = viewModel::redoCodeEdit,
                                        onSaveProject = viewModel::saveCurrentProject,
                                        onAiAction = viewModel::runAiCodeAction,
                                        onDismissTask = viewModel::clearAiTaskState,
                                        onDownloadSaf = {
                                            val fn = Mq5FileExporter.sanitizeFileName(uiState.blueprint.eaName, ".mq5")
                                            createDocumentLauncher.launch(fn)
                                        },
                                        onSaveDownloads = { viewModel.exportMq5ToDownloads(context) },
                                        onShareMq5 = { viewModel.shareMq5(context) },
                                        onShareStrategyReport = { viewModel.shareStrategyReport(context) },
                                        onShareAuditReport = { viewModel.shareAuditReport(context) },
                                        onNotify = viewModel::showToast
                                    )
                                }
                                composable(Routes.CODE_ANALYZER) {
                                    CodeAnalyzerScreen(
                                        uiState = uiState,
                                        lang = lang,
                                        onRunStaticCheck = viewModel::runStaticAnalysis,
                                        onRunAiQa = viewModel::runMultiAgentQaAudit,
                                        onAiAutoFix = { viewModel.runAiCodeAction("FIX") },
                                        onShareAuditReport = { viewModel.shareAuditReport(context) },
                                        onDismissTask = viewModel::clearAiTaskState
                                    )
                                }
                                composable(Routes.STRATEGY_LIBRARY) {
                                    StrategyLibraryScreen(
                                        lang = lang,
                                        onUseStrategyPrompt = { promptText ->
                                            viewModel.updatePrompt(promptText)
                                            navigateTo(Routes.AI_DESIGNER)
                                        }
                                    )
                                }
                                composable(Routes.RISK_MANAGEMENT) {
                                    RiskManagementScreen(
                                        uiState = uiState,
                                        lang = lang,
                                        onUpdateBlueprint = { viewModel.updateBlueprint(it, markApproved = true) },
                                        onApplyAndRegenerate = {
                                            viewModel.approveBlueprintAndGenerateMql5(false, "RISK_TUNED")
                                            navigateTo(Routes.CODE_EDITOR)
                                        }
                                    )
                                }
                                composable(Routes.PROJECT_HISTORY) {
                                    ProjectHistoryScreen(
                                        projects = projects,
                                        activeRevisions = activeRevisions,
                                        activeProjectId = uiState.activeProjectId,
                                        lang = lang,
                                        onOpenProject = { proj ->
                                            viewModel.openProject(proj)
                                            navigateTo(Routes.CODE_EDITOR)
                                        },
                                        onDuplicateProject = viewModel::duplicateProject,
                                        onRenameProject = viewModel::renameProject,
                                        onDeleteProject = viewModel::deleteProject,
                                        onRestoreRevision = viewModel::restoreRevision,
                                        onShareProjectMq5 = { proj ->
                                            val fn = Mq5FileExporter.sanitizeFileName(proj.eaName, ".mq5")
                                            Mq5FileExporter.shareFile(context, fn, proj.sourceCode, "Share $fn")
                                        }
                                    )
                                }
                                composable(Routes.DOCS_CENTER) {
                                    DocumentationCenterScreen(lang = lang)
                                }
                                composable(Routes.SETTINGS) {
                                    SettingsScreen(
                                        settings = settings,
                                        aiConnectionStatus = uiState.aiConnectionStatus,
                                        lang = lang,
                                        onSetLanguage = viewModel::setLanguage,
                                        onSetDarkMode = viewModel::setDarkMode,
                                        onSetAiModel = viewModel::setAiModel,
                                        onSetAutoAnalyze = viewModel::setAutoAnalyzeCode,
                                        onSetOfflineDocs = viewModel::setOfflineDocsEnabled,
                                        onTestAiConnection = viewModel::checkAiConnection
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun routeTitle(route: String, lang: String): String = when (route) {
    Routes.DASHBOARD -> "JARVIS AI EA BUILDER"
    Routes.AI_DESIGNER -> L("AI Strategy Designer", "AI Strategy Designer", lang)
    Routes.ADVANCED_BUILDER -> L("Advanced EA Builder", "Advanced EA Builder", lang)
    Routes.VISUAL_BUILDER -> L("Visual Strategy Builder", "Visual Strategy Builder", lang)
    Routes.CODE_EDITOR -> L("MQL5 Code Editor", "MQL5 Code Editor", lang)
    Routes.CODE_ANALYZER -> L("MQL5 Code Analyzer", "MQL5 Code Analyzer", lang)
    Routes.STRATEGY_LIBRARY -> L("Strategy Library", "Strategy Library", lang)
    Routes.RISK_MANAGEMENT -> L("Risk Management", "Risk Management", lang)
    Routes.PROJECT_HISTORY -> L("Project History", "Project History", lang)
    Routes.DOCS_CENTER -> L("Documentation Center", "Documentation Center", lang)
    Routes.SETTINGS -> L("Settings", "Settings", lang)
    else -> "JARVIS AI EA BUILDER"
}
