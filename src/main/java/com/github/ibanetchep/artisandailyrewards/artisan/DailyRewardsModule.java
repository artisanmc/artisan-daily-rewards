package com.github.ibanetchep.artisandailyrewards.artisan;

import com.github.ibanetchep.artisandailyrewards.DailyService;
import net.artisanmc.modules.api.ArtisanAPI;
import net.artisanmc.modules.api.ArtisanModule;
import net.artisanmc.modules.api.editor.EditorBundleDeclaration;
import net.artisanmc.modules.api.playercommand.PlayerCommandDeclaration;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ArtisanDailyRewards inside Artisan:
 * <ul>
 *   <li>the module's folder {@code plugins/Artisan/modules/installed/daily/}, whose {@code settings/settings.yml}
 *       and {@code settings/rewards.yml} ({@link CalendarFiles}) are edited in the editor's Settings
 *       screen ({@link SettingsModel}, a generated form) and Rewards screen ({@link RewardsModel},
 *       a grid of the cycle from the module's editor bundle, {@link #EDITOR_BUNDLE});</li>
 *   <li>its system files ({@link ModuleFiles}), kept there by Artisan: the calendar menu
 *       {@code daily:calendar}, which {@code /dailyrewards} opens, the milestones menu
 *       {@code daily:milestones} it links to, the two files and their models;</li>
 *   <li>the data sources {@code daily:calendar}, {@code daily:status} and
 *       {@code daily:milestones} of those menus ({@link CalendarData});</li>
 *   <li>the {@code /dailyrewards} and {@code /dailyadmin} commands; the menu's claim button runs
 *       {@code daily:claim} through {@code module_command}.</li>
 * </ul>
 * The {@code daily:*} actions and the placeholders come with the next steps of the design.
 */
public final class DailyRewardsModule implements ArtisanModule {

    public static final String ID = "daily";
    public static final String FOLDER = "daily";
    /** Legacy folder inside the plugin's own data folder, migrated once to {@code plugins/Artisan/modules/installed/daily/}. */
    public static final String LEGACY_DIR = "artisan_module";
    /** The editor view of the module (the Rewards grid), built from {@code editor/} into the jar. */
    static final String EDITOR_BUNDLE = "artisan-editor/ui.js";
    /** The {@code @artisan/editor-sdk} version the bundle is built against: keep it with editor/package.json. */
    static final String EDITOR_SDK = "1.20";

    private final DailyService service;
    private final List<PlayerCommandDeclaration> commands;
    private final Logger logger;
    /** Where the old {@code data/calendar.yml} is copied when it is split: the plugin's own folder. */
    private final File backupDir;
    private final File legacyDir;
    private @Nullable File folder;

    public DailyRewardsModule(DailyService service, List<PlayerCommandDeclaration> commands, Logger logger, File backupDir, File legacyDir) {
        this.legacyDir = legacyDir;
        this.service = service;
        this.commands = commands;
        this.logger = logger;
        this.backupDir = backupDir;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getSchemaVersion() {
        return "daily/v1";
    }

    @Override
    public void onEnable(ArtisanAPI api) {
        claimFolder(api);
        migrateCalendar();
        registerFiles(api);
        registerScreens(api);
        registerEditorBundle(api);
        CalendarData data = new CalendarData(service);
        api.getDataSources().register(data.calendar());
        api.getDataSources().register(data.status());
        api.getDataSources().register(data.milestones());
        // A first start reads the calendar before Artisan writes the shipped files (off the game
        // thread): it runs on the defaults until the next reload.
        service.loadCalendar(folder);
        // Owned by this module: Artisan removes the commands when the module is unregistered.
        commands.forEach(api.getPlayerCommands()::register);
    }

    /** {@code /artisan reload}: the calendar is read again; on an error the previous settings stay. */
    @Override
    public void onReload() {
        service.loadCalendar(folder);
    }

    @Override
    public void onDisable() {
        service.stop();
        folder = null;
    }

    /**
     * The menu, the settings, the rewards and their models. The module file ({@code artisan-module.yml}: the
     * folder's languages) cannot be shipped in a template: written when the folder has none.
     */
    private void registerFiles(ArtisanAPI api) {
        if (folder != null) {
            try {
                if (ModuleFiles.writeModuleFile(folder)) logger.fine("Wrote the module file of " + folder.getPath());
            } catch (IOException e) {
                logger.log(Level.WARNING, "Could not write the module file of " + folder.getPath(), e);
            }
        }
        try {
            api.getTemplates().register(ModuleFiles.template(getClass().getClassLoader()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            logger.log(Level.WARNING, "The calendar menu and the shipped settings and rewards are not available", e);
        }
    }

    /**
     * The Settings screen (a generated form) and the Rewards screen (the bundle's grid, else the
     * form of its model) of the daily folder.
     */
    private void registerScreens(ArtisanAPI api) {
        try {
            api.getModels().declare(SettingsModel.declaration());
            api.getModels().declare(RewardsModel.declaration());
            api.getScreens().declare(SettingsModel.SCREEN, "Settings", SettingsModel.TABLE, FOLDER, null, SettingsModel.ID);
            api.getScreens().declare(RewardsModel.SCREEN, "Rewards", RewardsModel.TABLE, FOLDER, RewardsModel.COMPONENT,
                    RewardsModel.ID);
        } catch (RuntimeException e) {
            logger.log(Level.WARNING, "The settings and rewards screens are not available", e);
        }
    }

    /** The module's editor view; without it the Rewards screen shows its generated form. */
    private void registerEditorBundle(ArtisanAPI api) {
        try {
            api.getEditorBundles().register(
                    EditorBundleDeclaration.fromResource(getClass().getClassLoader(), EDITOR_BUNDLE, EDITOR_SDK));
        } catch (RuntimeException e) {
            logger.log(Level.WARNING, "The rewards grid is not available in the editor: its form is shown instead", e);
        }
    }

    /**
     * Before the shipped files: the settings and the rewards of an earlier version move from
     * {@code data/} to {@code settings/}, and an edited {@code data/calendar.yml} of an older one
     * is split into both, so Artisan keeps them as the owner's edits.
     */
    private void migrateCalendar() {
        if (folder == null) return;
        try {
            List<String> moved = CalendarFiles.moveToSettings(folder);
            if (!moved.isEmpty()) logger.info("Moved " + String.join(" and ", moved.stream()
                    .map(id -> "data/" + id + ".yml").toList()) + " to settings/, where Artisan now keeps a module's settings");
        } catch (IOException | RuntimeException e) {
            logger.log(Level.SEVERE, "Could not move data/settings.yml and data/rewards.yml to settings/: "
                    + "they are still read from data/", e);
        }
        try {
            switch (CalendarFiles.migrate(folder, backupDir)) {
                case SPLIT -> logger.info("Split data/calendar.yml into settings/settings.yml and settings/rewards.yml "
                        + "(edited in the Settings and Rewards screens); the old file is kept in " + backupDir.getPath());
                case LEFT -> logger.warning("data/calendar.yml is no longer read: settings/settings.yml and "
                        + "settings/rewards.yml hold the calendar. Remove it once its values are there.");
                case NONE -> { }
            }
        } catch (IOException | RuntimeException e) {
            logger.log(Level.SEVERE, "Could not split data/calendar.yml into settings/settings.yml and settings/rewards.yml", e);
        }
        try {
            if (CalendarFiles.renameNotifyOnUnlock(folder))
                logger.info("settings/settings.yml: join_reminder is now notify_on_unlock, with the same value");
        } catch (IOException | RuntimeException e) {
            logger.log(Level.SEVERE, "Could not rename join_reminder to notify_on_unlock in settings/settings.yml", e);
        }
    }

    /** {@code plugins/Artisan/modules/installed/daily/}, before any template: Artisan migrates any legacy folder and seeds the shipped files there. */
    private void claimFolder(ArtisanAPI api) {
        try {
            folder = api.getProjectRoots().moduleFolder(FOLDER, ID, legacyDir);
            logger.fine("Module folder: " + folder.getPath());
        } catch (IllegalArgumentException | IllegalStateException | UnsupportedOperationException e) {
            logger.log(Level.WARNING, "The folder for " + FOLDER + " is not available", e);
        }
    }
}
