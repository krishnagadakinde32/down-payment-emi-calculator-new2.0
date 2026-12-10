package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.ThemeMode
import com.example.ui.components.SectionCard
import com.example.ui.components.SegmentedOptionRow
import com.example.ui.strings.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  themeMode: ThemeMode,
  language: AppLanguage,
  onThemeSelected: (ThemeMode) -> Unit,
  onLanguageSelected: (AppLanguage) -> Unit,
  onResetCalculator: () -> Unit,
  onShareApp: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  var showPrivacyPolicyScreen by rememberSaveable { mutableStateOf(false) }
  var showAppInfoDialog by rememberSaveable { mutableStateOf(false) }

  BackHandler {
    if (showPrivacyPolicyScreen) {
      showPrivacyPolicyScreen = false
    } else {
      onBack()
    }
  }

  if (showPrivacyPolicyScreen) {
    PrivacyPolicyScreen(
      onBack = { showPrivacyPolicyScreen = false },
      modifier = modifier,
    )
    return
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text(strings.settingsTitle) },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("settings_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
          ),
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      item {
        SectionCard(
          title = strings.appearance,
          modifier = Modifier.widthIn(max = 720.dp),
          trailing = {
            Icon(
              Icons.Filled.DarkMode,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
        ) {
          SegmentedOptionRow(
            options =
              listOf(
                ThemeMode.SYSTEM to strings.themeSystem,
                ThemeMode.LIGHT to strings.themeLight,
                ThemeMode.DARK to strings.themeDark,
              ),
            selected = themeMode,
            onSelect = onThemeSelected,
            tagPrefix = "theme_mode",
          )
        }
      }

      item {
        SectionCard(
          title = strings.languageTitle,
          modifier = Modifier.widthIn(max = 720.dp),
          trailing = {
            Icon(
              Icons.Filled.Language,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
        ) {
          SegmentedOptionRow(
            options =
              listOf(
                AppLanguage.ENGLISH to strings.languageEnglish,
                AppLanguage.HINDI to strings.languageHindi,
              ),
            selected = language,
            onSelect = onLanguageSelected,
            tagPrefix = "language_mode",
          )
        }
      }

      item {
        Column(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SettingsActionRow(
            icon = Icons.Filled.Refresh,
            title = strings.resetCalculatorTitle,
            subtitle = strings.resetCalculatorSubtitle,
            onClick = onResetCalculator,
            testTag = "settings_reset_calculator",
          )
          SettingsActionRow(
            icon = Icons.Filled.Share,
            title = strings.shareAppTitle,
            subtitle = strings.shareAppSubtitle,
            onClick = onShareApp,
            testTag = "settings_share_app",
          )
          SettingsActionRow(
            icon = Icons.Filled.Info,
            title = strings.appInfoTitle,
            subtitle = strings.appInfoVersion,
            onClick = { showAppInfoDialog = true },
            testTag = "settings_app_info",
          )
          SettingsActionRow(
            icon = Icons.Filled.Lock,
            title = strings.privacyPolicyTitle,
            subtitle = strings.appShortTitle,
            onClick = { showPrivacyPolicyScreen = true },
            testTag = "settings_privacy_policy",
          )
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }

  if (showAppInfoDialog) {
    AlertDialog(
      onDismissRequest = { showAppInfoDialog = false },
      title = { Text(strings.appInfoTitle) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = strings.appTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = strings.appInfoVersion,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = strings.appInfoDescription,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      },
      confirmButton = {
        Button(onClick = { showAppInfoDialog = false }) {
          Text(strings.ok)
        }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  BackHandler(onBack = onBack)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text(strings.privacyPolicyTitle) },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("privacy_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
          }
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = MaterialTheme.shapes.medium,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        ) {
          Text(
            text = strings.privacyPolicyBody,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SettingsActionRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.Filled.ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
