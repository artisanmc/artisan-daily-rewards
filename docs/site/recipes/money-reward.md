---
title: Money and a command as a reward
description: Give coins each day and add a crate key on day 28.
topic: daily-rewards
sidebar:
  hidden: true
---

Give players 100 coins and a streak message every day, plus a crate key on
day 28. This example uses Vault, an economy plugin and a crates plugin.

1. Open **Modules → Daily rewards → Settings → Rewards**. Keep the 28-day cycle.
2. Select **The other days**. Give the icon a title such as `100 coins`.
   Replace the bread action with **Give money** for `100`, then add
   **Send a message** with `Day {cycle_day}/{cycle_length}, streak {streak}.`
3. For days 7, 14 and 21, select **Back to the reward of the other days**.
4. Select day 28 and choose **Adds to it** to pay the coins before giving the key.
   Change the icon to a tripwire hook. Replace the diamond action with
   **Run a command** and run it as the console.
5. Enter your crates plugin's command without a leading slash. For example,
   `crates key give {player} legendary 1`. Check the syntax with your plugin.
6. Select **Deploy**, review the changes and confirm.

The [streak milestones](../../configuration/rewards/#streak-milestones) still
pay when a player's streak reaches them.
