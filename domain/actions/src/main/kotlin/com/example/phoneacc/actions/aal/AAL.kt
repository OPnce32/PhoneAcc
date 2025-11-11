package com.example.phoneacc.actions.aal

sealed interface AAL

data class OpenApp(val appQuery: String) : AAL

data class Tap(
    val text: String? = null,
    val desc: String? = null,
    val viewId: String? = null,
    val x: Int? = null,
    val y: Int? = null
) : AAL

data class TypeText(val value: String) : AAL

data class Swipe(val direction: Direction, val percent: Float = 0.6f) : AAL

data class Wait(val ms: Long) : AAL

data object Back : AAL

data object Home : AAL

data object OpenQuickSettings : AAL

data class TapQuickSettings(val tileLabel: String) : AAL

data object Screenshot : AAL

enum class Direction { UP, DOWN, LEFT, RIGHT }

data class Scenario(
    val id: String,
    val name: String,
    val steps: List<AAL>
)

object ScenarioValidator {
    fun validate(scenario: Scenario) {
        require(scenario.id.isNotBlank()) { "Scenario id cannot be blank" }
        require(scenario.name.isNotBlank()) { "Scenario name cannot be blank" }
        require(scenario.steps.isNotEmpty()) { "Scenario must contain at least one step" }
    }
}
