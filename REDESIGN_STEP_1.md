# Redesign step 1: fonts, theme/components, ExpensesScreen

Covers plan steps 2–4 of `FRONTEND_REDESIGN_PLAN.md`. Stopped after ExpensesScreen as agreed.
Budgets, Goals, Chat, Sign in, Register and the tab bar are **not** started. Nothing is committed.

All paths below are relative to `Frontend/smartspend/`.

---

## Files created

**Fonts (step 2)**

| File | What |
|---|---|
| `assets/fonts/Inter-Regular.ttf`, `Inter-Medium.ttf`, `Inter-SemiBold.ttf`, `Inter-Bold.ttf` | Inter 4.1 static TTFs, from the official rsms/inter release |
| `assets/fonts/JetBrainsMono-Regular.ttf`, `JetBrainsMono-Medium.ttf` | JetBrains Mono 2.304 static TTFs, from the official JetBrains release |
| `assets/licenses/Inter-OFL.txt`, `assets/licenses/JetBrainsMono-OFL.txt` | SIL Open Font License texts (both fonts are OFL) |
| `react-native.config.js` | `assets: ['./assets/fonts']` for font linking |
| `android/app/src/main/assets/fonts/*.ttf` | The 6 fonts, copied in by `react-native-asset` |
| `android/link-assets-manifest.json`, `ios/link-assets-manifest.json` | Written by `react-native-asset` to track linked fonts. Commit them; the tool needs them to update or unlink later. |

**Theme, utils, components (step 3)**

| File | What |
|---|---|
| `src/theme/tokens.js` | `colors` (spec palette, card `#1C2026`), `categoryColors` (7 tile/glyph pairs + fallback), `spacing` (8pt), `radii`, `fonts` (one family per weight), `type` (text styles), `layout` (screen padding, 44px tile, FAB size, list bottom inset) |
| `src/utils/format.js` | `formatMoney`, `parseLocalDate`, `formatMonthYear`, `formatDayLabel`, `dayGroupLabel`, `groupByDay` |
| `src/components/icons/Icon.jsx` | SVG icon set (react-native-svg). 7 categories + wallet fallback, receipt, calendar, back, chevrons, send, dot, sparkle |
| `src/components/Screen.jsx` | SafeAreaView + flat `#10141A` ground |
| `src/components/ScreenHeader.jsx` | Title, optional subtitle, optional back button and right-hand action |
| `src/components/Card.jsx` | `#1C2026` fill, 1px `#2A3038` border, radius 16, no shadow; `padded={false}` for row lists |
| `src/components/Chip.jsx` | Filter chip; selected = teal text + teal border + faint teal fill |
| `src/components/CategoryIcon.jsx` | 44px rounded tile in the category tint with the SVG glyph |
| `src/components/Amount.jsx` | Money in JetBrains Mono; sizes `xl/lg/md/sm`, tones `default/accent/negative/muted`, optional sign |
| `src/components/SectionLabel.jsx` | Small uppercase letter-spaced label |
| `src/components/ProgressBar.jsx` | 4px track, teal or salmon fill (for Budgets/Goals later) |
| `src/components/EmptyState.jsx` | Icon tile + title + one line of help |
| `src/components/PrimaryButton.jsx` | Flat teal button, loading/disabled (for Sign in/Register later) |
| `src/components/TextField.jsx` | Labelled input, teal border on focus, optional Show/Hide (for Sign in/Register later) |
| `src/components/ChatFab.jsx` | Flat teal chat button with an SVG sparkle icon, no shadow or glow |

## Files edited

| File | Change |
|---|---|
| `ios/smartspend/Info.plist` | Added a `UIAppFonts` array listing the 6 TTFs. Nothing else changed (see note 2). |
| `ios/smartspend.xcodeproj/project.pbxproj` | `react-native-asset` added the 6 fonts as bundle resources in a new `Resources` group |
| `src/screens/ExpensesScreen.jsx` | Redesigned (step 4), details below |

## Not touched (verified)

`DashboardScreen.jsx`, `theme/colors.js`, `App.jsx`, `index.js`, `navigation/*`, `context/*`, `api/*`, and every other
screen. Their SHA-256 checksums were recorded before step 2 and re-checked after each step: all identical. Neither the
dashboard nor navigation imports any new module.

---

## ExpensesScreen: what changed

**Unchanged logic:** `useAuth`, `fetchExpenses` (same API call, toast, `setPage(1)`), all state hooks, the category and
date filter rules (`isThisMonth`/`isLastMonth`/`isThisYear` as before), `PAGE_SIZE = 10`, `totalPages`/`paginated`,
the Prev/Next handlers, pull-to-refresh, and `navigation.navigate('Chat')`.

**New UI:**
- `ScreenHeader` "Expenses", then a **TOTAL SPENT** label and the big total in JetBrains Mono (36px).
- Under the total: **"N expenses · October 2026"**. The period follows the date chip ("October 2026", "September 2026",
  "2026" or "All time"), and the category is appended when one is selected ("· Food").
  - Total and count come from the filtered list across all pages.
- The two chip rows use `Chip`. The 📅 emoji is gone.
- Rows are grouped under **TODAY / YESTERDAY / 12 OCT 2026** labels. Each group is one card. Each row has:
  - a 44px `CategoryIcon` tile
  - the title, with the category name muted below it
  - **`-Rs. 1,200`** in mono, salmon, on the right
  - Dividers between rows are inset to line up with the text.
- Payment method removed from rows (D5).
- Pagination: bordered 40px buttons with chevron icons, and a mono "1 / 3".
- Empty list: `EmptyState`. The hint changes when filters are active.
- Loading spinner and pull-to-refresh are teal on the new ground.

**FAB bug fixed:**
- The old FAB drew a `✦` text glyph, which the system font doesn't have on Android, so it rendered blank. `ChatFab` now
  draws an SVG sparkle.
- The list now ends with `layout.listBottomInset` = 104px of padding, which is more than the FAB's 24px offset + 56px
  height. The last row and the pagination scroll clear of the FAB.
- The tab bar isn't absolutely positioned, so it never covers content.

**Checks run:**
- `eslint` and `prettier` on all new and changed files: clean.
- A full production `react-native bundle` for Android: builds.
- `format.js` tested in Node, including under a negative-offset time zone, for money formatting, date parsing (string and
  array), TODAY/YESTERDAY/date labels and grouping. All correct.
- I did **not** run the app or the existing Jest test.

---

## What to run

Take the **before** screenshot of the dashboard first, on the build currently installed on your device, before rebuilding.

The fonts are a native change, so a Metro reload is not enough:

```
cd Frontend/smartspend
npm start -- --reset-cache        # terminal 1
npm run android                   # terminal 2: full native rebuild + install
```

For your phone over Wi-Fi, run `adb connect 192.168.2.17:5555` and `adb -s 192.168.2.17:5555 reverse tcp:8081 tcp:8081`
first, as in `connect-phone-to-app.txt`. For iOS, run `npm run ios` (no `pod install` needed for fonts). The backend
must be running for real data.

## What to check on the device

**Dashboard (must be unchanged)**
1. Compare with your before screenshot: same colours, system font, emoji icons, and glowing FAB. Any difference is a bug.

**Expenses**
2. The title "Expenses", the TOTAL SPENT label and a large mono total (mono = equal-width digits).
3. The line under the total reads "N expenses · All time". Tap "This Month": it changes to "… · October 2026" and the
   total and count change. Tap "Food": "· Food" is appended.
4. Rows sit under TODAY / YESTERDAY / date labels. Check a known expense lands under the right day.
5. Each row: a coloured rounded tile with a line icon in the category colour (Food red-pink, Fuel blue, Bills violet,
   Shopping amber, Healthcare teal-green, Travel cyan, Entertainment pink), then the title and category, and a salmon
   `-Rs. X` on the right in mono.
6. Text is Inter. If it looks like the default Roboto, the fonts didn't link, so rebuild and reinstall.
7. No green tint, no gradients, no shadows. Card borders are a cool grey, not green.
8. The chat button shows a dark sparkle icon on teal and opens Chat.
9. Scroll to the very bottom: the last row (and the pagination row, if there is one) sits fully above the chat button.
10. With more than 10 expenses: the Prev/Next chevrons work, and disabled buttons are dimmed.
11. Pick a filter combination with no results: the empty state shows the "Try a different…" hint.
12. Pull to refresh still reloads.

---

## Things that didn't go as planned

1. **No screenshots from me.** No device was attached and you chose to take them yourself. I proved the dashboard is
   unchanged by file checksums instead. That covers the code, not pixels; your before/after comparison covers pixels.
2. **`react-native-asset` rewrote `Info.plist`.** It deleted the `<!-- Do not change NSAllowsArbitraryLoads… -->`
   comment and reformatted an empty string tag. I restored the original and added only the `UIAppFonts` block.
   It also printed "Group 'Resources' does not exist… created it automatically" for the Xcode project. That's expected
   for a fresh RN template, but I haven't built the app for iOS.
3. **API date format not confirmed.** The backend wasn't running. The shared Jackson mapper may send dates as arrays
   (`[2026,10,15]`) rather than `"2026-10-15"`. The new grouping handles both. However, the existing, unchanged
   date-filter logic (`new Date(dateStr)`) only works with strings. If "This Month" ever shows nothing, that's why.
   It's a pre-existing logic issue, not part of this UI step.
4. **Grouping is per page.** Groups are built from the 10 items on the current page and ordered newest day first
   within that page. Which items are on each page is unchanged, because the API order and pagination logic weren't
   touched. A day can therefore repeat at the top of the next page, and the page order may not be strictly by date.
5. **FAB and bottom padding are fixed on Expenses only.** Budgets and Goals still have the old FAB with the blank `✦`.
   Their lists already end with 100px of padding, so they aren't covered. They'll get `ChatFab` and the shared inset
   when redesigned. The dashboard (frozen) keeps its glyph FAB with only 32px of bottom padding, so its FAB can still
   cover the last recent transaction.
6. **The icons are simple hand-drawn strokes**, not a third-party icon set. That avoids a new dependency. They may want
   polish once you see them on the device.
