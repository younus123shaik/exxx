package dev.padforge.input

import android.content.Context
import android.hardware.input.InputManager
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import dev.padforge.model.ConnectedDevice
import java.util.concurrent.CopyOnWriteArrayList

/**
 * HardwareInputManager
 * Detects connected controllers (Xbox, PS4/PS5, Switch, GameSir) and Keyboards/Mice.
 * Tracks key chords and stick axes.
 */
class HardwareInputManager(context: Context) : InputManager.InputDeviceListener {

    private val inputManager = context.getSystemService(Context.INPUT_SERVICE) as InputManager
    val connectedDevices = CopyOnWriteArrayList<ConnectedDevice>()

    interface DeviceChangeListener {
        fun onDevicesUpdated(devices: List<ConnectedDevice>)
    }

    var listener: DeviceChangeListener? = null

    init {
        inputManager.registerInputDeviceListener(this, null)
        refreshDevices()
    }

    fun refreshDevices() {
        connectedDevices.clear()
        val deviceIds = inputManager.inputDeviceIds
        for (id in deviceIds) {
            val dev = inputManager.getInputDevice(id) ?: continue
            if (dev.isVirtual) continue

            val sources = dev.sources
            val isGamepad = (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                            (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
            val isKeyboard = (sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD
            val isMouse = (sources and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE

            if (isGamepad || isKeyboard || isMouse) {
                connectedDevices.add(
                    ConnectedDevice(
                        id = dev.id,
                        name = dev.name,
                        isGamepad = isGamepad,
                        isKeyboard = isKeyboard,
                        isMouse = isMouse
                    )
                )
            }
        }
        listener?.onDevicesUpdated(connectedDevices)
    }

    override fun onInputDeviceAdded(deviceId: Int) = refreshDevices()
    override fun onInputDeviceRemoved(deviceId: Int) = refreshDevices()
    override fun onInputDeviceChanged(deviceId: Int) = refreshDevices()

    fun destroy() {
        inputManager.unregisterInputDeviceListener(this)
    }
}
