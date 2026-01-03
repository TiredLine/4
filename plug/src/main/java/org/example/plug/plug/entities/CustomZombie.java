package org.example.plug.plug.entities;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

public class CustomZombie {

    private final JavaPlugin plugin;

    public CustomZombie(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Создаёт кастомного зомби по типу
     * @param location - где спавнить
     * @param mobType - тип моба ("custom-zombie" или "zombie-boss")
     * @return созданный зомби
     */
    public Zombie spawnCustomZombie(Location location, String mobType) {
        // Получаем конфиг
        FileConfiguration config = plugin.getConfig();

        // Создаём обычного зомби
        Zombie zombie = (Zombie) location.getWorld().spawnEntity(location, EntityType.ZOMBIE);

        // Устанавливаем имя (с цветами)
        String name = config.getString(mobType + ".name");
        if (name != null) {
            zombie.setCustomName(ChatColor.translateAlternateColorCodes('&', name));
            zombie.setCustomNameVisible(true);
        }

        // === УСТАНАВЛИВАЕМ ХАРАКТЕРИСТИКИ ===

        // Здоровье
        double health = config.getDouble(mobType + ".health", 20.0);
        Objects.requireNonNull(zombie.getAttribute(Attribute.GENERIC_MAX_HEALTH)).setBaseValue(health);
        zombie.setHealth(health);

        // Урон
        double damage = config.getDouble(mobType + ".damage", 4.0);
        Objects.requireNonNull(zombie.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE)).setBaseValue(damage);

        // Скорость
        double speed = config.getDouble(mobType + ".speed", 0.23);
        Objects.requireNonNull(zombie.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED)).setBaseValue(speed);

        // Броня
        double armor = config.getDouble(mobType + ".armor", 0.0);
        Objects.requireNonNull(zombie.getAttribute(Attribute.GENERIC_ARMOR)).setBaseValue(armor);

        // === ДОБАВЛЯЕМ ЭФФЕКТЫ ===
        List<String> effects = config.getStringList(mobType + ".effects");
        for (String effectStr : effects) {
            addPotionEffect(zombie, effectStr);
        }

        // === ЭКИПИРУЕМ ЗОМБИ ===
        EntityEquipment equipment = zombie.getEquipment();
        if (equipment != null) {
            // Оружие в руке
            String handItem = config.getString(mobType + ".equipment.hand");
            if (handItem != null) {
                ItemStack item = createItem(handItem);
                equipment.setItemInHand(item);
                equipment.setItemInHandDropChance(0.1f);
            }

            // Броня
            setArmorPiece(equipment, config.getString(mobType + ".equipment.helmet"), "helmet");
            setArmorPiece(equipment, config.getString(mobType + ".equipment.chestplate"), "chestplate");
            setArmorPiece(equipment, config.getString(mobType + ".equipment.leggings"), "leggings");
            setArmorPiece(equipment, config.getString(mobType + ".equipment.boots"), "boots");
        }

        // Делаем взрослым зомби (не ребёнком)
        zombie.setBaby(false);

        // Делаем так, чтобы не превращался в деревенского жителя
        zombie.setVillager(false);

        // Устанавливаем, что броня не будет выпадать (по желанию)
        if (equipment != null) {
            equipment.setHelmetDropChance(0.0f);
            equipment.setChestplateDropChance(0.0f);
            equipment.setLeggingsDropChance(0.0f);
            equipment.setBootsDropChance(0.0f);
        }

        return zombie;
    }

    /**
     * Добавляет эффект зомби
     */
    private void addPotionEffect(Zombie zombie, String effectStr) {
        try {
            // Формат: "EFFECT:LEVEL:DURATION"
            String[] parts = effectStr.split(":");
            if (parts.length != 3) return;

            PotionEffectType effectType = PotionEffectType.getByName(parts[0]);
            if (effectType == null) return;

            int amplifier = Integer.parseInt(parts[1]); // Уровень (0 = I, 1 = II, и т.д.)
            int duration = Integer.parseInt(parts[2]);  // Длительность в тиках

            zombie.addPotionEffect(new PotionEffect(effectType, duration, amplifier));

        } catch (Exception e) {
            plugin.getLogger().warning("Ошибка при добавлении эффекта: " + effectStr);
        }
    }

    /**
     * Создаёт предмет из строки
     */
    private ItemStack createItem(String materialName) {
        try {
            Material material = Material.valueOf(materialName);
            return new ItemStack(material);
        } catch (Exception e) {
            plugin.getLogger().warning("Неизвестный материал: " + materialName);
            return new ItemStack(Material.AIR);
        }
    }

    /**
     * Устанавливает часть брони
     */
    private void setArmorPiece(EntityEquipment equipment, String materialName, String slot) {
        if (materialName == null) return;

        ItemStack armorPiece = createItem(materialName);
        switch (slot) {
            case "helmet":
                equipment.setHelmet(armorPiece);
                break;
            case "chestplate":
                equipment.setChestplate(armorPiece);
                break;
            case "leggings":
                equipment.setLeggings(armorPiece);
                break;
            case "boots":
                equipment.setBoots(armorPiece);
                break;
        }
    }

    /**
     * Получает дроп для кастомного моба
     */
    public List<ItemStack> getCustomDrops(String mobType) {
        List<ItemStack> drops = new ArrayList<>();
        FileConfiguration config = plugin.getConfig();

        List<String> dropStrings = config.getStringList(mobType + ".drops");

        for (String dropStr : dropStrings) {
            try {
                // Форматы:
                // "MATERIAL:CHANCE" - 1 предмет, шанс
                // "MATERIAL:AMOUNT:CHANCE" - несколько предметов, шанс

                String[] parts = dropStr.split(":");
                if (parts.length < 2) continue;

                Material material = Material.valueOf(parts[0]);
                int amount = 1;
                float chance;

                if (parts.length == 2) {
                    chance = Float.parseFloat(parts[1]);
                } else {
                    amount = Integer.parseInt(parts[1]);
                    chance = Float.parseFloat(parts[2]);
                }

                // Проверяем шанс выпадения
                if (Math.random() <= chance) {
                    ItemStack item = new ItemStack(material, amount);
                    drops.add(item);
                }

            } catch (Exception e) {
                plugin.getLogger().warning("Ошибка в дропе: " + dropStr);
            }
        }

        return drops;
    }

    /**
     * Получает опыт за убийство кастомного моба
     */
    public int getCustomExperience(String mobType) {
        return plugin.getConfig().getInt(mobType + ".experience", 10);
    }

    /**
     * Проверяет, является ли зомби кастомным по имени
     */
    public boolean isCustomZombie(org.bukkit.entity.Entity entity) {
        if (!(entity instanceof Zombie)) return false;
        if (!entity.isCustomNameVisible()) return false;

        String customName = entity.getCustomName();
        if (customName == null) return false;

        // Проверяем имена из конфига
        FileConfiguration config = plugin.getConfig();

        String zombieName = config.getString("custom-zombie.name");
        String bossName = config.getString("zombie-boss.name");

        if (zombieName != null) {
            String strippedZombieName = ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', zombieName));
            String strippedEntityName = ChatColor.stripColor(customName);
            if (strippedEntityName.contains(strippedZombieName)) return true;
        }

        if (bossName != null) {
            String strippedBossName = ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', bossName));
            String strippedEntityName = ChatColor.stripColor(customName);
            if (strippedEntityName.contains(strippedBossName)) return true;
        }

        return false;
    }

    /**
     * Получает тип кастомного зомби по имени
     */
    public String getZombieType(org.bukkit.entity.Entity entity) {
        if (!isCustomZombie(entity)) return null;

        String customName = entity.getCustomName();
        FileConfiguration config = plugin.getConfig();

        String zombieName = config.getString("custom-zombie.name");
        String bossName = config.getString("zombie-boss.name");

        if (zombieName != null && customName.contains(ChatColor.translateAlternateColorCodes('&', zombieName))) {
            return "custom-zombie";
        }

        if (bossName != null && customName.contains(ChatColor.translateAlternateColorCodes('&', bossName))) {
            return "zombie-boss";
        }

        return null;
    }
}
