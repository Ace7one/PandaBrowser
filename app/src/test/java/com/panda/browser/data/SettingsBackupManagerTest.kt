package com.panda.browser.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsBackupManagerTest {

    @Test
    fun testPlainJsonExportAndImport() {
        val originalSettings = BrowserSettings().apply {
            themeMode = "DARK"
            isAmoledBlack = true
            homeUrlType = "PANDA_HOME"
            pandaHomeSettings.showClockAndDate = false
            pandaHomeSettings.weatherLocation = "Tokyo"
            pandaHomeSettings.weatherSource = "wttr.in"
        }

        val options = SettingsBackupManager.ExportOptions(
            includeGeneral = true,
            includeHome = true,
            includeSearchEngines = true,
            includeSiteSettings = true,
            includeBookmarks = false,
            password = ""
        )

        val exportedJson = SettingsBackupManager.exportSettingsToJson(null, originalSettings, options)
        assertFalse(SettingsBackupManager.isEncryptedBackup(exportedJson))
        assertTrue(exportedJson.contains("panda_settings_backup"))
        assertTrue(exportedJson.contains("Tokyo"))
        assertTrue(exportedJson.contains("wttr.in"))

        // Create fresh settings and restore
        val newSettings = BrowserSettings()
        val importResult = SettingsBackupManager.importSettingsFromJson(null, newSettings, exportedJson)
        assertTrue(importResult is SettingsBackupManager.ImportResult.Success)

        assertEquals("DARK", newSettings.themeMode)
        assertTrue(newSettings.isAmoledBlack)
        assertEquals("PANDA_HOME", newSettings.homeUrlType)
        assertFalse(newSettings.pandaHomeSettings.showClockAndDate)
        assertEquals("Tokyo", newSettings.pandaHomeSettings.weatherLocation)
        assertEquals("wttr.in", newSettings.pandaHomeSettings.weatherSource)
    }

    @Test
    fun testEncryptedExportAndImportWithPassword() {
        val originalSettings = BrowserSettings().apply {
            customHomeUrl = "https://privacy.org"
            pandaHomeSettings.weatherLocation = "London"
        }

        val options = SettingsBackupManager.ExportOptions(
            includeGeneral = true,
            includeHome = true,
            password = "SecurePandaPassword123!"
        )

        val encryptedPayload = SettingsBackupManager.exportSettingsToJson(null, originalSettings, options)
        assertTrue(SettingsBackupManager.isEncryptedBackup(encryptedPayload))
        assertFalse(encryptedPayload.contains("privacy.org")) // Fully encrypted ciphertext

        // Password required check
        val noPassResult = SettingsBackupManager.importSettingsFromJson(null, BrowserSettings(), encryptedPayload, "")
        assertTrue(noPassResult is SettingsBackupManager.ImportResult.PasswordRequired)

        // Invalid password check
        val wrongPassResult = SettingsBackupManager.importSettingsFromJson(null, BrowserSettings(), encryptedPayload, "WrongPass")
        assertTrue(wrongPassResult is SettingsBackupManager.ImportResult.InvalidPassword)

        // Correct password restores data
        val targetSettings = BrowserSettings()
        val successResult = SettingsBackupManager.importSettingsFromJson(null, targetSettings, encryptedPayload, "SecurePandaPassword123!")
        assertTrue(successResult is SettingsBackupManager.ImportResult.Success)
        assertEquals("https://privacy.org", targetSettings.customHomeUrl)
        assertEquals("London", targetSettings.pandaHomeSettings.weatherLocation)
    }
}
