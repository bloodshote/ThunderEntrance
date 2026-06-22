package ir.thunderentrance;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class ThunderCommand implements CommandExecutor {

    private final ThunderEntrance plugin;

    public ThunderCommand(ThunderEntrance plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("thunderentrance.admin")) {
            sender.sendMessage("§cYou don't have permission to use this command.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {

            case "set":
            case "add": {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /thunderentrance set <playername>");
                    return true;
                }
                String targetName = args[1];
                Player target = Bukkit.getPlayer(targetName);
                UUID uuid;
                String displayName;

                if (target != null) {
                    uuid = target.getUniqueId();
                    displayName = target.getName();
                } else {
                    // Try offline player
                    @SuppressWarnings("deprecation")
                    org.bukkit.OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(targetName);
                    if (offlinePlayer.getUniqueId() == null || !offlinePlayer.hasPlayedBefore()) {
                        sender.sendMessage("§cPlayer §e" + targetName + " §cnot found. Make sure they have joined the server before.");
                        return true;
                    }
                    uuid = offlinePlayer.getUniqueId();
                    displayName = offlinePlayer.getName() != null ? offlinePlayer.getName() : targetName;
                }

                List<UUID> vipPlayers = plugin.getVipPlayers();
                if (vipPlayers.contains(uuid)) {
                    sender.sendMessage("§e" + displayName + " §6is already a VIP player!");
                    return true;
                }

                vipPlayers.add(uuid);
                plugin.saveVipPlayers();
                sender.sendMessage("§a⚡ §e" + displayName + " §ahas been added to ThunderEntrance VIP list!");
                break;
            }

            case "remove":
            case "delete": {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /thunderentrance remove <playername>");
                    return true;
                }
                String targetName = args[1];

                @SuppressWarnings("deprecation")
                org.bukkit.OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(targetName);
                UUID uuid = offlinePlayer.getUniqueId();
                String displayName = offlinePlayer.getName() != null ? offlinePlayer.getName() : targetName;

                List<UUID> vipPlayers = plugin.getVipPlayers();
                if (!vipPlayers.contains(uuid)) {
                    sender.sendMessage("§e" + displayName + " §cis not in the VIP list.");
                    return true;
                }

                vipPlayers.remove(uuid);
                plugin.saveVipPlayers();
                sender.sendMessage("§c⚡ §e" + displayName + " §chas been removed from ThunderEntrance VIP list.");
                break;
            }

            case "list": {
                List<UUID> vipPlayers = plugin.getVipPlayers();
                if (vipPlayers.isEmpty()) {
                    sender.sendMessage("§6No VIP players in ThunderEntrance list.");
                    return true;
                }
                sender.sendMessage("§6§l⚡ ThunderEntrance VIP Players:");
                for (UUID uuid : vipPlayers) {
                    @SuppressWarnings("deprecation")
                    org.bukkit.OfflinePlayer op = Bukkit.getOfflinePlayer(uuid);
                    String name = op.getName() != null ? op.getName() : uuid.toString();
                    String status = op.isOnline() ? "§a[Online]" : "§7[Offline]";
                    sender.sendMessage("  §e" + name + " " + status);
                }
                break;
            }

            case "reload": {
                plugin.reloadConfig();
                plugin.loadVipPlayers();
                sender.sendMessage("§aThunderEntrance config reloaded!");
                break;
            }

            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6§l⚡ ThunderEntrance Commands:");
        sender.sendMessage("§e/thunderentrance set <player> §7- Add a VIP player");
        sender.sendMessage("§e/thunderentrance remove <player> §7- Remove a VIP player");
        sender.sendMessage("§e/thunderentrance list §7- List all VIP players");
        sender.sendMessage("§e/thunderentrance reload §7- Reload config");
    }
}
