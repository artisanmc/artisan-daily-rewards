---
title: settings.yml
description: When the game day ends, auto-claim, playtime, the join reminder and the freezes.
sidebar:
  order: 2
---

Set the reset time, minimum playtime and freeze limits in
`settings/settings.yml` in the `daily` project. Publish to apply changes.

```yaml
reset_time: "00:00"      # when the game day ends, server time
auto_claim: "off"        # off | on | player
min_playtime_minutes: 0  # minutes played in the day before it counts
notify_on_unlock: true   # tell the player their reward is unlocked
freeze:
  earn_every: 7          # days of streak per freeze; 0: never
  max_stock: 2           # freezes held at most
  starting: 0            # freezes a new player holds from their first day
```

| Key | Type | Default | Effect |
|---|---|---|---|
| `reset_time` | `HH:MM` | `"00:00"` | When the game day ends, in the server's time zone. |
| `auto_claim` | `off`, `on`, `player` | `off` | `off`: the player claims. `on`: claimed at join and at the reset. `player`: each player chooses with `/dailyrewards autoclaim`. |
| `min_playtime_minutes` | integer ≥ 0 | `0` | Minutes played in the game day before it counts and its reward can be claimed. The day's sessions add up, kept in the database: a reconnection or a server restart loses nothing (a crash loses the session running then). |
| `notify_on_unlock` | boolean | `true` | Tell a player when today's reward is unlocked, and remind them at join of the rewards of the days before that wait. Formerly `join_reminder`: a file that still says so is renamed at startup, its value kept. |
| `freeze.earn_every` | integer ≥ 0 | `7` | Days of streak per freeze. `0`: never. |
| `freeze.max_stock` | integer ≥ 0 | `2` | Freezes a player holds at most. |
| `freeze.starting` | integer ≥ 0 | `0` | Freezes a new player holds from their first counted day. Above `max_stock`, `max_stock`. Players already counted get none. |

## How a day counts

Once a player meets `min_playtime_minutes`, the day counts toward their streak.
`/dailyrewards claim`, the menu and auto-claim all pay every pending reward.

A freeze protects the streak without advancing the cycle. Rewards resume when
the player returns. Freezes only apply if they cover the entire gap.

| Days missed | Freezes held | Result |
| --- | --- | --- |
| 2 | 2 | Streak saved, no freezes left |
| 3 | 2 | Streak broken, both freezes kept |

Artisan records each claim before delivery to prevent double payouts across servers.
If a player disconnects before delivery, they receive the reward on their next join.

See [how to claim rewards automatically after 15 minutes of play](../../recipes/min-playtime/).

## Messages

Override MiniMessage keys in `lang/<code>.yml`.
For example, `daily.calendar.claim.states.1.title` labels an available reward with or without a theme.
Create another language file to add a translation.

## Menu themes

The calendar and milestones work without a resource pack. Vanilla Extended is an optional theme
for Java players with the pack loaded. It moves the arrows to the sides and draws the claim
button across three slots. The reward rules and page order stay the same.

An Artisan 2.0 theme can target elements and states by ID under `modules/daily/menus/`.
For the `claim` button in `calendar.yml`, the first matching state wins. The game checks
`waiting`, `available`, then `claimed`. Only `available` runs the claim action.
