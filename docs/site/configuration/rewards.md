---
title: rewards.yml
description: The length of the reward cycle, the reward of each day and the streak milestones.
sidebar:
  order: 3
---

Set daily rewards in `plugins/Artisan/modules/installed/daily/settings/rewards.yml`.

- **Cycle** — Repeat a schedule, such as a better reward every seventh day.
- **Milestones** — Add bonuses for long streaks, even after the cycle restarts.

The source title stays with the icon. Edit other languages in **Translations** or in
`lang/<language>.yml`. For example, the French title of the default reward is under
`sources.rewards.default_day.icon.title` in `lang/fr.yml`.

<details>
<summary>Show the default YAML file</summary>

```yaml
cycle_length: 28         # days before the rewards start again at day 1
default_day:             # the reward of a day not listed under days
  icon:
    material: BREAD
    count: 8
    title: "<white>8 bread"
  actions:
    - give_item: { material: BREAD, count: 8 }
with_default_day: false  # a day under days replaces default_day (true: pays both)
days:
  7:
    icon:
      material: IRON_INGOT
      count: 8
      title: "<white>8 iron ingots"
    actions:
      - give_item: { material: IRON_INGOT, count: 8 }
  14:
    icon: { material: GOLD_INGOT, count: 8, title: "<gold>8 gold ingots" }
    actions:
      - give_item: { material: GOLD_INGOT, count: 8 }
  21:
    icon: { material: EMERALD, count: 6, title: "<green>6 emeralds" }
    actions:
      - give_item: { material: EMERALD, count: 6 }
  28:
    icon: { material: DIAMOND, count: 3, title: "<aqua>3 diamonds" }
    actions:
      - give_item: { material: DIAMOND, count: 3 }
milestones:              # bonuses of the streak, on top of the day's reward
  - at: 30               # once per streak, the day the streak reaches 30
    icon: { material: ENCHANTED_GOLDEN_APPLE, title: "<light_purple>30-day streak: an enchanted golden apple" }
    actions:
      - give_item: { material: ENCHANTED_GOLDEN_APPLE, count: 1 }
  - every: 50            # again and again: at 50, 100, 150… of streak
    icon: { material: NETHERITE_INGOT, title: "<dark_purple>Every 50 days of streak: a netherite ingot" }
    actions:
      - give_item: { material: NETHERITE_INGOT, count: 1 }
```

</details>

## Keys

| Key | Type | Default | Effect |
|---|---|---|---|
| `cycle_length` | integer ≥ 1 | `28` | Days of the cycle. After the last, the next day is day 1 again. |
| `default_day` | reward | 8 bread | The reward of every day not under `days`. |
| `with_default_day` | boolean | `false` | `false`: a day under `days` pays its own reward in place of `default_day`. `true`: it pays `default_day` too, first. |
| `days.<n>` | reward | days 7, 14, 21, 28 | The reward of day `n` of the cycle, 1 to `cycle_length`. |
| `days.<n>.with_default_day` | boolean | `with_default_day` | That day only: overrides the setting above. |
| `<reward>.icon` | item | | What the calendar shows: `material`, `count`, `title` by language. |
| `<reward>.actions` | action chain | | Run at the claim. `{streak}`, `{cycle_day}` and `{cycle_length}` hold the values of the day claimed. |
| `milestones` | list | 30, then every 50 | Bonuses of the streak, paid on top of the day's reward. |
| `milestones[].at` | integer ≥ 1 | | Paid once per streak, the day the streak reaches it. |
| `milestones[].every` | integer ≥ 1 | | Paid again and again: each time the streak reaches `from`, `from + every`, `from + 2 × every`… |
| `milestones[].from` | integer ≥ 1 | `every` | With `every` only: the first streak it pays. |
| `milestones[].icon`, `.actions` | item, action chain | | As a day's reward; shown in the milestones menu, run with the claim of the day that reaches it. |

## Examples

- [Give a bigger reward every seventh day](../../recipes/weekly-cycle/).
- [Pay coins and run a console command](../../recipes/money-reward/).

## Milestones

Choose one rule per milestone. Players claim all matching bonuses with the day's reward.

| Rule | Streak days |
| --- | --- |
| `at: 30` | 30 only |
| `every: 50` | 50, 100, 150… |
| `every: 50` with `from: 100` | 100, 150, 200… |

Lowering a streak manually won't pay past milestones again. Breaking a streak resets
the record. Include a repeating bonus so players still have a reason to keep going.

## The calendar menu

Edit the `days` element in `menus/calendar.yml` to change how rewards appear.
Each state has its own `material`. Set `week: "7"` to align days 7, 14, 21 and 28
in the last column.

The default calendar shows 7 past days, today and 104 upcoming days.
`menus/milestones.yml` lists the next 112 bonuses. Both show 28 entries per page.

## Data sources for custom menus

| Source | Parameters |
| --- | --- |
| `daily:calendar` | `past` (7), `future` (20), `week` (0). Setting `week` to 7 shifts future days into the past to align the grid. The past is capped at 42 days. |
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
| Streak | `streak`, `longest`, `total`, `at_risk`, `broken`, `lost`. `today_streak` adds one while today's reward waits. |
| Freezes | `freezes`, `freeze_max`, `next_freeze_in` |
| Claims | `loaded`, `claimed_today`, `unclaimed`, `can_claim`, `playtime_locked`, `playtime_left` |
| Cycle | `cycle_day`, `cycle_length`, `until_reset` |
| Bonuses | `has_milestones`, `next_milestone` (0 if none), `next_milestone_in` (days, −1 if none) |

### Milestone fields

Each upcoming bonus provides `id`, `streak`, `offset`, `date`, `is_today`, `repeats`, `every` and `icon`.
