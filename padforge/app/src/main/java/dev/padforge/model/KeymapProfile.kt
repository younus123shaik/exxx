package dev.padforge.model

import com.google.gson.annotations.SerializedName

data class KeymapProfile(
    @SerializedName("id") val id: String,
    @SerializedName("gamePackage") val gamePackage: String,
    @SerializedName("name") val name: String,
    @SerializedName("nodes") val nodes: MutableList<KeyNode> = mutableListOf(),
    @SerializedName("isDefault") var isDefault: Boolean = false
)

enum class NodeType {
    @SerializedName("tap") TAP,
    @SerializedName("joystick_left") JOYSTICK_LEFT,
    @SerializedName("joystick_right_aim") JOYSTICK_RIGHT_AIM,
    @SerializedName("macro") MACRO,
    @SerializedName("turbo") TURBO,
    @SerializedName("moba_cast") MOBA_CAST
}

data class KeyNode(
    @SerializedName("id") val id: String,
    @SerializedName("nodeType") val nodeType: NodeType,
    @SerializedName("screenX") var screenX: Float,
    @SerializedName("screenY") var screenY: Float,
    @SerializedName("radius") var radius: Float = 60f,
    @SerializedName("keyCode") var keyCode: Int,
    @SerializedName("modifierKeyCode") var modifierKeyCode: Int = 0,
    @SerializedName("turboCps") var turboCps: Int = 10,
    @SerializedName("sensitivity") var sensitivity: Float = 1.0f,
    @SerializedName("deadzone") var deadzone: Float = 0.15f,
    @SerializedName("macroSteps") val macroSteps: MutableList<MacroStep> = mutableListOf()
)

data class MacroStep(
    @SerializedName("stepOrder") val stepOrder: Int,
    @SerializedName("action") val action: String, // "down", "up", "delay", "move"
    @SerializedName("x") val x: Float = 0f,
    @SerializedName("y") val y: Float = 0f,
    @SerializedName("delayMs") val delayMs: Long = 0L
)

data class ConnectedDevice(
    val id: Int,
    val name: String,
    val isGamepad: Boolean,
    val isKeyboard: Boolean,
    val isMouse: Boolean
)
