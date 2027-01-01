---
title: Commands and permissions
description: Check streaks, claim pending rewards and test the reward cycle.
sidebar:
  order: 4
---

Players can open the calendar with `/dailyrewards`. To rename a command or add
an alias, open **Modules → Daily rewards**, edit the command and select **Deploy**.

| Command | Permission | Effect | Example |
|---|---|---|---|
| `/dailyrewards` | `daily.use` | Opens the calendar. | `/dailyrewards` |
| `/dailyrewards claim` | `daily.use` | Claims all pending rewards. | `/dailyrewards claim` |
| `/dailyrewards status` | `daily.use` | Shows the player's streak, best streak, freezes and claim status or time left to play. | `/dailyrewards status` |
| `/dailyrewards autoclaim [on\|off]` | `daily.use` | Toggles automatic claims when [Auto-claim](../configuration/settings/) is set to `player`. Omit the argument to switch modes. | `/dailyrewards autoclaim on` |
| `/dailyadmin info <player>` | `daily.admin` | Shows the player's streak, freezes and reward history. | `/dailyadmin info Steve` |
| `/dailyadmin set <player> <streak\|longest\|freezes> <value>` | `daily.admin` | Corrects a counter. Setting a streak preserves any higher personal best and prevents past bonuses from paying again. Use `streak 0` to start over. | `/dailyadmin set Steve streak 40` |
| `/dailyadmin give <player> freezes <n>` | `daily.admin` | Adds freezes. A player above the normal limit stops earning freezes until below it again. | `/dailyadmin give Steve freezes 2` |
| `/dailyadmin day [+n\|-n\|reset]` | `daily.admin` | Shows or shifts the game day for everyone on an H2 test server. Use `reset` to restore the clock. | `/dailyadmin day +1` |

| Permission | Default | Allows |
|---|---|---|
| `daily.use` | everyone | `/dailyrewards` and its subcommands |
| `daily.admin` | op | `/dailyadmin` |
| `daily.restore`, `daily.restore.free` | everyone, nobody | Reserved for paid streak restoration, which is not available yet. |
