# SmartSpend frontend redesign plan

Scope: `Frontend/smartspend` (React Native 0.87, plain JSX). UI only. No logic, API or navigation changes.
`DashboardScreen.jsx` is frozen.
Status: **steps 2–9 done (code), not yet checked on a device.** Nothing committed. Step 1 (baseline commit + screenshots) is left to you.

---

## 0. Decisions needed before starting

These came out of reading the code. Each one blocks or changes part of the work.

| # | Question | Why it matters | My recommendation |
|---|---|---|---|
| D1 | **The dashboard does not use the spec palette.** Is it OK if the other screens end up a little different from it? | `DashboardScreen` reads `src/theme/colors.js`. Those values are close to the spec but not equal, and the greenish tint is in them: border `#3c4a43` (spec `#2A3038`), muted text `#bbcac1` (spec `#A8AFB9`), text `#dfe2eb` (spec `#E3E6EB`), teal `#42e5b0` (spec `#3EE6B3`). It also uses the system font, emoji icons in 42px circles, 12px gaps, and a FAB with a teal glow. If I change `colors.js`, the dashboard changes. If I don't, the other screens won't match it exactly. | Leave `colors.js` and the dashboard untouched. Put the spec values in a **new** tokens file used only by the redesigned screens. The dashboard will look slightly greener and use a different font than the rest until you decide to migrate it. |
| D2 | **There is no Add expense screen and no Insights screen.** | No file exists for either, and neither is in navigation (tabs: Dashboard, Expenses, Budgets, Goals; stack: Chat; auth: Login, Register). `api/expenses.js` has no create call. Building them would need new navigation, logic and API code, which the rules forbid. | Drop both from this redesign and do them as a separate task. The only "insights" UI today is the *Budget Insights* card inside `BudgetsScreen`, which is covered there. |
| D3 | **Card fill colour.** The spec gives the ground (`#10141A`) and border (`#2A3038`) but no card fill. | Every card, input and chip needs one. | `#1C2026`. It's what the dashboard cards use now (a neutral, not greenish, step above the ground), so cards will match. |
| D4 | **Tab bar.** It lives in `navigation/AppNavigator.jsx`, uses emoji icons and the greenish border, and appears on the dashboard. | Restyling it is UI-only, but it touches a navigation file and changes what's visible on the dashboard tab. | Leave it for now. Restyle it as an optional last step (§3, step 9) if you approve. |
| D5 | **Payment method on expense rows.** | The current Expenses card shows it. The target row is "name + category" only. | Follow the target and drop it from the row. The data is unchanged. |

---

## 1. Theme and shared components

### What exists today

- `src/theme/colors.js`: a Material-style palette (`primary`, `surfaceContainer`, `outlineVariant`, …). Nothing else.
- **No** `src/components/` folder, spacing scale, radii, typography, or formatting utilities.
- Every screen re-declares its own `fmt`, `formatDate`, category colour/emoji map, chip styles, card styles and FAB.
  There are three different category colour maps (Dashboard, Expenses, Budgets) and a fourth set of goal tag colours.
- **No custom fonts are bundled**: there's no `assets/fonts`, no `react-native.config.js`, no Android `assets/fonts`, no iOS `UIAppFonts`.

### New files

```
src/theme/tokens.js        colors, category palette, spacing, radii, typography
src/utils/format.js        formatMoney, formatDate, parseLocalDate, dayGroupLabel, groupByDay
src/components/
  Screen.jsx               SafeAreaView + #10141A background + standard padding
  ScreenHeader.jsx         title, optional subtitle, optional back button / right action
  Card.jsx                 #1C2026 fill, 1px #2A3038 border, radius 16, padding 16, no shadow
  Chip.jsx                 filter chip, selected = teal text + teal 1px border, flat
  CategoryIcon.jsx         tinted rounded tile (default 44px, radius 12) + SVG glyph in category colour
  Amount.jsx               JetBrains Mono money; props: value, size, tone (default|accent|negative|muted), sign
  SectionLabel.jsx         small uppercase letter-spaced label ("TODAY", "TOTAL BUDGET")
  ProgressBar.jsx          4px track #2A3038, fill teal or salmon
  EmptyState.jsx           muted icon + title + one line of help text
  PrimaryButton.jsx        flat teal button, dark text, loading + disabled states
  TextField.jsx            uppercase label, #1C2026 field, teal border on focus, optional show/hide toggle
  ChatFab.jsx              flat teal circle, no shadow or glow
  icons/                   small react-native-svg icon set (7 categories, send, back, calendar, sparkle)
```

`ChatFab`, `SectionLabel`, `ProgressBar`, `Screen` and `icons/` aren't in your list. Each one is repeated in 3–4 screens
today, so extracting it is less code than restyling each copy.

### `tokens.js` contents

```js
colors: {
  ground:   '#10141A',  // screen background
  card:     '#1C2026',  // D3
  border:   '#2A3038',  // 1px card/chip/input border, progress track, dividers
  accent:   '#3EE6B3',  // the only accent
  onAccent: '#003828',  // text on teal buttons
  negative: '#FFB3A7',  // negative amounts, warnings, over-budget
  text:     '#E3E6EB',
  muted:    '#A8AFB9',
}
category: {            // { tile, glyph }
  food:          { tile: '#3B2B2E', glyph: '#F28B82' },
  fuel:          { tile: '#1E3248', glyph: '#5BA8F0' },
  entertainment: { tile: '#2E1519', glyph: '#F5A3A3' },
  bills:         { tile: '#2C2A4A', glyph: '#A99BFF' },
  shopping:      { tile: '#3A2F1A', glyph: '#F5C26B' },
  healthcare:    { tile: '#1A3A33', glyph: '#5EE0C0' },
  travel:        { tile: '#1A3140', glyph: '#67D0F0' },
  fallback:      { tile: '#1C2026', glyph: '#A8AFB9' },
}
spacing: { half: 4, s1: 8, s2: 16, s3: 24, s4: 32, s5: 40 }   // 8pt grid; 4 only for hairline gaps
radii:   { sm: 8, md: 12, lg: 16, full: 999 }                 // tiles/inputs/buttons md, cards lg
typography (fontFamily is set per weight; see §4.2):
  title     Inter-SemiBold 28/34, letterSpacing -0.5
  headline  Inter-SemiBold 18/24
  body      Inter-Regular 15/22
  bodySm    Inter-Regular 13/18
  label     Inter-SemiBold 11/16, uppercase, letterSpacing 1
  moneyXL   JetBrainsMono-Medium 36/44   (screen totals)
  moneyLg   JetBrainsMono-Medium 20/28
  moneyMd   JetBrainsMono-Medium 15/20   (list rows)
  moneySm   JetBrainsMono-Regular 13/18
```

All colours are full hex or `rgba(...)`. The current trick of appending alpha to a hex string
(`colors.primary + '20'`) goes away.

### Fonts

- Add static TTFs (SIL OFL) to `assets/fonts/`:
  - `Inter-Regular`, `Inter-Medium`, `Inter-SemiBold`, `Inter-Bold`
  - `JetBrainsMono-Regular`, `JetBrainsMono-Medium`
- Add `react-native.config.js` with `assets: ['./assets/fonts']`, then run `npx react-native-asset`. That copies the
  fonts into `android/app/src/main/assets/fonts` and adds them to `UIAppFonts` in the iOS `Info.plist`.
- This is a **native change**: it needs a full rebuild (`npm run android`), not just a Metro reload.
- It doesn't affect the dashboard. React Native only uses a custom font where `fontFamily` is set, and the dashboard never sets it.

---

## 2. Screen-by-screen changes

Common to every redesigned screen: `Screen` + `ScreenHeader` replace the hand-rolled header and SafeArea.
Cards become `Card`, money becomes `Amount`, chips become `Chip`. Emoji are replaced with SVG icons. The FAB becomes
the flat `ChatFab`. Spacing moves to 8/16/24. Data fetching, state, filters, pagination and navigation calls stay
**exactly** as they are.

### DashboardScreen: no change
Not edited at all, not even imports (D1). I'll take a screenshot before starting and compare it after each step.

### ExpensesScreen (spending target)

| Now | After |
|---|---|
| 40px "Expenses" title + subtitle | `ScreenHeader` "Spending" style title, then the **big total** `Rs. X` (`moneyXL`, mono) |
| none | `"N expenses · <period>"` under the total. N and X come from the already-filtered list (all pages). The period is the active date chip: "This month", "Last month", "This year" or "All time". |
| Two chip rows; the date chips have 📅 emoji | Same two rows, restyled with `Chip`, emoji removed |
| One big card per expense (title, coloured badge, emoji, date, amount, payment method) | **Grouped list**: `SectionLabel` headers **TODAY / YESTERDAY / 12 OCT 2026**. Each row: 44px `CategoryIcon` tile, title on top, category name below (muted), and **`-Rs. 1,200`** on the right in mono, salmon. Rows sit in one `Card` per group, separated by 1px `#2A3038` dividers. |
| Pagination Prev/Next | Same logic, restyled (flat bordered buttons, mono page counter). Grouping is applied to the current page. |
| "No expenses found" text | `EmptyState` |
| FAB with teal glow | `ChatFab` |

The total, count and grouping are derived from data the screen already has, inside the render. No new state or API calls.

### BudgetsScreen

- Header: title, then TOTAL BUDGET / TOTAL SPENT `SectionLabel`s with mono `Amount`s. Total spent becomes text colour,
  not teal, so teal stays reserved for the accent.
- Month chips → `Chip`.
- Budget card: `CategoryIcon` tile (replacing the emoji circle), name, and a status tag:
  - SAFE: teal text
  - WARNING / OVER: salmon. **The yellow `#ffd580` is removed** because it isn't in the palette. WARNING gets a salmon
    outline and OVER a filled salmon tint, so they can still be told apart.
- Spent / limit in mono. `ProgressBar` fill is teal, or salmon at 75% and above.
- The *Budget Insights* card: keep the text and logic, restyle as a `Card` with `SectionLabel`s, and drop the nested bordered boxes.
- `EmptyState`, `ChatFab`.

### GoalsScreen

- Header: title, then "N goals · N completed" (unchanged text).
- Filter chips → `Chip`.
- **Remove the cycling GOAL/SAVE/TARGET/FUND/PLAN tags.** They're 5 extra accent colours that carry no meaning.
- Progress: replace the 130px SVG ring with a `ProgressBar` and a mono percentage, matching the dashboard's goal cards.
  (Alternative: keep a smaller ring in teal. Say if you prefer that.)
- SAVED / TARGET labels with mono `Amount`s.
- Deadline row: calendar SVG instead of 📅, and "Rs. X left" in mono. Use a teal "Completed" label instead of the ✓ emoji.
  Remove the second teal (`primaryContainer` `#00c896`).
- `EmptyState`, `ChatFab`.

### ChatScreen

- **Remove the "End-to-End Encrypted Session" badge.**
- Header: back SVG icon, title "SmartSpend AI" in text colour (not teal), 1px `#2A3038` bottom border.
- Bubbles:
  - user: `#1C2026` fill + border
  - assistant: ground fill + border
  - Radius 16, with a 4px corner on the speaker's side.
  - Keep the "✦ SmartSpend AI" label as a small teal uppercase label.
- Typing dots in teal. Input bar uses `TextField` styling. The send button is a flat teal square with an SVG arrow
  instead of ➤.
- Disclaimer in muted text, with no alpha-hex trick.
- Money inside AI replies is free text, so it can't be set in mono.

### LoginScreen (Sign in)

- Remove the glowing logo circle (`#00c89620` fill + 2px teal ring). Replace it with a flat wordmark: "SmartSpend" in
  Inter SemiBold text colour, plus a small teal mark.
- Form card → `Card`. Fields → `TextField` (the focus state moves inside the component; same behaviour). Button → `PrimaryButton`.
- The Register link stays teal text.

### RegisterScreen

- Same treatment as Sign in. "← Back" becomes an SVG back icon plus the label. Three `TextField`s, one `PrimaryButton`.

### Add expense, Insights
Not built; see D2.

---

## 3. Order of work

Your suggested order, adjusted for D2, with fonts and a baseline added at the front. Each step ends with a run on the
Android emulator and a dashboard screenshot comparison.

- [ ] 1. **Baseline.** Commit the current state. `src/` and `App.jsx` are untracked today, so redesign diffs couldn't be
   reviewed otherwise. Screenshot every screen.
- [x] 2. **Fonts.** Add the TTFs and `react-native.config.js`, link them, rebuild, and check the dashboard is pixel-identical.
- [x] 3. **Theme + utils + components.** `tokens.js`, `format.js`, `components/`, `icons/`. Nothing uses them yet.
- [x] 4. **Expenses.** This exercises almost every component (Chip, CategoryIcon, Amount, SectionLabel, EmptyState, ChatFab),
   so component problems show up here first.
- [x] 5. **Budgets.**
- [x] 6. **Goals.**
- [x] 7. **Chat.**
- [x] 8. **Sign in**, then **Register**. These share `TextField` and `PrimaryButton`, so I'll do them back to back.
- [x] 9. *(Optional, D4)* Tab bar restyle with SVG icons. Approved in the follow-up brief ("cover the tab/nav bar").

I'll stop for your review after step 4, before the pattern spreads to the other screens.

---

## 4. What makes this harder

1. **The dashboard and the spec disagree (D1).** "Match the dashboard" and "use this exact palette" can't both be fully
   true while the dashboard stays frozen. The visible differences: greenish border and muted text, system font,
   circular 42px emoji icons (target: 44px rounded tiles), 12px gaps (not on the 8pt grid), and the glowing FAB.
2. **Fonts on Android.** `fontWeight` doesn't reliably choose between font files on Android. Each weight needs its own
   file, and typography tokens must set `fontFamily: 'Inter-SemiBold'` rather than `fontWeight: '600'`. Variable fonts
   aren't reliable either, so the fonts must be static TTFs. Font linking also needs a native rebuild.
3. **Emoji icons can't be tinted.** The spec's glyph colours (`#F28B82`, …) need vector icons. `react-native-svg` is
   already installed, so I'll draw a small SVG icon set instead of adding `react-native-vector-icons`, which would mean
   a new dependency and more native linking.
4. **Heavy duplication.** `fmt`, `formatDate`, category maps, chip, card and FAB styles are copied into every screen with
   small differences. The extraction is mechanical, but each copy has to be checked for differences before it's replaced.
5. **Date parsing for TODAY / YESTERDAY.** `new Date('2026-10-15')` is parsed as UTC midnight. That works in Pakistan
   (UTC+5) but puts records on the wrong day in negative-offset time zones. The grouping helper will parse
   `YYYY-MM-DD` as a local date. The existing filter helpers (`isThisMonth`, …) are logic and stay as they are.
6. **Pagination plus grouping.** Groups are built per page of 10, so a day can be split across pages (its header repeats
   at the top of the next page). Fixing that properly would change the pagination logic, so I'm leaving it.
7. **No visual tests.** There's no Storybook or snapshot testing, so checks are manual screenshots on the emulator.
8. **Alpha-hex colour strings** (`colors.primary + '20'`, `colors.outlineVariant + '80'`) only work with 6-digit hex.
   The new tokens use explicit `rgba`, so any remaining copies must be found and replaced.

---

## Files that will change (after approval)

- **New:** `assets/fonts/*`, `react-native.config.js`, `src/theme/tokens.js`, `src/utils/format.js`,
  `src/components/*`, `src/components/icons/*`
- **Generated by font linking:** `android/app/src/main/assets/fonts/*`, `ios/*/Info.plist` (`UIAppFonts`)
- **Restyled:** `ExpensesScreen.jsx`, `BudgetsScreen.jsx`, `GoalsScreen.jsx`, `ChatScreen.jsx`, `LoginScreen.jsx`, `RegisterScreen.jsx`
- **Only if D4 is approved:** `navigation/AppNavigator.jsx` (tab bar styling and icons only)
- **Unchanged:** `DashboardScreen.jsx`, `src/theme/colors.js`, `src/api/*`, `src/context/*`, `RootNavigator.jsx`, `AuthNavigator.jsx`
