---
title: settings.yml
description: When the game day ends, auto-claim, playtime, the join reminder and the freezes.
sidebar:
  order: 2
---

`plugins/Artisan/modules/installed/daily/settings/settings.yml` sets how days count. Edit it in the editor (the
**daily** folder, **Settings**); a publish applies it.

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

A day counts for the streak when the player is there: they join (or are online at the reset) and play
`min_playtime_minutes`. Its reward then waits, with the day of the cycle and the streak of that day, until
they claim: `/dailyrewards claim`, the menu or auto-claim pays every reward that waits, however old.

A day the player was not there is missed. One freeze covers one missed day and the streak goes on; the
covered day does not count, so the reward the player would have reached that day (its day of the cycle,
its milestones) comes the day they are back: a big reward is delayed, never lost. Freezes are spent only
when they cover every missed day: 3 days missed with 2 freezes break the streak and keep the 2 freezes.

A claim is recorded in the database before the actions run, so two servers on one database never pay one
reward twice. A player who leaves before the reward is handed out gets it at their next join.

See [how to claim rewards automatically after 15 minutes of play](../../recipes/min-playtime/).

## Messages

The messages are in the jar's `lang/<code>.yml` (MiniMessage; en, fr, es, pt, de, ru, pl, where pt is Brazilian Portuguese). Override a key in
`plugins/Artisan/modules/installed/daily/lang/<code>.yml`; a new `<code>.yml` adds a language.
The calendar's and milestones' texts are keys there too, under `daily.` (`daily.calendar.title`,
`daily.common.close`…): the menu and its textured version name the same keys.
