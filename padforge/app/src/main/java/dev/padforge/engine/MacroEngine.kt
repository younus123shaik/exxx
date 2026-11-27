package dev.padforge.engine

import android.util.Log
import dev.padforge.model.KeyNode
import dev.padforge.model.MacroStep
import dev.padforge.service.ShizukuTouchBridge
import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentHashMap

/**
 * MacroEngine
 * Powers all advanced automation features (Macros, Combo Triggers, Turbo Tapping)
 * completely free and unlocked.
 */
object MacroEngine {

    private const val TAG = "PadForge_Macro"
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val activeTurboJobs = ConcurrentHashMap<String, Job>()
    private val activeMacroJobs = ConcurrentHashMap<String, Job>()

    /**
     * Executes a recorded multi-step macro sequence.
     */
    fun executeMacro(node: KeyNode) {
        val steps = node.macroSteps.sortedBy { it.stepOrder }
        if (steps.isEmpty()) return

        // Cancel previous if still running
        activeMacroJobs[node.id]?.cancel()

        activeMacroJobs[node.id] = scope.launch {
            try {
                for (step in steps) {
                    if (!isActive) break
                    when (step.action.lowercase()) {
                        "down" -> ShizukuTouchBridge.injectTouchDown(step.x, step.y)
                        "up" -> ShizukuTouchBridge.injectTouchUp(step.x, step.y)
                        "move" -> ShizukuTouchBridge.injectTouchMove(step.x, step.y)
                        "delay" -> delay(step.delayMs)
                        "tap" -> ShizukuTouchBridge.injectTap(step.x, step.y, step.delayMs)
                    }
                }
            } catch (e: CancellationException) {
                // Ensure touch is released on cancel
                ShizukuTouchBridge.injectTouchUp(node.screenX, node.screenY)
            } catch (e: Exception) {
                Log.e(TAG, "Macro execution error", e)
            } finally {
                activeMacroJobs.remove(node.id)
            }
        }
    }

    /**
     * Starts continuous turbo / rapid-fire tapping at configured Clicks-Per-Second.
     */
    fun startTurbo(node: KeyNode) {
        if (activeTurboJobs.containsKey(node.id)) return

        val cps = node.turboCps.coerceIn(1, 40)
        val intervalMs = (1000L / cps)
        val holdMs = (intervalMs / 2).coerceAtLeast(10L)

        activeTurboJobs[node.id] = scope.launch {
            try {
                while (isActive) {
                    ShizukuTouchBridge.injectTouchDown(node.screenX, node.screenY)
                    delay(holdMs)
                    ShizukuTouchBridge.injectTouchUp(node.screenX, node.screenY)
                    delay(intervalMs - holdMs)
                }
            } catch (e: CancellationException) {
                ShizukuTouchBridge.injectTouchUp(node.screenX, node.screenY)
            } catch (e: Exception) {
                Log.e(TAG, "Turbo execution error", e)
            }
        }
    }

    /**
     * Stops turbo tapping for a given key node.
     */
    fun stopTurbo(node: KeyNode) {
        activeTurboJobs.remove(node.id)?.cancel()
        scope.launch {
            ShizukuTouchBridge.injectTouchUp(node.screenX, node.screenY)
        }
    }

    fun stopAll() {
        activeTurboJobs.values.forEach { it.cancel() }
        activeTurboJobs.clear()
        activeMacroJobs.values.forEach { it.cancel() }
        activeMacroJobs.clear()
    }
}
