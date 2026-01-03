package org.example.plug.plug.commands;


import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.example.plug.plug.managers.PlayerScoreboardManager;

import java.util.ArrayList;
import java.util.List;

public class ExpScoreboardCommand implements CommandExecutor, TabCompleter {

    private final PlayerScoreboardManager scoreboardManager;

    public ExpScoreboardCommand(PlayerScoreboardManager scoreboardManager) {
        this.scoreboardManager = scoreboardManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Только игроки могут использовать эту команду!");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            // Показываем информацию о команде
            showHelp(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "show":
            case "on":
            case "create":
                scoreboardManager.createOrUpdateScoreboard(player);
                player.sendMessage(ChatColor.GREEN + "Scoreboard включён!");
                break;

            case "hide":
            case "off":
            case "remove":
                scoreboardManager.clearScoreboard(player);
                player.sendMessage(ChatColor.YELLOW + "Scoreboard отключён!");
                break;

            case "check":
            case "get":
                int exp = scoreboardManager.getExperience(player);
                player.sendMessage(ChatColor.GOLD + "Ваш опыт: " + ChatColor.GREEN + exp + " XP");
                break;

            case "add":
                if (args.length != 2) {
                    player.sendMessage(ChatColor.RED + "Использование: /expscore add <количество>");
                    return true;
                }
                try {
                    int amount = Integer.parseInt(args[1]);
                    scoreboardManager.addExperience(player, amount);
                    player.sendMessage(ChatColor.GREEN + "Добавлено " + amount + " опыта!");
                } catch (NumberFormatException e) {
                    player.sendMessage(ChatColor.RED + "Введите число!");
                }
                break;

            case "set":
                if (args.length != 2) {
                    player.sendMessage(ChatColor.RED + "Использование: /expscore set <количество>");
                    return true;
                }
                try {
                    int amount = Integer.parseInt(args[1]);
                    scoreboardManager.setExperience(player, amount);
                    player.sendMessage(ChatColor.GREEN + "Опыт установлен: " + amount);
                } catch (NumberFormatException e) {
                    player.sendMessage(ChatColor.RED + "Введите число!");
                }
                break;

            case "reload":
            case "update":
                scoreboardManager.createOrUpdateScoreboard(player);
                player.sendMessage(ChatColor.GREEN + "Scoreboard обновлён!");
                break;

            default:
                player.sendMessage(ChatColor.RED + "Неизвестная команда!");
                showHelp(player);
                break;
        }

        return true;
    }

    private void showHelp(Player player) {
        player.sendMessage(ChatColor.GOLD + "=== Команды Scoreboard ===");
        player.sendMessage(ChatColor.YELLOW + "/expscore show" + ChatColor.GRAY + " - показать scoreboard");
        player.sendMessage(ChatColor.YELLOW + "/expscore hide" + ChatColor.GRAY + " - скрыть scoreboard");
        player.sendMessage(ChatColor.YELLOW + "/expscore check" + ChatColor.GRAY + " - проверить опыт");
        player.sendMessage(ChatColor.YELLOW + "/expscore add <число>" + ChatColor.GRAY + " - добавить опыт");
        player.sendMessage(ChatColor.YELLOW + "/expscore set <число>" + ChatColor.GRAY + " - установить опыт");
        player.sendMessage(ChatColor.YELLOW + "/expscore update" + ChatColor.GRAY + " - обновить scoreboard");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            String[] subCommands = {"show", "hide", "check", "add", "set", "update", "reload", "on", "off"};
            for (String sub : subCommands) {
                if (sub.startsWith(args[0].toLowerCase())) {
                    completions.add(sub);
                }
            }
        }

        return completions;
    }
}
