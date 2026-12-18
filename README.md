# ArtisanDailyRewards

Daily rewards built on Artisan: each day a player comes counts for their
streak and earns a reward they claim, then or later; they keep a streak, earn bigger rewards as the streak grows, loop through a reward cycle, and can save a
broken streak with freezes or a paid restore.

Requires Paper 1.21+ (Folia supported) or Spigot 26.1+ (Spigot 1.21.x is not supported), and **Artisan with API 1.28.0 or later**. Artisan provides
the database (H2, MySQL or MariaDB, set in `plugins/Artisan/environment.yml`), the action engine
that pays the rewards, the menus and the editor.

**Status:** the daily claim, the streak, the freezes, one reward per day of the cycle, the streak
milestones and the calendar and milestones menus work. The base reward, the tiers, the paid restore,
the `daily:*` actions and the placeholders come next.

User docs: [`docs/site/`](docs/site/), published on
[artisanmc.net/docs/daily-rewards](https://artisanmc.net/docs/daily-rewards/) at each release.

## Commands

| Command | Permission | Does |
|---|---|---|
| `/dailyrewards` | `daily.use` (everyone) | Opens the calendar |
| `/dailyrewards claim`, `/dailyrewards status`, `/dailyrewards autoclaim [on\|off]` | `daily.use` | Claims what waits, the streak in chat, auto-claim when `auto_claim: player` |
| `/dailyadmin info <player>`, `set <player> <streak\|longest\|freezes> <value>`, `give <player> freezes <n>`, `day [+n\|-n\|reset]` | `daily.admin` (op) | Inspect, correct (`set … streak` restores a streak that holds, see below), give freezes (over `max_stock` if need be), shift this server's game day to test |

`daily.restore` and `daily.restore.free` are declared for the paid restore, not implemented yet.

## Calendar

Artisan keeps these files in `plugins/Artisan/modules/installed/daily/` (a system template: a missing file
is written again, an edited one stays yours until Reset in the editor):

The settings and the rewards are in `settings/`, where Artisan keeps a module's settings (API 1.20.0);
before, they were in `data/`, and a start moves them there once, values kept.

- `settings/settings.yml`: reset time, auto-claim, playtime before the day counts, join reminder,
  freezes (`freeze.earn_every`, `max_stock`, `starting`: held from a new player's first day). Edited in the editor's **Settings** screen.
- `settings/rewards.yml`: `cycle_length`, the rewards and the `milestones`. `days` is keyed by the day of the cycle
  (1 to `cycle_length`), `default_day` covers the others; `with_default_day` (global, or per day) pays
  `default_day` on top of a day's own reward instead of replacing it. Each reward has an `icon` (the item the
  menu shows) and `actions` (run at the claim, with `{streak}`, `{cycle_day}` and
  `{cycle_length}`). Edited in the editor's **Rewards** screen: a grid of the cycle, the days with
  their own reward highlighted, the others showing `default_day` faded; a click on a day edits it,
  gives it its own reward or sends it back to `default_day`. `milestones` (a list, under the grid
  in the Rewards screen) are bonuses of the streak paid on top of the day's reward: `at: N` once
  per streak, `every: N` (from `from`, by default `N`) again and again; everything a day reaches is
  paid. Keep at least one `every` milestone: a one-time milestone pays again after a break, so
  without a repeating one a player past the last milestone gains by breaking their streak.
- `menus/calendar.yml`: what `/dailyrewards` opens. The last 7 days as they went (claimed, waiting to be
  claimed, missed), today (a click claims everything that waits), and the next 104 days with the
  reward each one pays if the player comes every day, 28 days a page (arrows at the bottom). A reward
  to claim is a glowing lime dye, a claimed day a gray dye, a missed day a red dye, a day a freeze covered a light blue dye (the `material` of
  each state of the `days` element). A day to come that reaches a milestone glows; the beacon (shown only when `milestones` holds one) opens `menus/milestones.yml`, the next 112 milestones,
  28 a page.
- `variants.yml` and `variants/textured/menus/`: the `textured` variant of both menus, for Java players who
  loaded the server's resource pack (Artisan's `textured` menu variant; Bedrock players and those without the
  pack keep the menus above, and a player can pick theirs with `/artisan variant`). Same
  inputs, data and clicks, drawn with Artisan's base library (API 1.22.0): the window `artisan:screen.6.list`
  (`vanilla_texture: false`), the window `screen.6.list` named with its title (API 1.24.0), the components `stat`, `button` and `button.off` (API 1.23.0), the base's arrows and controls, and a 16×16
  tile per state of a day (`components/daily_day_*`: a tile of the base and its icon, named as an image
  because a list names images). A pack that redraws the base redraws these menus. These tiles are the
  module's only components: the names of the images shipped up to version 25 are gone since version 27. The texts ("Day N", the freezes count, the claim button's
  label) are title layers and labels. A day to come keeps its reward's item.

Before version 2 of these files, everything was in `data/calendar.yml`. At startup an edited
`data/calendar.yml` is split into the two files (the old one is copied to
`plugins/ArtisanDailyRewards/calendar-<date>.yml`, then removed); when both new files already
exist it is left as is and no longer read.

The menus read three data sources:

| Source | Rows | Fields |
|---|---|---|
| `daily:calendar` | one per game day; params `past` (7, at most 42 with `week`'s shift), `future` (20) and `week` (0; `7` starts the list on a grid column, today on the column of its cycle day, days from `future` moved to `past`) | `id`, `date`, `offset`, `status` (`before`, `claimed`, `missed`, `covered`, `available`, `upcoming`), `is_today`, `is_claimed`, `is_missed`, `is_covered`, `is_before`, `is_available`, `is_upcoming`, `cycle_day`, `has_reward`, `icon`, `streak`, `is_milestone`, `milestone_count`, `milestone_icon` |
| `daily:status` | one | `loaded`, `streak`, `today_streak` (the streak today makes: `streak`, plus 1 while today waits), `longest`, `total`, `freezes`, `freeze_max`, `next_freeze_in`, `claimed_today`, `unclaimed`, `can_claim`, `at_risk`, `broken`, `lost`, `cycle_day`, `cycle_length`, `until_reset`, `playtime_locked`, `playtime_left`, `has_milestones`, `next_milestone`, `next_milestone_in` |
| `daily:milestones` | one per coming milestone; param `count` (28, at most 200) | `id`, `streak`, `offset`, `date`, `is_today`, `repeats`, `every`, `icon` |

`available` is any day whose reward waits: today, or a day before when the player was there
without claiming.

## Days and claims

A day counts for the streak when the player is there: they join (or are online at the reset)
and play `min_playtime_minutes` that day, sessions added up (kept in the database, so a restart
loses nothing). Claiming is separate. The reward of a counted day waits, with
the day of the cycle and the streak of that day, until the player claims: `/dailyrewards claim` (or the
menu, or auto-claim) pays every reward that waits, however old. A day the player was not there is
missed: the freezes may keep the streak. A covered day does not count, so the reward the player would
have reached that day (its day of the cycle, its milestones) comes the day they are back: it is
delayed, never lost. Without enough freezes the streak breaks and no freeze is spent.

The first time a player counts in a game day, the `unlocked` message (in `lang/`, a click opens
`/dailyrewards`) tells them the reward is unlocked; `notify_on_unlock: false` turns it off, auto-claim
claims instead.

Whether a day pays milestones is decided when it counts: its streak is above the highest streak
already paid in this streak (`milestone_mark`, back to 0 at a break) and a milestone matches it.
The claim then runs the day's actions, then those of each milestone of that streak, and says so
in chat (`claim.milestone`).

`/dailyadmin set <player> streak <n>` restores a streak: the player counts as there yesterday
(today if today already counts), so the next day continues it even after a break; `longest`
rises to `n`, a kept-aside break is dropped, and `milestone_mark` rises to `n` (no milestone at or
below it is paid again). `streak 0` starts over, the mark with it.

A claim takes its delivery in the database before the actions run, so two servers never pay one
reward twice. A player who leaves before the reward is handed out gets it at their next join.

`/dailyrewards status` still prints the streak in chat.

## Build

```bash
./gradlew build   # → build/libs/ArtisanDailyRewards-<version>.jar
```

The Rewards grid is the module's view in the Artisan editor, built from `editor/` (React, against
`@artisan/editor-sdk`) into `src/main/resources/artisan-editor/ui.js`, which is committed and
served by the jar. After a change under `editor/`:

```bash
cd editor && npm install && npm test && npm run build
```

The SDK comes from its archive in `editor/vendor/` (`npm pack` of Artisan's
`editor/packages/editor-sdk`) as long as it is not on npm. Its `MAJOR.MINOR` is
`DailyRewardsModule.EDITOR_SDK`; an Artisan editor older than that shows the generated form instead.

`artisan-core-api` comes from `repo.artisanmc.net`. Until the version in `gradle.properties` is
released there, publish it locally from Artisan's `main` branch:

```bash
cd <artisan>/plugin && ./gradlew :artisan-api:publishToMavenLocal -PapiVersion=<artisanApiVersion>
```
