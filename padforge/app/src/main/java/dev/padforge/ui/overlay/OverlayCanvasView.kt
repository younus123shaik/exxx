package dev.padforge.ui.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import dev.padforge.engine.KeyMapperEngine
import dev.padforge.model.KeyNode
import dev.padforge.model.KeymapProfile
import dev.padforge.model.NodeType

/**
 * OverlayCanvasView
 * Interactive in-game overlay canvas.
 * - Displays placed key nodes with transparency.
 * - Allows dragging nodes to map touch positions.
 * - Dispatches input events to KeyMapperEngine.
 */
class OverlayCanvasView(
    context: Context,
    var profile: KeymapProfile,
    private val keyMapperEngine: KeyMapperEngine
) : View(context) {

    var isEditMode: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    private var selectedNode: KeyNode? = null
    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = Color.parseColor("#58A6FF") // Precision Cyan from tokens
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#40161B22") // Semi-transparent dark surface
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (node in profile.nodes) {
            val isSelected = (node == selectedNode && isEditMode)
            circlePaint.color = if (isSelected) Color.YELLOW else Color.parseColor("#58A6FF")

            // Draw widget circle
            canvas.drawCircle(node.screenX, node.screenY, node.radius, fillPaint)
            canvas.drawCircle(node.screenX, node.screenY, node.radius, circlePaint)

            // Draw label
            val label = when (node.nodeType) {
                NodeType.JOYSTICK_LEFT -> "L-STICK"
                NodeType.JOYSTICK_RIGHT_AIM -> "AIM"
                NodeType.MACRO -> "MACRO"
                NodeType.TURBO -> "TURBO"
                NodeType.TAP -> KeyEvent.keyCodeToString(node.keyCode).replace("KEYCODE_", "")
                NodeType.MOBA_CAST -> "MOBA"
            }
            canvas.drawText(label, node.screenX, node.screenY + 10f, textPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEditMode) return false

        val x = event.x
        val y = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                selectedNode = profile.nodes.findLast { node ->
                    val dx = node.screenX - x
                    val dy = node.screenY - y
                    (dx * dx + dy * dy) <= (node.radius * node.radius)
                }
                invalidate()
                return selectedNode != null
            }
            MotionEvent.ACTION_MOVE -> {
                selectedNode?.let { node ->
                    node.screenX = x
                    node.screenY = y
                    invalidate()
                    return true
                }
            }
            MotionEvent.ACTION_UP -> {
                selectedNode = null
                invalidate()
            }
        }
        return super.onTouchEvent(event)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        // Forward hardware controller events to engine
        if (keyMapperEngine.onKeyEvent(event)) {
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (keyMapperEngine.onGenericMotionEvent(event)) {
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }
}
