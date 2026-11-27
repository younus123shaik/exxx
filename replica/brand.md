# Brand Guide: PadForge

Rebranding of the input mapping utility into an independent open product.

## 1. Name Candidates & Screening

| Name | Style | Trademark Screening (Class 9/42) | Domain Check | App Store / Play Status |
| --- | --- | --- | --- | --- |
| **PadForge** (Recommended) | Compound | Clear in USPTO/WIPO (gaming utilities) | padforge.dev / padforge.io | Clear |
| TapWeaver | Metaphor | Clear | tapweaver.app | Clear |
| GridPad | Descriptive | Used in industrial tablet sector | gridpad.io taken | Potential conflict |
| VectraKey | Invented | Clear | vectrakey.com | Clear |
| FreeBind | Descriptive | Clear | freebind.app | Clear |

## 2. Palette & Visual Identity

- **Background (`bg`):** `#0e1117` (Deep Obsidian)
- **Card Surface (`surface`):** `#161b22` (Graphite)
- **Primary Brand Accent (`accent`):** `#58a6ff` (Precision Cyan-Blue)
- **Contrast Check:** Passed with 0 AA failures via `replica-design/contrast.py`.

## 3. Logo Brief

- **Concept:** A minimalist geometric game controller D-pad fusing into a crisp digital touch crosshair.
- **Style:** Flat vector monogram + wordmark.
- **Sizes:** 1024x1024 adaptive icon (Android foreground/background layers) and 32x32 favicon.
- **Rule:** Must not resemble K2er's red/orange stylized logo.

## 4. Voice and Tone

- **Direct, not blunt:** "Ready to map. Connect any controller and launch your game."
- **Technical, not jargon-heavy:** Explain latency and deadzones clearly without confusing beginners.
- **Honest & Respectful:** No fake VIP urgency banners, zero interstitial spam.

## 5. Rebrand Sweep

Run `python3 replica-brand/sweep.py . --config replica/brand.json` to guarantee zero target app artifacts in the codebase.
