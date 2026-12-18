---
title: Install
description: Put the jar next to Artisan, start the server, and claim the first reward.
sidebar:
  order: 1
---

1. Install [Artisan](../../artisan/getting-started/install-admin/) 1.3.0 or newer (API 1.30.0).
2. Drop `ArtisanDailyRewards-<version>.jar` into `plugins/`.
3. Start the server. The console names the time zone of the game day:

   ```text
   [ArtisanDailyRewards] Enabled in Europe/Paris (Artisan API 1.30.0).
   ```

4. Join, type `/dailyrewards`: the calendar opens, today's reward waits. A click on today claims it.

## What the first start writes

Artisan keeps these files in `plugins/Artisan/modules/installed/daily/`:

| Path | Contents |
|---|---|
| `settings/settings.yml` | [Settings](../configuration/settings/): reset time, auto-claim, playtime, reminder, freezes |
| `settings/rewards.yml` | [Rewards](../configuration/rewards/): the cycle and the reward of each day |
| `menus/calendar.yml` | What `/dailyrewards` opens |
| `lang/<code>.yml` | Your overrides of the messages |

They are system elements: a missing file is written again, an untouched one follows each new version,
an edited one stays yours until **Reset** in the editor.

## Coming from an older version

On startup, Artisan splits a customized `data/calendar.yml` into `settings.yml`
and `rewards.yml`. It backs up the old file as
`plugins/ArtisanDailyRewards/calendar-<date>.yml` before removing it.

If both new files exist, Artisan leaves the old file in place and ignores it.
