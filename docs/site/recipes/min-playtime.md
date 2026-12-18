---
title: Play before claiming
description: Count a day only after 15 minutes of play, and claim automatically.
topic: daily-rewards
sidebar:
  hidden: true
---

A day counts after 15 minutes played that day (sessions add up, a restart keeps them), and its reward is claimed for the player at once.

```yaml
# plugins/Artisan/modules/installed/daily/settings/settings.yml
min_playtime_minutes: 15
auto_claim: "on"
notify_on_unlock: true
```

Before the 15 minutes, `/dailyrewards claim` answers how long is left. With `auto_claim: "on"`, the reward is
also claimed at the reset for players online then.
