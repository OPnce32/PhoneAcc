package com.example.phoneacc.nlu

import com.example.phoneacc.actions.aal.AAL
import com.example.phoneacc.actions.aal.Back
import com.example.phoneacc.actions.aal.Home
import com.example.phoneacc.actions.aal.OpenApp
import com.example.phoneacc.actions.aal.OpenQuickSettings
import com.example.phoneacc.actions.aal.Screenshot
import com.example.phoneacc.actions.aal.Tap
import com.example.phoneacc.actions.aal.TapQuickSettings
import com.example.phoneacc.actions.aal.TypeText

class CommandParser {

    fun parse(input: String): List<AAL> {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return emptyList()

        OPEN_QUICK_SETTINGS.matchEntire(trimmed)?.let { return listOf(OpenQuickSettings) }
        WIFI_PATTERN.matchEntire(trimmed)?.let { return listOf(OpenQuickSettings, TapQuickSettings("Wi-Fi")) }
        OPEN_APP_PATTERN.matchEntire(trimmed)?.let { return listOf(OpenApp(it.groupValues[1].trim())) }
        TAP_PATTERN.matchEntire(trimmed)?.let { return listOf(Tap(it.groupValues[1].trimQuotes())) }
        TYPE_TEXT_PATTERN.matchEntire(trimmed)?.let { return listOf(TypeText(it.groupValues[1].trim())) }
        if (BACK_PATTERN.matches(trimmed)) return listOf(Back)
        if (HOME_PATTERN.matches(trimmed)) return listOf(Home)
        if (SCREENSHOT_PATTERN.matches(trimmed)) return listOf(Screenshot)
        return emptyList()
    }

    private fun String.trimQuotes(): String = trim('"', '\'', '“', '”', '«', '»', ' ')

    companion object {
        private val OPEN_APP_PATTERN = Regex("^открой\\s+(.+)$", RegexOption.IGNORE_CASE)
        private val TAP_PATTERN = Regex("^нажми\\s+['\"“”«»]?(.+?)['\"“”«»]?$", RegexOption.IGNORE_CASE)
        private val TYPE_TEXT_PATTERN = Regex("^введи\\s+(.+)$", RegexOption.IGNORE_CASE)
        private val BACK_PATTERN = Regex("^назад$", RegexOption.IGNORE_CASE)
        private val HOME_PATTERN = Regex("^домой$", RegexOption.IGNORE_CASE)
        private val OPEN_QUICK_SETTINGS = Regex("^открой\\s+быстрые\\s+настройки$", RegexOption.IGNORE_CASE)
        private val WIFI_PATTERN = Regex("^включи\\s+wi-?fi$", RegexOption.IGNORE_CASE)
        private val SCREENSHOT_PATTERN = Regex("^скрин(шот)?$", RegexOption.IGNORE_CASE)
    }
}
