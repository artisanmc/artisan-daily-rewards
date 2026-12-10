package com.github.ibanetchep.artisandailyrewards.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DayPlaytimeTest {

    @Test
    void addsTheStoredSessionsToTheRunningOne() {
        DayPlaytime day = DayPlaytime.joined(10, 1_000).withBefore(120_000);
        assertEquals(180_000, day.played(61_000));
        assertEquals(60_000, day.running(61_000));
    }

    @Test
    void theResetStartsANewDayFromZero() {
        DayPlaytime next = DayPlaytime.joined(10, 0).withBefore(120_000).nextDay(11, 50_000);
        assertEquals(11, next.day());
        assertEquals(10_000, next.played(60_000));
    }

    @Test
    void neverNegative() {
        DayPlaytime day = DayPlaytime.joined(10, 5_000).withBefore(-3);
        assertEquals(0, day.played(4_000));
    }
}
