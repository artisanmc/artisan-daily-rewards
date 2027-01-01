package com.github.ibanetchep.artisandailyrewards;

import com.github.ibanetchep.artisandailyrewards.artisan.CalendarFiles;
import com.github.ibanetchep.artisandailyrewards.artisan.DailyRewardsModule;
import com.github.ibanetchep.artisandailyrewards.artisan.ModuleFiles;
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
import java.util.List;
import java.util.logging.Level;

/**
 * Entry point. Artisan is required: its database keeps the streaks, its action engine pays the
 * rewards, its editor edits the calendar. Without a compatible Artisan the plugin disables itself
 * and says why.
 */
public final class DailyRewardsPlugin extends JavaPlugin {

    /** The oldest Artisan API this plugin runs on. */
    public static final String MIN_API_VERSION = "2.0.0";
    /** First Artisan release providing the required API. */
    public static final String MIN_ARTISAN_VERSION = "2.0.0";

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

        CalendarFiles calendar;
        try {
            calendar = DailyRewardsModule.registerProject(api.getProject(), getDataFolder(), getLogger());
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Could not register the daily rewards project", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        Messages messages = new Messages(api.getTranslations().register(
                MessageBundleDeclaration.files(this, Messages.NAMESPACE, ModuleFiles.LANGUAGES.toArray(String[]::new))
                        .inProject(calendar.projectId())),
                () -> DailyCommand.nameIn(calendar.projects().read(calendar.projectId(), "commands/" + DailyCommand.NAME + ".yml")));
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
                new DailyAdminCommand(service, messages, getLogger()).declaration()), getLogger(), calendar));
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

    @Override
    public void onDisable() {
        if (api != null) {
            api.getModules().unregister(DailyRewardsModule.ID);
        }
        if (service != null) service.stop();
        service = null;
        api = null;
    }
}
