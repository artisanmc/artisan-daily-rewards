---
title: Install
description: Install Daily Rewards, open the calendar and find the module in the Artisan editor.
sidebar:
  order: 1
---

1. Install [Artisan](../../artisan/getting-started/install-admin/) 2.0.0 or later.
2. With the server stopped, put the [Daily Rewards JAR](/modules/daily-rewards/versions/) in `plugins/`.
3. Start the server. Check the game day's time zone in the console.
   For example, `[ArtisanDailyRewards] Enabled in Europe/Paris.`
4. Join and run `/dailyrewards`. With the default settings, click today to claim your first reward.

## Where to make changes

Run `/artisan editor` and open **Modules → Daily rewards → Settings**.
Choose [General](../configuration/settings/) for the daily reset and freezes
or [Rewards](../configuration/rewards/) for the reward grid and streak bonuses.
Choose **Deploy**, review the changes and confirm.

Artisan stores the `daily` project in its database. Any YAML names in the
deployment review identify documents inside that project. Daily Rewards also
stores player streaks, playtime and claims in the database.
Artisan uses H2 by default. To change the database connection, edit
[environment.yml](../../artisan/configuration/environment/) on the server.

The calendar and milestones work without a resource pack. To change their
appearance, open [Themes](../../artisan/editor/themes/) in the editor.

## Coming from an older version

Before upgrading from 1.x, stop the server and back up the database, plugin
folders and JARs together. Update Artisan and Daily Rewards in the same shutdown.
On startup, Artisan imports existing projects into the database. After a
successful import, it archives the original project folders under
`plugins/Artisan/migrated-backup/`. Check your settings, rewards and menus
in the editor.

If your old calendar stored both settings and rewards in one document, Daily
Rewards separates them and saves a backup in
`plugins/ArtisanDailyRewards/calendar-<id>.yml`. If either part already exists,
Daily Rewards keeps the separate configuration and logs a warning about the old calendar.
