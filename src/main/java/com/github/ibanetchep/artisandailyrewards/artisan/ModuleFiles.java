package com.github.ibanetchep.artisandailyrewards.artisan;

import net.artisanmc.modules.api.template.TemplateDeclaration;

import java.util.List;

/** System template for the standalone calendar, milestones, settings and rewards in the daily project. */
public final class ModuleFiles {

    static final String ROOT = "module";
    static final String TEMPLATE = "daily_files";
    /** Raise it whenever a file of {@link #PATHS} changes: untouched copies follow, edited ones merge. */
    static final int VERSION = 36;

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

    static TemplateDeclaration template(ClassLoader loader) {
        return TemplateDeclaration.fromResources(loader, ROOT, TEMPLATE, VERSION, PATHS)
                .title("Daily rewards")
                .system()
                .build();
    }

    static final String MODULE_FILE = """
            schema: module/v1
            source_lang: en
            """;
}
