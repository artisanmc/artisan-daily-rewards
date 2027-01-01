package com.github.ibanetchep.artisandailyrewards.artisan;

import com.github.ibanetchep.artisandailyrewards.core.CalendarSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.util.logging.Logger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CalendarFilesTest {

    private static CalendarFiles calendar(Path root) {
        return new CalendarFiles(new TestProject(root), TestProject.ID);
    }

    private static int migrate(Path root) throws Exception {
        return new TestProject(root).apply(files -> CalendarFiles.migrate(files, root.resolve("backup"), Logger.getAnonymousLogger()));
    }

    @Test
    void shippedRewardsKeepTheirTranslationsInTheModuleLanguages(@TempDir Path tmp) throws Exception {
        var loader = getClass().getClassLoader();
        var template = ModuleFiles.template(loader);
        write(tmp, "settings/rewards.yml", new String(template.getFile("settings/rewards.yml"), java.nio.charset.StandardCharsets.UTF_8));
        for (String lang : List.of("de", "es", "fr", "pl", "pt", "ru", "zh")) {
            shippedLanguage(tmp, lang);
        }
        var calendar = calendar(tmp).read();
        var day = (Map<?, ?>) calendar.get("default_day");
        var titles = (Map<?, ?>) ((Map<?, ?>) day.get("icon")).get("title");
        assertEquals(8, titles.size());
        assertEquals("<white>8 pains", titles.get("fr"));
        assertEquals("<white>8 bread", titles.get("en"));
    }

    @Test
    void aRenamedRewardDoesNotTakeTheDefaultRewardsTranslations(@TempDir Path tmp) throws Exception {
        write(tmp, "settings/rewards.yml", """
                default_day: { icon: { material: SUNFLOWER, title: "100 coins" } }
                days:
                  7: { icon: { material: IRON_INGOT, title: "<white>8 iron ingots" } }
                  14: { icon: { material: SUNFLOWER, title: "500 coins" } }
                """);
        shippedLanguage(tmp, "de");
        write(tmp, "lang/fr.yml", "sources: { rewards: { default_day: { icon: { title: '100 pièces' } } } }");

        var calendar = calendar(tmp).read();

        assertEquals(Map.of("en", "100 coins", "fr", "100 pièces"), title(calendar.get("default_day")));
        var days = (Map<?, ?>) calendar.get("days");
        assertEquals(Map.of("en", "<white>8 iron ingots", "de", "<white>8 Eisenbarren"), title(days.get(7)));
        assertEquals(Map.of("en", "500 coins"), title(days.get(14)));
    }

    private static Object title(Object reward) {
        return ((Map<?, ?>) ((Map<?, ?>) reward).get("icon")).get("title");
    }

    private static void shippedLanguage(Path root, String lang) throws Exception {
        String path = "lang/" + lang + ".yml";
        write(root, path, new String(ModuleFiles.resource(CalendarFilesTest.class.getClassLoader(), path),
                java.nio.charset.StandardCharsets.UTF_8));
    }

    private static void write(Path root, String path, String text) throws Exception {
        Path file = root.resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    private static Object yaml(Path file) throws Exception {
        return new Yaml(new SafeConstructor(new LoaderOptions())).load(Files.readString(file));
    }

    @Test
    void anOldJoinReminderIsRenamedWithItsValueAndComments(@TempDir Path tmp) throws Exception {
        write(tmp, "settings/settings.yml", "# mine\nreset_time: \"06:00\"\njoin_reminder: false # quiet\n");
        assertEquals(1, migrate(tmp));
        assertEquals("# mine\nreset_time: \"06:00\"\nnotify_on_unlock: false # quiet\n",
                Files.readString(tmp.resolve("settings/settings.yml")));
        assertEquals(0, migrate(tmp), "once only");
    }

    @Test
    void aMovedSettingsFileGetsTheRenamedOptionInTheSameBatch(@TempDir Path tmp) throws Exception {
        write(tmp, "data/settings.yaml", "join_reminder: false # quiet\n");
        write(tmp, "settings/rewards.yml", "cycle_length: 5\n");
        var project = new TestProject(tmp);
        var calendar = DailyRewardsModule.registerProject(project, tmp.toFile(), Logger.getAnonymousLogger());
        assertEquals("notify_on_unlock: false # quiet\n", calendar.find(CalendarFiles.SETTINGS));
        assertNull(project.read(TestProject.ID, "data/settings.yml"));
        assertEquals(5, calendar.read().get("cycle_length"));
        write(tmp, "settings/rewards.yml", "cycle_length: 9\n");
        assertEquals(9, calendar.read().get("cycle_length"), "reload reads the new project revision");
        assertEquals(0, migrate(tmp));
    }

    @Test
    void invalidLegacyCalendarCannotInstallDefaultsOverExistingRewards(@TempDir Path tmp) throws Exception {
        var project = new TestProject(tmp);
        write(tmp, "data/calendar.yml", "- invalid\n");
        assertThrows(java.io.UncheckedIOException.class, () ->
                DailyRewardsModule.registerProject(project, tmp.toFile(), Logger.getAnonymousLogger()));
        assertEquals("- invalid\n", project.read(TestProject.ID, "data/calendar.yml"));
        assertNull(project.read(TestProject.ID, "settings/rewards.yml"));
        assertNull(project.read(TestProject.ID, "artisan-module.yml"));
    }

    @Test
    void theOwnersFileWinsOverTheShippedOneYmlBeforeYaml(@TempDir Path tmp) throws Exception {
        assertNull(calendar(tmp).find(CalendarFiles.SETTINGS));
        assertTrue(calendar(tmp).noneYet());
        write(tmp, "originals/data/settings.yml", "a: 1\n");
        assertEquals("a: 1\n", calendar(tmp).find(CalendarFiles.SETTINGS));
        assertFalse(calendar(tmp).noneYet());
        write(tmp, "data/settings.yml", "a: 2\n");
        assertEquals("a: 2\n", calendar(tmp).find(CalendarFiles.SETTINGS),
                "the former place, while the file has not moved");
        write(tmp, "settings/settings.yaml", "a: 3\n");
        assertEquals("a: 3\n", calendar(tmp).find(CalendarFiles.SETTINGS));
        write(tmp, "settings/settings.yml", "a: 4\n");
        assertEquals("a: 4\n", calendar(tmp).find(CalendarFiles.SETTINGS));
    }

    @Test
    void theSettingsAndTheRewardsMoveToSettingsOnce(@TempDir Path tmp) throws Exception {
        write(tmp, "data/settings.yml", "reset_time: \"06:00\"\n");
        write(tmp, "data/rewards.yaml", "cycle_length: 5\n");
        write(tmp, "data/ranks.yml", "- id: a\n");
        assertEquals(4, migrate(tmp));
        assertEquals("reset_time: \"06:00\"\n", Files.readString(tmp.resolve("settings/settings.yml")));
        assertEquals("cycle_length: 5\n", Files.readString(tmp.resolve("settings/rewards.yaml")));
        assertFalse(Files.exists(tmp.resolve("data/settings.yml")));
        assertTrue(Files.exists(tmp.resolve("data/ranks.yml")), "a table stays in data/");
        assertEquals(0, migrate(tmp));
        assertEquals(5, calendar(tmp).read().get("cycle_length"));
        assertEquals("06:00", calendar(tmp).read().get("reset_time"));
    }

    @Test
    void theTwoFilesReadAsOneCalendarEachKeyFromItsOwnFile(@TempDir Path tmp) throws Exception {
        write(tmp, "settings/settings.yml", "reset_time: \"06:00\"\ncycle_length: 99\nfreeze: { earn_every: 3 }\n");
        write(tmp, "originals/data/rewards.yml", "cycle_length: 7\nreset_time: \"12:00\"\n"
                + "days: { 7: { actions: [ { give_item: { material: DIAMOND } } ] } }\n");
        Map<String, Object> calendar = calendar(tmp).read();
        assertEquals("06:00", calendar.get("reset_time"));
        assertEquals(7, calendar.get("cycle_length"));
        CalendarSettings settings = CalendarSettings.read(calendar);
        assertEquals(7, settings.cycleLength());
        assertEquals(3, settings.freezeEarnEvery());
        assertNotNull(settings.reward(7).actions());
    }

    @Test
    void anEditedCalendarIsSplitOnceAndKeptAside(@TempDir Path tmp) throws Exception {
        var backup = tmp.resolve("backup").toFile();
        assertEquals(0, migrate(tmp));

        write(tmp, "data/calendar.yml", "reset_time: \"06:00\"\ncycle_length: 14\nauto_claim: \"on\"\n"
                + "default_day: { actions: [ { give_item: { material: BREAD, count: 8 } } ] }\n"
                + "days: { 14: { icon: { material: DIAMOND, title: { en: \"<aqua>Diamond\", fr: \"<aqua>Diamant\" } } } }\n");
        CalendarSettings before = CalendarSettings.read((Map<?, ?>) yaml(tmp.resolve("data/calendar.yml")));

        assertEquals(3, migrate(tmp));
        assertFalse(Files.exists(tmp.resolve("data/calendar.yml")));
        assertEquals(Map.of("reset_time", "06:00", "auto_claim", "on"), yaml(tmp.resolve("settings/settings.yml")));
        assertEquals(List.of("cycle_length", "default_day", "days"),
                List.copyOf(((Map<?, ?>) yaml(tmp.resolve("settings/rewards.yml"))).keySet()));
        assertEquals(before, CalendarSettings.read(calendar(tmp).read()));
        assertEquals(1, backup.listFiles().length);

        assertEquals(0, migrate(tmp));
    }

    @Test
    void aCalendarBesideTheNewFilesIsLeftUnread(@TempDir Path tmp) throws Exception {
        write(tmp, "data/calendar.yaml", "cycle_length: 3\n");
        write(tmp, "settings/rewards.yml", "cycle_length: 5\n");
        assertEquals(0, migrate(tmp));
        assertTrue(Files.exists(tmp.resolve("data/calendar.yaml")));
        assertEquals(5, calendar(tmp).read().get("cycle_length"));
    }

    @Test
    void anIconTakesItsTitleInEveryLanguageFromTheLangFiles(@TempDir Path tmp) throws Exception {
        write(tmp, "artisan-module.yml", "schema: module/v1\ndefault_lang: en\nlanguages: [en, fr]\n");
        write(tmp, "settings/rewards.yml", String.join("\n",
                "cycle_length: 7",
                "default_day:",
                "  icon: { extends: 'item:ci_1', title: '' }",
                "days:",
                "  7:",
                "    icon: { material: IRON_INGOT, title: '' }",
                "  6:",
                "    icon: { material: DIAMOND, title: '<aqua>Diamonds', lore: [a, b] }",
                "milestones:",
                "  - at: 30",
                "    icon: { material: APPLE, title: '' }",
                "  - every: 90",
                "    icon: { material: STONE, title: '' }",
                ""));
        write(tmp, "lang/fr.yml", String.join("\n",
                "artisan: { duration: { days: '{n}j' } }",
                "sources:",
                "  rewards:",
                "    default_day: { icon: { title: '<gold>500$' } }",
                "    days:",
                "      '6': { icon: { title: '<aqua>Diamants', lore_2: b-fr } }",
                "    milestones_2: { icon: { title: Pierre } }",
                ""));
        write(tmp, "lang/en.yml", "artisan: { duration: { days: '{n}d' } }\n");
        CalendarSettings settings = CalendarSettings.read(calendar(tmp).read());
        assertEquals(Map.of("extends", "item:ci_1", "title", Map.of("fr", "<gold>500$")), settings.reward(1).icon());
        // No text in any language: the item keeps its own name.
        assertEquals(Map.of("material", "IRON_INGOT"), settings.reward(7).icon());
        assertEquals(Map.of("material", "DIAMOND",
                "title", Map.of("en", "<aqua>Diamonds", "fr", "<aqua>Diamants"),
                "lore", Map.of("en", List.of("a", "b"), "fr", List.of("a", "b-fr"))), settings.reward(6).icon());
        assertEquals(Map.of("material", "APPLE"), settings.milestones().get(0).icon());
        assertEquals(Map.of("material", "STONE", "title", Map.of("fr", "Pierre")), settings.milestones().get(1).icon());
    }

    @Test
    void theInlineTextsAreInTheProjectsSourceLanguage(@TempDir Path tmp) throws Exception {
        write(tmp, "artisan-module.yml", "schema: module/v1\nsource_lang: fr\n");
        write(tmp, "settings/rewards.yml", "days:\n  6:\n    icon: { material: DIAMOND, title: '<aqua>Diamants' }\n");
        write(tmp, "lang/en.yml", "sources: { rewards: { days: { '6': { icon: { title: [Two, lines] } } } } }\n");
        CalendarSettings settings = CalendarSettings.read(calendar(tmp).read());
        assertEquals(Map.of("material", "DIAMOND", "title", Map.of("fr", "<aqua>Diamants", "en", "Two\nlines")),
                settings.reward(6).icon());
    }
}
