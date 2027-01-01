---
title: Changelog
description: The versions of Artisan Daily Rewards, newest first.
sidebar:
  order: 6
---

## 2.0.1 (2027-01-01)

- Fixed: on a new server, the calendar and the milestones showed text keys such as
  `{i18n:daily.calendar.streak.title}`. Servers that already have the problem are repaired at the next start.
- Fixed: on a new server, the default rewards had their titles in English only.
- Your own texts and rewards stay as they are. A default reward you renamed does not take the
  translations of its former title.

## 2.0.0 (2027-01-01)

- Requires Artisan 2.0.0 or later. Artisan stores the `daily` project in its database.
  Edit the calendar in **Modules → Daily rewards → Settings**.
- Themes can target the calendar and milestone states by ID. Existing translation keys and claim actions stay the same.
- Reward titles use the module's source text and seven translations. Existing inline translations remain readable.

## 1.2.0 (2026-12-18)

- Requires Artisan 1.3.0 or later.
- Simplified Chinese (`lang/zh.yml`): player messages, shipped menus and the editor view.
- The module's files move once, at start, to `plugins/Artisan/modules/installed/daily/`.
- The shipped menus' texts are keys of the lang files (`daily.<menu>.<button>.<field>`), the same for
  the menu and its textured version.
- A reward icon's inline title and lore are read in the project's source language (`source_lang`, the
  former `default_lang`), and a text of several lines in a lang file is read whole.

## 1.1.0 (2026-12-17)

- Requires Artisan 1.1.0 or later.
- Player messages, shipped menus, dialogs, templates and the editor are translated into Spanish,
  Brazilian Portuguese, German, Russian and Polish, alongside English and French (`lang/*.yml`);
  a `pt_br` client reads `pt`.
- `min_playtime_minutes` adds up the day's sessions, kept in the database (table `<prefix>playtime`): a
  reconnection or a server restart no longer starts the wait again.
- The calendar opens on the page of today, the past week on its first row, and goes back four weeks
  more with its previous arrow (Artisan's `iterates.start_page`; `daily:calendar` keeps 42 days back).
- The calendar's "Day N" is the streak today makes (`daily:status` field `today_streak`): "Day 1", not
  "Day 0", while a new streak's first day waits for its playtime.
- The Settings and Rewards screens name their models, so the folder no longer
  holds `models/settings.yaml` and `models/rewards.yaml` (untouched copies go at the next start).
- The settings and the rewards are in `settings/settings.yml` and `settings/rewards.yml`, where Artisan
  now keeps a module's settings: a server's `data/settings.yml` and `data/rewards.yml` move there once
  at start, values kept, before the shipped files are synced.
- Daily claim, streak, freezes, one reward per day of the cycle, auto-claim, join reminder and the
  calendar menu.
- Settings and rewards split into `data/settings.yml` and `data/rewards.yml`, edited in the editor's
  **Settings** and **Rewards** screens; an older `data/calendar.yml` is split on start.
- The calendar menu previews in the editor with a sample player (every state of a day) and the rewards
  being edited; previewed as a player, its days as they went with the draft's rewards.
- The calendar menu pages through the next 104 days, 28 a page, its rows laid out as the Rewards
  grid (days 7, 14, 21, 28 on the last column; `daily:calendar` param `week`).
- Streak milestones (`milestones` in `data/rewards.yml`): bonuses on top of the day's reward, `at` once per
  streak or `every` again and again, edited under the Rewards grid. A day that reaches one glows in the
  calendar; a new milestones menu (`menus/milestones.yml`) pages through the next ones. New data source
  `daily:milestones`, new fields in `daily:calendar` and `daily:status`. The calendar's milestones button shows only when `milestones`
  holds at least one (`daily:status` field `has_milestones`, tested with an `expression` condition:
  `placeholder_equals` reads PlaceholderAPI only, the button stayed).
- `with_default_day` in `data/rewards.yml`: a day with its own reward replaces `default_day` (`false`, as
  before) or pays it too (`true`), for every day or day by day; set in the Rewards screen, a `+` marks the
  days that pay both.
- A reward or milestone icon shows its title in the player's language: the editor keeps the other
  languages in `lang/<lang>.yml` (`sources.rewards.…icon.title`), now read with the rewards. With no title
  in any language, the item keeps its own name (it showed no name). The calendar's claim button shows "Claim" or the time to the next
  reward (it stayed on "Loading…").
- The calendar tells a day's state at a glance: a reward to claim is a glowing lime dye, a claimed day a
  gray dye, a missed day a red dye (they showed the reward's icon, as the days to come, and a red pane). A calendar menu edited in the editor
  keeps its look until Reset.
- `/dailyadmin set <player> streak <n>` restores a streak that holds: it continues the next day, even after a
  break, and raises the longest streak (it used to be broken again at the next day).
- Freezes: `freeze.starting` in `data/settings.yml` (Settings screen) gives a new player freezes from their
  first day; `/dailyadmin give <player> freezes <n>` adds freezes, over `max_stock` if need be. The calendar's
  freezes item no longer says a covered day's reward is lost: it comes the day the player is back.
- The calendar's freezes item says plainly that a freeze keeps the streak without raising it, and that more
  days missed than freezes start it over; it counts down to the next freeze earned (`daily:status` field
  `next_freeze_in`, days of streak, -1 when the stock is full).
- A day a freeze covered shows in the calendar as its own state, a light blue dye (`covered`, `is_covered` in
  `daily:calendar`), apart from a missed day that broke the streak. The texts say "freeze" in English and "gel" in
  French (the French ones said "joker").
- A `textured` variant of the calendar and milestones menus for Java players who loaded the server's resource
  pack (`variants.yml`, `variants/textured/menus/`): a vanilla-style window drawn by the pack, a tile per state
  of a day, a green "Claim" button over three slots (greyed when nothing waits), tall arrows on both sides of
  the days, "Day N" (the streak) centred at the top, the freezes count at the bottom left and a trophy next to
  the close button. Players without the pack, and Bedrock players, keep the menus as they were. Needs an
  Artisan that draws images on row-bound elements.
- The streak's tooltip (the trophy and "Day N" in the textured calendar, the nether star in the other one)
  reads "Streak", then the current streak, the longest and the days played, without the day of the cycle.
  The trophy's next milestone and its click to the milestones only show when `milestones` holds one.
- The streak's warnings say what happened: "Missed days: your freezes cover them" and "Streak lost: it
  starts again at 1 today" (menus and `/daily`).
- With `min_playtime_minutes`, the join reminder no longer announces today's reward before the playtime
  unlocks it: it names only the days before that wait, and the `unlocked` message tells when today counts.
- `join_reminder` is now `notify_on_unlock` ("Notify on unlock" in the editor). A `data/settings.yml` that
  still says `join_reminder` is renamed at startup and keeps its value; the old key is still read.
- While today waits for `min_playtime_minutes`, the calendar's claim button (greyed) shows the minutes
  left, in its text and its tooltip
  (`daily:status` gains `playtime_locked` and `playtime_left`; an open calendar follows each minute and turns
  to "Claim" when the day counts). Once claimed, it says "Reward claimed", "Come back tomorrow" and the time
  until the next one.
- The textured calendar's two title texts carry their `line_height`: without it, the editor drew them outside
  the menu.
- The streak's tooltip no longer says "Missed days: your freezes cover them" (the `/daily` message stays),
  nor the days played: only the current streak and the longest (and the milestones on the trophy).
- Not yet: paid restore, tiers, `daily:*` actions, placeholders.

## 1.0.0 (2026-11-18)

- First public release: daily claim, streaks, freezes, one reward per day of the cycle, streak
  milestones, calendar and milestones menus, auto-claim and the editor Settings and Rewards screens.
  Requires Artisan 1.1.0 or later.
