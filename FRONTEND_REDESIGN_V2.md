# SmartSpend frontend redesign, v2: warm dark, editorial, calm

Scope: `Frontend/smartspend` (React Native 0.87, plain JSX). Visual changes only: no API, auth, navigation,
state or business-logic changes. Backend is read-only. Nothing is committed.

This replaces `FRONTEND_REDESIGN_PLAN.md` and `REDESIGN_STEP_1.md`, which were only read here to learn the
screens. The old dark navy + teal theme (`src/theme/colors.js`, `src/theme/tokens.js`) is deleted.

---

## 1. Decisions

| # | Decision | Why |
|---|---|---|
| D1 | **No new font.** Inter (already bundled) does everything, with `fontVariant: ['tabular-nums']` for numbers. JetBrains Mono is no longer used. | No native rebuild needed. Contrast comes from size, weight and spacing. The two JetBrains Mono `.ttf` files stay in `assets/fonts` and `android/app/src/main/assets/fonts` for now. Removing them needs a native rebuild, so that is left to you. |
| D2 | **"Add" opens the AI chat.** | There is no add-expense screen or create API in the frontend. The dashboard gets one clear "Add" action in its hero. The other tabs keep a small flat apricot add button. Both go to the existing `Chat` route. |
| D3 | **Dashboard shows `categorySpending`** as horizontal bars. | It is already in the dashboard response but was never shown. No API change. |
| D4 | **Dashboard drops the saving-goal cards.** The budget overview becomes one quiet line plus a thin bar. | The brief lists hero, income/expenses, categories and recent transactions. Goals have their own tab. |
| D5 | **Filters become a slim filter bar plus a bottom sheet.** No chip rows. | Same filter state and options as before. Only the picker UI changes. No free-text search is added, because that would be new state and logic. |
| D6 | **Muted text is `#8E8497`, not `#7F7589`.** | `#7F7589` is only 4.08:1 on the background (fails AA for small text). `#8E8497` is 5.0:1 on the background and 4.55:1 on the raised surface. |
| D7 | **Budget status:** On track (< 75%), Close (75–99%), Over (≥ 100%). The bar is neutral, then amber, then coral. | "Amber then coral as it fills". Gold stays reserved for income and positive values, apricot for actions. |

Contrast on `#1A1620`: cream 15.0, secondary 7.9, muted 5.0, apricot 8.6, coral 6.1, gold 11.6, amber 9.1, danger 4.7.
Ink text on apricot: 8.6.

---

## 2. Theme: `src/theme/`

One folder, imported as `import { colors, spacing, radii, type, layout } from '../theme'`.

```
src/theme/colors.js       palette (the only place hex values live)
src/theme/spacing.js      spacing scale + layout constants
src/theme/radii.js        corner radii
src/theme/typography.js   font families + text styles
src/theme/index.js        re-exports everything
```

### Colors
| token | value | use |
|---|---|---|
| `bg` | `#1A1620` | screen background, tab bar, status bar |
| `surface` | `#241E2B` | raised: assistant bubble, input fill, toasts, sheets |
| `surfaceHigh` | `#2E2736` | pressed rows, progress track, sheet handle |
| `hairline` | `#3A3243` | dividers, underlines, borders |
| `text` | `#F1EBE1` | primary text |
| `textSecondary` | `#B3A9BA` | secondary text, inactive tab |
| `textMuted` | `#8E8497` | labels, meta, placeholders |
| `accent` | `#F0A35E` | primary button, active tab, user bubble, key highlight |
| `onAccent` | `#1A1620` | text and icons on accent |
| `expense` | `#E07A6B` | expense amounts, over budget |
| `income` | `#E8CE8A` | income amounts, positive, goal progress |
| `warning` | `#E8B04A` | budget "Close" |
| `danger` | `#D2604F` | errors, error toast edge |
| `overlay` | `rgba(10, 8, 12, 0.6)` | scrim behind sheets |

### Spacing
`xxs 4 · xs 8 · sm 12 · md 16 · lg 24 · xl 32 · xxl 48 · xxxl 64`. Screen gutter 20.

### Radii
`sm 6 · md 10 · lg 16 · full 999`. Buttons and inputs use `md`, bubbles use `lg`.

### Typography (Inter)
| style | font / size / line | notes |
|---|---|---|
| `display` | SemiBold 44/52, tracking -1.5 | hero amount, tabular |
| `headline` | SemiBold 40/48, tracking -1.2 | Login / Register headings |
| `title` | SemiBold 32/40, tracking -0.8 | screen titles |
| `heading` | SemiBold 18/26 | section titles, row group titles |
| `body` | Regular 15/24 | |
| `bodyStrong` | Medium 15/24 | row titles |
| `small` | Regular 13/20 | meta lines |
| `label` | SemiBold 11/16, tracking 1.4, uppercase | eyebrows, section labels |
| `amount` | Medium 15/22, tabular | row amounts |
| `amountLg` | Medium 24/30, tracking -0.5, tabular | secondary figures |

---

## 3. Shared components: `src/components/`

| component | replaces | notes |
|---|---|---|
| `Screen` | `Screen` | safe area + `bg` |
| `ScreenHeader` | `ScreenHeader` | eyebrow label + big left-aligned title, optional back and right slot |
| `SectionHeader` | `SectionLabel` | uppercase label + optional right-hand text/action, no box |
| `ListRow` | inline rows | leading icon, title, meta, trailing node, hairline divider |
| `ProgressBar` | `ProgressBar` | 3px, tones: neutral, income, warning, expense, accent |
| `SpendBar` | new | label + amount above a horizontal bar (dashboard categories) |
| `Amount` | `Amount` | Inter tabular, sizes display / lg / md, tones |
| `PrimaryButton` | `PrimaryButton` | flat apricot, ink label, loading and disabled |
| `TextField` | `TextField` | hairline underline, apricot underline on focus, show/hide |
| `EmptyState` | `EmptyState` | left-aligned, line icon, title, one line |
| `LoadingState` | inline spinners | centred apricot spinner on `bg` |
| `FilterBar` + `PickerSheet` | `Chip`, `ChipRow` | slim text bar, options in a bottom-sheet modal |
| `AddButton` | `ChatFab` | flat apricot circle with a plus, no shadow |
| `CategoryIcon` | `CategoryIcon` | line glyph in a hairline circle, one neutral colour |
| `Wordmark` | `Wordmark` | text-only "smartspend" with an apricot full stop |
| `toastConfig` | `toastConfig` | raised surface, hairline border, thin coloured edge |
| `icons/Icon` | `icons/Icon` | 1.75 stroke; adds `plus`, `chevronDown`, `check`, `home`, `logout`, `close` |

Deleted when unused: `Card`, `Chip`, `ChipRow`, `SectionLabel`, `ChatFab`, `theme/tokens.js`, `theme/colors.js` (old).

---

## 4. Checklist

### Foundation
- [x] `src/theme/` folder (colors, spacing, radii, typography, index)
- [x] `utils/format.js`: payment-method label, short day label
- [x] Shared components above
- [x] `App.jsx` status bar: light content on `bg`
- [x] Toasts restyled
- [x] Tab bar: line icons + labels, apricot active, no pill, hairline top border
- [x] `RootNavigator` boot spinner on new theme

### Dashboard
- [x] Header: eyebrow greeting + name, quiet "Log out" text action
- [x] Hero: month label, big net balance (coral with minus sign if negative), one "Add" action
- [x] Income and expenses as two quiet figures (gold / coral) under the hero
- [x] Budget overview as one line + thin bar
- [x] Top spending categories as horizontal bars with labels and amounts (top 5)
- [x] Recent transactions as divider rows, income gold "+", expense coral "−"
- [x] Empty and loading states; no emoji, no FAB glow, no sparkline

### Expenses
- [x] Title + total spent hero + summary meta line
- [x] Slim filter bar (Category, Period) opening a bottom sheet
- [x] Day groups: day label left, day total right
- [x] Rows: category icon, title, "Category · Method", coral amount
- [x] Pagination restyled as quiet text controls
- [x] Empty / loading states

### Budgets
- [x] Hero: spent of total budget, overall bar
- [x] Slim filter bar (Month)
- [x] Rows: category, "Rs. spent of Rs. limit", thin bar, status word (On track / Close / Over)
- [x] Insights as plain text section, no card
- [x] Empty / loading states

### Goals
- [x] Title + "N goals · N completed"
- [x] Slim filter bar (Show)
- [x] Each goal: title, percentage, thin gold bar, "Rs. X left" or "Completed", target date
- [x] Empty / loading states

### Chat
- [x] Header: back + left-aligned title, hairline under
- [x] User bubbles right, apricot surface, ink text
- [x] Assistant bubbles left, raised surface, no avatar or label
- [x] Subtle typing indicator (fading dots)
- [x] Slim input bar, disabled send state

### Login / Register
- [x] Wordmark, big left-aligned heading, underline fields, one apricot button, quiet switch link

### Cleanup and checks
- [x] Old components and old theme deleted, no hex values outside `src/theme/colors.js`
- [x] ESLint + Prettier on changed files
- [x] Production Android JS bundle builds
- [ ] Checked on a device (yours)
