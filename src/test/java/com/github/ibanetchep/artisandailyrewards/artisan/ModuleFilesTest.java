package com.github.ibanetchep.artisandailyrewards.artisan;

import com.github.ibanetchep.artisandailyrewards.command.DailyCommand;
import com.github.ibanetchep.artisandailyrewards.core.CalendarSettings;
import net.artisanmc.modules.api.model.ModelField;
import net.artisanmc.modules.api.template.TemplateDeclaration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleFilesTest {
    private static final TemplateDeclaration FILES = ModuleFiles.template(ModuleFilesTest.class.getClassLoader());
    private static final TemplateDeclaration LEGACY = TemplateDeclaration.fromResourceFolder(
            ModuleFilesTest.class.getClassLoader(), "legacy", "legacy", 1).build();

    private static Object yaml(String path) {
        return yaml(FILES, path);
    }

    private static Object yaml(TemplateDeclaration files, String path) {
        return new Yaml(new SafeConstructor(new LoaderOptions())).load(text(files, path));
    }

    @Test
    void theSystemTemplateAndJarContainOnlyTheStandaloneMenusAndSettingsInTheModuleFolder() throws IOException {
        assertTrue(FILES.isSystem());
        assertEquals(Set.of("settings/settings.yml", "settings/rewards.yml", "menus/calendar.yml", "menus/milestones.yml"),
                Set.copyOf(FILES.getPaths()));
        String root = ModuleFiles.ROOT + "/";
        try (JarFile jar = new JarFile(System.getProperty("pluginJar"))) {
            var files = jar.stream().filter(e -> !e.isDirectory()).map(JarEntry::getName).toList();
            assertFalse(files.stream().anyMatch(path -> path.startsWith("legacy/")));
            assertEquals(FILES.getPaths().stream().map(path -> root + path).sorted().toList(),
                    files.stream().filter(path -> path.startsWith(root)).sorted().toList());
            assertTrue(files.contains(DailyRewardsModule.EDITOR_BUNDLE));
            for (String lang : List.of("de", "en", "es", "fr", "pl", "pt", "ru", "zh"))
                assertTrue(files.contains("lang/" + lang + ".yml"), lang);
        }
    }

    @Test
    void theShippedCalendarReadsAsTheDefaultsWithRewards() throws Exception {
        Map<Object, Object> calendar = new java.util.LinkedHashMap<>((Map<?, ?>) yaml("settings/settings.yml"));
        calendar.putAll((Map<?, ?>) yaml("settings/rewards.yml"));
        CalendarSettings shipped = CalendarSettings.read(calendar);
        CalendarSettings d = CalendarSettings.DEFAULTS;
        assertEquals(new CalendarSettings(d.resetTime(), d.cycleLength(), d.autoClaim(), d.minPlaytimeMinutes(),
                d.notifyOnUnlock(), d.freezeEarnEvery(), d.freezeMaxStock(), shipped.days(), shipped.defaultDay(),
                shipped.milestones()), shipped);
        assertNotNull(shipped.defaultDay());
        // Going on must always pay more than starting over: the last milestone repeats.
        assertFalse(shipped.milestones().isEmpty());
        assertTrue(shipped.milestones().get(shipped.milestones().size() - 1).repeats());
        for (int day = 1; day <= shipped.cycleLength(); day++) {
            assertNotNull(shipped.reward(day).icon(), "day " + day);
            assertNotNull(shipped.reward(day).actions(), "day " + day);
        }
    }

    @Test
    void eachModelNamesTheKeysOfItsFile() {
        assertEquals(keys(SettingsModel.declaration().getFields()), keys("settings/settings.yml"));
        assertEquals(keys(RewardsModel.declaration().getFields()), keys("settings/rewards.yml"));
        assertEquals(CalendarFiles.REWARD_KEYS, keys("settings/rewards.yml"));
        assertEquals(net.artisanmc.modules.api.project.SettingsFiles.table(CalendarFiles.SETTINGS_ID), CalendarFiles.SETTINGS);
        assertEquals(net.artisanmc.modules.api.project.SettingsFiles.table(CalendarFiles.REWARDS_ID), CalendarFiles.REWARDS);
        assertEquals(CalendarFiles.SETTINGS, SettingsModel.TABLE);
        assertEquals(CalendarFiles.REWARDS, RewardsModel.TABLE);
    }

    private static Set<String> keys(List<ModelField> fields) {
        return new TreeSet<>(fields.stream().map(ModelField::getName).toList());
    }

    private static Set<String> keys(String path) {
        return new TreeSet<>(((Map<?, ?>) yaml(path)).keySet().stream().map(String::valueOf).toList());
    }

    @Test
    void theEditorBundleIsInTheJarBuiltAgainstTheDeclaredSdk() throws IOException {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(DailyRewardsModule.EDITOR_BUNDLE)) {
            assertNotNull(in, DailyRewardsModule.EDITOR_BUNDLE + ": run npm run build in editor/");
            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(script.contains(RewardsModel.COMPONENT), "the bundle names its view " + RewardsModel.COMPONENT);
        }
        String pkg = Files.readString(Path.of("editor/package.json"));
        Matcher sdk = Pattern.compile("artisan-editor-sdk-(\\d+\\.\\d+)\\.\\d+\\.tgz").matcher(pkg);
        assertTrue(sdk.find(), "editor/package.json takes the SDK from its archive");
        assertEquals(DailyRewardsModule.EDITOR_SDK, sdk.group(1));
    }

    @Test
    void theMenuReadsOnlyDeclaredSourcesAndFields() {
        Map<?, ?> menu = (Map<?, ?>) yaml("menus/calendar.yml");
        assertEquals("menu/v1", menu.get("schema"));
        assertEquals(DailyCommand.MENU, "daily:" + ModuleFiles.PATHS.stream()
                .filter(p -> p.startsWith("menus/")).findFirst().orElseThrow().replace("menus/", "").replace(".yml", ""));

        CalendarData data = new CalendarData(null);
        Map<String, Set<String>> fields = Map.of(
                "d", names(data.calendar().getSchema()),
                "status[0]", names(data.status().getSchema()));
        List<String> unknown = new ArrayList<>();
        var calendars = Map.of("menus/calendar.yml", FILES, "variants/textured/menus/calendar.yml", LEGACY);
        calendars.forEach((path, files) -> {
            Matcher m = Pattern.compile("\\b(d|status\\[0])\\.([a-z_]+)").matcher(text(files, path));
            while (m.find()) {
                if (!fields.get(m.group(1)).contains(m.group(2))) unknown.add(path + ": " + m.group());
            }
        });
        assertEquals(List.of(), unknown);
    }

    private static String text(TemplateDeclaration files, String path) {
        byte[] content = files.getFile(path);
        assertNotNull(content, path);
        return new String(content, StandardCharsets.UTF_8);
    }

    @Test
    void theLegacyTexturedMenusTakeTheSameInputsAndDrawWithTheBase() {
        Map<?, ?> rules = (Map<?, ?>) yaml(LEGACY, "variants.yml");
        assertEquals("variants/v1", rules.get("schema"));
        assertEquals(List.of("textured"), rules.get("variants"));
        // Which player sees it is the server's (Artisan's menu variants): no display rules of our own.
        assertFalse(rules.containsKey("show"));

        // The module's images are components named as images, built on Artisan's base library.
        Set<String> images = new TreeSet<>();
        for (String path : LEGACY.getPaths()) {
            Matcher a = Pattern.compile("^components/(\\w+)\\.yml$").matcher(path);
            if (a.find()) {
                images.add(a.group(1));
                Map<?, ?> component = (Map<?, ?>) yaml(LEGACY, path);
                assertTrue(List.of("texture", "glyph").contains(component.get("as")), path + ": named as an image");
            }
        }
        for (String menu : List.of("calendar", "milestones")) {
            Map<?, ?> module = (Map<?, ?>) yaml("menus/" + menu + ".yml");
            Map<?, ?> textured = (Map<?, ?>) yaml(LEGACY, "variants/textured/menus/" + menu + ".yml");
            assertEquals(module.get("inputs"), textured.get("inputs"), menu + ": a variant takes the menu's inputs");
            assertEquals(module.get("size"), textured.get("size"), menu);
            assertEquals(false, textured.get("vanilla_texture"), menu);
            // A name is the base's (artisan:<path>) or one of the module's components.
            Matcher m = Pattern.compile("asset: ([\\w.:/]+)").matcher(text(LEGACY, "variants/textured/menus/" + menu + ".yml"));
            int used = 0;
            while (m.find()) {
                String name = m.group(1);
                assertTrue(name.startsWith("artisan:") || images.contains(name), menu + " uses unknown image " + name);
                used++;
            }
            assertTrue(used > 0, menu);
        }
    }

    @Test
    void everyTitleTextareaCarriesTheFieldsTheSchemaRequires() {
        // menu/v1: a textarea layer requires x, y, width, line_height and alignment (the editor needs them all).
        for (var files : List.of(FILES, LEGACY)) {
            for (String path : files.getPaths()) {
                if (path.contains("menus/")) checkTitleFields((Map<?, ?>) yaml(files, path), path);
            }
        }
    }

    private static void checkTitleFields(Map<?, ?> menu, String path) {
        Object title = menu.get("title");
        if (!(title instanceof List<?> layers)) return;
        for (Object layer : layers) {
            Map<?, ?> l = (Map<?, ?>) layer;
            if (!"textarea".equals(l.get("kind"))) continue;
            for (String field : List.of("x", "y", "width", "line_height", "alignment"))
                assertTrue(l.containsKey(field), path + ": a textarea without " + field + " (" + l.get("value") + ")");
        }
    }

    @Test
    void aCentredTitleTextIsPlacedByItsCentre() {
        // Artisan centres a textarea's lines on its x: the window's middle is 88 (176 px wide).
        for (String menu : List.of("calendar", "milestones")) {
            Map<?, ?> textured = (Map<?, ?>) yaml(LEGACY, "variants/textured/menus/" + menu + ".yml");
            for (Object layer : (List<?>) textured.get("title")) {
                Map<?, ?> l = (Map<?, ?>) layer;
                if ("center".equals(l.get("alignment"))) assertEquals(88, l.get("x"), menu + ": " + l.get("value"));
            }
        }
    }

    @Test
    void theCalendarAndMilestonesExposeStableThemeTargets() {
        var calendar = elements("calendar");
        assertEquals(Set.of("border", "streak", "days", "freezes", "milestones", "previous", "next", "claim", "close"),
                calendar.keySet());
        var days = calendar.get("days");
        assertEquals(Map.of("source", "days", "alias", "d", "start_page", 1), days.get("iterates"));
        var dayStates = states(days);
        assertEquals(List.of("today_available", "available", "today_claimed", "claimed", "covered", "missed", "before", "milestone"),
                List.copyOf(dayStates.keySet()));
        for (var entry : dayStates.entrySet()) {
            boolean available = Set.of("today_available", "available").contains(entry.getKey());
            assertEquals(available ? CLAIM : null, entry.getValue().get("click"), entry.getKey());
        }
        assertEquals(List.of(Map.of("expression", "!status[0].has_milestones")),
                states(calendar.get("milestones")).get("disabled").get("if"));
        assertFalse(states(calendar.get("milestones")).get("disabled").containsKey("click"));

        var milestones = elements("milestones");
        assertEquals(Set.of("border", "streak", "milestones", "back", "previous", "next", "empty", "close"),
                milestones.keySet());
        assertEquals(Map.of("source", "milestones", "alias", "m"), milestones.get("milestones").get("iterates"));
        assertEquals(List.of(Map.of("expression", "m.is_today")), states(milestones.get("milestones")).get("today").get("if"));
        assertEquals(List.of(Map.of("expression", "status[0].next_milestone > 0")),
                states(milestones.get("empty")).get("has_upcoming").get("if"));
    }

    private static final Map<?, ?> CLAIM = Map.of("left", List.of(Map.of("module_command", Map.of("command", "daily:claim"))));

    @Test
    void waitingTakesPriorityAndOnlyAnAvailableRewardCanBeClaimed() {
        var claim = elements("calendar").get("claim");
        assertEquals(49, claim.get("positions"));
        assertFalse(claim.containsKey("click"));
        var states = states(claim);
        assertEquals(List.of("waiting", "available", "claimed"), List.copyOf(states.keySet()));
        var expressions = List.of("status[0].playtime_locked && status[0].unclaimed == 0",
                "status[0].can_claim", "status[0].claimed_today");
        int index = 0;
        for (var state : states.values()) {
            assertEquals(List.of(Map.of("expression", expressions.get(index))), state.get("if"));
            assertEquals("available".equals(state.get("id")) ? CLAIM : null, state.get("click"));
            String key = "{i18n:daily.calendar.claim.states." + index++;
            assertEquals(key + ".title}", state.get("title"));
            assertEquals(key + ".lore}", state.get("lore"));
        }
    }

    @Test
    void theArrowsStopAtTheFirstAndLastPagesOfTheirOwnList() {
        for (String menu : List.of("calendar", "milestones")) {
            var elements = elements(menu);
            String source = menu.equals("calendar") ? "days" : "milestones";
            for (String edge : List.of("first", "last")) {
                boolean first = edge.equals("first");
                var button = elements.get(first ? "previous" : "next");
                assertEquals(first ? 48 : 50, button.get("positions"));
                assertEquals(Map.of("left", List.of(Map.of(first ? "pagination_prev" : "pagination_next", source))),
                        button.get("click"));
                var disabled = states(button).get(edge);
                assertEquals(List.of(Map.of("pagination_at_" + edge, source)), disabled.get("if"));
                assertFalse(disabled.containsKey("click"));
            }
        }
    }

    private static Map<String, Map<?, ?>> elements(String menu) {
        return byId(((Map<?, ?>) yaml("menus/" + menu + ".yml")).get("elements"));
    }

    private static Map<String, Map<?, ?>> states(Map<?, ?> element) {
        return byId(element.get("states"));
    }

    private static Map<String, Map<?, ?>> byId(Object list) {
        var result = new LinkedHashMap<String, Map<?, ?>>();
        for (Object entry : (List<?>) list) {
            var row = (Map<?, ?>) entry;
            String id = (String) row.get("id");
            assertNotNull(id, row::toString);
            assertTrue(id.matches("[a-z][a-z0-9_]{0,63}"), id);
            assertFalse(result.containsKey(id), "duplicate id " + id);
            result.put(id, row);
        }
        return result;
    }

    @Test
    void aDayToClaimLooksNeitherClaimedNorToCome() {
        Map<?, ?> menu = (Map<?, ?>) yaml("menus/calendar.yml");
        Map<?, ?> days = ((List<?>) menu.get("elements")).stream().map(e -> (Map<?, ?>) e)
                .filter(e -> "days".equals(e.get("id"))).findFirst().orElseThrow();
        Map<String, Object> lookOf = new java.util.LinkedHashMap<>();
        for (Object o : (List<?>) days.get("states")) {
            Map<?, ?> state = (Map<?, ?>) o;
            String when = ((List<?>) state.get("if")).stream()
                    .map(c -> String.valueOf(((Map<?, ?>) c).get("expression"))).reduce((a, b) -> a + " && " + b).orElseThrow();
            lookOf.putIfAbsent(when, state.containsKey("item") ? state.get("item") : state.get("material"));
        }
        Object toClaim = lookOf.get("d.is_available");
        assertEquals(toClaim, lookOf.get("d.is_available && d.is_today"));
        assertEquals(lookOf.get("d.is_claimed"), lookOf.get("d.is_today"), "today claimed looks like a day claimed");
        Object toCome = days.get("item");
        for (Object other : List.of(lookOf.get("d.is_claimed"), toCome, lookOf.get("d.is_milestone"))) {
            assertNotEquals(toClaim, other);
        }
        assertNotEquals(lookOf.get("d.is_claimed"), toCome);
    }

    private static Set<String> names(List<net.artisanmc.modules.api.datasource.DataSourceField> schema) {
        Set<String> names = new TreeSet<>();
        schema.forEach(f -> names.add(f.getName()));
        return names;
    }

    @Test
    void registerAdoptsTheProjectAndPreservesLegacyManifest(@TempDir Path tmp) throws IOException {
        var logger = java.util.logging.Logger.getAnonymousLogger();
        var project = new TestProject(tmp.resolve("project"));
        var calendar = DailyRewardsModule.registerProject(project, tmp.toFile(), logger);
        assertEquals(TestProject.ID, calendar.projectId());
        assertEquals(ModuleFiles.MODULE_FILE, project.read(calendar.projectId(), "artisan-module.yml"));

        Path other = tmp.resolve("other");
        Files.createDirectories(other);
        Files.writeString(other.resolve("manifest.yaml"), "schema: module/v1\n");
        DailyRewardsModule.registerProject(new TestProject(other), tmp.toFile(), logger);
        assertFalse(Files.exists(other.resolve("artisan-module.yml")));
    }
}
