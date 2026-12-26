# UI/UX and animation improvements

Implemented in the Compose source:

- Added a smooth crossfade transition when switching between Home, Goals, Calendar, and Insights.
- Reworked the bottom navigation with theme-aware surfaces, higher touch targets, selected-state pills, stronger selected labels, and a slightly more prominent add action.
- Made app cards use `MaterialTheme.colorScheme.surface` instead of hard-coded white, so dark mode no longer renders bright white cards against a dark background.
- Expanded the Material 3 color system with primary/secondary containers, outlines, surface variants, and dark-mode equivalents.
- Added shared Material 3 rounded shapes for consistent controls, dialogs, and fields.
- Preserved existing data, backup, reminder, calendar, and localization behavior.

Validation:

- Source brace/parenthesis checks pass.
- `:app:testDebugUnitTest` passes.
- `:app:assembleDebug` passes and produces a debug APK for device testing.
- The sandbox has no attached emulator/device, so instrumented tests were compiled but not executed on hardware here.

## Dynamic menu update

- Replaced the fixed bottom navigation row with a compact dark floating pill inspired by the supplied dynamic-island reference.
- The pill shows the current destination and an add action when collapsed.
- Tapping the pill expands it into Home, Goals, Calendar, Insights, Add, and collapse controls.
- The expansion uses a spring size animation and selecting a destination automatically collapses the menu.

## Interactive animation update

- Added crossfade + scale transitions between collapsed and expanded menu states.
- Added spring-based corner-radius morphing as the pill expands.
- Added rotating expand/collapse affordance.
- Added spring emphasis to the add button and selected destination icon.

## Haptic and sound cues

- Added system haptic feedback when the menu opens or closes.
- Added a lighter selection cue when switching destinations.
- Added a distinct Add action cue.
- Added Android click sound effects through the system sound-effect channel, so device sound settings remain respected.

## Custom main-tab transition

- Replaced the main content crossfade with a directional slide transition.
- Tabs slide in from the navigation direction and the previous tab slides away in the opposite direction.
- Added subtle fade and scale layers for a softer handoff.
- Disabled clipping during the transition so the incoming screen can travel naturally beyond the content bounds.

## Lower-end performance optimization

- Reduced the tab transition to a short slide + fade, removing full-screen scale transforms.
- Shortened enter/exit durations to 180/140 ms.
- Reduced the slide travel distance.
- Enabled clipping during the transition to reduce off-screen drawing.

## Transition mode setting

- Added a persisted settings selector for Full-screen and Low-end transitions.
- Full-screen keeps the richer slide, fade, and scale handoff.
- Low-end uses the shorter slide + fade path with clipping enabled.
- The choice is stored in SharedPreferences and restored across app launches.

## Haptic intensity setting

- Added a persisted Dynamic Menu haptic selector with Off, Light, and Full levels.
- Off disables vibration while retaining the system click sound cue.
- Light uses a subtle `CLOCK_TICK` cue for every menu interaction.
- Full preserves interaction-specific Android haptic constants for opening, navigation, and Add actions.

## Automated UI tests and build

- Added Compose instrumentation coverage for switching from Home to Goals in both Full-screen and Low-end transition modes.
- The test marks onboarding complete, persists the selected mode, launches the activity, opens the Dynamic Menu, selects Goals, waits for Compose idle, and verifies the Goals screen.
- Added the Android test runner and Compose UI test dependencies.

## Notification improvements

- Added a clear notification title using the active resolution name and a larger quote body for better readability.
- Added a tap action that opens the Resolutions app, while Complete and Snooze remain available directly from the notification.
- Added reminder notification metadata including reminder category, private lock-screen visibility, timestamp, grouping, timeout, and expanded text styling.
- Improved the notification channel with a description, vibration pattern, and notification-badge support.
- Added defensive handling so disabled or expired reminders cannot display stale notifications.
- Reminders are now rescheduled after app updates as well as reboot, time changes, and timezone changes.

## Quick actions and widget

- Added launcher quick actions for New resolution, Goals, and Insights.
- New resolution opens the creation dialog directly; Goals and Insights open their corresponding app tabs.
- Added a lightweight classic Android home-screen widget showing today’s completed/total resolutions and percentage progress.
- The widget opens the app when tapped and refreshes after in-app check-ins, notification completion, resolution edits, and resolution creation/deletion.
- The widget uses `RemoteViews`, a 30-minute periodic refresh, and no additional UI runtime dependency for lower memory and battery overhead.
- Added a resource-qualified compact layout for small-screen devices with reduced padding, smaller typography, a single-line progress summary, and a shorter Open button.
- The compact layout keeps the same accessibility IDs and tap behavior as the standard widget layout.

## White-and-blue restyle with full dark mode

- Rebuilt the Material 3 palettes: light is white surfaces on a near-white canvas with a vivid blue primary; dark is deep ink surfaces with soft blue accents, both with containers, outlines and surface variants.
- Every accent colour is now theme-aware (primary/secondary/tertiary getters); the calendar heatmap, progress bars, quote card, check-in buttons, priority chips and week strip all follow the theme.
- Added a values-night system-bar theme so status and navigation bars match dark mode, with a dark splash background colour.
- Added a light/dark toggle in the Home header (sun/moon icon), persisted through the existing dark-theme setting; the Stats screen switch still works.
- The dynamic menu pill now uses the themed surface: white with blue accents in light mode, dark ink in dark mode.

## Animation polish

- Home content settles in with a staggered fade-and-rise cascade (check-in cards, mini cards, the progress card).
- Added an animated circular progress ring on the Home progress card that sweeps to today's percentage.
- Check-in cards now spring down slightly while pressed.
- Onboarding steps slide and fade in the navigation direction between the six steps.

## Full translation and bug-fix pass

- Every language table now covers every key: Yoruba and Igbo gained the 116 keys they were missing, and the menu, transition and haptic keys were added to all nine other languages, using the same terminology the existing tables already use.
- New localized strings: daily reflection card, "Days between reminders", "Monthly activity", the onboarding intro, and the exact-alarms row.
- Notifications, the widget and the launcher shortcuts are now localized through Android string resources (values-fr, -es, -pt, -ar, -ha, -yo, -ig, -de, -hi).
- All 30 daily quotes are translated into all nine other languages; the home card and notifications pick the quote in the user's language.
- Bug fixes: haptic "Off" no longer silences the click sound; the widget refresh uses goAsync so updates cannot be dropped; shortcut and notification taps while the app is already open now work (onNewIntent); the reminder chain reloads the resolution from the database before rescheduling, so repeat anchors no longer drift; the progress ring animates from zero on entry; and a Settings row now offers to enable exact alarms when Android has denied them.

## Round 5 — Onboarding polish, daily streak, celebration & features (2026-12-18)

Onboarding
- Breathing hero badge on the welcome step, staggered entrance for every block (intro card, how-it-works, language chips).
- Animated progress bar (springs to each step) plus animated dot indicators; step counter slides between values.

Daily streak
- New streak hero card on Home: flame badge, count-up animation, best-record chip, motivation line ("keep it going" vs "start a streak"), goals-on-a-streak line, and the last 7 days as dots (today squared).
- Insights gains a current-streak and goals-on-a-streak stat row.

Daily check-in
- Celebration card with a springy star burst appears whenever every active goal is checked in for today.
- Check-in button now pops (bouncy scale) at the moment a goal is checked.

More features
- Week navigation: the week strip (Home + Calendar) now has previous/next arrows with a date-range label; markers stay readable on the selected day.
- Quote shuffle: new shuffle button on the daily quote pulls a different quote instantly.
- Calendar week header replaces the old static caption.

Translations & bug fixes
- Fixed a missing comma in the English table that broke compilation, and repaired 60 entries across fr/es/pt/de whose closing quotes were lost (compile blockers).
- fr/es/pt/de had silently fallen back to English for the reflection, onboarding, exact-alarm and repeat keys; real translations restored.
- Removed ~1,000 duplicate map entries left by earlier rounds (later-wins behavior preserved exactly).
- Localized previously hardcoded strings: repeat schedule labels ("Repeats daily", "One-time resolution", "Repeat on", …), the 30-day activity caption and axis label.
- 26 new keys (streak, celebration, week navigation, repeat schedule) added to all 10 languages; every table verified complete: 278 keys, no duplicates, no untranslated values.

## Round 6 — Life balance review (from the notebook pages) (2026-12-19)

New Balance tab (5th tab in the bottom menu), built from the handwritten pages:
- **Rate your life**: the seven areas from the paper — Health, Family, Spirituality, Finance, Education, Friends, Fun — each scored 1–10 with tappable bars, saved per day into a new Room table (DB v6 → v7 with migration).
- **Yearly recap**: pick a year and see each area's average score for the first and second half (Jan–Jun vs Jul–Dec), with an up/down/equal arrow exactly like the paper's "Jan-Aug = 2, Sep-Dec = 9" layout.
- **Stop doing list**: add items, tick them off, delete them.
- **Open loops**: "write out anything pulling your attention", then close each loop with a tick.
- **Rules for a better life**: the four rules from the paper (Protect your time, Invest in yourself, Say no without guilt, Surround yourself with winners) plus your own rules you can add and remove.

Under the hood
- New entities LifeAreaRating and ReviewNote, LifeReviewDao, and LifeReviewEngine (latest scores + half-year averages).
- Backup format v3 now carries ratings and notes; v1/v2 backups still restore, and restore validates dates and area keys.
- 36 new strings translated into all 10 languages (314 keys per table, verified mechanically).
- APK review: the Manus-built app-debug.(3).apk matches this source (same classes, migrations, resources and localization keys) — nothing needed merging from it.

## Round 7 — To-do list, tickable home widget, rename (2026-12-19)

- **To-do list on Home**: a new card below today's check-ins. Add tasks, tick them with a springy check-pop animation, watch the progress bar fill (animated), strike through completed tasks, delete them, and clear all completed in one tap. The header shows "x of y done".
- **To-do home-screen widget**: a second widget next to the progress widget. It lists your four most recent open tasks with real tick boxes — tapping a row toggles the task on the spot, straight from the home screen (each row carries its own tap target). Tapping the title opens the app. Updates live whenever you change the list in the app.
- **Rename**: the app is now "Resolutions - New Year and Goal Tracker" in the launcher.
- **Under the hood**: new todo_items table (DB v7 → v8 with migration), TodoDao, backup format v4 (v1–v3 still restore), 5 new strings translated into all 10 languages, and 6 widget strings in every locale.
