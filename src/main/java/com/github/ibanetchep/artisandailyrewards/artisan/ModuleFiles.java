package com.github.ibanetchep.artisandailyrewards.artisan;

import net.artisanmc.modules.api.template.TemplateDeclaration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * The files the plugin ships for its folder {@code plugins/ArtisanDailyRewards/artisan_module/}: the calendar
 * menu and the milestones menu, the settings, the rewards and their models, the {@code textured} variant of
 * both menus drawn with Artisan's base library (players with the resource pack, {@code variants.yml}), a system template Artisan keeps there
 * ({@code TemplateDeclaration.system()}). A missing file is written again, an untouched one
 * follows each new version, an edited one stays the admin's until Reset in the editor, and a
 * file already on disk before counts as edited. Artisan writes them under {@code .yml}, whatever
 * {@link #ROOT} names them.
 */
public final class ModuleFiles {

    static final String ROOT = "module";
    static final String TEMPLATE = "daily_files";
    /** Raise it whenever a file of {@link #PATHS} changes: untouched copies follow, edited ones merge. */
    static final int VERSION = 31;

    /**
     * Version 2 split {@code data/calendar} into these two files ({@link CalendarFiles#migrate}); version 25
     * moved them from {@code data/} to {@code settings/} ({@link CalendarFiles#moveToSettings}).
     */
    static final List<String> PATHS = List.of(
            CalendarFiles.REWARDS + ".yml",
            CalendarFiles.SETTINGS + ".yml",
            "menus/calendar.yml",
            "menus/milestones.yml",
            // The "textured" variant: Java players with the resource pack (variants.yml).
            "variants.yml",
            "variants/textured/menus/calendar.yml",
            "variants/textured/menus/milestones.yml",
            // Version 26: drawn with Artisan's base library (API 1.22.0). Version 27: only the tiles of a
            // day (a list names an image, never a component); the former image names nothing named are
            // gone, Artisan deletes the untouched ones. Version 28: the base's buttons by colour
            // (`button.off`, API 1.23.0) and `stat` without its frame. Version 29: the calendar's window
            // named with its title (`kind: component`, `screen.6.list`'s `title`, API 1.24.0). Version 30:
            // no `models/*.yaml`, the screens name their models (API 1.27.0); Artisan deletes the untouched ones.
            // Version 31: the base's images and components under their folder names
            // (`buttons/button.off`, `boxes/stat`, `screens/screen.6.list`), no longer the former short ones.
            "components/daily_day_before.yml",
            "components/daily_day_claim.yml",
            "components/daily_day_claimed.yml",
            "components/daily_day_freeze.yml",
            "components/daily_day_missed.yml",
            "components/daily_day_today_claimed.yml");

    private ModuleFiles() {
    }

    static TemplateDeclaration template(ClassLoader loader) {
        return TemplateDeclaration.fromResources(loader, ROOT, TEMPLATE, VERSION, PATHS)
                .title("Daily rewards")
                .system()
                .build();
    }

    /** The module file under each name Artisan reads, the first one it looks for first. */
    private static final List<String> MODULE_FILE_NAMES = List.of("artisan-module.yml", "manifest.yml", "manifest.yaml");

    static final String MODULE_FILE = """
            schema: module/v1
            default_lang: en
            languages:
              - en
              - fr
            """;

    /**
     * The folder's languages ({@code artisan-module.yml}), which a template never ships: written
     * when the folder has no module file under any name, so the editor offers both languages of
     * the shipped texts. True when written.
     */
    static boolean writeModuleFile(File folder) throws IOException {
        for (String name : MODULE_FILE_NAMES) {
            if (new File(folder, name).exists()) return false;
        }
        Files.createDirectories(folder.toPath());
        File target = new File(folder, MODULE_FILE_NAMES.get(0));
        File tmp = new File(folder, "." + target.getName() + ".tmp");
        Files.writeString(tmp.toPath(), MODULE_FILE, StandardCharsets.UTF_8);
        Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE);
        return true;
    }
}
