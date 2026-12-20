package com.github.ibanetchep.artisandailyrewards.artisan;

import com.github.ibanetchep.artisandailyrewards.core.CalendarSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CalendarFilesTest {

    @Test
    void shippedRewardsKeepTheirTranslationsInTheModuleLanguages(@TempDir Path tmp) throws Exception {
        var loader = getClass().getClassLoader();
        var template = ModuleFiles.template(loader);
        write(tmp, "settings/rewards.yml", new String(template.getFile("settings/rewards.yml"), java.nio.charset.StandardCharsets.UTF_8));
        for (String lang : List.of("de", "es", "fr", "pl", "pt", "ru", "zh")) {
            String path = "lang/" + lang + ".yml";
            try (var in = loader.getResourceAsStream(path)) {
                write(tmp, path, new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            }
        }
        var calendar = CalendarFiles.read(tmp.toFile());
        var day = (Map<?, ?>) calendar.get("default_day");
        var titles = (Map<?, ?>) ((Map<?, ?>) day.get("icon")).get("title");
        assertEquals(8, titles.size());
        assertEquals("<white>8 pains", titles.get("fr"));
        assertEquals("<white>8 bread", titles.get("en"));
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
        assertTrue(CalendarFiles.renameNotifyOnUnlock(tmp.toFile()));
        assertEquals("# mine\nreset_time: \"06:00\"\nnotify_on_unlock: false # quiet\n",
                Files.readString(tmp.resolve("settings/settings.yml")));
        assertFalse(CalendarFiles.renameNotifyOnUnlock(tmp.toFile()), "once only");
    }

    @Test
    void theOwnersFileWinsOverTheShippedOneYmlBeforeYaml(@TempDir Path tmp) throws Exception {
        File folder = tmp.toFile();
        assertNull(CalendarFiles.find(folder, CalendarFiles.SETTINGS));
        assertTrue(CalendarFiles.noneYet(folder));
        write(tmp, "originals/data/settings.yml", "a: 1\n");
        assertEquals(tmp.resolve("originals/data/settings.yml").toFile(), CalendarFiles.find(folder, CalendarFiles.SETTINGS));
        assertFalse(CalendarFiles.noneYet(folder));
        write(tmp, "data/settings.yml", "a: 2\n");
        assertEquals(tmp.resolve("data/settings.yml").toFile(), CalendarFiles.find(folder, CalendarFiles.SETTINGS),
                "the former place, while the file has not moved");
        write(tmp, "settings/settings.yaml", "a: 3\n");
        assertEquals("settings.yaml", CalendarFiles.find(folder, CalendarFiles.SETTINGS).getName());
        write(tmp, "settings/settings.yml", "a: 4\n");
        assertEquals(tmp.resolve("settings/settings.yml").toFile(), CalendarFiles.find(folder, CalendarFiles.SETTINGS));
    }

    @Test
    void theSettingsAndTheRewardsMoveToSettingsOnce(@TempDir Path tmp) throws Exception {
        File folder = tmp.toFile();
        write(tmp, "data/settings.yml", "reset_time: \"06:00\"\n");
        write(tmp, "data/rewards.yaml", "cycle_length: 5\n");
        write(tmp, "data/ranks.yml", "- id: a\n");
        assertEquals(List.of("settings", "rewards"), CalendarFiles.moveToSettings(folder));
        assertEquals("reset_time: \"06:00\"\n", Files.readString(tmp.resolve("settings/settings.yml")));
        assertEquals("cycle_length: 5\n", Files.readString(tmp.resolve("settings/rewards.yaml")));
        assertFalse(Files.exists(tmp.resolve("data/settings.yml")));
        assertTrue(Files.exists(tmp.resolve("data/ranks.yml")), "a table stays in data/");
        assertEquals(List.of(), CalendarFiles.moveToSettings(folder));
        assertEquals(5, CalendarFiles.read(folder).get("cycle_length"));
        assertEquals("06:00", CalendarFiles.read(folder).get("reset_time"));
    }

    @Test
    void theTwoFilesReadAsOneCalendarEachKeyFromItsOwnFile(@TempDir Path tmp) throws Exception {
        write(tmp, "settings/settings.yml", "reset_time: \"06:00\"\ncycle_length: 99\nfreeze: { earn_every: 3 }\n");
        write(tmp, "originals/data/rewards.yml", "cycle_length: 7\nreset_time: \"12:00\"\n"
                + "days: { 7: { actions: [ { give_item: { material: DIAMOND } } ] } }\n");
        Map<String, Object> calendar = CalendarFiles.read(tmp.toFile());
        assertEquals("06:00", calendar.get("reset_time"));
        assertEquals(7, calendar.get("cycle_length"));
        CalendarSettings settings = CalendarSettings.read(calendar);
        assertEquals(7, settings.cycleLength());
        assertEquals(3, settings.freezeEarnEvery());
        assertNotNull(settings.reward(7).actions());
    }

    @Test
    void anEditedCalendarIsSplitOnceAndKeptAside(@TempDir Path tmp) throws Exception {
        File folder = tmp.toFile();
        File backup = tmp.resolve("backup").toFile();
        assertEquals(CalendarFiles.Migration.NONE, CalendarFiles.migrate(folder, backup));

        write(tmp, "data/calendar.yml", "reset_time: \"06:00\"\ncycle_length: 14\nauto_claim: \"on\"\n"
                + "default_day: { actions: [ { give_item: { material: BREAD, count: 8 } } ] }\n"
                + "days: { 14: { icon: { material: DIAMOND, title: { en: \"<aqua>Diamond\", fr: \"<aqua>Diamant\" } } } }\n");
        CalendarSettings before = CalendarSettings.read((Map<?, ?>) yaml(tmp.resolve("data/calendar.yml")));

        assertEquals(CalendarFiles.Migration.SPLIT, CalendarFiles.migrate(folder, backup));
        assertFalse(Files.exists(tmp.resolve("data/calendar.yml")));
        assertEquals(Map.of("reset_time", "06:00", "auto_claim", "on"), yaml(tmp.resolve("settings/settings.yml")));
        assertEquals(List.of("cycle_length", "default_day", "days"),
                List.copyOf(((Map<?, ?>) yaml(tmp.resolve("settings/rewards.yml"))).keySet()));
        assertEquals(before, CalendarSettings.read(CalendarFiles.read(folder)));
        assertEquals(1, backup.listFiles().length);

        assertEquals(CalendarFiles.Migration.NONE, CalendarFiles.migrate(folder, backup));
    }

    @Test
    void aCalendarBesideTheNewFilesIsLeftUnread(@TempDir Path tmp) throws Exception {
        write(tmp, "data/calendar.yaml", "cycle_length: 3\n");
        write(tmp, "settings/rewards.yml", "cycle_length: 5\n");
        assertEquals(CalendarFiles.Migration.LEFT, CalendarFiles.migrate(tmp.toFile(), tmp.resolve("backup").toFile()));
        assertTrue(Files.exists(tmp.resolve("data/calendar.yaml")));
        assertEquals(5, CalendarFiles.read(tmp.toFile()).get("cycle_length"));
    }

    @Test
    void anIconTakesItsTitleInEveryLanguageFromTheLangFiles(@TempDir Path tmp) throws Exception {
        File folder = tmp.toFile();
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
        CalendarSettings settings = CalendarSettings.read(CalendarFiles.read(folder));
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
        File folder = tmp.toFile();
        write(tmp, "artisan-module.yml", "schema: module/v1\nsource_lang: fr\n");
        write(tmp, "settings/rewards.yml", "days:\n  6:\n    icon: { material: DIAMOND, title: '<aqua>Diamants' }\n");
        write(tmp, "lang/en.yml", "sources: { rewards: { days: { '6': { icon: { title: [Two, lines] } } } } }\n");
        CalendarSettings settings = CalendarSettings.read(CalendarFiles.read(folder));
        assertEquals(Map.of("material", "DIAMOND", "title", Map.of("fr", "<aqua>Diamants", "en", "Two\nlines")),
                settings.reward(6).icon());
    }
}
