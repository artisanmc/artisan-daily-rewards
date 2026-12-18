package com.github.ibanetchep.artisandailyrewards.artisan;

import net.artisanmc.modules.api.project.SettingsFiles;
import org.jetbrains.annotations.Nullable;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.representer.Representer;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The calendar's two files in the module's folder, each edited by its own screen of the editor,
 * in {@code settings/} (Artisan's ADR {@code module-settings-folder}):
 * <ul>
 *   <li>{@code settings/settings.yml}: reset time, auto-claim, playtime, reminder, freezes (Settings);</li>
 *   <li>{@code settings/rewards.yml}: the cycle length, the reward of each day and the milestones (Rewards).</li>
 * </ul>
 * Before 1.20.0 of Artisan's API they were {@code data/settings.yml} and {@code data/rewards.yml}:
 * {@link #moveToSettings} moves them once, and {@link #find} still reads them while they are there.
 * An older Artisan kept the shipped files under {@code originals/}: read last. Before them,
 * everything was in {@code data/calendar.yml}: {@link #migrate} splits an edited one once. Pure:
 * no Bukkit, tested on its own.
 */
public final class CalendarFiles {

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

    private CalendarFiles() {
    }

    /**
     * The file Artisan loads for {@code stem} ({@code settings/settings}): the owner's
     * {@code .yml}, else {@code .yaml}, else its former place in {@code data/} (a folder not
     * moved yet), else the shipped one an older Artisan kept under {@code originals/}; null when
     * none exists yet (a first start, before Artisan wrote the shipped files).
     */
    public static @Nullable File find(File folder, String stem) {
        File own = ownFile(folder, stem);
        if (own != null) return own;
        File originals = new File(folder, ORIGINALS);
        File shipped = ownerFile(originals, stem);
        if (shipped != null) return shipped;
        String former = former(stem);
        return former == null ? null : ownerFile(originals, former);
    }

    /** The owner's file of {@code stem}, at its place or its former one in {@code data/}. */
    static @Nullable File ownFile(File folder, String stem) {
        File own = ownerFile(folder, stem);
        if (own != null) return own;
        String former = former(stem);
        return former == null ? null : ownerFile(folder, former);
    }

    /** {@code data/<id>} for a settings file's stem, null for any other. */
    static @Nullable String former(String stem) {
        return stem.startsWith("settings/") ? FORMER_DIR + "/" + stem.substring("settings/".length()) : null;
    }

    /**
     * Moves the owner's {@code data/settings.yml} and {@code data/rewards.yml} to {@code settings/}
     * ({@code SettingsFiles.migrate}), before Artisan syncs the shipped files: the sync then finds
     * them at their new place and keeps them, instead of writing the shipped ones beside them.
     *
     * @return the ids moved, in order
     */
    public static List<String> moveToSettings(File folder) throws IOException {
        List<String> moved = new ArrayList<>();
        for (String id : List.of(SETTINGS_ID, REWARDS_ID)) {
            if (SettingsFiles.migrate(folder, id)) moved.add(id);
        }
        return moved;
    }

    /** {@code <stem>.yml}, else {@code <stem>.yaml}, in {@code dir}; null for neither. */
    static @Nullable File ownerFile(File dir, String stem) {
        File yml = new File(dir, stem + ".yml");
        if (yml.isFile()) return yml;
        File yaml = new File(dir, stem + ".yaml");
        return yaml.isFile() ? yaml : null;
    }

    /**
     * The settings and the rewards as one calendar, the shape {@code CalendarSettings.read}
     * takes. A missing file adds nothing (its keys keep their defaults); a reward key found in
     * the settings file, or the reverse, is ignored, so each key has one place.
     */
    public static Map<String, Object> read(File folder) throws IOException {
        Map<String, Object> calendar = new LinkedHashMap<>();
        copy(load(find(folder, SETTINGS)), calendar, false);
        copy(load(find(folder, REWARDS)), calendar, true);
        return RewardTexts.inline(calendar, translations(folder), defaultLang(folder));
    }

    /** The project's languages: {@code lang/<lang>.yml} (owner's, else shipped), flattened to dotted keys. */
    static Map<String, Map<String, String>> translations(File folder) {
        Set<String> langs = new java.util.TreeSet<>();
        for (File dir : new File[] {new File(folder, LANG), new File(new File(folder, ORIGINALS), LANG)}) {
            String[] names = dir.list();
            if (names == null) continue;
            for (String name : names) {
                if (name.endsWith(".yml")) langs.add(name.substring(0, name.length() - 4));
                else if (name.endsWith(".yaml")) langs.add(name.substring(0, name.length() - 5));
            }
        }
        Map<String, Map<String, String>> out = new LinkedHashMap<>();
        for (String lang : langs) {
            // A lang file that does not read leaves its language out, never the rewards.
            try {
                Map<String, String> keys = RewardTexts.flatten(load(find(folder, LANG + "/" + lang)));
                if (!keys.isEmpty()) out.put(lang, keys);
            } catch (IOException | RuntimeException ignored) {
                // The other languages and the inline texts still show.
            }
        }
        return out;
    }

    /** {@code source_lang} of {@code artisan-module.yml} (formerly {@code default_lang}), else {@code en}. */
    static String defaultLang(File folder) {
        try {
            Map<?, ?> manifest = load(ownerFile(folder, MANIFEST));
            Object lang = manifest.containsKey("source_lang") ? manifest.get("source_lang") : manifest.get("default_lang");
            return lang == null || String.valueOf(lang).isBlank() ? "en" : String.valueOf(lang).trim();
        } catch (IOException | RuntimeException e) {
            return "en";
        }
    }

    /** True when neither file exists yet, owner's or shipped. */
    public static boolean noneYet(File folder) {
        return find(folder, SETTINGS) == null && find(folder, REWARDS) == null;
    }

    private static void copy(Map<?, ?> from, Map<String, Object> into, boolean rewards) {
        for (Map.Entry<?, ?> e : from.entrySet()) {
            String key = String.valueOf(e.getKey());
            if (REWARD_KEYS.contains(key) != rewards) continue;
            into.put(key, e.getValue());
        }
    }

    private static Map<?, ?> load(@Nullable File file) throws IOException {
        if (file == null) return Map.of();
        Object root = new Yaml(new SafeConstructor(new LoaderOptions()))
                .load(Files.readString(file.toPath(), StandardCharsets.UTF_8));
        if (root == null) return Map.of();
        if (!(root instanceof Map<?, ?> map)) throw new IOException(file.getPath() + ": expected a YAML section");
        return map;
    }

    /** What {@link #migrate} did. */
    public enum Migration {
        /** No owner's {@code data/calendar} file: nothing to split. */
        NONE,
        /** Split into the two files; the old one is copied to the backup folder and removed. */
        SPLIT,
        /** The two files already exist beside the old one: it is left as is, unread. */
        LEFT
    }

    /**
     * Splits the owner's {@code data/calendar.yml} (or {@code .yaml}) into
     * {@code settings/settings.yml} and {@code settings/rewards.yml}, then copies
     * it to {@code backupDir} and removes it. Runs before Artisan syncs the shipped files, so
     * both new files count as the owner's edits and keep their values. A shipped calendar the
     * owner never changed lives under {@code originals/}: Artisan drops it on its own, nothing
     * to do. When an owner's settings or rewards file already exists, nothing is touched.
     */
    public static Migration migrate(File folder, File backupDir) throws IOException {
        File legacy = ownerFile(folder, LEGACY);
        if (legacy == null) return Migration.NONE;
        if (ownFile(folder, SETTINGS) != null || ownFile(folder, REWARDS) != null) return Migration.LEFT;

        Map<?, ?> calendar = load(legacy);
        Map<String, Object> settings = new LinkedHashMap<>();
        Map<String, Object> rewards = new LinkedHashMap<>();
        copy(calendar, settings, false);
        copy(calendar, rewards, true);

        write(new File(folder, SETTINGS + ".yml"), settings);
        write(new File(folder, REWARDS + ".yml"), rewards);
        Files.createDirectories(backupDir.toPath());
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Files.copy(legacy.toPath(), new File(backupDir, "calendar-" + stamp + ".yml").toPath(),
                StandardCopyOption.REPLACE_EXISTING);
        Files.delete(legacy.toPath());
        return Migration.SPLIT;
    }

    /**
     * Renames {@code join_reminder} to {@code notify_on_unlock} in the owner's settings
     * file, its value, comments and order kept. Runs before Artisan syncs the shipped files, which
     * then hold the new name only: the owner's value stays theirs. Nothing to do without the old
     * key, or when the new one is already there. True when the file was rewritten.
     */
    public static boolean renameNotifyOnUnlock(File folder) throws IOException {
        File settings = ownFile(folder, SETTINGS);
        if (settings == null) return false;
        String text = Files.readString(settings.toPath(), StandardCharsets.UTF_8);
        if (!OLD_NOTIFY.matcher(text).find() || NEW_NOTIFY.matcher(text).find()) return false;
        String renamed = OLD_NOTIFY.matcher(text).replaceFirst("notify_on_unlock:");
        File tmp = new File(settings.getParentFile(), "." + settings.getName() + ".tmp");
        Files.writeString(tmp.toPath(), renamed, StandardCharsets.UTF_8);
        Files.move(tmp.toPath(), settings.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        return true;
    }

    private static final java.util.regex.Pattern OLD_NOTIFY =
            java.util.regex.Pattern.compile("^join_reminder:", java.util.regex.Pattern.MULTILINE);
    private static final java.util.regex.Pattern NEW_NOTIFY =
            java.util.regex.Pattern.compile("^notify_on_unlock:", java.util.regex.Pattern.MULTILINE);

    /** Written beside, then moved over: never a half-written file. */
    private static void write(File target, Map<String, Object> content) throws IOException {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setIndent(2);
        options.setAllowUnicode(true);
        options.setWidth(120);
        String text = new Yaml(new SafeConstructor(new LoaderOptions()), new Representer(options), options).dump(content);
        Files.createDirectories(target.getParentFile().toPath());
        File tmp = new File(target.getParentFile(), "." + target.getName() + ".tmp");
        Files.writeString(tmp.toPath(), text, StandardCharsets.UTF_8);
        Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

}
