---
name: Zen Focus Framework
colors:
  surface: '#fff8f5'
  surface-dim: '#eed5c8'
  surface-bright: '#fff8f5'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#fff1ea'
  surface-container: '#ffeadf'
  surface-container-high: '#fde3d6'
  surface-container-highest: '#f7ded0'
  on-surface: '#261911'
  on-surface-variant: '#444840'
  inverse-surface: '#3c2d24'
  inverse-on-surface: '#ffede4'
  outline: '#75786f'
  outline-variant: '#c5c8bd'
  surface-tint: '#526445'
  primary: '#47583a'
  on-primary: '#ffffff'
  primary-container: '#5f7151'
  on-primary-container: '#e0f4cd'
  inverse-primary: '#b9cda7'
  secondary: '#6b5c41'
  on-secondary: '#ffffff'
  secondary-container: '#f2ddba'
  on-secondary-container: '#706145'
  tertiary: '#6b495b'
  on-tertiary: '#ffffff'
  tertiary-container: '#856174'
  on-tertiary-container: '#ffe7f1'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#d5e9c2'
  primary-fixed-dim: '#b9cda7'
  on-primary-fixed: '#101f07'
  on-primary-fixed-variant: '#3b4c2f'
  secondary-fixed: '#f5e0bd'
  secondary-fixed-dim: '#d8c4a2'
  on-secondary-fixed: '#241a05'
  on-secondary-fixed-variant: '#52452b'
  tertiary-fixed: '#ffd8ea'
  tertiary-fixed-dim: '#e6bad0'
  on-tertiary-fixed: '#2d1323'
  on-tertiary-fixed-variant: '#5d3d4f'
  background: '#fff8f5'
  on-background: '#261911'
  surface-variant: '#f7ded0'
typography:
  headline-lg:
    fontFamily: Nunito Sans
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg-mobile:
    fontFamily: Nunito Sans
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Nunito Sans
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Nunito Sans
    fontSize: 18px
    fontWeight: '400'
    lineHeight: 28px
  body-md:
    fontFamily: Nunito Sans
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  label-md:
    fontFamily: Nunito Sans
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.05em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  unit: 8px
  container-max: 640px
  gutter: 24px
  margin-mobile: 20px
  stack-sm: 12px
  stack-md: 24px
  stack-lg: 48px
---

## Brand & Style

The design system is centered on the concept of "Digital Minimalism" and "Earthly Grounding." It aims to reduce cognitive load by removing all unnecessary visual noise, favoring a flat, matte aesthetic that feels more like physical paper or linen than a digital screen.

The target audience consists of individuals seeking to reclaim their attention from hyper-stimulating interfaces. The emotional response is one of immediate physiological calm—lowering the heart rate through a palette of organic, muted tones and generous negative space. 

The style is a hybrid of **Minimalism** and **Tactile Matte**. It avoids shadows, blurs, and gradients in favor of clear spatial relationships and a singular focus on the task at hand. Every element serves a functional purpose; if it does not contribute to the user's current intent, it is omitted.

## Colors

The palette is derived from natural, unbleached materials to provide a grounding experience.

- **Background (#E8DCC4):** A matte, calm yellowish-brown that serves as the canvas. It reduces eye strain compared to pure white.
- **Primary (#5F7151):** A muted, matte moss green used exclusively for primary actions and completion states. It signifies growth and "go" without being alarming.
- **Text & Ink (#3E2F26):** A thick, deep umber brown. This replaces pure black to maintain a softer contrast ratio while ensuring perfect legibility.
- **Accents (#D9C5A3):** A mid-tone tan used for secondary elements, containers, or subtle dividers that blend into the background.

## Typography

This design system utilizes **Nunito Sans** for its rounded terminal ends and humanist proportions, which evoke a sense of friendliness and approachability without being overly "bubbly."

- **Headlines:** Use a slightly heavier weight but keep the tracking tight to maintain a cohesive visual block.
- **Body Text:** Leading is intentionally generous (1.5x - 1.6x) to create an airy, readable flow that encourages slow, intentional consumption of information.
- **Labels:** Used sparingly for metadata. They are set in uppercase with increased letter spacing to provide a distinct structural contrast to body text without needing additional colors.

## Layout & Spacing

The layout philosophy follows a **Centered Fixed Grid** for desktop and a **Fluid Single Column** for mobile. By limiting the maximum width of content to 640px, we ensure the user's eyes don't have to travel far, reinforcing the "focus" aspect of the brand.

- **Whitespace:** Use whitespace as a functional tool. Elements should be grouped with `stack-sm` but separated from other logical sections with `stack-lg`.
- **Rhythm:** All spacing is a multiple of 8px. 
- **Mobile Adaptivity:** On smaller screens, horizontal margins are reduced to 20px, and vertical stacks are compressed by 25% to ensure key actions remain visible without scrolling.

## Elevation & Depth

In keeping with the matte, Zen aesthetic, this design system **eschews all shadows.** Depth is communicated through **Tonal Layering** and **Line Weight.**

- **Base Layer:** The primary background color.
- **Raised Elements:** Use a slightly lighter or darker tint of the background color to indicate a "surface."
- **Focus States:** Indicated by a solid 2px border using the "Ink" (dark brown) color.
- **Separation:** Thin, 1px solid lines in a low-contrast tan are used to separate list items or section headers. 
- **Interaction:** Instead of a shadow, a "pressed" state is communicated by a slight color shift (darkening the matte finish) or a subtle scale reduction (98%).

## Shapes

Shapes are intentionally soft to avoid the "sharpness" of traditional corporate interfaces. 

- **Containers & Cards:** Use a consistent 0.5rem (8px) radius to feel organic.
- **Interactive Elements:** Buttons and inputs follow the same 8px radius to create a unified visual language.
- **Icons:** Should be stroke-based with rounded caps and corners to match the typography.

## Components

### Buttons
- **Primary:** Solid matte Green (#5F7151) with Dark Brown (#3E2F26) text. High contrast but grounded.
- **Secondary:** Transparent background with a 2px Dark Brown border.
- **Shape:** 8px rounded corners. No gradients.

### Input Fields
- **Style:** A solid matte tan background (#D9C5A3) with no border unless focused.
- **Focus State:** 2px solid Dark Brown border.
- **Text:** Dark Brown, 16px for easy legibility without zoom on mobile.

### Cards & Lists
- **Cards:** Used for grouping related tasks. Background is a subtle shift from the main page color. No shadows; use a 1px border for definition.
- **Lists:** Clean lines with generous vertical padding (16px - 20px) between items.

### Selection (Checkboxes/Radios)
- **Checkbox:** A simple square with 4px rounding. When checked, it fills with the primary Green and displays a Dark Brown checkmark.
- **Radio:** A circle that fills with a smaller centered circle of the primary Green when selected.

### Focus Timer / Progress
- Use thick, solid lines. Avoid thin, spindly strokes. The progress should feel "heavy" and significant, like a physical dial.