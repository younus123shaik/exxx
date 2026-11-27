# Architecture: OpenMapper (Clean Rebuild of K2er Core Features)

## Stack

| layer | choice | why |
| --- | --- | --- |
| Mobile Platform | Android (Kotlin + Jetpack Compose) | Native performance, required for system overlay window and low-latency input handling |
| Touch Injection Engine | Shizuku API (Moe Shizuku) + Wireless ADB | Non-root touch event injection without app-cloning or risk of game account bans |
| Input Subsystem | Android `InputManager` + `KeyEvent` / `MotionEvent` | Native hardware support for Bluetooth/USB gamepads (Xbox, DualShock/Sense, Switch) and HID mouse/keyboard |
| Local Database | SQLite via Android Room ORM | Zero-latency local storage for game profiles, custom keymaps, and macro steps |
| Optional Backend / Cloud | Supabase or lightweight Cloudflare Worker API | Optional community preset sharing and cloud backup; fully functional offline |
| UI Design Tokens | Jetpack Compose Theme & Material 3 | Accessible, clean typography, system dark theme, configurable HUD transparency |

## Schema

Tables: 5 (devices, games, profiles, key_mappings, macro_steps).
See `replica/schema.sql` for complete SQL definitions with check constraints and indices.

## API (Local Engine & Cloud Presets)

| method path | does | who | input | output | flow |
| --- | --- | --- | --- | --- | --- |
| Local: `InputService.bindDevice()` | Detects & registers connected controller | App Service | `InputDevice` | Device metadata | F01 |
| Local: `ShizukuTouchBridge.inject()` | Injects touch down/move/up events | Input Service | `(x, y, action, pointerId)` | Boolean success | F03 |
| Local: `ProfileStore.saveKeymap()` | Persists widget positions & bindings | UI / Overlay | `ProfileDTO` | Profile ID | F03 |
| GET `/api/presets/{packageName}` | Lists verified community presets | Public | `packageName` | `List<KeymapPreset>` | F02 |
| POST `/api/presets` | Shares user preset with community | Authenticated | `KeymapPresetDTO` | Preset ID | F02 |

## The parts that bite

- **Touch Injection Latency:** Calling high-frequency ADB commands directly via shell (`input tap`) creates ~50-100ms latency. Solution: Use direct binder IPC via Shizuku (`IWindowManager.injectInputEvent` or `InputManager.injectInputEvent`) for sub-5ms touch response.
- **Overlay Window Permissions:** Android 11+ aggressively restricts `SYSTEM_ALERT_WINDOW` and background foreground services. Must request `FOREGROUND_SERVICE_SPECIAL_USE` and maintain sticky foreground notification.
- **Wireless Debugging Port Jitter:** On Android 11+, the Wireless Debugging port changes on every Wi-Fi reconnect. Using Shizuku eliminates manual port re-entry after initial setup.
- **Mouse Aiming vs Native Pointer:** Capturing mouse movement without showing standard Android pointer requires `View.requestPointerCapture()` when aiming mode is toggled.

## Build order

1. **Vertical slice:** Gamepad detection (`InputManager`), Shizuku handshake check, single touch injection on screen tap.
2. **Must-haves:**
   - S01 Dashboard & S02 Activation Center
   - S05 In-Game Floating HUD Canvas
   - L-Stick / WASD virtual joystick mapping
   - R-Stick / Mouse Aim camera control
   - S07 Profile Manager (Room SQLite)
3. **Should-haves:**
   - Turbo / rapid-fire tap frequency
   - Combo bindings & Macro sequence recorder
   - Floating widget opacity slider
   - JSON export & import
4. **Fixes from replica-entrepreneur:**
   - 100% ad-free experience
   - Direct 1-tap Shizuku activation (no convoluted split-screen manual code needed)
   - Zero paywalled core mapping features
