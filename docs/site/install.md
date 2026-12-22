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
| `lang/<code>.yml` | Your overrides of the messages |

They are system elements: a missing file is written again, an untouched one follows each new version,
an edited one stays yours until **Reset** in the editor.

## Coming from an older version

Upgrade Artisan and Daily Rewards together. Before upgrading from Artisan 1.x, back up
the database, `plugins/Artisan/modules/installed/daily/` and any legacy
`plugins/ArtisanDailyRewards/artisan_module/`. Artisan adopts existing customizations into
the `daily` project during startup.

Daily Rewards splits a customized `data/calendar.yml` into `settings/settings.yml`
and `settings/rewards.yml`. It backs up the old file as
`plugins/ArtisanDailyRewards/calendar-<id>.yml` before removing it.

If either new file exists, Artisan leaves the old file in place and ignores it.
