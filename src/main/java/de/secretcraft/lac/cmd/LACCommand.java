package de.secretcraft.lac.cmd;

import de.secretcraft.lac.LACPlugin;
import de.secretcraft.lac.config.ItemSnapshot;
import de.secretcraft.lac.config.ItemSnapshotMatch;
import de.secretcraft.lac.config.MaterialsManager;
import de.secretcraft.lac.util.EnchantUtil;
import de.secretcraft.lac.util.TextUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LACCommand implements CommandExecutor, TabCompleter {
    private final LACPlugin plugin;
    public LACCommand(LACPlugin plugin){ this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "/lac <add|remove|check|list|reload|enchants|itemflags|help>");
            return true;
        }
        String sub = args[0].toLowerCase();
        switch (sub) {
            case "reload" -> {
                if (!sender.hasPermission("lac.admin")) { sender.sendMessage(color(plugin.prefix()+plugin.msg("no-perm"))); return true; }
                plugin.reloadAll();
                sender.sendMessage(color(plugin.prefix()+plugin.msg("reloaded")));
            }
            case "help" -> {
                if (!sender.hasPermission("lac.help")) { sender.sendMessage(color(plugin.prefix()+plugin.msg("no-perm"))); return true; }
                sender.sendMessage(color(plugin.prefix()+plugin.msg("help-header")));
                List<String> lines = plugin.materials().msgList("help-lines");
                if (lines != null) for (String s : lines) sender.sendMessage(color(s));
            }
            case "list" -> {
                if (!sender.hasPermission("lac.admin")) { sender.sendMessage(color(plugin.prefix()+plugin.msg("no-perm"))); return true; }
                sender.sendMessage(color(plugin.prefix()+ChatColor.YELLOW+"Einträge: "+plugin.materials().all().size()));
                for (ItemSnapshot s : plugin.materials().all()) {
                    String disp = (s.name()!=null?s.name():"<kein Name>") + " / " + ((s.lores()!=null && !s.lores().isEmpty())?s.lores().get(0):"<keine Lore>");
                    sender.sendMessage(color("&7- &f"+s.material().name()+" &8["+disp+"] &7→ GUI:"+s.blocked().anvil()+"/"+s.blocked().smithing()+"/"+s.blocked().grindstone()+", place:"+s.blocked().place()+", consume:"+s.blocked().consume()));
                }
            }
            case "add" -> {
                if (!(sender instanceof Player)) { sender.sendMessage(color(plugin.prefix()+plugin.msg("only-player"))); return true; }
                if (!sender.hasPermission("lac.admin")) { sender.sendMessage(color(plugin.prefix()+plugin.msg("no-perm"))); return true; }
                Player p = (Player) sender;
                ItemStack hand = p.getInventory().getItemInMainHand();
                if (hand.getType() == Material.AIR) { p.sendMessage(color(plugin.prefix()+plugin.msg("no-item-in-hand"))); return true; }

                if (args.length >= 2 && (args[1].equalsIgnoreCase("place") || args[1].equalsIgnoreCase("consume"))) {
                    MaterialsManager.Scope scope = args.length >= 3 ? parseScope(args[2]) : MaterialsManager.Scope.BOTH;
                    if (scope == null) { p.sendMessage(ChatColor.RED+"Ungültiger Scope. Nutze: name | lore | both | type"); return true; }
                    MaterialsManager.Target target = args[1].equalsIgnoreCase("place") ? MaterialsManager.Target.PLACE : MaterialsManager.Target.CONSUME;
                    int added = plugin.materials().addFromHand(p, hand, scope, target);
                    plugin.materials().save();
                    p.sendMessage(color(plugin.prefix()+ (target==MaterialsManager.Target.PLACE?plugin.msg("added-place"):plugin.msg("added-consume"))));
                    return true;
                }

                MaterialsManager.Scope scope = args.length >= 2 ? parseScope(args[1]) : MaterialsManager.Scope.BOTH;
                if (scope == null) { sender.sendMessage(ChatColor.RED+"Ungültiger Scope. Nutze: name | lore | both | type"); return true; }
                int added = plugin.materials().addFromHand((Player) sender, hand, scope, MaterialsManager.Target.GUI);
                plugin.materials().save();
                ((Player)sender).sendMessage(color(plugin.prefix()+plugin.msg("added-gui")));
            }
            case "remove" -> {
                if (!(sender instanceof Player)) { sender.sendMessage(color(plugin.prefix()+plugin.msg("only-player"))); return true; }
                if (!sender.hasPermission("lac.admin")) { sender.sendMessage(color(plugin.prefix()+plugin.msg("no-perm"))); return true; }
                Player p = (Player) sender;
                ItemStack hand = p.getInventory().getItemInMainHand();
                if (hand.getType() == Material.AIR) { p.sendMessage(color(plugin.prefix()+plugin.msg("no-item-in-hand"))); return true; }
                int removed = plugin.materials().removeForHand(hand, null);
                plugin.materials().save();
                if (removed>0) p.sendMessage(color(plugin.prefix()+plugin.msg("removed"))); else p.sendMessage(color(plugin.prefix()+plugin.msg("not-found")));
            }
            case "check" -> {
                if (!(sender instanceof Player)) { sender.sendMessage(color(plugin.prefix()+plugin.msg("only-player"))); return true; }
                if (!sender.hasPermission("lac.check")) { sender.sendMessage(color(plugin.prefix()+plugin.msg("no-perm"))); return true; }
                Player p = (Player) sender;
                ItemStack hand = p.getInventory().getItemInMainHand();
                if (hand.getType() == Material.AIR) { p.sendMessage(color(plugin.prefix()+plugin.msg("no-item-in-hand"))); return true; }
                ItemSnapshotMatch m = plugin.materials().match(hand);
                if (m == null) { p.sendMessage(color(plugin.prefix()+plugin.msg("not-found"))); return true; }
                ItemSnapshot s = m.snapshot();
                String display = "";
                ItemMeta meta = hand.getItemMeta();
                if (meta != null && meta.hasDisplayName()) display = TextUtil.color(meta.getDisplayName());
                p.sendMessage(color(plugin.prefix()+plugin.msg("check-header")
                        .replace("{material}", hand.getType().name()).replace("{display}", display)));
                p.sendMessage(color(plugin.msg("check-gui")
                        .replace("{anvil}", String.valueOf(s.blocked().anvil()))
                        .replace("{smithing}", String.valueOf(s.blocked().smithing()))
                        .replace("{grind}", String.valueOf(s.blocked().grindstone()))));
                p.sendMessage(color(plugin.msg("check-place")
                        .replace("{place}", String.valueOf(s.blocked().place()))
                        .replace("{consume}", String.valueOf(s.blocked().consume()))));
                p.sendMessage(color(plugin.msg("check-added")
                        .replace("{by}", String.valueOf(s.meta().addedBy()))
                        .replace("{at}", String.valueOf(s.meta().addedAt()))));
                p.sendMessage(color(plugin.msg("check-summary")
                        .replace("{anvil}", String.valueOf(s.blocked().anvil()))
                        .replace("{smithing}", String.valueOf(s.blocked().smithing()))
                        .replace("{grind}", String.valueOf(s.blocked().grindstone()))
                        .replace("{place}", String.valueOf(s.blocked().place()))
                        .replace("{consume}", String.valueOf(s.blocked().consume()))));

            }
            case "enchants" -> {
                if (!(sender instanceof Player)) { sender.sendMessage(color(plugin.prefix()+plugin.msg("only-player"))); return true; }
                if (!sender.hasPermission("lac.enchants")) { sender.sendMessage(color(plugin.prefix()+plugin.msg("no-perm"))); return true; }
                Player p = (Player) sender;
                ItemStack hand = p.getInventory().getItemInMainHand();
                if (hand.getType() == Material.AIR) { p.sendMessage(color(plugin.prefix()+plugin.msg("no-item-in-hand"))); return true; }
                var ench = hand.getEnchantments();
                p.sendMessage(color(plugin.prefix()+plugin.msg("enchants-header")));
                if (ench.isEmpty()) { p.sendMessage(color("&7- &8Keine")); return true; }
                ench.forEach((k,v)-> p.sendMessage(color(plugin.msg("enchants-line")
                        .replace("{de}", EnchantUtil.germanName(k)).replace("{lvl}", String.valueOf(v)))));
            }
            case "itemflags" -> {
                if (!(sender instanceof Player)) { sender.sendMessage(color(plugin.prefix()+plugin.msg("only-player"))); return true; }
                if (!sender.hasPermission("lac.itemflags")) { sender.sendMessage(color(plugin.prefix()+plugin.msg("no-perm"))); return true; }
                Player p = (Player) sender;
                ItemStack hand = p.getInventory().getItemInMainHand();
                if (hand.getType() == Material.AIR) { p.sendMessage(color(plugin.prefix()+plugin.msg("no-item-in-hand"))); return true; }
                ItemMeta meta = hand.getItemMeta();
                p.sendMessage(color(plugin.prefix()+plugin.msg("itemflags-header")));
                if (meta == null || meta.getItemFlags().isEmpty()) { p.sendMessage(color("&7- &8Keine")); return true; }
                for (ItemFlag f : meta.getItemFlags()) p.sendMessage(color(plugin.msg("itemflags-line").replace("{flag}", f.name())));
            }
            default -> sender.sendMessage(ChatColor.YELLOW + "/lac <add|remove|check|list|reload|enchants|itemflags|help>");
        }
        return true;
    }

    private MaterialsManager.Scope parseScope(String arg){
        return switch (arg.toLowerCase()) {
            case "type" -> MaterialsManager.Scope.TYPE;
            case "name" -> MaterialsManager.Scope.NAME;
            case "lore" -> MaterialsManager.Scope.LORE;
            case "both" -> MaterialsManager.Scope.BOTH;
            default -> null;
        };
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) return Arrays.asList("add","remove","check","list","reload","enchants","itemflags","help");
        if (args.length == 2 && args[0].equalsIgnoreCase("add"))
            return Arrays.asList("name","lore","both","type","place","consume");
        if (args.length == 3 && args[0].equalsIgnoreCase("add") && (args[1].equalsIgnoreCase("place") || args[1].equalsIgnoreCase("consume")))
            return Arrays.asList("name","lore","both","type");
        return List.of();
    }

    private String color(String s){ return ChatColor.translateAlternateColorCodes('&', s); }
}
