package com.github.ibanetchep.artisandailyrewards;

import com.github.ibanetchep.artisandailyrewards.artisan.CalendarFiles;
import com.github.ibanetchep.artisandailyrewards.artisan.DailyRewardsModule;
import com.github.ibanetchep.artisandailyrewards.core.CalendarException;
import com.github.ibanetchep.artisandailyrewards.core.CalendarSettings;
import com.github.ibanetchep.artisandailyrewards.core.CalendarView;
import com.github.ibanetchep.artisandailyrewards.core.ClaimHistory;
import com.github.ibanetchep.artisandailyrewards.core.DayPlaytime;
import com.github.ibanetchep.artisandailyrewards.core.Durations;
import com.github.ibanetchep.artisandailyrewards.core.GameClock;
import com.github.ibanetchep.artisandailyrewards.core.Milestone;
import com.github.ibanetchep.artisandailyrewards.core.PlayerState;
import com.github.ibanetchep.artisandailyrewards.core.StreakRules;
import com.github.ibanetchep.artisandailyrewards.storage.CheckInResult;
import com.github.ibanetchep.artisandailyrewards.storage.DailyRepository;
import com.github.ibanetchep.artisandailyrewards.storage.LedgerEntry;
import net.artisanmc.modules.api.action.ModuleActionsApi;
import net.artisanmc.modules.api.menu.MenuApi;
import net.artisanmc.modules.api.menu.MenuRef;
import net.artisanmc.modules.api.scheduler.TaskScheduler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The claim flow around the pure rule: the calendar settings, the cache of online players, the
 * day counted for the streak once the player is there (at join, after the minimum playtime, and at
 * each reset), the claim of every reward that waits (off the game threads, then back on the
 * player's thread), auto-claim, the reminder, and the calendar menu.
 *
 * <p>The database is only touched from {@link TaskScheduler#runAsync}; the cache is read from
 * any thread and answers placeholders without I/O.
 */
public final class DailyService {

    /** How far back the calendar menu can show: the claims read at join. */
    public static final int HISTORY_DAYS = 42;
    /** How far ahead the calendar menu can show. */
    public static final int MAX_FUTURE_DAYS = 366;

    private final TaskScheduler scheduler;
    private final DailyRepository repository;
    private final Messages messages;
    private final Logger logger;
    private final GameClock clock;
    private final String server;
    private final boolean sharedDatabase;
    private final ModuleActionsApi actions;
    private final MenuApi menus;

    private volatile CalendarSettings settings = CalendarSettings.DEFAULTS;
    /** False when this server's time zone differs from the network's: claiming would pay a day twice. */
    private volatile boolean claimsAllowed = true;

    private final Map<UUID, PlayerState> cache = new ConcurrentHashMap<>();
    private final Map<UUID, ClaimHistory> history = new ConcurrentHashMap<>();
    /** The time each online player has played today, earlier sessions included ({@link DayPlaytime}). */
    private final Map<UUID, DayPlaytime> played = new ConcurrentHashMap<>();
    private final Set<UUID> claiming = ConcurrentHashMap.newKeySet();
    private final Set<UUID> checkingIn = ConcurrentHashMap.newKeySet();
    /** Players whose open calendar is opened again at each minute of the playtime left ({@link #countdown}). */
    private final Set<UUID> countingDown = ConcurrentHashMap.newKeySet();
    /** Raised on every reschedule: a reset task from an older schedule does nothing. */
    private final AtomicInteger resetGeneration = new AtomicInteger();

    public DailyService(TaskScheduler scheduler, DailyRepository repository, Messages messages, Logger logger,
                        GameClock clock, String server, boolean sharedDatabase, ModuleActionsApi actions,
                        MenuApi menus) {
        this.scheduler = scheduler;
        this.repository = repository;
        this.messages = messages;
        this.logger = logger;
        this.clock = clock;
        this.server = server;
        this.sharedDatabase = sharedDatabase;
        this.actions = actions;
        this.menus = menus;
    }

    public CalendarSettings settings() {
        return settings;
    }

    public GameClock clock() {
        return clock;
    }

    public boolean sharedDatabase() {
        return sharedDatabase;
    }

    // ---- Calendar

    /**
     * Reads {@code settings/settings.yml} and {@code settings/rewards.yml} of the module's folder, the
     * owner's copies else the shipped ones ({@link CalendarFiles}). Neither yet: the defaults.
     * Unreadable or wrong: the previous settings stay and the error is logged. Reschedules the reset.
     */
    public void loadCalendar(@Nullable File moduleFolder) {
        if (moduleFolder == null || CalendarFiles.noneYet(moduleFolder)) {
            apply(CalendarSettings.DEFAULTS);
            logger.info("No " + CalendarFiles.SETTINGS + ".yml nor " + CalendarFiles.REWARDS
                    + ".yml in the module folder yet: default settings.");
            return;
        }
        try {
            apply(CalendarSettings.read(CalendarFiles.read(moduleFolder)));
        } catch (IOException | RuntimeException e) {
            logger.log(Level.SEVERE, "Cannot read the calendar of " + moduleFolder.getPath() + ", the previous settings stay", e);
        } catch (CalendarException e) {
            logger.severe("The calendar of " + moduleFolder.getPath() + " cannot be used, the previous settings stay: " + e.getMessage());
        }
    }

    private void apply(CalendarSettings next) {
        settings = next;
        clock.setResetTime(next.resetTime());
        scheduleReset();
    }

    /**
     * Records the server's time zone, or compares it with the one recorded. On a database of its
     * own a change is only logged; on a shared one, claims stop here until the zones agree.
     */
    public void checkZone() throws SQLException {
        String zone = clock.zone().getId();
        String recorded = repository.meta(DailyRepository.ZONE);
        if (recorded == null || recorded.equals(zone)) {
            if (recorded == null) repository.putMeta(DailyRepository.ZONE, zone);
            claimsAllowed = true;
            return;
        }
        if (!sharedDatabase) {
            logger.warning("The server's time zone changed from " + recorded + " to " + zone
                    + ": one game day may have been created or skipped for everyone.");
            repository.putMeta(DailyRepository.ZONE, zone);
            claimsAllowed = true;
            return;
        }
        claimsAllowed = false;
        logger.severe("This server runs in " + zone + " but the network's daily rewards use " + recorded
                + ": claims are refused here so no day is paid twice. Start every server with the same "
                + "-Duser.timezone, or delete the row 'zone' of " + repository.metaTable() + " if the whole network moved.");
    }

    // ---- Players

    public @Nullable PlayerState state(UUID uuid) {
        return cache.get(uuid);
    }

    public StreakRules.Displayed displayed(PlayerState state) {
        return StreakRules.display(state, clock.today());
    }

    public void join(Player player) {
        UUID uuid = player.getUniqueId();
        long joinedDay = clock.today();
        played.put(uuid, DayPlaytime.joined(joinedDay, System.currentTimeMillis()));
        scheduler.runAsync(() -> {
            List<DailyRepository.Reward> pending;
            try {
                long before = repository.playtime(uuid, joinedDay);
                played.computeIfPresent(uuid, (id, p) -> p.day() == joinedDay ? p.withBefore(before) : p);
                cache.put(uuid, repository.load(uuid));
                history.put(uuid, repository.history(uuid, clock.today() - HISTORY_DAYS));
                pending = repository.undelivered(uuid);
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Could not load the streak of " + player.getName(), e);
                return;
            }
            // Rewards claimed but not handed out: the player left first, or a server stopped.
            CalendarSettings current = settings;
            for (DailyRepository.Reward reward : pending) deliver(player, reward, current);
            scheduler.runFor(player, () -> greet(player, true));
        });
    }

    public void quit(Player player) {
        UUID uuid = player.getUniqueId();
        DayPlaytime ended = played.remove(uuid);
        if (ended != null && waitsForPlaytime(uuid, ended.day())) {
            long ms = ended.running(System.currentTimeMillis());
            scheduler.runAsync(() -> storePlaytime(uuid, ended.day(), ms));
        }
        cache.remove(player.getUniqueId());
        history.remove(player.getUniqueId());
        claiming.remove(player.getUniqueId());
        checkingIn.remove(player.getUniqueId());
        countingDown.remove(player.getUniqueId());
    }

    /**
     * At join and at the reset: counts the day once the player has played long enough, then
     * claims for an auto-claim player, else reminds of the rewards that wait ({@code remind}).
     */
    private void greet(Player player, boolean remind) {
        if (!player.isOnline()) return;
        UUID uuid = player.getUniqueId();
        PlayerState state = cache.get(uuid);
        if (state == null) return;
        if (claimsAllowed && !state.countedOn(clock.today())) {
            Duration wait = playtimeLeft(uuid);
            if (wait.isZero()) {
                checkIn(player, remind);
                return;
            }
            scheduler.runForLater(player, ticks(wait), () -> greet(player, false));
            if (countingDown.add(uuid)) countdown(player);
            int waiting = remindedWhileLocked(unclaimed(uuid), autoClaims(state), settings.notifyOnUnlock());
            if (remind && waiting > 0) remind(player, waiting);
            return;
        }
        offer(player, remind);
    }

    /** Claims what waits for an auto-claim player, else reminds of it. */
    private void offer(Player player, boolean remind) {
        PlayerState state = cache.get(player.getUniqueId());
        int waiting = unclaimed(player.getUniqueId());
        if (state == null || waiting == 0) return;
        if (autoClaims(state)) claim(player, true);
        else if (remind && settings.notifyOnUnlock()) remind(player, waiting);
    }

    /**
     * The rewards a join reminder names while today waits for its playtime: those of the days before
     * that wait ({@code unclaimed}, today's is not counted yet, so not unlocked: the {@code unlocked}
     * message tells it when the day counts). None for an auto-claim player or with
     * {@code notify_on_unlock: false}.
     */
    static int remindedWhileLocked(int unclaimed, boolean autoClaims, boolean notifyOnUnlock) {
        return autoClaims || !notifyOnUnlock ? 0 : unclaimed;
    }

    private void remind(Player player, int waiting) {
        if (waiting > 1) messages.send(player, "reminder_many", Map.of("count", waiting));
        else messages.send(player, "reminder");
    }

    /** {@code day} counted and its reward not claimed yet, from the cache. */
    public boolean unclaimedOn(UUID uuid, long day) {
        ClaimHistory claims = history.get(uuid);
        return claims != null && claims.unclaimedOn(day);
    }

    /** The rewards of counted days that wait to be claimed, from the cache. */
    public int unclaimed(UUID uuid) {
        ClaimHistory claims = history.get(uuid);
        return claims != null ? claims.unclaimed().size() : 0;
    }

    /**
     * Counts today for the player, who is there and played long enough: off the game threads, then
     * tells them what it did to the streak and offers what waits. On a failure the day is tried
     * again at the next join or reset.
     */
    private void checkIn(Player player, boolean remind) {
        UUID uuid = player.getUniqueId();
        if (!checkingIn.add(uuid)) return;
        long today = clock.today();
        CalendarSettings current = settings;
        scheduler.runAsync(() -> {
            CheckInResult result;
            try {
                result = countDay(uuid, today, current);
            } catch (SQLException | RuntimeException e) {
                logger.log(Level.SEVERE, "Could not count the day of " + player.getName(), e);
                return;
            } finally {
                checkingIn.remove(uuid);
            }
            scheduler.runFor(player, () -> {
                announce(player, result, current);
                if (result.status() == CheckInResult.Status.CONFLICT) return;
                refreshMenu(player);
                PlayerState state = cache.get(uuid);
                if (result.counted() && state != null && !autoClaims(state) && current.notifyOnUnlock()) {
                    unlocked(player, result, current);
                } else {
                    offer(player, remind || result.counted());
                }
            });
        });
    }

    /** Counts {@code today} in the database and the cache. Off the game threads. */
    private CheckInResult countDay(UUID uuid, long today, CalendarSettings current) throws SQLException {
        CheckInResult result = repository.checkIn(uuid, today, current, server, System.currentTimeMillis());
        if (result.status() != CheckInResult.Status.CONFLICT) cache.put(uuid, result.state());
        if (result.counted()) {
            history.compute(uuid, (id, old) -> (old != null ? old : ClaimHistory.EMPTY).with(today, result.cycleDay(),
                    result.milestone() ? result.state().streak() : 0, result.state().streak()));
        }
        return result;
    }

    /**
     * The first time the player is counted on a game day: today's reward is unlocked, a click on
     * the message opens {@code /dailyrewards}; with the rewards of the days before when some still wait.
     */
    private void unlocked(Player player, CheckInResult result, CalendarSettings current) {
        int waiting = unclaimed(player.getUniqueId());
        messages.send(player, waiting > 1 ? "unlocked_many" : "unlocked", Map.of(
                "streak", result.state().streak(),
                "cycle_day", result.cycleDay(),
                "cycle_length", current.cycleLength(),
                "count", waiting));
    }

    /** What counting the day did to the streak: freezes used, a break, a freeze earned. */
    private void announce(Player player, CheckInResult result, CalendarSettings current) {
        if (!result.counted()) return;
        PlayerState state = result.state();
        if (result.outcome() == StreakRules.Outcome.COVERED) {
            messages.send(player, "claim.covered", Map.of("count", result.freezesUsed()));
        } else if (result.outcome() == StreakRules.Outcome.BROKEN) {
            messages.send(player, "claim.broken", Map.of("lost", result.before().streak()));
        }
        if (result.freezeEarned()) {
            messages.send(player, "claim.freeze_earned", Map.of("freezes", state.freezes(), "max", current.freezeMaxStock()));
        }
    }

    public boolean autoClaims(PlayerState state) {
        return switch (settings.autoClaim()) {
            case OFF -> false;
            case ON -> true;
            case PLAYER -> Boolean.TRUE.equals(state.autoClaim());
        };
    }

    /**
     * The playtime left before today counts for the player: zero once it is counted, or with no
     * {@code min_playtime_minutes}. The calendar's claim button shows it ({@code daily:status}).
     */
    public Duration playtimeLock(UUID uuid) {
        PlayerState state = cache.get(uuid);
        if (state == null || !claimsAllowed || state.countedOn(clock.today())) return Duration.ZERO;
        return playtimeLeft(uuid);
    }

    /**
     * While today waits for its playtime: a calendar the player has open is opened again each time
     * the minutes left change, so its countdown follows (it shows whole minutes, never seconds: each
     * refresh opens the window again). The count itself opens it once more ({@link #checkIn}).
     */
    private void countdown(Player player) {
        UUID uuid = player.getUniqueId();
        Duration left = playtimeLock(uuid);
        if (!player.isOnline() || left.isZero()) {
            countingDown.remove(uuid);
            return;
        }
        scheduler.runForLater(player, ticks(untilMinuteTurns(left)), () -> {
            if (!playtimeLock(uuid).isZero()) refreshMenu(player);
            countdown(player);
        });
    }

    /** How long until {@code left} shows one minute less ({@link Durations#countdown}). */
    static Duration untilMinuteTurns(Duration left) {
        long ms = left.toMillis() % 60_000;
        return Duration.ofMillis(ms == 0 ? 60_000 : ms);
    }

    private Duration playtimeLeft(UUID uuid) {
        int minutes = settings.minPlaytimeMinutes();
        if (minutes <= 0) return Duration.ZERO;
        DayPlaytime day = played.get(uuid);
        long now = System.currentTimeMillis();
        // A day the reset has not rolled yet counts only from the session's start.
        long ms = day == null ? 0 : day.day() == clock.today() ? day.played(now) : day.running(now);
        Duration left = Duration.ofMinutes(minutes).minus(Duration.ofMillis(ms));
        return left.isNegative() ? Duration.ZERO : left;
    }

    /** {@code day} not counted yet for an online player while a minimum playtime is set: its time matters. */
    private boolean waitsForPlaytime(UUID uuid, long day) {
        PlayerState state = cache.get(uuid);
        return settings.minPlaytimeMinutes() > 0 && state != null && !state.countedOn(day);
    }

    /** Off the game threads (or at shutdown): adds a session's time to its day. */
    private void storePlaytime(UUID uuid, long day, long ms) {
        try {
            repository.addPlaytime(uuid, day, ms);
        } catch (SQLException e) {
            logger.log(Level.WARNING, "Could not keep the playtime of " + uuid + " (it counts from the next join)", e);
        }
    }

    // ---- Claim

    /**
     * Claims every reward that waits for {@code player}: today's, counted first when the player
     * has played long enough, and those of the days before when they were there without claiming.
     * From {@code /dailyrewards claim}, the menu, the action or auto-claim. Call on the player's thread;
     * answers there.
     */
    public void claim(Player player, boolean automatic) {
        UUID uuid = player.getUniqueId();
        if (!claimsAllowed) {
            if (!automatic) messages.send(player, "claim.disabled");
            return;
        }
        long today = clock.today();
        PlayerState cached = cache.get(uuid);
        Duration wait = playtimeLeft(uuid);
        boolean countToday = (cached == null || !cached.countedOn(today)) && wait.isZero();
        if (!claiming.add(uuid)) return; // a click while the previous claim is on its way
        CalendarSettings current = settings;
        scheduler.runAsync(() -> {
            CheckInResult counted = null;
            List<DailyRepository.Reward> rewards;
            try {
                if (countToday) counted = countDay(uuid, today, current);
                rewards = repository.claimAll(uuid, System.currentTimeMillis());
            } catch (SQLException | RuntimeException e) {
                claiming.remove(uuid);
                logger.log(Level.SEVERE, "Could not claim the daily reward of " + player.getName(), e);
                scheduler.runFor(player, () -> messages.send(player, "claim.error"));
                return;
            }
            List<Long> days = rewards.stream().map(DailyRepository.Reward::day).toList();
            history.computeIfPresent(uuid, (id, old) -> old.claimed(days));
            for (DailyRepository.Reward reward : rewards) deliver(player, reward, current);
            CheckInResult count = counted;
            scheduler.runFor(player, () -> {
                claiming.remove(uuid);
                if (count != null) {
                    if (count.status() == CheckInResult.Status.CONFLICT) messages.send(player, "claim.conflict");
                    announce(player, count, current);
                }
                answer(player, rewards, current, automatic);
                refreshMenu(player);
            });
        });
    }

    private void answer(Player player, List<DailyRepository.Reward> rewards, CalendarSettings current, boolean automatic) {
        UUID uuid = player.getUniqueId();
        PlayerState state = cache.get(uuid);
        boolean countedToday = state != null && state.countedOn(clock.today());
        if (rewards.isEmpty()) {
            if (automatic) return;
            Duration wait = playtimeLeft(uuid);
            if (!countedToday && !wait.isZero()) messages.send(player, "claim.playtime", Map.of("time", Durations.format(wait)));
            else if (countedToday) messages.send(player, "claim.already", Map.of("time", Durations.format(clock.untilReset())));
            return;
        }
        DailyRepository.Reward last = rewards.get(rewards.size() - 1);
        if (rewards.size() == 1) {
            messages.send(player, automatic ? "claim.success_auto" : "claim.success", Map.of(
                    "streak", last.streak(),
                    "cycle_day", last.cycleDay(),
                    "cycle_length", current.cycleLength()));
        } else {
            messages.send(player, automatic ? "claim.success_many_auto" : "claim.success_many", Map.of(
                    "count", rewards.size(),
                    "streak", state != null ? state.streak() : last.streak()));
        }
        for (DailyRepository.Reward reward : rewards) {
            if (reward.milestone()) messages.send(player, "claim.milestone", Map.of("streak", reward.streak()));
        }
        // Today could not be counted yet: its reward comes once the player has played long enough.
        Duration wait = playtimeLeft(uuid);
        if (!countedToday && !automatic && !wait.isZero()) {
            messages.send(player, "claim.playtime", Map.of("time", Durations.format(wait)));
        }
    }

    /**
     * Hands out a claimed reward: the actions of its day of the cycle ({@code days}, else
     * {@code default_day}; both, {@code default_day} first, when {@code with_default_day}), then those of every milestone its streak reaches when the day pays
     * milestones (decided when it was counted, {@link StreakRules#checkIn}), run by Artisan with {@code {streak}}, {@code {cycle_day}} and
     * {@code {cycle_length}} of the day it was counted. Off the game threads. The delivery is taken
     * in the database first, so two servers never pay one reward twice; a player who left keeps it
     * for their next join.
     */
    private void deliver(Player player, DailyRepository.Reward claimed, CalendarSettings current) {
        if (!player.isOnline()) return;
        int cycleDay = claimed.cycleDay();
        try {
            if (!repository.takeDelivery(player.getUniqueId(), claimed.day())) return;
        } catch (SQLException e) {
            logger.log(Level.WARNING, "Could not deliver the daily reward of " + player.getName()
                    + "; it is tried again at their next join", e);
            return;
        }
        Map<String, Object> variables = Map.of(
                "streak", claimed.streak(),
                "cycle_day", cycleDay,
                "cycle_length", current.cycleLength());
        for (CalendarSettings.DayReward reward : current.rewards(cycleDay)) {
            if (reward.actions() != null) actions.run(player, reward.actions(), variables, DailyRewardsModule.FOLDER);
        }
        if (!claimed.milestone()) return;
        for (Milestone milestone : current.milestonesAt(claimed.streak())) {
            if (milestone.actions() != null) actions.run(player, milestone.actions(), variables, DailyRewardsModule.FOLDER);
        }
    }

    // ---- Auto-claim choice

    /** {@code /dailyrewards autoclaim}: sets the choice, or flips it when {@code enabled} is null. */
    public void setAutoClaim(Player player, @Nullable Boolean enabled) {
        if (settings.autoClaim() != CalendarSettings.AutoClaim.PLAYER) {
            messages.send(player, "autoclaim.fixed");
            return;
        }
        UUID uuid = player.getUniqueId();
        PlayerState cached = cache.get(uuid);
        boolean next = enabled != null ? enabled : !(cached != null && Boolean.TRUE.equals(cached.autoClaim()));
        scheduler.runAsync(() -> {
            try {
                cache.put(uuid, repository.setAutoClaim(uuid, next, System.currentTimeMillis()));
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Could not save the auto-claim choice of " + player.getName(), e);
                scheduler.runFor(player, () -> messages.send(player, "command.error"));
                return;
            }
            scheduler.runFor(player, () -> {
                messages.send(player, next ? "autoclaim.enabled" : "autoclaim.disabled");
                if (next) greet(player, true);
            });
        });
    }

    // ---- Calendar menu

    /**
     * {@code past} days, today and {@code future} days for the calendar menu, from the cache:
     * null until the player's streak is loaded. Capped to {@link #HISTORY_DAYS} and
     * {@link #MAX_FUTURE_DAYS}.
     */
    public @Nullable List<CalendarView.Day> calendar(UUID uuid, int past, int future) {
        return calendar(uuid, past, future, 0);
    }

    /**
     * As {@link #calendar(UUID, int, int)}, laid out on a grid {@code week} days wide: as many
     * days move from the end to the start as put today on the column of its day of the cycle
     * ({@link CalendarView#weekShift}), so the number of days stays the same.
     */
    public @Nullable List<CalendarView.Day> calendar(UUID uuid, int past, int future, int week) {
        PlayerState state = cache.get(uuid);
        if (state == null) return null;
        ClaimHistory claims = history.getOrDefault(uuid, ClaimHistory.EMPTY);
        CalendarSettings current = settings;
        long today = clock.today();
        int shift = CalendarView.weekShift(state, claims, today, current.cycleLength(), week);
        int before = Math.clamp(past, 0, HISTORY_DAYS);
        int after = Math.clamp(future, 0, MAX_FUTURE_DAYS);
        int moved = Math.min(shift, Math.min(after, HISTORY_DAYS - before));
        return CalendarView.around(state, claims, today, current.cycleLength(), current.milestones(),
                before + moved, after - moved);
    }

    /** How many coming milestones the milestones menu can ask for. */
    public static final int MAX_MILESTONES = 200;

    /**
     * A coming milestone for the milestones menu.
     *
     * @param offset days from today until the player reaches it, coming every day: 0 today
     */
    public record UpcomingMilestone(int streak, int offset, Milestone milestone) {
    }

    /**
     * The next {@code count} milestones the player reaches if they come every day, from the
     * cache: from today's streak (counted or to count) when today still pays them, else from
     * tomorrow's, and above the milestone mark of the current streak. Null until the player's
     * streak is loaded; capped to {@link #MAX_MILESTONES}.
     */
    public @Nullable List<UpcomingMilestone> upcomingMilestones(UUID uuid, int count) {
        PlayerState state = cache.get(uuid);
        if (state == null) return null;
        CalendarSettings current = settings;
        StreakRules.Displayed shown = displayed(state);
        int todayStreak = shown.countedToday() ? shown.streak() : shown.streak() + 1;
        int mark = shown.broken() ? 0 : state.milestoneMark();
        // A day counted today has made its milestones' decision: the list starts tomorrow.
        int from = Math.max(shown.countedToday() ? todayStreak + 1 : todayStreak, mark + 1);
        return Milestone.upcoming(current.milestones(), from, Math.clamp(count, 0, MAX_MILESTONES)).stream()
                .map(o -> new UpcomingMilestone(o.streak(), o.streak() - todayStreak, o.milestone()))
                .toList();
    }

    /** Opens again a menu of the module's folder the player has open: what it shows changed. */
    private void refreshMenu(Player player) {
        MenuRef open = menus.openMenu(player);
        if (open != null && DailyRewardsModule.FOLDER.equals(open.getProjectId())) menus.open(player, open, Map.of());
    }

    // ---- Reset

    /** Runs {@link #onReset} when the game day ends, then again each day. */
    private void scheduleReset() {
        int generation = resetGeneration.incrementAndGet();
        Duration wait = clock.untilReset().plusSeconds(1);
        scheduler.runGlobalLater(ticks(wait), () -> {
            if (resetGeneration.get() != generation) return;
            onReset();
            scheduleReset();
        });
    }

    private void onReset() {
        long today = clock.today();
        long now = System.currentTimeMillis();
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();
            DayPlaytime day = played.get(uuid);
            if (day != null && day.day() != today) {
                if (waitsForPlaytime(uuid, day.day())) {
                    long ms = day.running(now);
                    scheduler.runAsync(() -> storePlaytime(uuid, day.day(), ms));
                }
                played.put(uuid, day.nextDay(today, now));
            }
            scheduler.runFor(player, () -> greet(player, true));
        }
    }

    /**
     * Stops the reset loop and keeps the time played by those still online (plugin disabled, or
     * the server stops): written here, the async pool may not run any more.
     */
    public void stop() {
        resetGeneration.incrementAndGet();
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, DayPlaytime> entry : played.entrySet()) {
            DayPlaytime day = entry.getValue();
            if (!waitsForPlaytime(entry.getKey(), day.day())) continue;
            storePlaytime(entry.getKey(), day.day(), day.running(now));
            // Stored: a module enabled again keeps counting from here, without storing it twice.
            entry.setValue(new DayPlaytime(day.day(), day.played(now), now));
        }
    }

    private static long ticks(Duration duration) {
        return Math.max(1, (duration.toMillis() + 49) / 50);
    }

    // ---- Admin

    public record Info(PlayerState state, List<LedgerEntry> ledger) {
    }

    public CompletableFuture<Info> info(UUID uuid) {
        CompletableFuture<Info> done = new CompletableFuture<>();
        scheduler.runAsync(() -> {
            try {
                done.complete(new Info(repository.load(uuid), repository.recentLedger(uuid, 10)));
            } catch (SQLException e) {
                done.completeExceptionally(e);
            }
        });
        return done;
    }

    public CompletableFuture<PlayerState> adminSet(UUID uuid, DailyRepository.AdminField field, int value, String by) {
        CompletableFuture<PlayerState> done = new CompletableFuture<>();
        scheduler.runAsync(() -> {
            try {
                PlayerState state = repository.adminSet(uuid, field, value, by, clock.today(), System.currentTimeMillis());
                cache.computeIfPresent(uuid, (id, old) -> state);
                done.complete(state);
            } catch (SQLException e) {
                done.completeExceptionally(e);
            }
        });
        return done;
    }

    public CompletableFuture<PlayerState> giveFreezes(UUID uuid, int amount, String by) {
        CompletableFuture<PlayerState> done = new CompletableFuture<>();
        scheduler.runAsync(() -> {
            try {
                PlayerState state = repository.giveFreezes(uuid, amount, by, System.currentTimeMillis());
                cache.computeIfPresent(uuid, (id, old) -> state);
                done.complete(state);
            } catch (SQLException e) {
                done.completeExceptionally(e);
            }
        });
        return done;
    }

    /** {@code /dailyadmin day}: moves this server's game day; the online players are greeted again. */
    public void shiftDay(long days) {
        if (days == 0) clock.resetShift();
        else clock.shift(days);
        onReset();
    }
}
