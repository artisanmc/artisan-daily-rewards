package com.github.ibanetchep.artisandailyrewards.command;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DailyCommandNameTest {

    @Test
    void defaultsToDailyrewards() {
        assertEquals("dailyrewards", DailyCommand.nameIn(null));
    }

    @Test
    void followsTheAdminsRename() {
        assertEquals("calendrier", DailyCommand.nameIn("schema: command/v1\nname: calendrier\n"));
    }

    @Test
    void ignoresAFileWithoutName() {
        assertEquals("dailyrewards", DailyCommand.nameIn("schema: command/v1\npermission: daily.use\n"));
    }
}
