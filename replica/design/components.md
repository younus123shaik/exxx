# Component Specs: OpenMapper

## StatusBadge
- **variants:** connected, disconnected, warning
- **states:** default
- **tokens:** text sm/500, radius pill, bg surface, border border
- **a11y:** aria-label describes status (e.g., "Shizuku service active")
- **used on:** S01, S02

## GameCard
- **variants:** default (dashboard card), compact (library list)
- **states:** default, hover, active, focused
- **tokens:** bg surface, border border, radius md, text base/600
- **a11y:** Role button, keyboard focusable with visible focus ring
- **used on:** S01, S04

## FloatingPill (HUD Handle)
- **variants:** collapsed (semi-transparent edge pill), expanded (toolbar)
- **states:** idle, dragging, open
- **tokens:** bg surface (80% opacity), radius pill, shadow pop
- **a11y:** Screen overlay token, non-intrusive drag handle
- **used on:** S05

## KeyWidget
- **variants:** tap, joystick-left, joystick-right-aim, macro, smart-cast
- **states:** unassigned, assigned, selected, dragging
- **tokens:** radius pill, border accent, text-mono, on-accent label
- **a11y:** Touch target minimum 48dp, visual label for hardware key bound
- **used on:** S05

## InputBinderModal
- **variants:** key-listener dialog, property sheet
- **states:** default, listening-for-input, conflict-warning
- **tokens:** bg surface, border border, shadow pop, radius lg
- **a11y:** Traps focus while listening for controller input, ESC / Back cancels
- **used on:** S06

## SensitivitySlider
- **variants:** linear, curved
- **states:** default, active, disabled
- **tokens:** track surface, fill accent, thumb accent
- **a11y:** Range input with aria-valuenow and step increments
- **used on:** S06, S08
