---
title: Artisan Daily Rewards
description: Daily rewards with a streak, a reward cycle and freezes, edited in Artisan.
sidebar:
  order: 0
---

Reward players for returning each day. Players can claim unlocked rewards later.

A cycle sets the daily rewards. Milestones add streak bonuses, and freezes protect streaks when players miss a day.

## Requirements

| Requirement | Details |
|---|---|
| Server | Paper 1.21 or newer, Folia supported |
| Java | 21 |
| Artisan | API 1.30.0 or newer (Artisan 1.3.0 or later) |

Artisan provides the database (H2, MySQL or MariaDB, set in `plugins/Artisan/environment.yml`), the
action engine that pays the rewards, the menu and the editor.

## Set up the module

- [Install the module](install/).
- [Settings](configuration/settings/) (reset time, auto-claim, freezes) and
  [rewards](configuration/rewards/) (the cycle).
- [Commands and permissions](commands/).

## Examples

- [A weekly cycle](recipes/weekly-cycle/)
- [Play before claiming](recipes/min-playtime/)
- [Money and a command as a reward](recipes/money-reward/)
