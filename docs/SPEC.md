# Timeblock v1 spec

Android-first day planner built around timeblocks and habit building. Offline only for now.

## v1 (this release)

- **Day timeline.** Blocks for the selected day in time order. Each block shows start and end time, duration, an icon in a colored pill sized by duration, and a done toggle. Gaps of 15 minutes or more show as "free" time.
- **Week strip.** Seven days at the top, arrows to change week, a dot on days that have blocks, a "Today" button when away from today.
- **Block editor** (bottom sheet). Title, icon, color, date, start time, duration (presets plus 5 minute steps). Edit or delete by tapping a block.
- **Icon from name.** Typing a title picks an icon and color automatically ("Gym" gives a dumbbell). English and French keywords. Picking an icon or color by hand stops the automatic choice for that block, and "Auto" in the icon picker turns it back on.
- **Smart default start.** New blocks start after the last block of the day, and never in the past when planning today.
- **Notifications.** A notification fires when a block starts, unless it's already done. Alerts survive reboots and app updates.
- **Storage.** Local Room database on the phone.

## Next (planned)

1. **Memory layer.** Remember every block. Title autocomplete from past blocks, pre-filling icon, color, duration and usual start time. Recurring blocks (daily, weekdays, custom). Habit streak per block.
2. **Feedback loop.** Ideas from Paul go into the backlog and ship in small releases.
3. **Later.** Sync and backup, calendar import, widgets.

## Install

Every push to `main` builds a signed APK and publishes it as a GitHub release named `build-N`. Download the APK on the phone and install it. Builds share one signing key, so a new build installs over the old one and keeps your data.
