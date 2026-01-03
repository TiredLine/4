package org.example.plug.plug.managers;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerScoreboardManager { // ПЕРЕИМЕНОВАЛ КЛАСС

    private final Map<UUID, Integer> playerExperience = new HashMap<>();
    private final Map<UUID, Scoreboard> playerScoreboards = new HashMap<>();

    /**
     * Создаёт или обновляет scoreboard для игрока
     */
    public void createOrUpdateScoreboard(Player player) {
        // Получаем Bukkit ScoreboardManager
        ScoreboardManager bukkitScoreboardManager = Bukkit.getScoreboardManager();
        if (bukkitScoreboardManager == null) return;

        // Получаем или создаём scoreboard
        Scoreboard scoreboard;

        if (playerScoreboards.containsKey(player.getUniqueId())) {
            scoreboard = playerScoreboards.get(player.getUniqueId());
        } else {
            scoreboard = bukkitScoreboardManager.getNewScoreboard();
            playerScoreboards.put(player.getUniqueId(), scoreboard);
        }

        // Создаём или получаем объектив
        Objective objective;
        if (scoreboard.getObjective("exp") == null) {
            objective = scoreboard.registerNewObjective("exp", "dummy");
            objective.setDisplayName(ChatColor.GOLD + "⚔ " + ChatColor.YELLOW + "Статистика" + ChatColor.GOLD + " ⚔");
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        } else {
            objective = scoreboard.getObjective("exp");
        }

        // Получаем текущий опыт игрока (или 0 если нет записи)
        int exp = playerExperience.getOrDefault(player.getUniqueId(), 0);

        // Очищаем старые строки
        for (String entry : scoreboard.getEntries()) {
            scoreboard.resetScores(entry);
        }

        // Добавляем информацию в scoreboard
        // Пустая строка для отступа
        addScore(objective, ChatColor.GRAY + "────────────", 10);

        // Ник игрока
        addScore(objective, ChatColor.WHITE + "Игрок:", 9);
        addScore(objective, ChatColor.GREEN + "➥ " + player.getName(), 8);

        // Пустая строка
        addScore(objective, "", 7);

        // Опыт
        addScore(objective, ChatColor.WHITE + "Опыт:", 6);
        addScore(objective, ChatColor.AQUA + "➥ " + exp + " XP", 5);

        // Уровень игрока (стандартный Minecraft опыт)
        addScore(objective, ChatColor.WHITE + "Уровень:", 4);
        addScore(objective, ChatColor.LIGHT_PURPLE + "➥ " + player.getLevel(), 3);

        // Прогресс до следующего уровня
        addScore(objective, ChatColor.WHITE + "Прогресс:", 2);
        int progressPercent = (int) (player.getExp() * 100);
        addScore(objective, ChatColor.GREEN + "➥ " + progressPercent + "%", 1);

        // Нижняя строка
        addScore(objective, ChatColor.GRAY + "────────────", 0);

        // Устанавливаем scoreboard игроку
        player.setScoreboard(scoreboard);
    }

    /**
     * Добавляет строку в scoreboard
     */
    private void addScore(Objective objective, String text, int score) {
        objective.getScore(text).setScore(score);
    }

    /**
     * Добавляет опыт игроку и обновляет scoreboard
     */
    public void addExperience(Player player, int amount) {
        UUID playerId = player.getUniqueId();
        int currentExp = playerExperience.getOrDefault(playerId, 0);
        playerExperience.put(playerId, currentExp + amount);

        // Обновляем scoreboard
        createOrUpdateScoreboard(player);

        // Можно добавить сообщение о получении опыта
        player.sendMessage(ChatColor.GREEN + "+" + amount + " XP");
    }

    /**
     * Устанавливает опыт игроку
     */
    public void setExperience(Player player, int amount) {
        playerExperience.put(player.getUniqueId(), amount);
        createOrUpdateScoreboard(player);
    }

    /**
     * Получает опыт игрока
     */
    public int getExperience(Player player) {
        return playerExperience.getOrDefault(player.getUniqueId(), 0);
    }

    /**
     * Сбрасывает scoreboard (убирает его)
     */
    public void clearScoreboard(Player player) {
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        playerScoreboards.remove(player.getUniqueId());
    }

    /**
     * Обновляет scoreboard для всех онлайн игроков
     */
    public void updateAllScoreboards() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            createOrUpdateScoreboard(player);
        }
    }

    /**
     * Создаёт простой scoreboard только с опытом (упрощённая версия)
     */
    public void createSimpleScoreboard(Player player) {
        ScoreboardManager bukkitScoreboardManager = Bukkit.getScoreboardManager();
        if (bukkitScoreboardManager == null) return;

        Scoreboard scoreboard = bukkitScoreboardManager.getNewScoreboard();

        Objective objective = scoreboard.registerNewObjective("exp", "dummy");
        objective.setDisplayName(ChatColor.GOLD + "Ваш опыт");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        int exp = getExperience(player);

        objective.getScore(ChatColor.GRAY + "────────").setScore(3);
        objective.getScore(ChatColor.WHITE + "Опыт: " + ChatColor.GREEN + exp).setScore(2);
        objective.getScore(ChatColor.WHITE + "Уровень: " + ChatColor.AQUA + player.getLevel()).setScore(1);
        objective.getScore(ChatColor.GRAY + "────────").setScore(0);

        player.setScoreboard(scoreboard);
        playerScoreboards.put(player.getUniqueId(), scoreboard);
    }
}