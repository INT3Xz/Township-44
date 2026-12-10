package com.example.aitownshipmanager

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Touch layer only. It deliberately does not guess game coordinates.
 * Coordinates must come from a verified vision/calibration stage.
 */
class TownshipAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        isConnected = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() { stopAutomation() }

    override fun onDestroy() {
        isConnected = false
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun tap(x: Float, y: Float, durationMs: Long = 80L, onDone: ((Boolean) -> Unit)? = null) {
        if (stopped.get()) { onDone?.invoke(false); return }
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) { onDone?.invoke(true) }
            override fun onCancelled(gestureDescription: GestureDescription?) { onDone?.invoke(false) }
        }, Handler(Looper.getMainLooper()))
    }

    fun drag(fromX: Float, fromY: Float, toX: Float, toY: Float, durationMs: Long = 500L,
             onDone: ((Boolean) -> Unit)? = null) {
        if (stopped.get()) { onDone?.invoke(false); return }
        val path = Path().apply {
            moveTo(fromX, fromY)
            lineTo(toX, toY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) { onDone?.invoke(true) }
            override fun onCancelled(gestureDescription: GestureDescription?) { onDone?.invoke(false) }
        }, Handler(Looper.getMainLooper()))
    }

    companion object {
        @Volatile var instance: TownshipAccessibilityService? = null
            private set
        @Volatile var isConnected: Boolean = false
            private set
        private val stopped = AtomicBoolean(true)

        fun startAutomation() { stopped.set(false) }
        fun stopAutomation() { stopped.set(true) }
        fun isStopped(): Boolean = stopped.get()
    }
}
