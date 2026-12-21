# Frosted Jelly component catalog

Names in the first column are **design-system names** for future reuse. They are not claims that Arc Music already exposes composables with those exact names. The bundled `frosted-jelly` Compose library implements `FrostedQuietCard`, `FrostedGlassCard`, `FrostedBottomNavigation`, `FrostedMiniPlayer`, `FrostedPlayerContainer`, `FrostedModalSheet`, `FrostedMorphingOverflowMenu`, `FrostedMagneticSlider`, the chart/calendar components and the immersive hero morph; the final column maps each recipe to the existing Arc Music implementation. The demo uses the specialized navigation and playback components rather than placing `FrostedGlassCard` around their fixed layouts.

## Card selection rule

Use **`FrostedQuietCard`** for every card placed directly on the plain Frosted Jelly page background. This includes Home sections, settings groups, information panels, list containers, and stats cards. Do not add blur, noise, a border, or a drop shadow to create separation; the fill difference is the separation.

Use **`FrostedGlassCard`** only for floating layers over artwork, video, scrolling content, or another non-uniform backdrop that should remain visible through the surface. If the backdrop is only a solid white or black page, glass adds no useful information and is the wrong component.

`FrostedQuietCard` is the base for ordinary content cards. A documented specialized variant may add semantic or artwork-derived color, but it must not switch to blur on a plain page or add a default border or shadow.

| Contract | `FrostedQuietCard` |
| --- | --- |
| Shape | 32dp corners (`radius.surface.large`) |
| Fill | `surfaceContainer` at 55% alpha over the page background |
| Blur / noise | None |
| Border | None |
| Shadow | None |
| Default content padding | 24dp (`space.page.gutter`) |
| Foreground | `onSurface` and `onSurfaceVariant`, rendered sharply above the fill |
| Dark reference | `#0B0B0B` card on `#000000` page |
| Light reference | `#F6F2F1` card on `#FCF8F9` page |

The reference hex values describe the approved appearance. Implement the card with theme roles so it remains correct in both modes and over future palette changes.

## Surfaces, navigation and media

| Frosted Jelly name | Visual contract | Arc Music implementation / where to see it |
| --- | --- | --- |
| **FrostedGlassSurface** | Rounded translucent surface; API-aware blur path; theme tint and controlled noise; tint fallback when blur is unavailable. Reserve for layers over artwork or other non-uniform content, not cards on a plain page. Compose name: `FrostedGlassCard`. | `ReusableComponents.kt`: `glassEffect`; Home bottom controls, mini-player and other glass surfaces. |
| **FrostedQuietCard** | Required default for cards on plain page backgrounds: 32dp shape, `surfaceContainer` at 55% alpha, no blur, border, or shadow. Foreground content stays sharp. | `MainActivity.kt`: `GlassCard`; stats, collection and info cards. |
| **FrostedArtworkGlow** | Oversized low-contrast radial glow with slow drift, breathing opacity and artwork-aware color. | `ReusableComponents.kt`: `AnimatedGlowBackground`; Home, welcome overlay, Canvas settings, playlist creation. |
| **FrostedNavigationBar** | Floating glass bar; moving selected capsule; filled/outline icon transition; tactile press and show/hide. | `ReusableComponents.kt`: `BottomNavigation`; `MainActivity.kt`: bottom of main destinations. |
| **FrostedMiniPlayer** | 76dp rounded frosted row with 48dp artwork, title/artist, playback actions, optional expansion, optional swipe-to-dismiss and immersive raised tint. | `ReusableComponents.kt`: `MiniPlayer`; appears above the bottom navigation across app screens. |
| **FrostedPlayerContainer** | Arc-style full-screen vertical player morph with crossfade, shape interpolation, drag thresholds and a stationary progressive 12dp Compose blur behind the sharp player. | `ui/components/PlayerBottomSheet.kt`; reusable implementation in `PlayerContainer.kt`. |
| **FrostedHomeFeatureCard** | 1.3:1 full-image pager; 36dp corners; 16dp shadow; bottom text/scrim; suggestion metadata or now-playing lyrics. | `MainActivity.kt`: `HeroSection`; Home screen. |
| **FrostedImmersiveArtworkHeader** | Square full-bleed cover/photo, palette-tinted background, parallax/fade, overlaid title and actions, collapse snap. Not a separate raised card. | `ReusableComponents.kt`: immersive helpers; album, artist and playlist details screens. |
| **FrostedImmersiveActionButton** | Round Back/More controls with neutral or translucent artwork-colored background; scroll-direction visibility. | Album, artist and playlist detail headers in their respective screen files. |
| **FrostedMorphingOverflowMenu** | Implemented anchor-to-panel morph with a vertical three-dot trigger, Arc-style rows, outside/back dismissal and scrollable overflow. | `ui/components/MorphingMenu.kt`; reusable implementation in `frosted-jelly/.../components/MorphingOverflowMenu.kt`; demo Library detail header. |
| **FrostedModalSheet** | Implemented Material modal wrapper with 36dp top corners, 32×4dp handle, Arc panel reveal and measured content-size morph. | `ui/components/ArcModalBottomSheet.kt`; sheets throughout app. |
| **FrostedCanvasArtwork** | Square-cropped video artwork played in a zooming texture surface and faded in when ready. | `ui/components/CanvasArtworkPlayer.kt`; now-playing artwork mode. |
| **FrostedProgressIsland** | Compact global status pill that expands into details while preserving a connected surface and state transition. | `ui/components/GlobalProgressOverlay.kt`; global transfer/connection overlay. |

## Morphing overflow menu contract

`FrostedMorphingOverflowMenu` is implemented in `frosted-jelly/src/main/java/com/aeswox/frostedjelly/core/components/MorphingOverflowMenu.kt`. It is a focusable popup, not a modal action sheet: use it for a small set of actions anchored to a toolbar or header button.

| Part | Implemented contract |
| --- | --- |
| Trigger | 48×48dp circle with the same translucent white 14% fill as the immersive Back button, a sharp 22dp vertical three-dot glyph, Jelly press and an Expanded/Collapsed state description. An empty item list does not open. |
| Surface | The same 48dp circle expands to 183dp wide with height derived from row count. Three standard rows produce the reference 172dp height, capped at 75% of screen height. Corners morph from 24dp to 20dp; there is no blur or horizontal slide. |
| Standard theme | Closed `surfaceContainerHigh` at 55% alpha; open `surfaceContainerHigh`, `outlineVariant` at 35% alpha and up to 12dp elevation. |
| Immersive theme | Closed white at 14% alpha; open artwork-derived accent surface, white border at 25% alpha and white content. Destructive rows use a light error tint. |
| Motion | Opening uses a `0.76` damping-ratio spring at `StiffnessMediumLow`; closing uses `1.0` at the same stiffness. Rows fade in after 45% progress with a 10dp rise. Reduced motion snaps between states. |
| Rows | Minimum 48dp height, 20dp corners, 20dp glyph, 14dp icon-to-label gap, 16dp horizontal padding and Body Large Medium labels. Icons are decorative because the label supplies the accessible name. |
| Dismissal | Outside tap, system back and item selection close the menu. Item callbacks run after the close animation. |
| Overflow / large text | Height is derived from row count and capped at 75% of screen height. Long or large-font rows scroll inside the menu instead of clipping or shrinking. |
| Applicable states | Resting, pressed, focused, open and closed. Disabled, loading, error and success are not part of the base menu; destructive is an item treatment, not a separate state. |
| Reduced motion | Reads the system animator duration scale and snaps open/closed while preserving focus, labels and actions. |
| Demo placement | Library album, artist and playlist detail headers expose Play, Shuffle and Save/Saved. These update real demo playback or favorite state rather than acting as dead controls. |

## Magnetic slider contract

`FrostedMagneticSlider` is implemented in `frosted-jelly/src/main/java/com/aeswox/frostedjelly/core/components/MagneticSlider.kt`. It is a controlled discrete slider: the parent owns the selected stop and receives the new index when a drag, key press or accessibility adjustment completes.

| Part | Implemented contract |
| --- | --- |
| Geometry | 22.4dp capsule track and thumb inside a 48dp minimum touch target. The thumb center defines the travel endpoints, so the visible control remains aligned at Off and Max. |
| Step indicators | Subtle 2dp-radius dots mark every stop at 35% alpha. Markers behind the thumb use the track color; remaining markers use the fill color so they stay readable across both halves of the track. |
| Stops | Ordered text labels supplied by the caller; at least two stops are required. The demo uses Off, Low, Medium, High and Max, with Medium selected initially. |
| Interaction | Pressing the track moves the thumb directly to the pointer. Dragging follows the finger without intermediate snap points; release chooses the nearest stop. |
| Color | `surfaceContainerHighest` track, `onSurface` fill clipped to the thumb center, and `surface` thumb with a 2dp shadow. The fill is hidden at the minimum stop. |
| Motion | Held thumb scales to 1.06 over 180ms with `CubicBezierEasing(0.22, 1, 0.36, 1)`. Release snaps over 380ms with `CubicBezierEasing(0.34, 1.45, 0.64, 1)` for a small magnetic overshoot. |
| Focus / accessibility | Visible focus ring, slider range and step semantics, current stop as the state description, `setProgress`, and arrow/D-pad key adjustment. The 48dp target remains larger than the visible thumb. |
| Reduced motion | Reads the system animator duration scale. Held scale and snap travel are removed while the selected value, focus and actions remain available. |
| Applicable states | Resting, dragging, focused and each discrete selected value. Disabled, loading, error and success are not part of the base component. |
| Demo placement | Settings → Appearance shows a separate quiet card labeled “Demo only.” It previews the control and does not change a real preference. |

## Collapsed mini-player contract

`FrostedMiniPlayer` is implemented in `frosted-jelly/src/main/java/com/aeswox/frostedjelly/core/components/MiniPlayer.kt`. It remains reusable as a standalone collapsed row, but the bundled demo wraps it in `FrostedPlayerContainer` so row tap and upward drag open a real full-player destination.

| Part | Implemented contract |
| --- | --- |
| Surface | 32dp corners, 24dp blur on API 34+ with Haze, 0.06 noise, no border and no shadow. |
| Tint | White at 0.4 alpha in light mode; black at 0.7 alpha in dark mode (`0.4 + 0.3`, capped at 0.85). A sufficiently tinted fallback is used when blur is unavailable. |
| Geometry | 24dp outer gutters, 76dp minimum row height, 16dp horizontal content padding, 48dp artwork with 16dp corners, 16dp artwork-to-text gap. The row grows for system font scaling. |
| Content | One-line title and artist. Title uses Body Large with **Bold** as an exact Arc mini-player exception; artist uses Body Medium. Immersive mode changes both to white over 600ms. |
| Immersive glass | Sampled artwork color blended 18% toward white; tint, alpha and text colors transition over 600ms. |
| Actions | 22dp Play/Pause and Next glyphs inside 48×48dp targets, with Jelly press feedback and a visible focus fill. |
| Dismissal | When used standalone, vertical drag follows the finger; more than 150px downward dismisses, otherwise the row springs back. A “Dismiss mini-player” accessibility action provides the same result without the gesture. Inside `FrostedPlayerContainer`, the container owns expansion/dismissal gestures and the row's independent swipe handler is disabled. |
| Expansion | Optional `onExpand` adds Jelly press feedback, a Button role, an “Open Now Playing” accessible name and an “Expand player” accessibility action. Omit it when there is no destination. |
| Semantics | Concise action labels and Button roles; artwork is decorative because the adjacent title and artist provide the equivalent text. |
| Demo placement | Bottom offset is 90dp plus the system navigation inset while navigation is visible, and 24dp plus the inset otherwise. Visible chrome adds at least 80dp to scroll-content clearance and grows if font scaling makes the row taller. |

Applicable mini-player states are resting, pressed, focused and playing/paused. Disabled, loading, error and success states are not part of this compact playback-row contract. Keep the row non-clickable when the product has no real expanded-player destination.

## Full player container contract

`FrostedPlayerContainer` is implemented in `frosted-jelly/src/main/java/com/aeswox/frostedjelly/core/components/PlayerContainer.kt`. It owns the underlying page, collapsed mini-player, full-player slot and their vertical gestures. The demo's `NowPlayingScreen.kt` supplies the Arc-style content; it is a UI demo, not a playback backend or lyric catalog.

| Part | Implemented contract |
| --- | --- |
| Expansion | Tap the collapsed row or drag upward. Release expands below 70% of the collapsed offset or on a sufficiently fast upward velocity. |
| Collapse / dismissal | In the expanded player, a downward drag past 30% of the collapsed offset or a fast downward velocity collapses. While collapsed, dragging 40dp beyond the resting offset or a fast downward velocity dismisses and pauses demo playback. |
| Geometry | The full-screen surface moves vertically from the collapsed offset to zero. Horizontal inset contracts from 24dp to zero; 32dp top corners blend away over the final 18% of travel and 28dp bottom corners close as expansion completes. |
| Crossfade | Mini-player alpha is `(1 - fraction × 2.5)`; full-player alpha is the expansion fraction. Z-order switches at 0.5, and the collapsed row counter-translates upward by half the expansion travel. This is a container morph, not an artwork shared-element transform. |
| Background blur | The underlying page receives a stationary Compose `RenderEffect` that grows from 0 to 12dp with expansion. The mini-player, full-screen artwork and controls remain sharp. Do not use live Haze for this morph. |
| Full player content | Artwork-derived background/text palette, 80dp blurred cover atmosphere, sharp masked cover, title/artist, wavy seekbar, favorite, track options, word-synced demo lyrics, Lyrics/Previous/Play-Pause/Next/Queue and a selectable demo queue. |
| Placeholder boundary | Lyrics use original demo lines with word timings and are visibly labeled “Demo lyrics.” Track options and queue selection update demo state; no real audio service, lyric catalog or persistence backend is implied. |
| States / access | Resting, pressed, focused, selected, playing/paused and expanded/collapsed are implemented. Back leaves Lyrics/Queue before collapsing the player. Minimum 48dp targets, visible focus and a “Collapse player” accessibility action are provided. |
| Reduced motion | Reads the system animator duration scale. At a disabled/near-zero scale, positional springs and color/mode transitions snap or use near-zero durations. Lyric word lift, held-letter growth, glow and animated auto-scroll are removed, and the controls card snaps without its scale dip while preserving state and legibility. |
| Responsive layout | Portrait uses the Arc cover/title/control-card composition. Short screens and landscape switch to a compact two-column composition. Lyrics and queue scroll rather than shrink; large-text and TalkBack behavior still require physical-device verification. |

## Content-adaptive modal sheet contract

`FrostedModalSheet` is implemented in `frosted-jelly/src/main/java/com/aeswox/frostedjelly/core/components/ModalSheet.kt`. It accepts a nullable typed sheet state and its content. A non-null state opens the modal; changing to another non-null state morphs the content without dismissing it; null starts the hide animation.

| Part | Implemented contract |
| --- | --- |
| Surface | Material `ModalBottomSheet`, `surface` container, 36dp top corners, black scrim at 0.4 alpha, 32×4dp handle with 16dp top and 8dp bottom spacing. Partially expanded state is skipped. |
| Panel reveal | Content travels 93.5dp and fades with `CubicBezierEasing(0.22, 1, 0.36, 1)`: 400ms opening, 350ms closing. A 2dp exit blur resolves on entry and returns on exit. |
| Content sizing | Content wraps naturally inside a maximum height of 75% of the screen. `AnimatedContent` measures each state; a 300ms fade and `SizeTransform` animate the sheet to the new content height. Do not replace this with a fixed height or manual height math. |
| Overflow | Long or large-font content scrolls inside the capped area instead of shrinking or clipping. |
| Option rows | Minimum 56dp row height, 24dp horizontal and 16dp vertical padding, 24dp custom glyph, 16dp icon-to-label gap, Jelly press and a persistent focus fill. Labels supply the accessible name; icons are decorative. |
| Applicable states | Resting, pressed, focused, content-changing and dismissed. Disabled, loading, error and success are not part of the base modal wrapper. |

### Demo track-options preview

The Home playback card has a custom three-dot **Track options** button. It opens the full placeholder menu; **Add to playlist** changes to a shorter three-row playlist menu so the content-size animation is visible, and **Back to track options** restores the full menu. The menu uses only glyphs already copied into `HugeIcons`.

This is a modal track-options/action sheet, not an expanded player. Other placeholder actions are intentionally inert in the demo and must not be presented as working product features. The full player opens independently from the mini-player through `FrostedPlayerContainer`.

## Controls and content patterns

| Frosted Jelly name | Visual contract | Arc Music implementation / where to see it |
| --- | --- | --- |
| **JellyActionButton** | Material button foundation with Arc's press scale/rebound instead of ripple; use capsule geometry for primary actions. | `ui/components/JellyButtons.kt`, `ReusableComponents.kt` (`AppPrimaryButton`); Home hero, detail pages, dialogs. |
| **JellyIconButton** | Compact icon action with tactile press and app icon language. | `ui/components/JellyButtons.kt`; Back/More, player and stats controls. |
| **FrostedArtworkTile** | Cropped square artwork with rounded corners and jelly tap response. | Home artwork lists and album/artist recommendation rows. |
| **FrostedTrackRow** | Compact track information row, optional cover/number/quality state and immersive colors. | Album, artist, playlist track lists. |
| **FrostedMediaSlider** | Canvas-drawn capsule track, custom thumb and direct pointer interaction; horizontal and vertical variants. | `ui/components/CustomHorizontalSlider.kt`, `CustomVerticalSlider.kt`; player, settings/equalizer surfaces. |
| **FrostedMagneticSlider** | Implemented discrete capsule slider with a 22.4dp track/thumb, subtle stop indicators, direct dragging, nearest-stop magnetic snap, held thumb scale, clipped fill and explicit slider semantics. | `frosted-jelly/.../components/MagneticSlider.kt`; demo Settings Appearance card. |
| **FrostedPlayPauseGlyph** | Canvas/path morph between play and pause forms. | `ui/components/PlayPauseMorphIcon.kt`; playback controls where selected. |
| **FrostedFavoriteControl** | Heart icon with color change, glyph crossfade and small anticipatory pop. | `ui/components/FavoriteHeartIcon.kt`; artist/album favorites. |
| **FrostedSelectionMark** | Circular animated checkbox with fill, border and check transition. | `AnimationUtils.kt`; multi-select list interactions. |
| **FrostedCountBadge** | Count content with a brief growth pulse when the count increases. | `AnimationUtils.kt`; count-bearing UI where used. |
| **FrostedTrackSkeleton** | 56dp cover or number block plus two text placeholders. | `ReusableComponents.kt`; track loading states. |
| **FrostedArtworkSkeleton** | 120dp artwork placeholder with title/subtitle bars. | `ReusableComponents.kt`; grid loading states. |
| **FrostedShimmer** | Diagonal low-contrast sweep over themed skeleton placeholders. | `AnimationUtils.kt`; album, artist, playlist and share loading views. |
| **FrostedListeningTimeReadout** | Quiet-card period selector and staggered character-by-character time change. | `ListeningStatsScreen.kt`: `TotalListeningTimeCard` / `PopInText`; Listening Stats. |
| **FrostedActivityChart** | Neutral capsule bars grow to represent period activity; horizontal scrolling when data is dense. Expose a text summary with each label and value. | `ListeningStatsScreen.kt`: `TimelineActivitySection`; Listening Stats. |
| **FrostedArtistStatTile** | Circular artist image, name and listening time; refreshed row fades in with blur resolving away. | `ListeningStatsScreen.kt`: `TopArtistsSection`; Listening Stats. |
| **FrostedGenreCard** | Paired information cards with mapped icons and cycling Material-role container colors. | `ListeningStatsScreen.kt`: `TopGenresSection`; Listening Stats. |
| **FrostedLyricDisplay** | Playback-synchronized line and word reveal, active-line scale/glow and soft edge fades. | `ArcLyricEngine.kt`, `ArcNowPlayingScreen.kt`; Now Playing and Home hero playback state. |
| **FrostedScanPulse** | Expanding scan rings and animated device/progress states around the nearby-sharing UI. | `sharing/ShareScreen.kt`; send/share device discovery. |
| **FrostedReceiveProgressCard** | Receive-state card whose size/content/progress changes with the current receiving step. | `sharing/ReceiveScreen.kt`; receive flow. |
| **FrostedOnboardingPager** | Page content transition plus animated progress dots that widen for the selected page. | `ui/screens/OnboardingScreen.kt`; onboarding. |
| **FrostedTimerPresetControl** | Preset and end-of-track states change through animated content, selected fills and an expanding timer indicator. | `SleepTimerSheet.kt`; sleep timer. |
| **FrostedSearchField** | Rounded search field that changes its surface and icon tint when AI search mode is active; clear and AI actions use Jelly feedback. | `MainActivity.kt`: `SearchBar`; Search. |
| **FrostedLibraryPagerMarker** | Small active/inactive page dots with animated size and tint; library title changes with a vertical fade/slide. | `LibraryComponents.kt`; Library tabs. |
| **FrostedSelectionDock** | Context-aware rounded action dock for selected library items, with icon/label actions and destructive state color. | `LibraryComponents.kt`: `SelectionBottomBar`; multi-select mode. |
| **FrostedCollectionScoreRing** | Large circular health indicator with a rounded 12dp stroke, neutral track, centered score and label. | `CollectionHealthScreen.kt`; Collection Health. |
| **FrostedCollectionStoryCard** | Photo-led 300dp card with 24dp corners, top dismiss affordance and a bottom surface gradient behind copy/actions. | `CollectionGrowthScreen.kt`; New Releases, Complete Collection and Trending. |
| **FrostedPersonalityCard** | Subtle tinted glass card with a personality-specific low-alpha gradient and border; locked state has an 8dp progress track. | `ListeningStatsScreen.kt`; Listening Personality in Listening Stats. |
| **FrostedGenreSpotlight** | Large 28dp outlined panel, optional category chip when it communicates real context, oversized title and capsule shuffle action. | `GenreHubScreen.kt`; genre detail. |
| **FrostedAppIconChoice** | Preview row with softly tinted selected background, gradient border and small selected scale. | `AppIconScreen.kt`; app appearance settings. |
| **FrostedUpdateDialog** | Centered rounded update card over a dim layer; card grows with state content. | `components/UpdaterCard.kt`; update prompt/download. |

## Row, action and copy contracts

- Use one leading text line, one icon column and one trailing edge per container. Center toolbar items on a shared line when their heights differ.
- Fix alignment through container padding, row gaps or shared tokens. Do not compensate one item with a one-off margin.
- Use an 8dp gap between an icon and its label inside a compact action. Similar controls in the same container use the same gap.
- Name actions by their result or destination, such as “Show all albums” or “Read full bio.” Avoid “See all,” “Show more,” “Learn more” and “Submit” when a specific name is available.
- Remove decorative eyebrows, numbering, fake status badges and repeated explanations. Keep labels, counts, track order and badges that communicate real state.
- Copy cleanup must preserve visible form labels, accessible names, content descriptions, roles and state.

## Arc Music visual evidence

For a screen-by-screen tour and source map, see [Arc Music reference map](../Reference/ARC_MUSIC_REFERENCE.md). Shared tokens and recipes live mainly in `app/src/main/java/com/aeswox/arcmusic/ReusableComponents.kt`, `AnimationUtils.kt`, `ui/theme/`, and `ui/components/`. Screen compositions intentionally remain app-specific; extract their reusable visual contracts, not music-domain behavior. For common dimensions and values, see the [token guide](../Tokens/TOKENS.md).

## State contract for future components

When extracting a recipe for another product, document the states that apply to it instead of specifying only its resting appearance:

| State | Required treatment |
| --- | --- |
| Resting | Surface, hierarchy, label/icon and contrast on both themes. |
| Pressed | Jelly compression/rebound plus a visible state cue; keep it clear without relying on motion alone. |
| Focused | Persistent visible focus treatment, distinct from selected and pressed. |
| Selected / active | Stable shape, text or icon cue with semantic state exposed to assistive technology. |
| Disabled | Lower emphasis without making the label unreadable; no misleading press response. |
| Loading | Preserve context and announce meaningful waits; do not make skeleton shimmer carry information. |
| Error / success | Use semantic color with a text or icon cue and a clear next step where relevant. |

Not every component needs every state. Mark inapplicable states as such and specify the interaction semantics, minimum target and expanded-text behavior for interactive controls. Follow the [accessibility guidance](../Accessibility/ACCESSIBILITY.md) for system-wide requirements.
