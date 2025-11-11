package com.example.phoneacc.service.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.IBinder
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class PhoneAccService : AccessibilityService() {

    private lateinit var executor: AALExecutor
    private lateinit var binder: AALExecutorBinder

    override fun onServiceConnected() {
        super.onServiceConnected()
        executor = AALExecutor(this)
        binder = AALExecutorBinder(executor)
        Log.i(TAG, "PhoneAccService connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event?.let { executor.onAccessibilityEvent(it) }
    }

    override fun onInterrupt() {
        executor.onInterrupt()
    }

    override fun onBind(intent: Intent): IBinder? {
        return if (SERVICE_INTERFACE == intent.action) {
            super.onBind(intent)
        } else {
            if (!::binder.isInitialized) {
                executor = AALExecutor(this)
                binder = AALExecutorBinder(executor)
            }
            binder
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        if (::binder.isInitialized) {
            binder.cancel()
        }
        Log.i(TAG, "PhoneAccService unbound")
        return super.onUnbind(intent)
    }

    companion object {
        private const val TAG = "PhoneAccService"
        const val ACTION_EXECUTE = "com.example.phoneacc.service.accessibility.EXECUTE"
    }
}
