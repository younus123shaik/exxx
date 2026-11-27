# Recon map: K2er Gamepad Keyboard Mapper (Android)

Scope: Core Android input mapping engine and game profile manager (gamepad/keyboard/mouse to touch overlay via Shizuku/Wireless Debugging)
For: Mobile gamers seeking a native, ban-safe, clean gamepad/keyboard mapping utility without aggressive ads or paywalls
Date: 2026-11-28

## Sources

| # | source | URL | notes |
| --- | --- | --- | --- |
| 1 | Google Play Store listing | https://play.google.com/store/apps/details?id=com.k2tap.master | Feature pitch, screenshots, permission list |
| 2 | Official Help / Docs | https://k2er.com | Wireless debugging activation guides, pairing instructions, keymap setup tutorials |
| 3 | Package metadata & permissions | com.k2tap.master_0.4.130.xapk | SDK target, Shizuku permission `moe.shizuku.manager.permission.API_V23`, `SYSTEM_ALERT_WINDOW` |
| 4 | Public Video Tutorials & Walkthroughs | YouTube ("K2er activation guide", "K2er keymapping tutorial") | Visual step-by-step HUD interaction, button placement, stick calibration |
| 5 | Public Reviews & Community Forums | Reddit (r/AndroidGaming), AppBrain, Chrome-Stats | User complaints regarding paywalled features, ads, activation dropouts, and mouse acceleration |

## Core loop

Connect a controller or keyboard/mouse, pair via Shizuku/Wireless Debugging for touch injection, launch an installed game with a floating HUD, map physical buttons to on-screen touch positions, and play native games with hardware controls.

## Screens

| ID | screen | route / how to reach | purpose | key components | states seen |
| --- | --- | --- | --- | --- | --- |
| S01 | Home / Game Dashboard | Default launch screen | Show activation status, connected peripherals, and launchable games | Device Status Card, Activation Banner, Game Grid, Add Game FAB | unactivated, activated, no devices connected, gamepad connected |
| S02 | Activation Center | Tap "Not Activated" banner on S01 | Guide user through Wireless Debugging pairing code or Shizuku permission | Step indicator (1/3, 2/3, 3/3), Shizuku One-Tap Connect button, Split-screen tutorial | disconnected, waiting for pairing, pairing failed, activated |
| S03 | Hardware Tester & Calibrator | Tap connected device card on S01 | Test physical buttons and calibrate analog stick deadzones | Gamepad Controller Wireframe, Button Press Indicator, Stick X/Y Axis Chart | idle, button pressed, trigger axis active, stick calibrated |
| S04 | Game Picker / Library | Tap "+ Add Game" on S01 | Select installed games to add to K2er dashboard | App list search bar, package list item with icon, toggle switch | loading, empty search, populated list |
| S05 | In-Game Floating HUD Canvas | Floating icon tap inside running game | Overlay interface allowing users to place, move, and edit touch widgets | Floating Icon Pill, Widget Palette (L-Stick, R-Stick, Tap, Macro), Canvas Grid | collapsed icon, expanded editor, active gameplay |
| S06 | Key Property Inspector | Tap any placed widget on S05 | Configure properties of a specific mapping widget | Key Binding Listener, Tap/Hold/Turbo Segmented Control, Sensitivity Slider, Deadzone Slider | default, listening for key, macro steps editor |
| S07 | Profile Manager | Tap "Profiles" icon on S05 or S01 | Save, duplicate, or switch mapping profiles for the current game | Profile Card, "Save New", "Cloud Preset", "Export/Import" buttons | default profile, custom saved, cloud list |
| S08 | Settings & VIP | Bottom Nav / Top Bar gear icon | App settings (HUD opacity, vibration) and VIP subscription options | Opacity Slider, Language Picker, VIP Tier Card, Restore Purchases | free tier with ads, VIP active |

## Flows

```
F01 Initial Setup & Activation
    S01 Dashboard -> S02 Activation Center -> Grant Shizuku / Wireless Debugging -> S01 Activated Status
    happy path clicks: 4
    edge: pairing code expired, wireless debugging disabled, Wi-Fi disconnected

F02 Add Game & Launch with Mapping
    S01 Dashboard -> S04 Game Picker -> Select game -> S01 -> Tap Game to Launch -> S05 Floating HUD shows over game
    happy path clicks: 3
    edge: accessibility or overlay permission revoked

F03 Map Controls on Canvas
    S05 Expand HUD -> Drag L-Stick to virtual D-pad -> Drag Tap Widget to Shoot button -> S06 Bind to 'R2' -> Save
    happy path clicks: 5
    edge: key conflict, widget placed off-screen, unsupported input key

F04 Calibrate Controller Deadzones
    S01 Dashboard -> S03 Hardware Tester -> Rotate analog sticks -> Adjust deadzone threshold -> Save
    happy path clicks: 3
    edge: stick drift detected
```

## Components

| component | variants | states | used on |
| --- | --- | --- | --- |
| StatusBadge | connected, disconnected, warning | default | S01, S02 |
| GameCard | default, active, compact | default, pressed, hover | S01, S04 |
| FloatingPill | collapsed, expanded | idle, dragging, open | S05 |
| KeyWidget | tap, joystick, aim-stick, macro, smart-cast | unassigned, assigned, selected, dragging | S05 |
| InputBinderModal | key-listener, slider-config | listening, configured, error | S06 |
| SegmentedControl | 2-option, 3-option | selected, unselected | S06, S07 |
| SensitivitySlider | horizontal with value badge | default, active, disabled | S06, S08 |
| ActionButton | primary, secondary, danger, ghost | default, active, disabled, loading | all |

## Inferred data model

```
DeviceProfile   id, name, device_type (gamepad | keyboard | mouse), vendor_id, product_id, deadzones (json)
                evidence: S03 Hardware Tester, InputManager API
                confidence: high

GameProfile     id, package_name, game_title, active_preset_id, icon_uri
                evidence: S01 Dashboard, S04 Game Picker
                confidence: high

KeymapPreset    id, game_profile_id, preset_name, created_at, updated_at, is_cloud
                evidence: S07 Profile Manager, cloud preset lists
                confidence: high

KeymapNode      id, preset_id, node_type (tap | joystick | aim_stick | macro | moba), 
                screen_x, screen_y, radius, hardware_code, modifier_code, 
                properties (json: sensitivity, deadzone, turbo_rate, macro_sequence)
                evidence: S05 Canvas, S06 Property Inspector
                confidence: high

UserConfig      id, overlay_opacity, activation_method (shizuku | wireless_adb), 
                is_vip, show_floating_ball
                evidence: S08 Settings, manifest permissions
                confidence: high
```

Relationships: GameProfile 1-n KeymapPreset, KeymapPreset 1-n KeymapNode

## Feature matrix

See `features.csv`. Must: 10, should: 6, could: 3, skip: 1.

## Out of scope (cannot or should not be cloned)

- Proprietary K2er branding, logos, icons, and copyrighted UI assets
- Closed-source companion PC activation software (we leverage open Shizuku protocol and standard Wireless ADB)
- Proprietary cloud backend servers (clean-room open API & local SQLite storage instead)

## Size

Screens 8, flows 4, entities 5. Hard parts: low-latency touch injection via Shizuku/ADB, floating overlay lifecycle with Android permission management, multi-touch gesture emulation. Size: M (a few weeks).
