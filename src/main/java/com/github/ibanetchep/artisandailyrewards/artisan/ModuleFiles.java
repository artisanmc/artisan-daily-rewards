package com.github.ibanetchep.artisandailyrewards.artisan;

import net.artisanmc.modules.api.template.TemplateDeclaration;

import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

/** System template for the standalone calendar, milestones, settings and rewards in the daily project. */
public final class ModuleFiles {

    static final String ROOT = "module";
    static final String TEMPLATE = "daily_files";
    /** Raise it whenever a file of {@link #PATHS} or of {@code lang/} changes: untouched copies follow, edited ones merge. */
    static final int VERSION = 37;

    public static final List<String> LANGUAGES = List.of("en", "fr", "es", "pt", "de", "ru", "pl", "zh");

    /**
     * Version 2 split {@code data/calendar} into these two files ({@link CalendarFiles#migrate}); version 25
     * moved them from {@code data/} to {@code settings/} ({@link CalendarFiles#migrate}).
     */
    static final List<String> PATHS = List.of(
            CalendarFiles.REWARDS + ".yml",
            CalendarFiles.SETTINGS + ".yml",
            "menus/calendar.yml",
            "menus/milestones.yml");

    private ModuleFiles() {
    }

    /** The menus name their texts by key: the project needs the language files beside them. */
    static TemplateDeclaration template(ClassLoader loader) {
        TemplateDeclaration.Builder files = TemplateDeclaration.fromResources(loader, ROOT, TEMPLATE, VERSION, PATHS)
                .title("Daily rewards")
                .system();
        for (String lang : LANGUAGES) {
            String path = CalendarFiles.LANG + "/" + lang + ".yml";
            byte[] file = resource(loader, path);
            if (file == null) throw new IllegalArgumentException("No " + path + " in the jar");
            files.file(path, file);
        }
        return files.build();
    }

    static byte @Nullable [] resource(ClassLoader loader, String path) {
        try (InputStream in = loader.getResourceAsStream(path)) {
            return in == null ? null : in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static final String MODULE_FILE = """
            schema: module/v1
            source_lang: en
            """;
}
