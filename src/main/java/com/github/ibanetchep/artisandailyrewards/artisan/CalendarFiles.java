package com.github.ibanetchep.artisandailyrewards.artisan;

import net.artisanmc.modules.api.project.ProjectContentApi;
import net.artisanmc.modules.api.project.ProjectEdit;
import net.artisanmc.modules.api.project.SettingsFiles;
import org.jetbrains.annotations.Nullable;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.representer.Representer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The calendar's two files in the module's project, each edited by its own screen of the editor,
 * in {@code settings/} (Artisan's ADR {@code module-settings-folder}):
 * <ul>
 *   <li>{@code settings/settings.yml}: reset time, auto-claim, playtime, reminder, freezes (Settings);</li>
 *   <li>{@code settings/rewards.yml}: the cycle length, the reward of each day and the milestones (Rewards).</li>
 * </ul>
 * Before 1.20.0 of Artisan's API they were {@code data/settings.yml} and {@code data/rewards.yml}:
 * {@link #migrate} moves them once, and {@link #find} still reads them while they are there.
 * An older Artisan kept the shipped files under {@code originals/}: read last. Before them,
 * everything was in {@code data/calendar.yml}: {@link #migrate} splits an edited one once. Pure:
 * no Bukkit, tested on its own.
 */
public record CalendarFiles(ProjectContentApi projects, String projectId) {

    /** The settings' id: {@code settings/settings.yml}, the Settings screen's table. */
    static final String SETTINGS_ID = "settings";
    /** The rewards' id: {@code settings/rewards.yml}, the Rewards screen's table. */
    static final String REWARDS_ID = "rewards";
    /** {@code SettingsFiles.table(SETTINGS_ID)}, spelled out: the screen and the template name it. */
    public static final String SETTINGS = "settings/" + SETTINGS_ID;
    public static final String REWARDS = "settings/" + REWARDS_ID;
    /** Where both were before {@code settings/}. */
    static final String FORMER_DIR = "data";
    /** The single file before the split. */
    static final String LEGACY = "data/calendar";
    /** Where Artisan keeps the shipped files the owner has not changed. */
    static final String ORIGINALS = "originals";
    /** The project's lang files, {@code lang/<lang>.yml}. */
    static final String LANG = "lang";
    static final String MANIFEST = "artisan-module";

    /** The keys of the rewards file; every other key of the calendar is a setting. */
    static final Set<String> REWARD_KEYS = Set.of("cycle_length", "days", "default_day", "with_default_day", "milestones");

    /** Owner content wins over older shipped copies in originals/. */
    @Nullable String find(String stem) {
        String id = stem.startsWith("settings/") ? stem.substring("settings/".length()) : null;
        String own = id == null ? projects.read(projectId, stem + ".yml") : SettingsFiles.read(projects, projectId, id);
        if (own != null) return own;
        String shipped = projects.read(projectId, ORIGINALS + "/" + stem + ".yml");
        if (shipped != null || id == null) return shipped;
        return projects.read(projectId, ORIGINALS + "/" + FORMER_DIR + "/" + id + ".yml");
    }

    /**
     * The settings and the rewards as one calendar, the shape {@code CalendarSettings.read}
     * takes. A missing file adds nothing (its keys keep their defaults); a reward key found in
     * the settings file, or the reverse, is ignored, so each key has one place.
     */
    public Map<String, Object> read() throws IOException {
        Map<String, Object> calendar = new LinkedHashMap<>();
        copy(load(find(SETTINGS)), calendar, false);
        copy(load(find(REWARDS)), calendar, true);
        return RewardTexts.inline(calendar, DefaultRewardTitles.withoutRenamed(calendar, translations()), defaultLang());
    }

    /** The project's languages: {@code lang/<lang>.yml} (owner's, else shipped), flattened to dotted keys. */
    private Map<String, Map<String, String>> translations() {
        Set<String> langs = new java.util.TreeSet<>();
        for (String dir : List.of(LANG, ORIGINALS + "/" + LANG)) {
            for (String name : projects.list(projectId, dir)) {
                if (name.contains("/")) continue;
                if (name.endsWith(".yml")) langs.add(name.substring(0, name.length() - 4));
                else if (name.endsWith(".yaml")) langs.add(name.substring(0, name.length() - 5));
            }
        }
        Map<String, Map<String, String>> out = new LinkedHashMap<>();
        for (String lang : langs) {
            // A lang file that does not read leaves its language out, never the rewards.
            try {
                Map<String, String> keys = RewardTexts.flatten(load(find(LANG + "/" + lang)));
                if (!keys.isEmpty()) out.put(lang, keys);
            } catch (IOException | RuntimeException ignored) {
                // The other languages and the inline texts still show.
            }
        }
        return out;
    }

    /** {@code source_lang} of {@code artisan-module.yml} (formerly {@code default_lang}), else {@code en}. */
    private String defaultLang() {
        try {
            Map<?, ?> manifest = load(projects.read(projectId, MANIFEST + ".yml"));
            Object lang = manifest.containsKey("source_lang") ? manifest.get("source_lang") : manifest.get("default_lang");
            return lang == null || String.valueOf(lang).isBlank() ? "en" : String.valueOf(lang).trim();
        } catch (IOException | RuntimeException e) {
            return "en";
        }
    }

    /** True when neither file exists yet, owner's or shipped. */
    public boolean noneYet() {
        return find(SETTINGS) == null && find(REWARDS) == null;
    }

    private static void copy(Map<?, ?> from, Map<String, Object> into, boolean rewards) {
        for (Map.Entry<?, ?> e : from.entrySet()) {
            String key = String.valueOf(e.getKey());
            if (REWARD_KEYS.contains(key) != rewards) continue;
            into.put(key, e.getValue());
        }
    }

    private static Map<?, ?> load(@Nullable String text) throws IOException {
        if (text == null) return Map.of();
        Object root = new Yaml(new SafeConstructor(new LoaderOptions())).load(text);
        if (root == null) return Map.of();
        if (!(root instanceof Map<?, ?> map)) throw new IOException("Expected a YAML section");
        return map;
    }

    /** Move, split and rename before defaults, in a single registration transaction. */
    static List<ProjectEdit> migrate(Map<String, String> files, Path backupDir, Logger logger) throws IOException {
        List<ProjectEdit> edits = new ArrayList<>();
        boolean hasSettings = upgrade(files, SETTINGS_ID, edits);
        boolean hasRewards = upgrade(files, REWARDS_ID, edits);
        String legacy = path(files, LEGACY);
        if (legacy == null) return edits;
        if (hasSettings || hasRewards) {
            logger.warning("Existing settings or rewards take precedence. Review " + legacy + " before removing it.");
            return edits;
        }

        String original = files.get(legacy);
        Map<?, ?> calendar = load(original);
        Map<String, Object> settings = new LinkedHashMap<>();
        Map<String, Object> rewards = new LinkedHashMap<>();
        copy(calendar, settings, false);
        copy(calendar, rewards, true);
        edits.add(ProjectEdit.text(SETTINGS + ".yml", null, rename(dump(settings))));
        edits.add(ProjectEdit.text(REWARDS + ".yml", null, dump(rewards)));
        edits.add(ProjectEdit.text(legacy, original, null));

        // Keep the original with its comments outside the managed project, even if registration fails.
        Files.createDirectories(backupDir);
        Files.writeString(Files.createTempFile(backupDir, "calendar-", ".yml"), original);
        return edits;
    }

    private static boolean upgrade(Map<String, String> files, String id, List<ProjectEdit> edits) {
        String target = path(files, "settings/" + id);
        String source = target != null ? target : path(files, FORMER_DIR + "/" + id);
        if (source == null) return false;
        String before = files.get(source);
        String after = id.equals(SETTINGS_ID) ? rename(before) : before;
        if (before.equals(after)) {
            edits.addAll(SettingsFiles.migrate(files, id));
        } else if (target == null) {
            edits.add(ProjectEdit.text(source, before, null));
            edits.add(ProjectEdit.text(SETTINGS + source.substring(source.lastIndexOf('.')), null, after));
        } else {
            edits.add(ProjectEdit.text(target, before, after));
        }
        return true;
    }

    private static @Nullable String path(Map<String, String> files, String stem) {
        if (files.containsKey(stem + ".yml")) return stem + ".yml";
        return files.containsKey(stem + ".yaml") ? stem + ".yaml" : null;
    }

    private static String rename(String text) {
        if (NEW_NOTIFY.matcher(text).find()) return text;
        return OLD_NOTIFY.matcher(text).replaceFirst("notify_on_unlock:");
    }

    private static final java.util.regex.Pattern OLD_NOTIFY =
            java.util.regex.Pattern.compile("^join_reminder:", java.util.regex.Pattern.MULTILINE);
    private static final java.util.regex.Pattern NEW_NOTIFY =
            java.util.regex.Pattern.compile("^notify_on_unlock:", java.util.regex.Pattern.MULTILINE);

    private static String dump(Map<String, Object> content) {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setIndent(2);
        options.setAllowUnicode(true);
        options.setWidth(120);
        return new Yaml(new SafeConstructor(new LoaderOptions()), new Representer(options), options).dump(content);
    }
}
