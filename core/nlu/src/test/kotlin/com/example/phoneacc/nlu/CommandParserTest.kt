package com.example.phoneacc.nlu

import com.example.phoneacc.actions.aal.Back
import com.example.phoneacc.actions.aal.Home
import com.example.phoneacc.actions.aal.OpenApp
import com.example.phoneacc.actions.aal.OpenQuickSettings
import com.example.phoneacc.actions.aal.Screenshot
import com.example.phoneacc.actions.aal.Tap
import com.example.phoneacc.actions.aal.TapQuickSettings
import com.example.phoneacc.actions.aal.TypeText
import org.junit.Assert.assertEquals
import org.junit.Test

class CommandParserTest {

    private val parser = CommandParser()

    @Test
    fun `parses open app`() {
        val result = parser.parse("Открой YouTube")
        assertEquals(listOf(OpenApp("YouTube")), result)
    }

    @Test
    fun `parses tap with quotes`() {
        val result = parser.parse("Нажми \"Play\"")
        assertEquals(listOf(Tap("Play")), result)
    }

    @Test
    fun `parses tap with fancy quotes`() {
        val result = parser.parse("нажми “Настройки”")
        assertEquals(listOf(Tap("Настройки")), result)
    }

    @Test
    fun `parses tap with single quotes`() {
        val result = parser.parse("нажми 'Ок'")
        assertEquals(listOf(Tap("Ок")), result)
    }

    @Test
    fun `parses type text`() {
        val result = parser.parse("Введи привет")
        assertEquals(listOf(TypeText("привет")), result)
    }

    @Test
    fun `parses back`() {
        val result = parser.parse("Назад")
        assertEquals(listOf(Back), result)
    }

    @Test
    fun `parses home`() {
        val result = parser.parse("домой")
        assertEquals(listOf(Home), result)
    }

    @Test
    fun `parses quick settings`() {
        val result = parser.parse("Открой быстрые настройки")
        assertEquals(listOf(OpenQuickSettings), result)
    }

    @Test
    fun `parses wifi toggle`() {
        val result = parser.parse("включи wifi")
        assertEquals(listOf(OpenQuickSettings, TapQuickSettings("Wi-Fi")), result)
    }

    @Test
    fun `parses screenshot`() {
        val result = parser.parse("скриншот")
        assertEquals(listOf(Screenshot), result)
    }

    @Test
    fun `returns empty for unknown`() {
        val result = parser.parse("что-то")
        assertEquals(emptyList<Any>(), result)
    }
}
