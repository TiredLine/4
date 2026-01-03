package org.example.plug.plug.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class Spawn implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        Player player = (Player) sender;

        // Телепортируем прямо на координаты X=100, Y=64, Z=100
        player.teleport(new Location(player.getWorld(), 142, 75, 255));
        player.sendMessage("§aТелепортация на спавн!");

        return true;
    }
}
