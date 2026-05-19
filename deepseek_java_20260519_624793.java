package me.you.monsteroptimizer;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class MonsterCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("monster.admin")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission.");
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "/monster reload|status|emergency <10|12|15|18|off>");
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "reload":
                MonsterOptimizer.getInstance().getConfigManager().load();
                MonsterOptimizer.getInstance().getEmergencyHandler().adjustViewDistanceForPlayerCount();
                sender.sendMessage(ChatColor.GREEN + "Configuration reloaded.");
                break;
            case "status":
                showStatus(sender);
                break;
            case "emergency":
                if (args.length < 2) {
                    sender.sendMessage("Usage: /monster emergency <10|12|15|18|off>");
                    return true;
                }
                String param = args[1];
                if (param.equalsIgnoreCase("off")) {
                    MonsterOptimizer.getInstance().getEmergencyHandler().setManualStage(-1);
                    sender.sendMessage("Manual emergency disabled.");
                } else try {
                    int stage = Integer.parseInt(param);
                    if (stage == 10 || stage == 12 || stage == 15 || stage == 18) {
                        MonsterOptimizer.getInstance().getEmergencyHandler().setManualStage(stage);
                        sender.sendMessage("Manual emergency stage set to " + stage);
                    } else {
                        sender.sendMessage("Invalid stage. Use 10,12,15,18 or off.");
                    }
                } catch (NumberFormatException e) {
                    sender.sendMessage("Invalid stage. Use 10,12,15,18 or off.");
                }
                break;
            default:
                sender.sendMessage("Unknown command. Use reload/status/emergency.");
        }
        return true;
    }

    private void showStatus(CommandSender sender) {
        MonsterOptimizer inst = MonsterOptimizer.getInstance();
        String stage = inst.getEmergencyHandler().getCurrentStage() == -1 ? "Normal" : String.valueOf(inst.getEmergencyHandler().getCurrentStage());
        sender.sendMessage(ChatColor.GOLD + "--- Server Status ---");
        sender.sendMessage("TPS: " + String.format("%.2f", inst.getTpsMonitor().getTPS()));
        sender.sendMessage("Players: " + org.bukkit.Bukkit.getOnlinePlayers().size());
        sender.sendMessage("View Distance: " + inst.getEmergencyHandler().getCurrentViewDistance());
        sender.sendMessage("Emergency Stage: " + stage);
    }
}