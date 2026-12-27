# CrackGauge — Design Identity & Anti-Slop Specification

## 1. Visual Archetype
**Architectural Blueprint & Structural Field Log** — inspired by Mitutoyo crack-comparator cards, structural engineer drafting pads, and physical site-inspection clipboards. Crisp drafting-board surfaces, millimeter ruler ticks, sharp hairline dividers (`1.dp`), tabular monospace measurements, and zero generic purple Material templates.

## 2. Verified Brand Color System (WCAG AA >= 4.5:1)
- **Light Mode (Drafting Paper)**
  - Surface / Background: `#F6F7F4` (`surfaceContainer`: `#ECEEE8`, `surfaceContainerHigh`: `#E3E6DE`)
  - Primary (Drafting Terracotta Ink): `#B54513` (`onPrimary`: `#FFFFFF`, contrast **5.50:1**; brand accent stroke/gauge `#D95D24` paired with `#12161A` ink at **4.84:1**)
  - Secondary (Blueprint Steel): `#1F5E78` (`onSecondary`: `#FFFFFF`, contrast **7.18:1**)
  - Tertiary (Amber Caution / Active Monitor): `#8A5200` (`onTertiary`: `#FFFFFF`, contrast **6.12:1**)
  - Error (Urgent Structural Referral): `#B3261E` (`onError`: `#FFFFFF`, contrast **5.98:1**)
  - Text Ink: `#14191D` (`onSurface`, contrast **16.1:1** on `#F6F7F4`) & `#434D54` (`onSurfaceVariant`, contrast **7.8:1**)
- **Dark Mode (Field Darkroom)**
  - Surface / Background: `#12161A` (`surfaceContainer`: `#1B2127`, `surfaceContainerHigh`: `#242B33`)
  - Primary: `#F48554` (`onPrimary`: `#240A00`, contrast **6.9:1**)
  - Secondary: `#73C6E8` (`onSecondary`: `#002736`, contrast **8.9:1**)
  - Tertiary: `#F3B552` (`onTertiary`: `#291700`, contrast **9.4:1**)
  - Error: `#F28B82` (`onError`: `#3B0907`, contrast **7.3:1**)
  - Text Ink: `#ECEFE9` (`onSurface`, contrast **14.5:1** on `#12161A`) & `#B5BFC8` (`onSurfaceVariant`, contrast **9.1:1**)
- **Material You Dynamic Color:** Optional toggle in Pro & Sync settings (`useDynamicColor = false` by default so the Architectural Blueprint palette defines screenshots and first launch).

## 3. Typography Pairing
- **Display & Headers:** `Space Grotesk` (`res/font/space_grotesk.ttf`) — geometric technical authority.
- **Metrics, Width (mm), Shear Angle (deg), Timestamps:** `IBM Plex Mono` (`res/font/ibm_plex_mono_regular.ttf` / `ibm_plex_mono_semibold.ttf`) with `fontFeatureSettings = "tnum"` on every numeric metric, ruler scale, and risk score.
- **Font Scaling:** Verified up to `150%` (`1.5f`) fontScale using flexible `FlowRow`, `Modifier.weight(1f)` + `minHeightIn(min = 48.dp)` touch targets, and vertical scrolling so labels never clip or overlap.

## 4. Navigation Paradigm: Split-Pane Field Clipboard
- **Compact Phones (< 600dp):** 4-station bottom navigation bar (`Gauge`, `Clipboard`, `Field Key`, `Pro & Sync`) with immediate offline launch into the live Crack-Card Gauge + Triage workspace (zero login wall, zero onboarding carousel).
- **Tablets / Landscape (>= 600dp):** True **Split-Pane Field Clipboard** with a compact `NavigationRail`, a left measurement/clipboard pane (45% width), and a right structural triage & inspector sheet pane (55% width).

## 5. Signature Interactive Compose `Canvas` Control
- **Interactive Crack-Card Gauge & Shear-Vector Overlay (`CrackCardGaugeCanvas`):**
  - Calibrated millimeter crack-width comparator ruler bars (`0.2 mm` to `8.0 mm`) with hairline architectural ticks and draggable caliper line.
  - Shear-angle & mortar pattern overlay (`0°` horizontal shear, `45°` settlement diagonal, `90°` vertical shrinkage, stair-step CMU/brick mortar profile).
  - Haptic threshold clicks (`HapticFeedbackType.TextHandleMove`) when crossing ASHI/ACI band boundaries (`0.5 mm`, `1.5 mm`, `3.0 mm`, `5.0 mm`).

## 6. Native Android Superpower
1. **CameraX Torch-Locked Macro Reticle:** Live macro camera reticle with hardware torch toggle and tap-to-focus directly behind the transparent Crack-Card Gauge overlay, plus local photo capture (gracefully degrades to sample/imported photo or manual gauge when camera hardware is unavailable or permission is declined).
2. **Static App Shortcut (`New Room Defect`) + Jetpack Glance Home Screen Widget:** 1-tap shortcut into room defect logging and a Glance widget displaying active property defect tally, peak triage tier, and quick capture launch.
