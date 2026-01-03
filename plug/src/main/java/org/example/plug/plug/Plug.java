package org.example.plug.plug;

import org.bukkit.plugin.java.JavaPlugin;
import org.example.plug.plug.commands.ExpScoreboardCommand;
import org.example.plug.plug.commands.Spawn;
import org.example.plug.plug.commands.SpawnCustomZombieCommand;
import org.example.plug.plug.commands.StatsCommand;
import org.example.plug.plug.entities.CustomZombie;
import org.example.plug.plug.listeners.ScoreboardListener;
import org.example.plug.plug.listeners.ZombieListener;
import org.example.plug.plug.managers.PlayerScoreboardManager;

public final class Plug extends JavaPlugin {
    private CustomZombie customZombie;

    private PlayerScoreboardManager scoreboardManager;
    @Override
    public void onEnable() {
        saveDefaultConfig();

        // Инициализируем менеджеры
        customZombie = new CustomZombie(this);
        scoreboardManager = new PlayerScoreboardManager();

        // Регистрируем команды
        getCommand("spawn").setExecutor(new Spawn());
        getCommand("spawnzombie").setExecutor(new SpawnCustomZombieCommand(customZombie));

        // Новые команды для scoreboard'а
        getCommand("expscore").setExecutor(new ExpScoreboardCommand(scoreboardManager));
        getCommand("expscore").setTabCompleter(new ExpScoreboardCommand(scoreboardManager));
        getCommand("stats").setExecutor(new StatsCommand(scoreboardManager));

        // Регистрируем слушатели
        getServer().getPluginManager().registerEvents(
                new ZombieListener(customZombie, scoreboardManager), this);
        getServer().getPluginManager().registerEvents(
                new ScoreboardListener(scoreboardManager), this);

        // Обновляем scoreboard для всех онлайн игроков (если плагин включили при работающем сервере)
        getServer().getScheduler().runTask(this, () -> {
            scoreboardManager.updateAllScoreboards();
        });

        getLogger().info("==================================");
        getLogger().info("Плагин успешно загружен!");
        getLogger().info("Команды:");
        getLogger().info("  /spawn - телепорт на спавн");
        getLogger().info("  /spawnzombie - спавн кастомных зомби");
        getLogger().info("  /expscore - управление scoreboard'ом");
        getLogger().info("  /stats - ваша статистика");
        getLogger().info("==================================");

    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
