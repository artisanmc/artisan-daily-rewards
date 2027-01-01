---
title: General settings
description: Choose when a game day counts, how players claim rewards and how freezes protect a streak.
sidebar:
  order: 2
---

Open **Modules → Daily rewards → Settings → General** in the Artisan editor.
Changes stay in your draft until you select **Deploy** and confirm.
Artisan stores the published settings in its database.

| Setting | Default | What it does |
|---|---|---|
| **Reset time** | `00:00` | Starts a new game day in the server's time zone. Use 24-hour time, such as `06:00`. |
| **Auto-claim** | `off` | Choose `off` for manual claims, `on` to claim automatically when a reward unlocks, or `player` to let players choose with `/dailyrewards autoclaim`. |
| **Playtime before the day counts** | `0` | Minutes a player must spend online during that game day. Zero counts the day on join or at reset. |
| **Notify on unlock** | On | Tell players who claim manually when a reward unlocks and remind them about pending rewards when they join. |

## How a day counts

Sessions in the same game day add up. With a 15-minute minimum, a player who
plays 10 minutes and returns for 5 more earns today's reward. The streak
advances when the day counts, even if the player claims later.
See [how to set up automatic claims after 15 minutes](../../recipes/min-playtime/).

Players can click an available reward in `/dailyrewards` or run
`/dailyrewards claim` to collect all pending rewards. If they disconnect
before delivery, the module retries on their next join.

## Freezes

Each freeze covers one missed day. A covered day preserves the streak without
advancing the [reward cycle](../rewards/).

| Setting under **Freezes** | Default | What it does |
|---|---|---|
| **Earned every** | `7` | Award a freeze every seven days of a streak. Set this to `0` to disable earning freezes. |
| **Held at most** | `2` | Stop awarding freezes when the player reaches this limit. |
| **Held at the start** | `0` | Give new players this many freezes on their first counted day, up to the limit. |

Freezes are spent only if they cover the whole gap. A player with two freezes
who misses two days keeps the streak and spends both. If they miss three days,
the streak breaks and they keep both freezes.

## Messages

Open **Translations → Daily rewards**, choose a language and search for the
message. For example, `daily.calendar.claim.states.1.title` labels the
button when a reward is available. Edit the text and deploy the translation.
