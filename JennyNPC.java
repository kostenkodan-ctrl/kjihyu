package me.jennynpc;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Set;

public final class JennyNPC extends JavaPlugin {
    private static final Set<String> CHARACTERS =
            Set.of("jenny", "allie", "bee", "bia", "ellie", "slime");
    private NamespacedKey npcKey;

    @Override
    public void onEnable() {
        npcKey = new NamespacedKey(this, "character");
        getLogger().info("JennyNPC enabled. Commands: /jenny, /allie, /bee, /bia, /ellie, /slime");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String character = command.getName().toLowerCase(Locale.ROOT);
        if (!CHARACTERS.contains(character)) return false;

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Эту команду может использовать только игрок.");
            return true;
        }
        if (!player.hasPermission("jennynpc.use")) {
            player.sendMessage(ChatColor.RED + "У тебя нет прав: jennynpc.use");
            return true;
        }

        Entity existing = findNpc(player.getWorld(), character);
        if (existing != null) {
            existing.remove();
            player.sendMessage(ChatColor.YELLOW + "NPC " + title(character) + " убран.");
            return true;
        }

        EntityType type = character.equals("slime") ? EntityType.SLIME : EntityType.VILLAGER;
        Entity entity = player.getWorld().spawnEntity(player.getLocation(), type);
        entity.getPersistentDataContainer().set(npcKey, PersistentDataType.STRING, character);
        entity.setPersistent(true);
        entity.setCustomName(ChatColor.GREEN + title(character));
        entity.setCustomNameVisible(true);
        entity.setInvulnerable(true);
        entity.setSilent(true);
        entity.setGravity(false);
        entity.setGlowing(false);

        if (entity instanceof LivingEntity living) {
            living.setAI(false);
            living.setCollidable(false);
            living.setCanPickupItems(false);
        }
        if (entity instanceof Villager villager) {
            villager.setProfession(Villager.Profession.NONE);
            villager.setVillagerLevel(1);
            villager.setAdult();
        }
        if (entity instanceof org.bukkit.entity.Slime slime) {
            slime.setSize(2);
        }

        player.sendMessage(ChatColor.GREEN + "NPC " + title(character) + " создан.");
        return true;
    }

    private Entity findNpc(World world, String character) {
        for (Entity entity : world.getEntities()) {
            String value = entity.getPersistentDataContainer()
                    .get(npcKey, PersistentDataType.STRING);
            if (character.equals(value)) return entity;
        }
        return null;
    }

    private String title(String value) {
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }
}
