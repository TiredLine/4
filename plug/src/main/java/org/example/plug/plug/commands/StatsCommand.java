package org.example.plug.plug.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.example.plug.plug.managers.PlayerScoreboardManager;

public class StatsCommand implements CommandExecutor {

    private final PlayerScoreboardManager scoreboardManager;

    public StatsCommand(PlayerScoreboardManager scoreboardManager) {
        this.scoreboardManager = scoreboardManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Только игроки могут использовать эту команду!");
            return true;
        }

        Player player = (Player) sender;
        int exp = scoreboardManager.getExperience(player);

        player.sendMessage(ChatColor.GOLD + "=== Ваша статистика ===");
        player.sendMessage(ChatColor.YELLOW + "Игрок: " + ChatColor.WHITE + player.getName());
        player.sendMessage(ChatColor.YELLOW + "Опыт: " + ChatColor.GREEN + exp + " XP");
        player.sendMessage(ChatColor.YELLOW + "Уровень: " + ChatColor.AQUA + player.getLevel());
        player.sendMessage(ChatColor.YELLOW + "Здоровье: " + ChatColor.RED +
                String.format("%.1f", player.getHealth()) + " / " +
                String.format("%.1f", player.getMaxHealth()));
        player.sendMessage(ChatColor.YELLOW + "Еда: " + ChatColor.GOLD +
                player.getFoodLevel() + " / 20");

        return true;
    }
}
