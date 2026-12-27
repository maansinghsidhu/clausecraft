# ClauseCraft — Design Identity (`docs/DESIGN_IDENTITY.md`)

- **App Name:** ClauseCraft (`com.northfield.clausecraft`)
- **Archetype:** **Vivid Expressive** — Creator Studio Folio with Crisp Violet & Emerald Risk Tokens
- **Navigation Paradigm:** **Bottom-Sheet Risk Heatmap & Inline Clause Drawer** (Zero generic bottom tab bar — focused single-stage contract studio with inline expandable clause drawers, modal 8-pillar risk heatmap drawer, vault/deadlines sheet, and Pro AI redline packet sheet).

## 1. Verified Light & Dark Color System (`>= 4.5:1` WCAG Contrast)

### Light Theme (Studio Folio Paper)
- `background` / `surface`: `#FAF8FF`
- `surfaceContainerLow`: `#F3EFFD`
- `surfaceContainer`: `#EBE5FA`
- `surfaceContainerHigh`: `#E2DAF7`
- `onBackground` / `onSurface`: `#181426` (~16.5:1 on `#FAF8FF`)
- `onSurfaceVariant`: `#4B4362` (~8.3:1 on `#FAF8FF`)
- `primary`: `#6D28D9` (`onPrimary`: `#FFFFFF` ~7.1:1)
- `primaryContainer`: `#EDE9FE` (`onPrimaryContainer`: `#2E1065` ~13.1:1)
- `secondary`: `#059669` (`onSecondary`: `#021A12` ~4.96:1)
- `secondaryContainer`: `#D1FAE5` (`onSecondaryContainer`: `#064E3B` ~9.6:1)
- `tertiary` (Caution Amber): `#B45309` (`onTertiary`: `#FFFFFF` ~5.02:1)
- `tertiaryContainer`: `#FEF3C7` (`onTertiaryContainer`: `#78350F` ~9.3:1)
- `error` (Trap Red): `#B91C1C` (`onError`: `#FFFFFF` ~6.47:1)
- `errorContainer`: `#FEE2E2` (`onErrorContainer`: `#7F1D1D` ~8.7:1)
- `outline`: `#7E7398`, `outlineVariant`: `#D7CEF0`

### Dark Theme (Studio Folio Night)
- `background` / `surface`: `#121118`
- `surfaceContainerLow`: `#1A1823`
- `surfaceContainer`: `#221F2E`
- `surfaceContainerHigh`: `#2C283B`
- `onBackground` / `onSurface`: `#F4F1FF` (~16.2:1 on `#121118`)
- `onSurfaceVariant`: `#C4BBD9` (~9.5:1 on `#121118`)
- `primary`: `#A78BFA` (`onPrimary`: `#1E0B4B` ~7.5:1)
- `primaryContainer`: `#4C1D95` (`onPrimaryContainer`: `#EDE9FE` ~9.8:1)
- `secondary`: `#34D399` (`onSecondary`: `#022C22` ~10.8:1)
- `secondaryContainer`: `#064E3B` (`onSecondaryContainer`: `#D1FAE5` ~9.6:1)
- `tertiary`: `#FBBF24` (`onTertiary`: `#2E1900` ~10.4:1)
- `tertiaryContainer`: `#78350F` (`onTertiaryContainer`: `#FEF3C7` ~8.6:1)
- `error`: `#FCA5A5` (`onError`: `#450A0A` ~9.2:1)
- `errorContainer`: `#7F1D1D` (`onErrorContainer`: `#FEE2E2` ~8.1:1)
- `outline`: `#968BB0`, `outlineVariant`: `#3D3652`

*Material You Dynamic Color:* Disabled by default to preserve ClauseCraft's unmistakable Violet/Emerald brand identity; available as an opt-in toggle in Settings.

## 2. Typography Pairing & Tabular Numerals
- **Display (`displayLarge`..`headlineMedium`):** `Fraunces` (Editorial Display serif, variable/semibold) for studio titles, Deal Safety Score hero, and clause folio headings.
- **UI & Body (`titleMedium`..`bodySmall`):** `Inter` for clean high-legibility contract excerpts, risk explanations, and redline diffs.
- **Clause IDs & Metrics (`labelMedium` / numeric overlays):** `Fira Code` + `fontFeatureSettings = "tnum"` on ALL numeric scores, hourly rates (`$/hr`), revision counts, Net-days, and kill-fee percentages so interactive canvas scrubbers never jitter horizontally.
- **Font Scaling:** Tested up to `1.5x` (`150%`) `fontScale` with `FlowRow` / wrap-aware chips and non-clipped metric cards.

## 3. Signature Interactive Compose `Canvas` Control
- **`ContractRiskHeatstripAndYieldCanvas`**:
  1. **8-Pillar Contract Risk Heatstrip:** 8 clickable vector heat segments (`Work-for-Hire`, `Perpetual License`, `Kill Fee`, `Net Terms`, `Non-Compete`, `Revisions`, `Indemnity`, `Portfolio`) encoded by semantic risk color + icon/score badge, with spring-animated focus ring (`spring(dampingRatio = 0.65f, stiffness = 420f)`).
  2. **Scope-Creep Yield Curve:** Interactive Compose `Canvas` plotting Effective Hourly Rate (`$/hr`) across `0..8` revision loops, a dashed Kill-Fee break-even floor, and a Net-Days cash-wait drag gradient. Dragging horizontally updates revision count; dragging vertically (or adjusting Net-Days scrubber/steppers) animates take-home rate with `HapticFeedbackType.TextHandleMove` ticks and `animateFloatAsState`.

## 4. Native Android Superpowers
1. **Android Share Sheet & Open-With Intent Receiver (`ACTION_SEND`, `ACTION_VIEW`):** Accepts `application/pdf`, `text/plain`, and `image/*` contracts directly from Gmail, Slack, and Google Drive.
2. **Jetpack Glance Home Screen Widget (`DeadlineGlanceWidget`):** Shows upcoming Net-30 / Kill-Fee contract deadlines, Deal Safety Score pill, and one-tap deep link to open the active contract in ClauseCraft.
3. **Static App Shortcuts (`shortcuts.xml`):** Quick-launch actions for *Scan New Contract* and *Open Revision Simulator*.
