# Fixes and Positioning Angle: OpenMapper

## 1. What they hate
- **Intrusive Ads:** Fullscreen interstitial ads interrupting key configuration in the middle of gaming sessions.
- **Paywalled Core Functionality:** Locking macros, combos, and basic sensitivity curves behind an ongoing VIP subscription ($15-20/yr).
- **Fragile Activation:** Wireless debugging drops when Wi-Fi is disconnected or phone reboots, requiring a tedious split-screen pairing process every time.
- **Camera Aim Jitter & Acceleration:** Inability to achieve true 1:1 raw mouse aiming due to forced software acceleration curves.

## 2. What is missing
- **One-Tap Shizuku Handshake:** Instant permission grant if Shizuku is already authorized, avoiding manual wireless debugging steps.
- **Offline JSON Profile Import & Export:** Direct file-based profile sharing so users own their keymaps without cloud account requirements.
- **Raw Input Aim Curve Toggle:** Option for 1:1 linear camera translation without artificial smoothing or acceleration.
- **Clean Overlay HUD:** Lightweight overlay with true transparency controls that never interferes with game touch responsiveness.

## 3. What is unsolved
- **Gamer-Centric Privacy & Reliability:** Existing tools rely on proprietary daemon binaries or closed PC software that trigger anti-cheat or fail across Android updates.

## 4. Fix Plan

| Fix | Solution | Size | Handled By |
| --- | --- | --- | --- |
| 1. Zero Ads Ever | Completely free and open utility without ad SDKs | S | Architecture & Design |
| 2. Free Macros & Combos | Include macro sequence editor and combo triggers in core local app | M | replica-build |
| 3. Seamless Shizuku Integration | Direct 1-tap bind to Shizuku IPC service with auto-reconnect | M | replica-build |
| 4. Raw Mouse Aim Mode | Add pointer capture toggle with configurable linear sensitivity | S | replica-build |
| 5. Offline JSON Profile Sync | Single-click export/import of `.keymap.json` files | S | replica-build |

## 5. The Angle

> **For mobile gamers who hate intrusive ads, recurring VIP subscriptions, and clunky pairing in keymappers like K2er, OpenMapper delivers a clean, 100% ad-free, open-source input mapper with instant Shizuku 1-tap activation and uncompromised raw mouse precision.**
