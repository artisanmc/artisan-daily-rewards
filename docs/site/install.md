---
title: Install
description: Put the jar next to Artisan, start the server, and claim the first reward.
sidebar:
  order: 1
---

1. Install [Artisan](../../artisan/getting-started/install-admin/) 2.0.0 or later.
2. Drop `ArtisanDailyRewards-<version>.jar` into `plugins/`.
3. Start the server. The console names the time zone of the game day:

   ```text
   [ArtisanDailyRewards] Enabled in Europe/Paris.
   ```

4. Join, type `/dailyrewards`: the calendar opens, today's reward waits. A click on today claims it.

## What the first start writes

Artisan manages these files in the `daily` project. Edit and publish them in the Artisan editor.

| Path | Contents |
|---|---|
| `settings/settings.yml` | [Settings](../configuration/settings/): reset time, auto-claim, playtime, reminder, freezes |
| `settings/rewards.yml` | [Rewards](../configuration/rewards/): the cycle and the reward of each day |
| `menus/calendar.yml` | What `/dailyrewards` opens |
| `menus/milestones.yml` | Upcoming streak milestones |
| `lang/<code>.yml` | Your overrides of the messages |

New projects use the standard menus. A separate theme can change their appearance.
Artisan adds new files and merges updates while preserving local edits and deletions.

## Coming from an older version

Upgrade Artisan and Daily Rewards together. Before upgrading from Artisan 1.x, back up
the database, `plugins/Artisan/modules/installed/daily/` and any legacy
`plugins/ArtisanDailyRewards/artisan_module/`. Artisan adopts existing customizations into
the `daily` project during startup. Older projects keep any textured variants and day tiles.
If a player still sees the old layout, check the project's `variants.yml` and the server's variant rules.

Daily Rewards splits a customized `data/calendar.yml` into `settings/settings.yml`
and `settings/rewards.yml`. It backs up the old file as
`plugins/ArtisanDailyRewards/calendar-<id>.yml` before removing it.

If either new file exists, Artisan leaves the old file in place and ignores it.
