---
title: A weekly cycle with a big day 7
description: Give 500 coins on days 1 to 6 and a diamond block on day 7.
topic: daily-rewards
sidebar:
  hidden: true
---

Give 500 coins on days 1 to 6 and a diamond block on day 7, then repeat.
This example uses Vault and an economy plugin.

1. Open **Modules → Daily rewards → Settings → Rewards** and set **Cycle length** to `7`.
2. Under **Days past the cycle**, remove days 14, 21 and 28 from the default schedule.
3. Select **The other days**. Set **Icon** to a gold nugget and replace
   the bread action with **Give money** for `500`.
4. Select day 7 and choose **Replaces it**. Change the icon to a diamond
   block and replace the iron ingot action with **Give an item** for one `DIAMOND_BLOCK`.
5. To announce the reward, add **Broadcast** with
   `{player} completed a week of daily rewards!`.
6. Select **Deploy**, review the changes and confirm.

To test on an isolated H2 server, start with a new player and claim day 1
with `/dailyrewards claim`. Run `/dailyadmin day +1` and claim again for
each following day. After day 7, check that the next reward is 500 coins.
`/dailyadmin day reset` restores the clock. It leaves the claims in the database.
