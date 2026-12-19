package com.github.ibanetchep.artisandailyrewards;

import com.github.ibanetchep.artisandailyrewards.artisan.DailyRewardsModule;
import com.github.ibanetchep.artisandailyrewards.command.DailyAdminCommand;
import com.github.ibanetchep.artisandailyrewards.command.DailyCommand;
import com.github.ibanetchep.artisandailyrewards.core.GameClock;
import com.github.ibanetchep.artisandailyrewards.listener.PlayerConnectionListener;
import com.github.ibanetchep.artisandailyrewards.storage.DailyRepository;
import net.artisanmc.modules.api.Artisan;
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

    /** The oldest Artisan API this plugin runs on. */
    public static final String MIN_API_VERSION = "1.30.0";
    /** First Artisan release providing the required API. */
    public static final String MIN_ARTISAN_VERSION = "1.3.0";

    private @Nullable ArtisanAPI api;
    private @Nullable DailyService service;

    @Override
    public void onEnable() {
        api = Artisan.require(this, MIN_API_VERSION);
        if (api == null) {
            getLogger().severe(getName() + " needs Artisan " + MIN_ARTISAN_VERSION + " or later.");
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

        File legacyDir = legacyModuleDir();
        File moduleFolder = claimFolder(api, legacyDir);
        Messages messages = new Messages(api.getTranslations().register(
                messageFiles(moduleFolder)), () -> DailyCommand.nameIn(moduleFolder != null ? moduleFolder : legacyDir));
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
                new DailyAdminCommand(service, messages, getLogger()).declaration()), getLogger(), getDataFolder(), legacyDir));
        getServer().getPluginManager().registerEvents(new PlayerConnectionListener(service), this);

        // After a reload of the plugin, players already online are loaded (and greeted) as if they joined.
        for (Player player : getServer().getOnlinePlayers()) service.join(player);
        getLogger().info("Enabled in " + service.clock().zone().getId() + ".");
    }

    /** Written on each claim, to tell servers apart in the history: {@code host:port}. */
    private String serverName() {
        String ip = getServer().getIp();
        return (ip == null || ip.isBlank() ? "*" : ip) + ":" + getServer().getPort();
    }

    /**
     * Claims {@code plugins/Artisan/modules/installed/daily/} (migrating {@code legacyDir} if present)
     * before messages and commands read from it.
     */
    private @Nullable File claimFolder(ArtisanAPI api, File legacyDir) {
        try {
            return api.getProjectRoots().moduleFolder(DailyRewardsModule.FOLDER, DailyRewardsModule.ID, legacyDir);
        } catch (RuntimeException e) {
            getLogger().log(Level.WARNING, "plugins/Artisan/modules/installed/" + DailyRewardsModule.FOLDER
                    + " is not available: the messages stay in plugins/" + getName() + "/lang/", e);
            return null;
        }
    }

    /**
     * The messages, read from {@code plugins/Artisan/modules/installed/daily/lang/} beside the module's
     * other files. Without that folder they stay in this plugin's.
     */
    private MessageBundleDeclaration messageFiles(@Nullable File moduleFolder) {
        MessageBundleDeclaration files = MessageBundleDeclaration.files(this, Messages.NAMESPACE, "en", "fr", "es", "pt", "de", "ru", "pl", "zh");
        return moduleFolder != null ? files.inFolder(moduleFolder) : files;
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

    /** Legacy module folder in this plugin's own data directory, migrated once into {@code plugins/Artisan/modules/installed/daily/}. */
    private File legacyModuleDir() {
        return new File(getDataFolder(), DailyRewardsModule.LEGACY_DIR);
    }
}
