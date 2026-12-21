# Frosted Jelly AI implementation rules

Read this file before generating or changing UI code. These rules are mandatory unless a product requirement, platform limitation or accessibility need requires a documented exception.

## Read in this order

1. [README](README.md) for the system intent and implementation boundary.
2. [Tokens](Tokens/TOKENS.md) for named values.
3. [Foundations](Foundations/FOUNDATIONS.md) for color, type, shape, cards and interaction.
4. [Components](Components/COMPONENTS.md) for reusable component contracts and states.
5. The relevant [pattern](Patterns/README.md), [motion](Motion/MOTION.md), [platform](Platform/PLATFORM.md), [accessibility](Accessibility/ACCESSIBILITY.md) and [responsive](Responsive/RESPONSIVE.md) guides.

Prefer the bundled `frosted-jelly` Compose components and tokens over new one-off implementations.

## Mandatory rules

### Theme and color

- Use semantic theme roles such as `background`, `surfaceContainer`, `onSurface`, `onSurfaceVariant`, `primary` and `error`. Do not hardcode reference hex values in components.
- Keep the page background warm near-white in light mode and true black in dark mode. Support both modes.
- Keep chrome, controls and data visualization neutral. Artwork may supply accents, but text and controls must retain contrast over the final composited surface.
- Do not use color alone for state, status, selection or errors.

### Card and surface selection

- Use `FrostedQuietCard` for every card directly on the plain light or dark page background: 32dp corners, `surfaceContainer` at 55% alpha, 24dp default content padding, no blur, no border and no shadow.
- Use `FrostedGlassCard` only for floating layers over artwork, video, lists or other non-uniform content worth preserving through the surface.
- Keep text and controls in a sharp foreground layer above glass, tint, noise and blur.
- Do not add a border, shadow or blur to make a quiet card feel separated. The fill difference is the separation.

### Spacing and alignment

- Use the shared layout scale for padding, gaps and spacers: **4, 8, 12, 16, 20, 24, 32, 40, 48 and 64dp**.
- Control internals may also use **2, 6, 10 and 14dp**. Named dimensions such as artwork sizes, glyph sizes, bar heights and chrome clearance are not general spacing steps.
- Similar siblings doing the same job use the same spacing value.
- Keep one leading text line, one icon column and one trailing edge per container. Center toolbar items on a shared line when heights differ.
- Fix alignment through container padding, row gaps or shared tokens. Do not compensate one child with a one-off margin.
- Use an 8dp gap between an icon and its label in a compact action unless a documented component contract specifies otherwise.
- Reserve the system status-bar and navigation-bar insets. Scrollable screens with floating navigation use `space.bottom.chromeClearance` (120dp) plus the system navigation-bar inset. Add at least `size.player.mini.clearance` (80dp) while the mini-player is visible, growing with its measured height for large text.

### Typography

- Use Inter and the shared type roles. Preserve component-level display sizes where documented.
- Use Medium or SemiBold for ordinary body text, controls and metadata. Bold is for compact headings. The collapsed mini-player title is a documented Bold exception because it is an exact Arc component port.
- Reserve ExtraBold for intentional display roles. Do not use 800–900 weights to make routine UI louder.
- Respect system font scaling. Allow text, cards, rows and sheets to grow or scroll instead of shrinking or clipping content.

### Actions and copy

- Name actions by their result or destination, such as “Show all albums,” “Show fewer playlists,” “Read full bio” or “All albums.”
- Avoid generic labels such as “See all,” “Show more,” “Learn more” or “Submit” when a specific name is available.
- Remove decorative eyebrows, numbering, fake badges and repeated explanations.
- Preserve visible form labels, real counts, real order, track numbers, state badges, accessible names, content descriptions, roles and state. Copy cleanup must not remove information.

### Components and states

- Reuse the shared component when it matches the contract. Do not create a parallel local component with different spacing, shape or motion.
- Use `FrostedModalSheet` for modal action sheets. Let measured content drive the height, cap it at 75% of the screen and animate state changes with the shared 300ms size morph; do not substitute a fixed-height sheet. A track-options sheet is not an expanded-player destination.
- Use `FrostedMiniPlayer` for the compact playback row. Add `onExpand` only when a real expanded-player destination exists; otherwise keep it non-clickable and remove upward expansion.
- Implement the states that apply: resting, pressed, focused, selected/active, disabled, loading, error and success. Mark inapplicable states rather than inventing behavior.
- Do not leave decorative controls or dead actions in a delivered flow. If an action is not implemented, do not present it as functional.
- Loading skeletons preserve incoming content geometry. Empty, error and success states need clear context and a next action where relevant.

### Motion and blur

- Use the documented Jelly press and Physics Bounce behavior instead of unmodified Material ripple or generic overscroll.
- Motion clarifies cause and effect. Do not animate every element, add continuous background motion to utilitarian screens or make controls wait for animation.
- Provide a reduced-motion path that removes or greatly reduces ambient drift, parallax, bounce, large travel and overshoot while preserving state and legibility.
- Stop or reduce repeated animation when its surface is hidden or off-screen.
- Keep blur and noise nonessential. Supply a tinted fallback with readable contrast when a backdrop effect is unavailable.

### Accessibility

- Give every touch action at least a **48 × 48dp** interactive area, including visually small icon buttons.
- Expose concise action labels, correct roles and current state. Announce meaningful playback, toggle and selection changes rather than decorative icon changes.
- Provide visible keyboard, switch and D-pad focus that is distinct from pressed and selected states.
- Give meaningful artwork an appropriate text alternative; treat duplicate or decorative imagery as decorative.
- Charts and score rings need an accessible text summary containing the real labels and values, not only the chart type or range.
- Custom Canvas controls and gestures need explicit semantics and accessibility actions.

## Approved Frosted Jelly signatures

Do not “clean up” these intentional choices into generic UI:

- Borderless, shadowless quiet cards with a subtle surface fill.
- Artwork-derived gradients, palette accents and the low-contrast ambient glow.
- ExtraBold Home and immersive detail display titles.
- Jelly springs, Physics Bounce overscroll and the 1000ms Activity Timeline grow.
- Arc’s collapsed mini-player glass, 76dp row geometry, Bold title and swipe-down dismissal. In the demo, row tap or an upward swipe expands through `FrostedPlayerContainer`; downward swipe dismisses only while collapsed.
- Arc’s full-screen player container morph, sharp artwork/control foreground and stationary 0→12dp Compose background blur. Do not replace the progressive background blur with live Haze or blur the moving content.
- Arc’s content-adaptive modal sheet: 36dp top corners, 93.5dp panel reveal and a measured 300ms content-size morph inside the 75% screen-height cap.
- Direct grid-artwork-to-detail expansion using the same artwork, not a duplicate overlay card.
- The bundled immersive morph’s stationary 12dp Compose backdrop blur, predictive-back gesture and spring-back on cancellation. Do not replace it with live Haze blur.
- Named component exceptions such as the Home feature card’s documented shadow; do not generalize those exceptions to other cards.

## AI workflow

1. Inspect existing tokens, theme and components before adding values or primitives.
2. Map each requested surface to quiet card, glass or another documented component.
3. Implement with shared tokens, semantic roles and container-level alignment.
4. Add applicable interaction states and accessibility semantics.
5. Check light and dark themes, system insets, large text, reduced motion and long or empty content.
6. Report any deliberate deviation and why it was necessary. Do not claim visual or device verification that was not performed.

## Pre-delivery checklist

- [ ] Correct card or glass treatment for the actual background.
- [ ] Shared spacing scale and aligned text, icon and trailing edges.
- [ ] Medium/SemiBold routine text; ExtraBold only for display roles; documented component exceptions preserved.
- [ ] Specific action labels; no decorative or duplicated copy.
- [ ] Real counts, order, labels, roles and state preserved.
- [ ] 48dp touch targets, visible focus and meaningful semantics.
- [ ] Chart values available as text.
- [ ] Both themes, system insets, font scaling and reduced motion considered.
- [ ] Approved Frosted Jelly surfaces, motion and immersive morph preserved.

Spacing, alignment and copy-cleanup guidance is adapted from [unslop-ui](https://github.com/felipebasurto/unslop-ui), licensed under MIT.
