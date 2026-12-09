package com.github.ibanetchep.artisandailyrewards;

import com.github.ibanetchep.artisandailyrewards.artisan.DailyRewardsModule;
import com.github.ibanetchep.artisandailyrewards.command.DailyAdminCommand;
import com.github.ibanetchep.artisandailyrewards.command.DailyCommand;
import com.github.ibanetchep.artisandailyrewards.core.GameClock;
import com.github.ibanetchep.artisandailyrewards.listener.PlayerConnectionListener;
import com.github.ibanetchep.artisandailyrewards.storage.DailyRepository;
import net.artisanmc.modules.api.ArtisanAPI;
import net.artisanmc.modules.api.database.DatabaseDialect;
import net.artisanmc.modules.api.translation.MessageBundleDeclaration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.sql.SQLException;
import java.time.LocalTime;
import java.io.File;
import java.util.List;
import java.util.logging.Level;

/**
 * Entry point. Artisan is required: its database keeps the streaks, its action engine pays the
 * rewards, its editor edits the calendar. Without a compatible Artisan the plugin disables itself
 * and says why.
 */
public final class DailyRewardsPlugin extends JavaPlugin {

    /**
     * Lowest Artisan API this plugin compiles against: messages in the module's folder, system
     * templates, {@code MessageBundle.send}, {@code DatabaseApi.tablePrefix},
     * {@code ProjectRootRegistry.pluginFolder} (1.1.0: the module's files in this plugin's own folder,
     * {@code plugins/ArtisanDailyRewards/artisan_module/}), Config screens with a module view,
     * {@code PlayerCommandRegistry}, {@code TemplateRegistry}, {@code TranslationsApi}. 1.11.0: the
     * textured menus' button labels and invisible hover areas (menu format, no Java member). 1.20.0:
     * {@code SettingsFiles}, the settings and the rewards in {@code settings/}, which an older editor
     * cannot open in their screens. 1.22.0: the base library's components and images the textured
     * menus draw with ({@code stat}, {@code button}, {@code screen.6.list}, the tiles and icons).
     * 1.23.0: the base's buttons by colour ({@code button.off}) and {@code stat} filling its slots.
     * 1.24.0: the textured calendar names its window with its title ({@code kind: component},
     * {@code screen.6.list}'s {@code title}; menu format, no Java member). 1.27.0: the Settings and
     * Rewards screens name their models, no {@code models/*.yaml} in the folder.
     */
    public static final String MIN_API_VERSION = "1.27.0";

    private @Nullable ArtisanAPI api;
    private @Nullable DailyService service;

    @Override
    public void onEnable() {
        api = resolveArtisan();
        if (api == null) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        DailyRepository repository;
        try {
            repository = new DailyRepository(api.getDatabase().dataSource(this),
                    api.getDatabase().tablePrefix(DailyRepository.MODULE));
            repository.migrate();
        } catch (SQLException | IllegalStateException | IllegalArgumentException e) {
            getLogger().log(Level.SEVERE, "The database is not available, ArtisanDailyRewards is disabled. "
                    + "Check plugins/Artisan/environment.yml.", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        File moduleDir = moduleDir();
        Messages messages = new Messages(api.getTranslations().register(
                messageFiles(api)), () -> DailyCommand.nameIn(moduleDir));
        // H2 is a file of this server; MySQL/MariaDB may be shared by the network.
        boolean shared = api.getDatabase().getDialect() != DatabaseDialect.H2;
        service = new DailyService(api.getScheduler().forPlugin(this), repository, messages, getLogger(),
                GameClock.system(LocalTime.MIDNIGHT), serverName(), shared, api.getActions(), api.getMenus());
        try {
            service.checkZone();
        } catch (SQLException e) {
            getLogger().log(Level.WARNING, "Could not check the time zone recorded for the daily rewards", e);
        }

        api.getModules().register(new DailyRewardsModule(service, List.of(
                new DailyCommand(service, messages).declaration(),
                new DailyAdminCommand(service, messages, getLogger()).declaration()), getLogger(), getDataFolder(), moduleDir()));
        getServer().getPluginManager().registerEvents(new PlayerConnectionListener(service), this);

        // After a reload of the plugin, players already online are loaded (and greeted) as if they joined.
        for (Player player : getServer().getOnlinePlayers()) service.join(player);
        getLogger().info("Enabled in " + service.clock().zone().getId() + " (Artisan API " + api.getApiVersion() + ").");
    }

    /** Written on each claim, to tell servers apart in the history: {@code host:port}. */
    private String serverName() {
        String ip = getServer().getIp();
        return (ip == null || ip.isBlank() ? "*" : ip) + ":" + getServer().getPort();
    }

    /**
     * The messages, read from {@code plugins/ArtisanDailyRewards/artisan_module/lang/} beside the module's
     * other files: Artisan moves {@code plugins/ArtisanDailyRewards/lang/*.yml} there once. Without that
     * folder they stay in this plugin's.
     */
    private MessageBundleDeclaration messageFiles(ArtisanAPI api) {
        MessageBundleDeclaration files = MessageBundleDeclaration.files(this, Messages.NAMESPACE, "en", "fr");
        try {
            return files.inFolder(api.getProjectRoots().pluginFolder(DailyRewardsModule.FOLDER, DailyRewardsModule.ID, moduleDir()));
        } catch (RuntimeException e) {
            getLogger().log(Level.WARNING, "No folder " + moduleDir().getPath()
                    + ": the messages stay in plugins/" + getName() + "/lang/", e);
            return files;
        }
    }

    @Override
    public void onDisable() {
        if (api != null) {
            api.getModules().unregister(DailyRewardsModule.ID);
        }
        if (service != null) service.stop();
        service = null;
        api = null;
    }

    private @Nullable ArtisanAPI resolveArtisan() {
        try {
            ArtisanAPI found = getServer().getServicesManager().load(ArtisanAPI.class);
            if (found == null) {
                getLogger().severe("Artisan is required but its API is not available. "
                        + "Install Artisan (API " + MIN_API_VERSION + "+) next to ArtisanDailyRewards.");
                return null;
            }
            if (!found.isCompatibleWith(MIN_API_VERSION)) {
                getLogger().severe("Artisan API " + found.getApiVersion() + " is too old: ArtisanDailyRewards needs "
                        + MIN_API_VERSION + "+ (same major). Update Artisan.");
                return null;
            }
            return found;
        } catch (LinkageError e) {
            getLogger().log(Level.SEVERE, "Installed Artisan is incompatible: ArtisanDailyRewards needs API "
                    + MIN_API_VERSION + "+.", e);
            return null;
        }
    }

    /** The module's files, in this plugin's own folder: Artisan moves a former {@code plugins/Artisan/modules/daily/} there once. */
    private File moduleDir() {
        return new File(getDataFolder(), DailyRewardsModule.MODULE_DIR);
    }
}
