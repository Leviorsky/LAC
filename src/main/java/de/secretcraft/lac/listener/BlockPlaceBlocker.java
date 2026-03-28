package de.secretcraft.lac.listener;

import de.secretcraft.lac.LACPlugin;
import de.secretcraft.lac.config.ItemSnapshotMatch;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

public class BlockPlaceBlocker implements Listener {
    private final LACPlugin plugin;
    public BlockPlaceBlocker(LACPlugin plugin){ this.plugin = plugin; }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e){
        Player p = e.getPlayer();
        if (p.hasPermission("lac.bypass.place")) return;
        ItemStack hand = e.getItemInHand();
        ItemSnapshotMatch match = plugin.materials().match(hand);
        if (match != null && match.snapshot().blocked().place()) {
            e.setCancelled(true);
            p.sendMessage(color(plugin.prefix()+plugin.msg("blocked-place")));
        }
    }
    private String color(String s){ return ChatColor.translateAlternateColorCodes('&', s); }
}
