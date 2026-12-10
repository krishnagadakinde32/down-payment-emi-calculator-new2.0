package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.LoanRepository
import com.example.domain.calculator.EmiCalculatorEngine
import com.example.domain.export.PdfReportGenerator
import com.example.domain.model.AppLanguage
import com.example.ui.MainViewModel
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.strings.LocalAppStrings
import com.example.ui.strings.stringsFor
import com.example.ui.theme.DownPaymentEmiTheme
import kotlinx.coroutines.launch

object AppRoutes {
  const val CALCULATOR = "calculator"
  const val TOOLS = "tools"
  const val COMPARE = "compare"
  const val SCHEDULE = "schedule"
  const val SAVED = "saved"
}

data class BottomTabItem(
  val route: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val labelProvider: (com.example.ui.strings.AppStrings) -> String,
)

private val bottomTabs =
  listOf(
    BottomTabItem(
      route = AppRoutes.CALCULATOR,
      selectedIcon = Icons.Filled.Calculate,
      unselectedIcon = Icons.Outlined.Calculate,
      labelProvider = { it.navCalculator },
    ),
    BottomTabItem(
      route = AppRoutes.TOOLS,
      selectedIcon = Icons.Filled.Build,
      unselectedIcon = Icons.Outlined.Build,
      labelProvider = { it.navTools },
    ),
    BottomTabItem(
      route = AppRoutes.COMPARE,
      selectedIcon = Icons.AutoMirrored.Filled.CompareArrows,
      unselectedIcon = Icons.AutoMirrored.Outlined.CompareArrows,
      labelProvider = { it.navCompare },
    ),
    BottomTabItem(
      route = AppRoutes.SCHEDULE,
      selectedIcon = Icons.Filled.CalendarMonth,
      unselectedIcon = Icons.Outlined.CalendarMonth,
      labelProvider = { it.navSchedule },
    ),
    BottomTabItem(
      route = AppRoutes.SAVED,
      selectedIcon = Icons.Filled.Bookmark,
      unselectedIcon = Icons.Outlined.BookmarkBorder,
      labelProvider = { it.navSaved },
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getInstance(applicationContext)
    val loanRepository = LoanRepository(database.savedCalculationDao())
    val prefsRepository = UserPreferencesRepository(applicationContext)
    val factory = MainViewModel.Factory(loanRepository, prefsRepository)

    setContent {
      val viewModel: MainViewModel = viewModel(factory = factory)
      val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
      val language by viewModel.language.collectAsStateWithLifecycle()
      val strings = stringsFor(language)

      CompositionLocalProvider(LocalAppStrings provides strings) {
        DownPaymentEmiTheme(themeMode = themeMode) {
          DownPaymentEmiApp(viewModel = viewModel)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownPaymentEmiApp(viewModel: MainViewModel) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.CALCULATOR

  var showSettings by rememberSaveable { mutableStateOf(false) }

  val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
  val language by viewModel.language.collectAsStateWithLifecycle()
  val fields by viewModel.fields.collectAsStateWithLifecycle()
  val loanInput by viewModel.loanInput.collectAsStateWithLifecycle()
  val result by viewModel.calculationResult.collectAsStateWithLifecycle()
  val errors by viewModel.validationErrors.collectAsStateWithLifecycle()
  val dpToolState by viewModel.downPaymentTool.collectAsStateWithLifecycle()
  val interestToolState by viewModel.interestTool.collectAsStateWithLifecycle()
  val tenureToolState by viewModel.tenureTool.collectAsStateWithLifecycle()
  val comparisonResults by viewModel.comparisonResults.collectAsStateWithLifecycle()
  val savedCalculations by viewModel.savedCalculations.collectAsStateWithLifecycle()

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun exportAndSharePdf(
    title: String = strings.categoryName(loanInput.category),
    inputToExport: com.example.domain.model.LoanInput = loanInput,
    resultToExport: com.example.domain.model.LoanCalculationResult = result,
  ) {
    val file =
      PdfReportGenerator.generatePdfFile(
        context = context,
        title = title,
        input = inputToExport,
        result = resultToExport,
        strings = strings,
      )
    PdfReportGenerator.shareFile(
      context = context,
      file = file,
      mimeType = "application/pdf",
      chooserTitle = strings.exportPdf,
    )
  }

  fun exportAndPrintPdf() {
    val file =
      PdfReportGenerator.generatePdfFile(
        context = context,
        title = strings.categoryName(loanInput.category),
        input = loanInput,
        result = result,
        strings = strings,
      )
    PdfReportGenerator.printPdfFile(
      context = context,
      pdfFile = file,
      jobName = strings.appTitle,
    )
  }

  fun exportAndShareCsv() {
    val file =
      PdfReportGenerator.generateCsvFile(
        context = context,
        result = result,
        strings = strings,
      )
    PdfReportGenerator.shareFile(
      context = context,
      file = file,
      mimeType = "text/csv",
      chooserTitle = strings.exportCsv,
    )
  }

  if (showSettings) {
    SettingsScreen(
      themeMode = themeMode,
      language = language,
      onThemeSelected = viewModel::setThemeMode,
      onLanguageSelected = viewModel::setLanguage,
      onResetCalculator = {
        viewModel.resetCalculator()
        showSettings = false
        scope.launch { snackbarHostState.showSnackbar(strings.resetCalculatorTitle) }
      },
      onShareApp = {
        val shareIntent =
          Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, strings.shareAppMessage)
          }
        context.startActivity(Intent.createChooser(shareIntent, strings.shareAppTitle))
      },
      onBack = { showSettings = false },
    )
    return
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 700.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = strings.appTitle,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          actions = {
            TextButton(
              onClick = viewModel::toggleLanguageQuick,
              modifier = Modifier.testTag("quick_language_toggle"),
            ) {
              Text(
                text = if (language == AppLanguage.ENGLISH) "हिन्दी" else "EN",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            IconButton(
              onClick = { showSettings = true },
              modifier = Modifier.testTag("open_settings_button"),
            ) {
              Icon(Icons.Filled.Settings, contentDescription = strings.settingsTitle)
            }
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface,
            ),
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            bottomTabs.forEach { tab ->
              val selected = currentRoute == tab.route
              val label = tab.labelProvider(strings)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = {
                  Text(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                modifier = Modifier.testTag("nav_${tab.route}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            bottomTabs.forEach { tab ->
              val selected = currentRoute == tab.route
              val label = tab.labelProvider(strings)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label, maxLines = 1) },
                modifier = Modifier.testTag("rail_${tab.route}"),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          NavHost(
            navController = navController,
            startDestination = AppRoutes.CALCULATOR,
          ) {
            composable(AppRoutes.CALCULATOR) {
              CalculatorScreen(
                fields = fields,
                result = result,
                errors = errors,
                viewModel = viewModel,
                onSaveClicked = { title ->
                  viewModel.saveCurrentCalculation(title)
                  scope.launch { snackbarHostState.showSnackbar(strings.savedSuccessMessage) }
                },
                onShareText = {
                  PdfReportGenerator.shareTextReport(context, loanInput, result, strings)
                },
                onExportPdf = { exportAndSharePdf() },
                onPrintPdf = { exportAndPrintPdf() },
              )
            }
            composable(AppRoutes.TOOLS) {
              ToolsScreen(
                dpState = dpToolState,
                interestState = interestToolState,
                tenureState = tenureToolState,
                viewModel = viewModel,
                onAppliedToCalculator = {
                  navigateToTab(AppRoutes.CALCULATOR)
                },
              )
            }
            composable(AppRoutes.COMPARE) {
              CompareScreen(
                comparisonResults = comparisonResults,
                viewModel = viewModel,
              )
            }
            composable(AppRoutes.SCHEDULE) {
              ScheduleScreen(
                result = result,
                onExportPdf = { exportAndSharePdf() },
                onExportCsv = { exportAndShareCsv() },
                onPrintPdf = { exportAndPrintPdf() },
              )
            }
            composable(AppRoutes.SAVED) {
              SavedScreen(
                savedCalculations = savedCalculations,
                onLoadCalculation = { entity ->
                  viewModel.loadSavedCalculation(entity)
                  navigateToTab(AppRoutes.CALCULATOR)
                  scope.launch { snackbarHostState.showSnackbar(strings.loadedSuccessMessage) }
                },
                onAddToCompare = { entity ->
                  viewModel.addSavedCalculationToCompare(entity)
                  navigateToTab(AppRoutes.COMPARE)
                },
                onExportSavedPdf = { entity ->
                  val savedInput = entity.toLoanInput()
                  val savedResult = EmiCalculatorEngine.calculate(savedInput)
                  exportAndSharePdf(
                    title = entity.title,
                    inputToExport = savedInput,
                    resultToExport = savedResult,
                  )
                },
                onDeleteCalculation = viewModel::deleteSavedCalculation,
                onDeleteAll = viewModel::deleteAllSavedCalculations,
              )
            }
          }
        }
      }
    }
  }
}
