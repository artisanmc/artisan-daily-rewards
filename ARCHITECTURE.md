# Architecture — the map

ArtisanDailyRewards: Daily rewards with streaks, freezes and milestones. One page: the parts, the patterns, where new code goes.
The developer's detail is in `README.md`; size rules are in `AGENTS.md`.

## The parts

```
src/main/java/com/github/ibanetchep/artisandailyrewards/   the Paper plugin
editor/                                                    the editor view of the rewards (TypeScript + React)
src/main/resources/artisan-editor/                         ui.js built from editor/, committed
src/main/resources/module/                                 standalone menus, settings and rewards in ModuleFiles.PATHS (shipped with lang/)
src/test/resources/legacy/                                 textured menus and day tiles for upgrade tests only
```

## Patterns, and what enforces them

| Pattern | What it means here | Enforced by |
|---|---|---|
| Add-on of Artisan | From Artisan, the plugin imports `net.artisanmc.modules.api.*` only. Artisan provides the database, the menus, the translations and the editor. | The `compileOnly` dependency on `artisan-core-api` |
| Composition root | `DailyRewardsPlugin` builds every object at start and hands each its dependencies. No global state elsewhere. | Review |
| Pure core | `core` holds the rules of days and streaks with no Bukkit and no SQL, so they are tested without a server. | Review |

## Packages

Packages:

| Package | Holds |
|---|---|
| (root) | `DailyRewardsPlugin` (start, wiring), `DailyService` (a claim from start to end), `Messages` |
| `core` | The rules, pure: `StreakRules`, `GameClock`, `CalendarSettings`, `CalendarView`, `Milestone`, `PlayerState` |
| `storage` | SQL: `DailyRepository`, the ledger of what happened |
| `artisan` | The Artisan module (`DailyRewardsModule`): settings and rewards models, the data the calendar menu shows |
| `command`, `listener` | `/dailyrewards`, `/dailyadmin`, join and quit |

## Where does new code go?

| You are adding… | Put it in |
|---|---|
| A rule on days, streaks, freezes | `core`, with its test |
| A column or a query | `storage` |
| Something the calendar menu shows | `artisan` (`CalendarData`) |
| A field of the rewards editor | `editor/src`, then `npm run build` |

## Tests

`src/test/`, in the same package as the class tested. `./gradlew build` runs them.
