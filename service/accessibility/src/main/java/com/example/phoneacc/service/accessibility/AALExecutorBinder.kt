package com.example.phoneacc.service.accessibility

import android.os.Binder
import android.os.IBinder
import android.util.Log
import com.example.phoneacc.actions.aal.AAL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class AALExecutorBinder(
    private val executor: AALExecutor
) : Binder() {

    private val scope = CoroutineScope(Dispatchers.Main)
    private var currentJob: Job? = null

    fun execute(steps: List<AAL>) {
        Log.d(TAG, "Executing ${steps.size} steps")
        currentJob?.cancel()
        currentJob = scope.launch {
            executor.execute(steps)
        }
    }

    fun asBinder(): IBinder = this

    fun cancel() {
        currentJob?.cancel()
        currentJob = null
    }

    companion object {
        private const val TAG = "AALExecutorBinder"
    }
}
