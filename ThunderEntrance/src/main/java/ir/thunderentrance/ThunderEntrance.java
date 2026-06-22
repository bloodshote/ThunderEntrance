package ir.thunderentrance;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ThunderEntrance extends JavaPlugin implements Listener {

    private List<UUID> vipPlayers = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadVipPlayers();
        getServer().getPluginManager().registerEvents(this, this);
        getCommand("thunderentrance").setExecutor(new ThunderCommand(this));
        getLogger().info("ThunderEntrance enabled! ⚡");
    }

    @Override
    public void onDisable() {
        getLogger().info("ThunderEntrance disabled.");
    }

    public void loadVipPlayers() {
        vipPlayers.clear();
        List<String> uuidStrings = getConfig().getStringList("vip-players");
        for (String uuidStr : uuidStrings) {
            try {
                vipPlayers.add(UUID.fromString(uuidStr));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Invalid UUID in config: " + uuidStr);
            }
        }
    }

    public void saveVipPlayers() {
        List<String> uuidStrings = new ArrayList<>();
        for (UUID uuid : vipPlayers) {
            uuidStrings.add(uuid.toString());
        }
        getConfig().set("vip-players", uuidStrings);
        saveConfig();
    }

    public List<UUID> getVipPlayers() {
        return vipPlayers;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Only trigger for the VIP player (you)
        boolean isVip = vipPlayers.contains(player.getUniqueId())
                || player.hasPermission("thunderentrance.vip");

        if (!isVip) return;

        int lightningCount = getConfig().getInt("lightning-count", 5);
        int lightningDelay = getConfig().getInt("lightning-delay", 3);
        float soundVolume = (float) getConfig().getDouble("sound-volume", 10.0);
        String rawMessage = getConfig().getString("announce-message",
                "&6&l⚡ &e%player% &6وارد سرور شد! &6&l⚡");

        String announceMessage = rawMessage
                .replace("%player%", player.getName())
                .replace("&", "§");

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) return;

                Location center = player.getLocation();

                // Strike lightning visible to everyone
                for (int i = 0; i < lightningCount; i++) {
                    final int index = i;
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            if (!player.isOnline()) return;

                            Location strikeLoc = getStrikeLocation(center, index, lightningCount);
                            player.getWorld().strikeLightningEffect(strikeLoc);

                            if (index == lightningCount - 1) {
                                player.getWorld().strikeLightningEffect(center);
                            }
                        }
                    }.runTaskLater(ThunderEntrance.this, (long) index * lightningDelay);
                }

                // Play thunder sound for ALL players on the server
                for (Player online : Bukkit.getOnlinePlayers()) {
                    online.playSound(online.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER,
                            soundVolume, 0.8f);
                }

                // Announce to everyone
                Bukkit.broadcastMessage(announceMessage);
            }
        }.runTaskLater(this, 10L);
    }

    private Location getStrikeLocation(Location center, int index, int total) {
        if (index == 0) return center.clone();

        double angle = (2 * Math.PI / (total - 1)) * (index - 1);
        double radius = 3.0;
        double x = center.getX() + radius * Math.cos(angle);
        double z = center.getZ() + radius * Math.sin(angle);

        return new Location(center.getWorld(), x, center.getY(), z);
    }
}
