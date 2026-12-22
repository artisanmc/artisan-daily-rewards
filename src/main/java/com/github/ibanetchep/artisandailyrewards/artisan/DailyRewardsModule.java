package com.github.ibanetchep.artisandailyrewards.artisan;

import com.github.ibanetchep.artisandailyrewards.DailyService;
import net.artisanmc.modules.api.ArtisanAPI;
import net.artisanmc.modules.api.ArtisanModule;
import net.artisanmc.modules.api.editor.EditorBundleDeclaration;
import net.artisanmc.modules.api.playercommand.PlayerCommandDeclaration;
import net.artisanmc.modules.api.project.ProjectContentApi;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ArtisanDailyRewards inside Artisan:
 * <ul>
 *   <li>the daily project, whose {@code settings/settings.yml}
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
    /** Legacy folder inside the plugin's own data folder, adopted once by Artisan. */
    public static final String LEGACY_DIR = "artisan_module";
    /** The editor view of the module (the Rewards grid), built from {@code editor/} into the jar. */
    static final String EDITOR_BUNDLE = "artisan-editor/ui.js";
    /** The {@code @artisan/editor-sdk} version the bundle is built against: keep it with editor/package.json. */
    static final String EDITOR_SDK = "1.20";

    private final DailyService service;
    private final List<PlayerCommandDeclaration> commands;
    private final Logger logger;
    private final CalendarFiles calendar;

    public DailyRewardsModule(DailyService service, List<PlayerCommandDeclaration> commands, Logger logger, CalendarFiles calendar) {
        this.service = service;
        this.commands = commands;
        this.logger = logger;
        this.calendar = calendar;
    }

    /** Register before translations and commands so all three read the same upgraded project. */
    public static CalendarFiles registerProject(ProjectContentApi projects, File dataDir, Logger logger) {
        String projectId = projects.registerModuleProject(FOLDER, ID,
                Map.of("artisan-module.yml", ModuleFiles.MODULE_FILE.getBytes(StandardCharsets.UTF_8)),
                new File(dataDir, LEGACY_DIR), files -> CalendarFiles.migrate(files, dataDir.toPath(), logger));
        return new CalendarFiles(projects, projectId);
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
    public int getCommandTemplateVersion() {
        return 3;
    }

    @Override
    public void onEnable(ArtisanAPI api) {
        registerFiles(api);
        registerScreens(api);
        registerEditorBundle(api);
        CalendarData data = new CalendarData(service);
        api.getDataSources().register(data.calendar());
        api.getDataSources().register(data.status());
        api.getDataSources().register(data.milestones());
        // A first start reads the calendar before Artisan writes the shipped files (off the game
        // thread): it runs on the defaults until the next reload.
        service.loadCalendar(calendar);
        // Owned by this module: Artisan removes the commands when the module is unregistered.
        commands.forEach(api.getPlayerCommands()::register);
    }

    /** {@code /artisan reload}: the calendar is read again; on an error the previous settings stay. */
    @Override
    public void onReload() {
        service.loadCalendar(calendar);
    }

    @Override
    public void onDisable() {
        service.stop();
    }

    private void registerFiles(ArtisanAPI api) {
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
}
