# Frosted Jelly Now Playing visual system

The Now Playing screen is its own composition system. It uses sampled artwork to color both the sharp artwork and the surrounding atmosphere, then layers scrims and content modes over it. These are design recipes, not playback behavior.

## Mini-player to full-player expansion

The bundled demo opens Now Playing by tapping the mini-player or dragging upward. `FrostedPlayerContainer` ports Arc's full-screen vertical container morph: a no-bounce, low-stiffness spring moves the surface to the top, horizontal insets and corners interpolate away, the collapsed row fades out while drifting upward, and full-player content fades in. The full-player slot takes z-order at 50% expansion. This is not an artwork shared-element animation.

Frosted Jelly adds one deliberate difference to Arc's player shell: the underlying page receives the same stationary Compose `RenderEffect` blur used by Library details, growing from **0dp to 12dp** with expansion. It affects only the page behind the player. The moving mini-player, sharp cover, text and controls never receive this blur, and live Haze is not used for the morph.

Swipe down or press Back to collapse. In Lyrics or Queue, Back first returns to the normal player. Reduced-motion settings replace the spring with a snap; the underlying blur still preserves the state change without long travel.

## Demo boundary

`NowPlayingScreen.kt` implements the visual layout and demo interactions: sampled artwork palette, blurred atmosphere, sharp masked cover, title/artist, wavy seekbar, favorite, track options, word-synced demo lyrics, playback controls and queue selection. It does not include a real audio service, a real lyric catalog, Canvas video artwork or persisted queue settings. The lyrics use original demo lines with explicit word timings, and the queue panel identifies itself as a demo queue.

## Artwork atmosphere

1. A full-screen cover image is enlarged to fill and blurred by **80dp** behind the controls.
2. Arc samples the bottom 20% of the current cover and averages its pixels. That boundary color drives the accent and page tint. If the sampled strip is very bright (luminance above 0.65), the accent is neutralized to `#666666` so pale art does not wash out white controls.
3. Accent, light/dark background tint and text colors transition over **1400ms** using a Fast Out Slow In curve.
4. A darkening color layer overlays the blur. Typical alpha is 0.5; for near-white art it rises to 0.92.
5. Sharp artwork occupies a top-centered **0.9:1 aspect ratio** surface with **32dp corners**. A destination-in mask is transparent at 0%, black from 15% through 40%, then transparent again at 100%. Video Canvas art may sit **1.05×** over the still; it fades in after becoming ready.

Arc Music reference: `ArcNowPlayingScreen.kt` and `ui/components/CanvasArtworkPlayer.kt`.

## Now Playing scrims

There are several coordinated overlays on this screen:

- **Top legibility wash:** a gradient from background tint at the top to transparent. Its top alpha is normally 0.4 and rises to 0.88 in Lyrics or Queue mode.
- **Bottom text wash:** occupies the bottom 70% of the screen and fades from transparent through background tint to a stronger background tint. Typical stops use 0.4 and 0.8 alpha; bright cover strips use 0.85 and 1.0.
- **Lyrics/Queue dim layer:** black overlay alpha animates from zero to 0.38 over 600ms.
- **Artwork mask:** a transparent/black/transparent vertical mask makes the sharp cover image blend into the blurred background and controls. It is a content mask, distinct from the color scrims above.

Do not merge these into one generic gradient. Each has a different purpose and is driven by different state. Source: `ArcNowPlayingScreen.kt`.

## Lyrics and queue mode transition

Normal content and Lyrics/Queue content share the same full-screen container. Entering a mode brings the overlay up from 45% of its height with a spring and 280ms fade; normal content fades out over 180ms. Returning slides the overlay down by 35% of its height, then fades out over 220ms while normal controls return. Lyrics ↔ Queue uses a 200ms crossfade. The size transform does not clip the transition.

The full Arc lyrics presentation has an edge-faded viewport, active-line emphasis and timed word drawing; Home's hero has a simpler lyric preview. The Frosted Jelly demo ports the active `ArcSweptLyricLine` path with original demo lyrics: a dim base layer, API 31+ bloom glow, fractional character sweep, 2dp word lift, held-letter growth, 350–500ms scroll lead, line falloff and edge fades. Source for the full recipe: `ArcNowPlayingScreen.kt`, `ArcLyricEngine.kt`.

## Lyrics controls auto-collapse

Lyrics and Queue use Arc's controls-card collapse. After **5000ms** idle, the card morphs over **552ms** with `CubicBezierEasing(0.25, 1, 0.5, 1)`:

- Expanded progress is `1`; collapsed progress is `0`.
- The favorite/options/seekbar section keeps its measured height, scales that height by progress and stays bottom-anchored.
- The upper section fades only during the final 40% of the morph.
- Corners interpolate **32dp → 100dp**, outer bottom padding **32dp → 16dp**, inner top padding **32dp → 12dp** and inner bottom padding **26dp → 12dp**.
- The card dips to **96.5%** scale mid-transition and returns to 100% at both endpoints.
- Main playback controls remain visible. Tapping the collapsed card or scrolling the lyric list reveals it again; scrolling the other direction hides it after 20dp of accumulated travel.

Reduced motion snaps the state change, removes the scale dip, word lift, held-letter growth, glow and animated auto-scroll, while preserving the active lyric and readable controls.

## Frosted Wave Seekbar

The progress control is a custom Canvas, not a stock slider:

- **36dp** high, tap- and drag-seekable, with elapsed and duration labels below.
- The played area has a solid baseline and an upward-only animated wave along its top edge. Its wave crests taper toward both ends of the played region.
- A second phase-shifted, lower-opacity wave sits behind the primary wave as a soft shadow.
- Wave phase loops every **1800ms** while the composable is active. Amplitude transitions between flat and playing state over the configured bloom duration; seeking suppresses the motion.
- Track baseline, wave amplitude, cycle length, shadow offset/opacity, primary opacity, thumb radius, unplayed stroke and bloom duration are read from settings, so the recipe is intentionally tunable.

Arc Music reference: `ArcNowPlayingScreen.kt`, `ScrubberAndTimer`.

## Other Now Playing transitions

- Current and previous artwork can coexist during a track change so the blur/cover replacement does not expose an empty frame.
- Sharp image alpha fades in over 800ms once loaded.
- Canvas artwork video fades in over 600ms after ready and slightly overscales the still art.
- Artwork-derived accent, background and text colors transition together over **1400ms**. The blurred backdrop fades in over **800ms**, retaining the previous blurred image while a replacement loads.
