package org.example.plug.plug.commands;


import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.example.plug.plug.entities.CustomZombie;

import java.util.ArrayList;
import java.util.List;

public class SpawnCustomZombieCommand implements CommandExecutor, TabCompleter {

    private final CustomZombie customZombie;

    public SpawnCustomZombieCommand(CustomZombie customZombie) {
        this.customZombie = customZombie;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Только игроки могут использовать эту команду!");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "=== Спавн кастомных зомби ===");
            player.sendMessage(ChatColor.GREEN + "/spawnzombie normal" + ChatColor.GRAY + " - обычный кастомный зомби");
            player.sendMessage(ChatColor.GREEN + "/spawnzombie boss" + ChatColor.GRAY + " - зомби-босс");
            player.sendMessage(ChatColor.GRAY + "Зомби появится на 2 блока перед вами");
            return true;
        }

        String zombieType;
        String displayName;

        if (args[0].equalsIgnoreCase("normal")) {
            zombieType = "custom-zombie";
            displayName = "Обычный кастомный зомби";
        } else if (args[0].equalsIgnoreCase("boss")) {
            zombieType = "zombie-boss";
            displayName = "Зомби-босс";
        } else {
            player.sendMessage(ChatColor.RED + "Используйте: /spawnzombie [normal|boss]");
            return true;
        }

        // Спавним зомби на 2 блока перед игроком
        Location spawnLocation = player.getLocation().add(
                player.getLocation().getDirection().multiply(2)
        );

        // Создаём кастомного зомби
        Zombie zombie = customZombie.spawnCustomZombie(spawnLocation, zombieType);

        // Сообщение игроку
        player.sendMessage(ChatColor.GREEN + "✓ " + displayName + " создан!");
        player.sendMessage(ChatColor.GRAY + "Опыт за убийство: " +
                ChatColor.YELLOW + customZombie.getCustomExperience(zombieType));

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            if ("normal".startsWith(args[0].toLowerCase())) completions.add("normal");
            if ("boss".startsWith(args[0].toLowerCase())) completions.add("boss");
        }

        return completions;
    }
}
