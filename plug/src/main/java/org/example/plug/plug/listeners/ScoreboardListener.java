package org.example.plug.plug.listeners;

import org.example.plug.plug.managers.PlayerScoreboardManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class ScoreboardListener implements Listener {

    private final PlayerScoreboardManager scoreboardManager;

    public ScoreboardListener(PlayerScoreboardManager scoreboardManager) {
        this.scoreboardManager = scoreboardManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Просто показываем scoreboard при входе
        scoreboardManager.createOrUpdateScoreboard(event.getPlayer());
    }
}