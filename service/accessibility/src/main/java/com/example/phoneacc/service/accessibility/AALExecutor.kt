package com.example.phoneacc.service.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.content.getSystemService
import com.example.phoneacc.actions.aal.AAL
import com.example.phoneacc.actions.aal.Back
import com.example.phoneacc.actions.aal.Direction
import com.example.phoneacc.actions.aal.Home
import com.example.phoneacc.actions.aal.OpenApp
import com.example.phoneacc.actions.aal.OpenQuickSettings
import com.example.phoneacc.actions.aal.Scenario
import com.example.phoneacc.actions.aal.Screenshot
import com.example.phoneacc.actions.aal.Swipe
import com.example.phoneacc.actions.aal.Tap
import com.example.phoneacc.actions.aal.TapQuickSettings
import com.example.phoneacc.actions.aal.TypeText
import kotlinx.coroutines.delay

class AALExecutor(
    private val service: AccessibilityService
) {

    suspend fun execute(steps: List<AAL>) {
        if (steps.isEmpty()) return
        Log.d(TAG, "Executing scenario: ${steps.joinToString()}")
        steps.forEachIndexed { index, step ->
            Log.d(TAG, "Step ${index + 1}/${steps.size}: $step")
            when (step) {
                is OpenApp -> openApp(step.appQuery)
                is Tap -> if (!performTap(step)) Log.w(TAG, "Tap failed: $step")
                is TypeText -> typeText(step.value)
                is Swipe -> swipe(step.direction, step.percent)
                is com.example.phoneacc.actions.aal.Wait -> delay(step.ms)
                Back -> service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
                Home -> service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
                OpenQuickSettings -> service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS)
                is TapQuickSettings -> tapQuickSettings(step.tileLabel)
                Screenshot -> requestScreenshot()
                is Scenario -> execute(step.steps)
            }
            delay(200)
        }
    }

    private fun openApp(query: String) {
        val launchIntent = service.packageManager.getLaunchIntentForPackage(query)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("market://search?q=$query")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { service.startActivity(launchIntent) }.onFailure {
            Log.e(TAG, "Unable to open app", it)
        }
    }

    private fun performTap(tap: Tap): Boolean {
        val root = service.rootInActiveWindow ?: return false
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        root.collectNodes(nodes)
        val node = nodes.firstOrNull {
            matches(it.text, tap.text) || matches(it.contentDescription, tap.desc) || matches(it.viewIdResourceName, tap.viewId)
        }
        return node?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
    }

    private fun matches(value: CharSequence?, target: String?): Boolean {
        if (target.isNullOrBlank() || value == null) return false
        return value.toString().equals(target, ignoreCase = true)
    }

    private fun typeText(value: String) {
        val clipboard = service.getSystemService<ClipboardManager>()
        clipboard?.setPrimaryClip(ClipData.newPlainText("phoneacc", value))
        val root = service.rootInActiveWindow ?: return
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        root.collectNodes(nodes)
        nodes.firstOrNull { it.isEditable }?.let { editable ->
            val args = Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value)
            }
            if (!editable.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)) {
                editable.performAction(AccessibilityNodeInfo.ACTION_PASTE)
            }
        }
    }

    private fun swipe(direction: Direction, percent: Float) {
        Log.d(TAG, "Swipe $direction at ${percent * 100}%")
    }

    private fun tapQuickSettings(label: String) {
        Log.d(TAG, "Tap quick settings tile: $label")
    }

    private fun requestScreenshot() {
        Log.d(TAG, "Screenshot requested")
    }

    private fun AccessibilityNodeInfo.collectNodes(acc: MutableList<AccessibilityNodeInfo>) {
        acc += this
        for (i in 0 until childCount) {
            getChild(i)?.collectNodes(acc)
        }
    }

    fun onAccessibilityEvent(event: AccessibilityEvent) {
        Log.v(TAG, "event: ${event.eventType}")
    }

    fun onInterrupt() {
        Log.w(TAG, "Accessibility service interrupted")
    }

    companion object {
        private const val TAG = "AALExecutor"
    }
}
