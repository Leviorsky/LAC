package de.secretcraft.lac.listener;

import de.secretcraft.lac.LACPlugin;
import de.secretcraft.lac.config.ItemSnapshotMatch;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

public class ConsumeBlocker implements Listener {
    private final LACPlugin plugin;
    public ConsumeBlocker(LACPlugin plugin){ this.plugin = plugin; }

    @EventHandler(ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent e){
        Player p = e.getPlayer();
        if (p.hasPermission("lac.bypass.consume")) return;
        ItemStack item = e.getItem();
        ItemSnapshotMatch match = plugin.materials().match(item);
        if (match != null && match.snapshot().blocked().consume()) {
            e.setCancelled(true);
            p.sendMessage(color(plugin.prefix()+plugin.msg("blocked-consume")));
        }
    }
    private String color(String s){ return ChatColor.translateAlternateColorCodes('&', s); }
}
