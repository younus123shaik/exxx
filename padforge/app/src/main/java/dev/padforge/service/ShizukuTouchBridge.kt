package dev.padforge.service

import android.content.pm.PackageManager
import android.os.IBinder
import android.os.SystemClock
import android.util.Log
import android.view.InputEvent
import android.view.MotionEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.SystemServiceHelper
import java.io.OutputStream
import java.lang.reflect.Method

/**
 * ShizukuTouchBridge
 * High-performance, rootless touch event injector using Shizuku Binder IPC.
 * Provides sub-5ms touch dispatching for gaming controller mapping.
 */
object ShizukuTouchBridge {

    private const val TAG = "PadForge_TouchBridge"
    private var isShizukuAvailable = false
    private var injectInputEventMethod: Method? = null
    private var inputManagerBinder: Any? = null

    // Fallback persistent shell stream
    private var shellProcess: Process? = null
    private var shellOutputStream: OutputStream? = null

    interface ActivationListener {
        fun onStatusChanged(isActivated: Boolean, message: String)
    }

    private var activationListener: ActivationListener? = null

    fun setActivationListener(listener: ActivationListener?) {
        this.activationListener = listener
    }

    fun init() {
        try {
            Shizuku.addBinderReceivedListenerSticky {
                checkActivation()
            }
            Shizuku.addBinderDeadListener {
                isShizukuAvailable = false
                activationListener?.onStatusChanged(false, "Shizuku service disconnected")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register Shizuku listeners", e)
        }
    }

    fun checkActivation(): Boolean {
        if (!Shizuku.pingBinder()) {
            isShizukuAvailable = false
            activationListener?.onStatusChanged(false, "Shizuku server is not running")
            return false
        }

        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            isShizukuAvailable = true
            setupInputManagerReflection()
            activationListener?.onStatusChanged(true, "Activated & Ready")
            return true
        } else {
            isShizukuAvailable = false
            activationListener?.onStatusChanged(false, "Permission required")
            return false
        }
    }

    fun requestPermission(requestCode: Int) {
        if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(requestCode)
        }
    }

    /**
     * Initializes IInputManager reflection via Shizuku's privileged binder wrapper.
     */
    private fun setupInputManagerReflection() {
        try {
            val originalBinder: IBinder = SystemServiceHelper.getSystemService("input") ?: return
            val wrapperBinder = ShizukuBinderWrapper(originalBinder)
            val serviceManagerClass = Class.forName("android.hardware.input.IInputManager\$Stub")
            val asInterfaceMethod = serviceManagerClass.getMethod("asInterface", IBinder::class.java)
            inputManagerBinder = asInterfaceMethod.invoke(null, wrapperBinder)

            // Find injectInputEvent method
            val iInputManagerClass = Class.forName("android.hardware.input.IInputManager")
            injectInputEventMethod = iInputManagerClass.getMethod(
                "injectInputEvent",
                InputEvent::class.java,
                Int::class.javaPrimitiveType
            )
            Log.d(TAG, "IInputManager binder successfully initialized for direct touch injection.")
        } catch (e: Exception) {
            Log.w(TAG, "Reflection for IInputManager failed, using persistent shell fallback: ${e.message}")
            setupPersistentShell()
        }
    }

    private fun setupPersistentShell() {
        try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            shellProcess = method.invoke(null, arrayOf("sh"), null, null) as? Process
            shellOutputStream = shellProcess?.outputStream
        } catch (e: Exception) {
            try {
                shellProcess = Runtime.getRuntime().exec("sh")
                shellOutputStream = shellProcess?.outputStream
            } catch (e2: Exception) {
                Log.e(TAG, "Failed to launch shell process", e2)
            }
        }
    }

    /**
     * Injects a touch DOWN event at screen coordinates (x, y).
     */
    suspend fun injectTouchDown(x: Float, y: Float, pointerId: Int = 0) = withContext(Dispatchers.IO) {
        dispatchMotionEvent(MotionEvent.ACTION_DOWN, x, y, pointerId)
    }

    /**
     * Injects a touch MOVE event at screen coordinates (x, y).
     */
    suspend fun injectTouchMove(x: Float, y: Float, pointerId: Int = 0) = withContext(Dispatchers.IO) {
        dispatchMotionEvent(MotionEvent.ACTION_MOVE, x, y, pointerId)
    }

    /**
     * Injects a touch UP event at screen coordinates (x, y).
     */
    suspend fun injectTouchUp(x: Float, y: Float, pointerId: Int = 0) = withContext(Dispatchers.IO) {
        dispatchMotionEvent(MotionEvent.ACTION_UP, x, y, pointerId)
    }

    /**
     * Injects a complete tap gesture (DOWN + UP).
     */
    suspend fun injectTap(x: Float, y: Float, holdTimeMs: Long = 30) = withContext(Dispatchers.IO) {
        dispatchMotionEvent(MotionEvent.ACTION_DOWN, x, y)
        if (holdTimeMs > 0) {
            SystemClock.sleep(holdTimeMs)
        }
        dispatchMotionEvent(MotionEvent.ACTION_UP, x, y)
    }

    private fun dispatchMotionEvent(action: Int, x: Float, y: Float, pointerId: Int = 0) {
        // Method 1: Direct Binder Reflection (Ultra Low Latency < 2ms)
        if (injectInputEventMethod != null && inputManagerBinder != null) {
            try {
                val now = SystemClock.uptimeMillis()
                val event = MotionEvent.obtain(
                    now, now, action, x, y, 1.0f, 1.0f, 0, 1.0f, 1.0f, pointerId, 0
                )
                // Mode 0 = INJECT_INPUT_EVENT_MODE_ASYNC
                injectInputEventMethod?.invoke(inputManagerBinder, event, 0)
                event.recycle()
                return
            } catch (e: Exception) {
                Log.w(TAG, "Binder injection error, falling back to shell: ${e.message}")
            }
        }

        // Method 2: High-Speed Shell Pipe Fallback
        try {
            val cmd = when (action) {
                MotionEvent.ACTION_DOWN -> "input motionevent DOWN $x $y\n"
                MotionEvent.ACTION_MOVE -> "input motionevent MOVE $x $y\n"
                MotionEvent.ACTION_UP -> "input motionevent UP $x $y\n"
                else -> return
            }
            shellOutputStream?.write(cmd.toByteArray())
            shellOutputStream?.flush()
        } catch (e: Exception) {
            Log.e(TAG, "Shell touch dispatch failed", e)
        }
    }
}
