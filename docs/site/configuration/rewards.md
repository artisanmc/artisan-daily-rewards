---
title: Rewards
description: Set the daily rewards, edit a day in the cycle and add streak milestones.
sidebar:
  order: 3
---

Open **Modules → Daily rewards → Settings → Rewards** in the Artisan editor.
Choose a day in the grid to edit its reward. Select **Deploy** and confirm
when you're ready to apply the draft.

## Set the cycle

**Cycle length** starts at 28 days and must be at least one day. After the
last day the cycle returns to day 1 and the player's streak continues.
If you shorten the cycle, remove the entries under **Days past the cycle**
or increase the length before deploying.

| Day | Default reward |
|---|---|
| 7 | 8 iron ingots |
| 14 | 8 gold ingots |
| 21 | 6 emeralds |
| 28 | 3 diamonds |
| All other days | 8 bread |

## Edit a reward

1. Select **The other days** to edit the shared reward. To change one day,
   select its number and choose **Give this day its own reward** if it uses
   the shared reward.
2. Set **Icon** to the item players should see in the calendar.
3. Use **Actions** to set what players receive when they claim. For example,
   to give two diamonds, choose **Give an item** and set the item to
   `DIAMOND` and the count to `2`.
4. For a custom day, choose **Replaces it** to give only that day's reward
   or **Adds to it** to pay the shared reward first. Set the default under
   **The other days**.

Select **Back to the reward of the other days** to remove a day's custom
reward. Choose **No reward on the other days** to reward only the days
you customize.

To translate an icon title, open **Translations → Daily rewards**.
For example, search for `sources.rewards.default_day.icon.title` to translate
the shared reward.

See [a seven-day cycle](../../recipes/weekly-cycle/) or
[pay coins and run a command](../../recipes/money-reward/).

## Streak milestones

Below the grid, choose **+ Once per streak** or **+ Again and again**.
Set the rule, icon and actions. Players receive every matching bonus on top
of the day's reward when they claim.

| Rule | Example | Streak days |
|---|---|---|
| **Once per streak** | **At streak** = `30` | 30 only |
| **Again and again** | **Every (days of streak)** = `50` | 50, 100, 150… |
| **Again and again** | Every 50 with **From streak** = `100` | 100, 150, 200… |

The default bonuses are an enchanted golden apple at 30 days and a netherite
ingot every 50 days. Lowering a streak manually won't pay past milestones
again. Breaking a streak resets the record.

## Calendar and milestones menus

Open **Daily rewards** and select the `calendar` or `milestones` menu.
The calendar shows 28 days per page and opens on the page containing today.
The milestones menu lists up to 112 upcoming bonuses, 28 per page.

Use a [theme](../../../artisan/editor/themes/) to change the layout and artwork.
The standard menus work without a resource pack. The `claim` button checks
`waiting`, `available` and `claimed` in order. Only `available` runs the claim action.

## Data sources for custom menus

| Source | Parameters |
| --- | --- |
| `daily:calendar` | `past` (7, maximum 42), `future` (20, maximum 366), `week` (0). Set `week` to 7 to align days 7, 14, 21 and 28 in the last column. |
| `daily:status` | One row for the current player. |
| `daily:milestones` | `count` (28, maximum 200) upcoming milestones. |

### Calendar fields

| Purpose | Fields |
| --- | --- |
| Date | `id`, `date`, `offset`, `cycle_day`, `is_today` |
| Status | `status` is `before`, `claimed`, `missed`, `covered`, `available` or `upcoming`. Check one with `is_before`, `is_claimed`, `is_missed`, `is_covered`, `is_available` or `is_upcoming`. |
| Reward | `has_reward`, `icon`, `streak`, `is_milestone`, `milestone_count`, `milestone_icon` |

### Player status fields

| Purpose | Fields |
| --- | --- |
| Identifier | `id` is always `status`. |
| Streak | `streak`, `longest`, `total`, `at_risk`, `broken`, `lost`. `today_streak` includes today even before the player meets the playtime requirement. |
| Freezes | `freezes`, `freeze_max`, `next_freeze_in` |
| Claims | `loaded`, `claimed_today`, `unclaimed`, `can_claim`, `playtime_locked`, `playtime_left` |
| Cycle | `cycle_day`, `cycle_length`, `until_reset` |
| Bonuses | `has_milestones`, `next_milestone` (0 if none), `next_milestone_in` (days, −1 if none) |

### Milestone fields

Each upcoming bonus provides `id`, `streak`, `offset`, `date`, `is_today`, `repeats`, `every` and `icon`.
