---
title: Troubleshooting
description: Check the project settings, reset time and streak when rewards do not arrive.
sidebar:
  order: 5
---

For reset, playtime and freeze settings, open **Modules → Daily rewards → Settings → General**.
After editing, select **Deploy** and confirm the changes.

| Symptom | Cause | Fix |
|---|---|---|
| `ArtisanDailyRewards needs Artisan 2.0.0 or later` | Artisan is missing, too old or failed to start. | Install Artisan 2.0.0 or later and check the console. |
| No configuration files in the plugin folder | Artisan stores the module project in its database. | Open [General](../configuration/settings/) or [Rewards](../configuration/rewards/) in the editor. |
| `Play … more to claim today's reward.` | The player has not reached **Playtime before the day counts**. | Check `/dailyrewards status`. Sessions in the same game day add up. |
| `Your streak changed at the same time elsewhere, please try again.` | Two servers tried to update the same streak. | Check `/dailyrewards status` and claim any rewards still pending. |
| `Daily rewards are paused on this server, ask an administrator.` | A server uses a different time zone from the shared database. | Check both zones in the console. Give all servers on this database the same time zone with `-Duser.timezone=…`, then restart them. |
| The day does not change at midnight | **Reset time** uses the server's time zone. | Check `Enabled in …` at startup and set the reset time for that zone. |
| A streak broke after missed days | The player had too few freezes to cover the gap. | Use `/dailyadmin set <player> streak <n>` to restore the streak without paying missed rewards. Use `/dailyadmin give <player> freezes <n>` to cover future gaps. |
