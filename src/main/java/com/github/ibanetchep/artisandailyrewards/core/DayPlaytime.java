package com.github.ibanetchep.artisandailyrewards.core;

/**
 * The time a player has played in one game day, for {@code min_playtime_minutes}: the sessions
 * already ended that day (stored, {@code before}) plus the one running since {@code since}. A
 * restart or a reconnection keeps what was played; the reset starts a new day from zero.
 *
 * @param day    the game day it counts
 * @param before milliseconds played that day before {@code since}
 * @param since  when the running part started (epoch milliseconds): the join, or the reset
 */
public record DayPlaytime(long day, long before, long since) {

    public static DayPlaytime joined(long day, long now) {
        return new DayPlaytime(day, 0, now);
    }

    /** The time played that day at {@code now}. */
    public long played(long now) {
        return before + running(now);
    }

    /** The running part: what to store when the session ends or the day turns. */
    public long running(long now) {
        return Math.max(0, now - since);
    }

    /** With the stored time of the day's earlier sessions, read after the join. */
    public DayPlaytime withBefore(long stored) {
        return new DayPlaytime(day, Math.max(0, stored), since);
    }

    /** At the reset: {@code next} starts with nothing played, counted from {@code now}. */
    public DayPlaytime nextDay(long next, long now) {
        return new DayPlaytime(next, 0, now);
    }
}
