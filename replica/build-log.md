# Build Log: PadForge

Rebuild of K2er input mapper core features as an open-source, ad-free, non-paywalled utility.

## Milestone 1: Core Shell & Input Architecture
- **Date:** 2026-11-28
- **Status:** Complete
- **Components Built:**
  - `ShizukuTouchBridge.kt`: Low-latency touch injection using `IInputManager` reflection via Shizuku Binder IPC.
  - `HardwareInputManager.kt`: Real-time controller detection for Xbox, DualSense, Switch, and Keyboards/Mice.
  - `MacroEngine.kt`: Multi-step macro sequence runner, combo chords, and configurable CPS turbo tapping (all VIP features unlocked).
  - `KeyMapperEngine.kt`: Analog stick coordinate translation and camera look panning.
  - `OverlayService.kt` & `OverlayCanvasView.kt`: In-game floating HUD canvas (`TYPE_APPLICATION_OVERLAY`).
  - `ProfileRepository.kt`: Offline JSON export and import of `.keymap.json` profiles.
  - `MainActivity.kt`: Dashboard with activation status, device status, and overlay launch.
