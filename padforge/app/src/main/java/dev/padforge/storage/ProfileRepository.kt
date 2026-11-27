package dev.padforge.storage

import android.content.Context
import android.view.KeyEvent
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dev.padforge.model.KeyNode
import dev.padforge.model.KeymapProfile
import dev.padforge.model.NodeType
import java.io.File

/**
 * ProfileRepository
 * Handles offline profile persistence and portable JSON export/import.
 */
class ProfileRepository(private val context: Context) {

    private val gson = Gson()
    private val profilesDir = File(context.filesDir, "profiles").apply { mkdirs() }

    fun saveProfile(profile: KeymapProfile) {
        val file = File(profilesDir, "${profile.gamePackage}.json")
        file.writeText(gson.toJson(profile))
    }

    fun loadProfile(gamePackage: String): KeymapProfile {
        val file = File(profilesDir, "$gamePackage.json")
        if (file.exists()) {
            try {
                return gson.fromJson(file.readText(), KeymapProfile::class.java)
            } catch (e: Exception) {
                // fall back to default
            }
        }
        return createDefaultProfile(gamePackage)
    }

    private fun createDefaultProfile(gamePackage: String): KeymapProfile {
        val profile = KeymapProfile(
            id = "profile_$gamePackage",
            gamePackage = gamePackage,
            name = "Default Mapping",
            isDefault = true
        )
        // Add Left Stick (Default movement)
        profile.nodes.add(
            KeyNode(
                id = "node_lstick",
                nodeType = NodeType.JOYSTICK_LEFT,
                screenX = 350f,
                screenY = 750f,
                radius = 120f,
                keyCode = 0
            )
        )
        // Add Right Stick (Default camera look)
        profile.nodes.add(
            KeyNode(
                id = "node_rstick",
                nodeType = NodeType.JOYSTICK_RIGHT_AIM,
                screenX = 1700f,
                screenY = 700f,
                radius = 160f,
                keyCode = 0,
                sensitivity = 1.0f
            )
        )
        // Add Primary Action (A button / Space)
        profile.nodes.add(
            KeyNode(
                id = "node_btn_a",
                nodeType = NodeType.TAP,
                screenX = 1800f,
                screenY = 850f,
                radius = 55f,
                keyCode = KeyEvent.KEYCODE_BUTTON_A
            )
        )
        saveProfile(profile)
        return profile
    }

    fun exportToJson(profile: KeymapProfile): String {
        return gson.toJson(profile)
    }

    fun importFromJson(jsonString: String): KeymapProfile? {
        return try {
            val profile = gson.fromJson(jsonString, KeymapProfile::class.java)
            saveProfile(profile)
            profile
        } catch (e: Exception) {
            null
        }
    }
}
