package org.example.plug.plug.listeners;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.example.plug.plug.entities.CustomZombie;
import org.example.plug.plug.managers.PlayerScoreboardManager; // ИМПОРТИРУЕМ ВАШ КЛАСС

public class ZombieListener implements Listener {

    private final CustomZombie customZombie;
    private final PlayerScoreboardManager scoreboardManager; // ИСПОЛЬЗУЕМ ВАШ КЛАСС

    public ZombieListener(CustomZombie customZombie, PlayerScoreboardManager scoreboardManager) {
        this.customZombie = customZombie;
        this.scoreboardManager = scoreboardManager;
    }

    @EventHandler
    public void onZombieDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        if (customZombie.isCustomZombie(event.getEntity())) {
            String zombieType = customZombie.getZombieType(event.getEntity());
            if (zombieType == null) return;

            // Убираем стандартный дроп и опыт
            event.getDrops().clear();
            event.setDroppedExp(0);

            // Получаем опыт из конфига
            int customExp = customZombie.getCustomExperience(zombieType);

            // === ВАЖНО: Добавляем опыт в scoreboard ===
            scoreboardManager.addExperience(killer, customExp); // Теперь этот метод существует

            // Выдаём кастомный дроп
            for (org.bukkit.inventory.ItemStack item : customZombie.getCustomDrops(zombieType)) {
                event.getEntity().getWorld().dropItemNaturally(event.getEntity().getLocation(), item);
            }

            // Сообщение
            String mobName = event.getEntity().getCustomName();
            killer.sendMessage(ChatColor.GOLD + "⚔ " + ChatColor.YELLOW +
                    "Вы получили " + ChatColor.GREEN + customExp +
                    ChatColor.YELLOW + " опыта за убийство " +
                    ChatColor.RED + mobName);

            // Обновляем scoreboard
            scoreboardManager.createOrUpdateScoreboard(killer); // Теперь этот метод существует
        }
    }
}