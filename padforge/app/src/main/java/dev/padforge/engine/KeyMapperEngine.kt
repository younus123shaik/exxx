package dev.padforge.engine

import android.view.KeyEvent
import android.view.MotionEvent
import dev.padforge.model.KeyNode
import dev.padforge.model.KeymapProfile
import dev.padforge.model.NodeType
import dev.padforge.service.ShizukuTouchBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * KeyMapperEngine
 * Central dispatcher: maps hardware button presses and analog sticks to touch events.
 */
class KeyMapperEngine(var activeProfile: KeymapProfile?) {

    private val scope = CoroutineScope(Dispatchers.Default)
    private val pressedKeys = mutableSetOf<Int>()

    // Joystick virtual tracking
    private var lastJoystickX = 0f
    private var lastJoystickY = 0f

    /**
     * Handles hardware key down / up events.
     * Returns true if event was consumed.
     */
    fun onKeyEvent(event: KeyEvent): Boolean {
        val profile = activeProfile ?: return false
        val keyCode = event.keyCode
        val action = event.action

        if (action == KeyEvent.ACTION_DOWN) {
            pressedKeys.add(keyCode)
        } else if (action == KeyEvent.ACTION_UP) {
            pressedKeys.remove(keyCode)
        }

        // Find matching nodes
        val matchingNodes = profile.nodes.filter { node ->
            if (node.modifierKeyCode != 0) {
                node.keyCode == keyCode && pressedKeys.contains(node.modifierKeyCode)
            } else {
                node.keyCode == keyCode
            }
        }

        if (matchingNodes.isEmpty()) return false

        for (node in matchingNodes) {
            when (node.nodeType) {
                NodeType.TAP -> {
                    scope.launch {
                        if (action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                            ShizukuTouchBridge.injectTouchDown(node.screenX, node.screenY)
                        } else if (action == KeyEvent.ACTION_UP) {
                            ShizukuTouchBridge.injectTouchUp(node.screenX, node.screenY)
                        }
                    }
                }
                NodeType.TURBO -> {
                    if (action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                        MacroEngine.startTurbo(node)
                    } else if (action == KeyEvent.ACTION_UP) {
                        MacroEngine.stopTurbo(node)
                    }
                }
                NodeType.MACRO -> {
                    if (action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                        MacroEngine.executeMacro(node)
                    }
                }
                else -> {}
            }
        }
        return true
    }

    /**
     * Handles Gamepad Analog Stick Motion Events.
     */
    fun onGenericMotionEvent(event: MotionEvent): Boolean {
        val profile = activeProfile ?: return false

        // 1. Process Left Stick (Movement)
        val lStickNode = profile.nodes.firstOrNull { it.nodeType == NodeType.JOYSTICK_LEFT }
        if (lStickNode != null) {
            val axisX = event.getAxisValue(MotionEvent.AXIS_X)
            val axisY = event.getAxisValue(MotionEvent.AXIS_Y)
            handleVirtualJoystick(lStickNode, axisX, axisY)
        }

        // 2. Process Right Stick / Camera Aim
        val rStickNode = profile.nodes.firstOrNull { it.nodeType == NodeType.JOYSTICK_RIGHT_AIM }
        if (rStickNode != null) {
            val axisZ = event.getAxisValue(MotionEvent.AXIS_Z)
            val axisRZ = event.getAxisValue(MotionEvent.AXIS_RZ)
            handleCameraAim(rStickNode, axisZ, axisRZ)
        }

        return true
    }

    private fun handleVirtualJoystick(node: KeyNode, axisX: Float, axisY: Float) {
        val deadzone = node.deadzone
        val mag = kotlin.math.sqrt(axisX * axisX + axisY * axisY)

        if (mag < deadzone) {
            if (lastJoystickX != 0f || lastJoystickY != 0f) {
                scope.launch { ShizukuTouchBridge.injectTouchUp(node.screenX, node.screenY, pointerId = 1) }
                lastJoystickX = 0f
                lastJoystickY = 0f
            }
            return
        }

        val clampedMag = mag.coerceAtMost(1.0f)
        val normX = axisX / mag
        val normY = axisY / mag

        val touchX = node.screenX + (normX * clampedMag * node.radius)
        val touchY = node.screenY + (normY * clampedMag * node.radius)

        scope.launch {
            if (lastJoystickX == 0f && lastJoystickY == 0f) {
                ShizukuTouchBridge.injectTouchDown(touchX, touchY, pointerId = 1)
            } else {
                ShizukuTouchBridge.injectTouchMove(touchX, touchY, pointerId = 1)
            }
        }
        lastJoystickX = touchX
        lastJoystickY = touchY
    }

    private fun handleCameraAim(node: KeyNode, axisX: Float, axisY: Float) {
        val deadzone = node.deadzone
        val mag = kotlin.math.sqrt(axisX * axisX + axisY * axisY)
        if (mag < deadzone) return

        val sens = node.sensitivity * 50f
        val deltaX = axisX * sens
        val deltaY = axisY * sens

        scope.launch {
            // Emulate quick swipe vector for camera pan
            val startX = node.screenX
            val startY = node.screenY
            ShizukuTouchBridge.injectTouchDown(startX, startY, pointerId = 2)
            ShizukuTouchBridge.injectTouchMove(startX + deltaX, startY + deltaY, pointerId = 2)
            ShizukuTouchBridge.injectTouchUp(startX + deltaX, startY + deltaY, pointerId = 2)
        }
    }
}
