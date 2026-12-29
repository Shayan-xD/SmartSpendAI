---
name: Luminous Finance
colors:
  surface: '#10141a'
  surface-dim: '#10141a'
  surface-bright: '#353940'
  surface-container-lowest: '#0a0e14'
  surface-container-low: '#181c22'
  surface-container: '#1c2026'
  surface-container-high: '#262a31'
  surface-container-highest: '#31353c'
  on-surface: '#dfe2eb'
  on-surface-variant: '#bbcac1'
  inverse-surface: '#dfe2eb'
  inverse-on-surface: '#2d3137'
  outline: '#85948c'
  outline-variant: '#3c4a43'
  surface-tint: '#3adfab'
  primary: '#42e5b0'
  on-primary: '#003828'
  primary-container: '#00c896'
  on-primary-container: '#004d38'
  inverse-primary: '#006c4f'
  secondary: '#ffb3af'
  on-secondary: '#68000d'
  secondary-container: '#960519'
  on-secondary-container: '#ff9e99'
  tertiary: '#9fd1ff'
  on-tertiary: '#003351'
  tertiary-container: '#5ab8ff'
  on-tertiary-container: '#00476e'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#60fcc6'
  primary-fixed-dim: '#3adfab'
  on-primary-fixed: '#002116'
  on-primary-fixed-variant: '#00513b'
  secondary-fixed: '#ffdad7'
  secondary-fixed-dim: '#ffb3af'
  on-secondary-fixed: '#410005'
  on-secondary-fixed-variant: '#920117'
  tertiary-fixed: '#cde5ff'
  tertiary-fixed-dim: '#93ccff'
  on-tertiary-fixed: '#001d31'
  on-tertiary-fixed-variant: '#004b74'
  background: '#10141a'
  on-background: '#dfe2eb'
  surface-variant: '#31353c'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 48px
    fontWeight: '600'
    lineHeight: 56px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '500'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-sm:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  mono-lg:
    fontFamily: JetBrains Mono
    fontSize: 20px
    fontWeight: '500'
    lineHeight: 28px
  mono-md:
    fontFamily: JetBrains Mono
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
  label-caps:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '700'
    lineHeight: 16px
    letterSpacing: 0.05em
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  base: 4px
  xs: 4px
  sm: 8px
  md: 16px
  lg: 24px
  xl: 40px
  container-max: 1200px
  gutter: 20px
---

## Brand & Style

The design system is built on a foundation of **Calm Intelligence**. It serves as a premium financial assistant that prioritizes clarity, precision, and a sense of controlled power. The aesthetic leans heavily into **Modern Minimalism** with a technical edge, reminiscent of high-end developer tools and sophisticated AI interfaces.

The user experience should evoke a sense of "quiet confidence." By utilizing a deep, monochromatic base paired with high-contrast functional accents, the UI directs focus toward data insights rather than the interface itself. Expect heavy use of whitespace (negative space), sharp execution of details, and a systematic approach to information density.

## Colors

The palette is anchored by a deep navy-black background, providing a low-light environment that reduces cognitive load. 

- **Primary (#00C896):** Used for growth, positive balances, "Safe to Spend" indicators, and primary action buttons.
- **Secondary (#FF5A5A):** Reserved strictly for over-budget states, critical alerts, and debt indicators.
- **Neutral Surface:** The base is `#0D1117`, with elevated containers using `#161B22`. 
- **Accents:** Use a muted blue-grey for secondary data points and a soft blue (`#3FB1FF`) for neutral AI-driven insights or planned future transactions.

Avoid gradients unless they are used for subtle progress bar fills. Text should primarily be High-Emphasis White (92% opacity) or Medium-Emphasis Slate (60% opacity).

## Typography

This design system employs a dual-type strategy to separate UI navigation from financial data.

- **UI & Navigation:** Use **Inter**. It provides a clean, neutral canvas for the application logic. Use tighter letter-spacing for large headlines to maintain a "premium" feel.
- **Financial Data:** Use **JetBrains Mono** for all currency values, transaction amounts, and percentages. The monospaced nature ensures that numbers align perfectly in lists and tables, conveying mathematical precision. 

When displaying "Rs." currency formats, the "Rs." symbol should be treated as a label-style element, often 2pt smaller than the following value to keep the focus on the figure.

## Layout & Spacing

The layout follows a strict 4px soft grid. Information density is kept "Medium" to "High" to allow for data-rich dashboards without feeling cluttered.

- **Desktop:** 12-column fluid grid with 24px gutters. Use "Sidebar + Content" patterns.
- **Mobile:** 4-column grid with 16px margins. Bottom-sheet navigation is preferred for primary actions.
- **Sectioning:** Use generous `xl` (40px) vertical spacing between major dashboard widgets to create a clear visual hierarchy. 

Dashboards should utilize a "card-based" modularity, where each card represents a specific financial insight (e.g., "Monthly Spend vs. Budget").

## Elevation & Depth

This design system avoids traditional drop shadows in favor of **Tonal Layering** and **Low-Contrast Outlines**.

1. **Floor:** `#0D1117` (The deepest layer).
2. **Surface:** `#161B22` (Used for cards and main UI containers).
3. **Stroke:** `1px` solid `#30363D` borders are used to define boundaries. This creates a "blueprint" or "technical" aesthetic.
4. **Interaction:** When a card is hovered, the border color shifts to a subtle Primary Teal (`#00C896` at 30% opacity) rather than casting a shadow.

For high-priority modals, a `20px` backdrop blur (Glassmorphism) is applied to the background to keep the user’s context visible while focusing on the task.

## Shapes

The shape language is "Soft-Technical." Elements use a consistent `0.25rem` (4px) or `0.5rem` (8px) radius to maintain a professional, slightly sharp edge. 

- **Cards/Containers:** 8px (`rounded-lg`)
- **Buttons/Inputs:** 4px (`rounded-md`)
- **Pills/Tags:** Full rounded (Pill) for category tags to distinguish them from interactive buttons.

## Components

### Buttons & Inputs
- **Primary Action:** Solid teal (`#00C896`) with black text. No gradients.
- **Secondary Action:** Ghost style with `#30363D` border and white text.
- **Inputs:** Darker than the card background with a subtle bottom-border focus state in teal.

### Financial Indicators
- **Category Pills:** Small, uppercase labels with a subtle background tint corresponding to the category (e.g., Food = Muted Orange, Rent = Muted Blue).
- **Progress Bars:** Thin (4px height). The "track" is `#30363D`. The "fill" is Primary Teal. If the value exceeds 100%, the entire bar transitions to Secondary Red-Orange.
- **Goal Rings:** Circular progress indicators using a stroke width of 2px. Center the percentage in JetBrains Mono.

### Goal Cards
Cards should feature a "Header-Metric-Chart" layout. The metric (the balance) is always the largest element, displayed in monospaced font. Charts should be simplified sparklines with no axes, emphasizing the trend over specific data points.