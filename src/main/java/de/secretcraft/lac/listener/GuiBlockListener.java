package de.secretcraft.lac.listener;

import de.secretcraft.lac.LACPlugin;
import de.secretcraft.lac.config.ItemSnapshotMatch;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

public class GuiBlockListener implements Listener {

    private final LACPlugin plugin;

    private static final Set<Integer> ANVIL_INPUT = Set.of(0, 1);
    private static final Set<Integer> GRIND_INPUT = Set.of(0, 1);
    private static final Set<Integer> SMITH_INPUT = Set.of(0, 1, 2);

    public GuiBlockListener(LACPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent e) {
        final InventoryView view = e.getView();
        final Inventory top = view.getTopInventory();
        final InventoryType type = top.getType();

        if (!isTargetGui(type)) return;

        final Player p = (e.getWhoClicked() instanceof Player) ? (Player) e.getWhoClicked() : null;
        if (p == null) return;

        if (e.isShiftClick() && e.getClickedInventory() != null && e.getClickedInventory().equals(view.getBottomInventory())) {
            ItemStack moving = e.getCurrentItem();
            if (isBlockedForGui(type, moving)) {
                deny(e, p, type);
            }
            return;
        }

        if (e.getClickedInventory() != null && e.getClickedInventory().equals(top)) {
            int raw = e.getRawSlot();
            if (isInputSlot(type, raw)) {
                ItemStack cursor = e.getCursor();
                if (isBlockedForGui(type, cursor)) {
                    deny(e, p, type);
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrag(InventoryDragEvent e) {
        final InventoryView view = e.getView();
        final Inventory top = view.getTopInventory();
        final InventoryType type = top.getType();

        if (!isTargetGui(type)) return;

        final Player p = (e.getWhoClicked() instanceof Player) ? (Player) e.getWhoClicked() : null;
        if (p == null) return;

        boolean hitsInput = e.getRawSlots().stream().anyMatch(raw -> raw < top.getSize() && isInputSlot(type, raw));
        if (!hitsInput) return;

        ItemStack dragged = e.getOldCursor();
        if (isBlockedForGui(type, dragged)) {
            e.setCancelled(true);
            if (plugin.isCloseInventoryOnBlock()) p.closeInventory();
            p.sendMessage(color(plugin.prefix() + switch (type) {
                case ANVIL -> "blocked-anvil";
                case SMITHING -> "blocked-smithing";
                case GRINDSTONE -> "blocked-grindstone";
                default -> "&cDieses Item ist hier gesperrt.";
            }));
        }
    }

    private boolean isTargetGui(InventoryType type) {
        return type == InventoryType.ANVIL || type == InventoryType.SMITHING || type == InventoryType.GRINDSTONE;
    }

    private boolean isInputSlot(InventoryType type, int rawTopSlot) {
        return switch (type) {
            case ANVIL -> ANVIL_INPUT.contains(rawTopSlot);
            case GRINDSTONE -> GRIND_INPUT.contains(rawTopSlot);
            case SMITHING -> SMITH_INPUT.contains(rawTopSlot);
            default -> false;
        };
    }

    private boolean isBlockedForGui(InventoryType type, ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return false;
        ItemSnapshotMatch match = plugin.materials().match(stack);
        if (match == null) return false;
        return switch (type) {
            case ANVIL -> match.snapshot().blocked().anvil();
            case SMITHING -> match.snapshot().blocked().smithing();
            case GRINDSTONE -> match.snapshot().blocked().grindstone();
            default -> false;
        };
    }

    private void deny(InventoryClickEvent e, Player p, InventoryType type) {
        e.setCancelled(true);
        p.updateInventory();
        if (plugin.isCloseInventoryOnBlock()) p.closeInventory();
        String key = switch (type) {
            case ANVIL -> "blocked-anvil";
            case SMITHING -> "blocked-smithing";
            case GRINDSTONE -> "blocked-grindstone";
            default -> "not-found";
        };
        p.sendMessage(color(plugin.prefix() + plugin.msg(key)));
    }

    private String color(String s) { return ChatColor.translateAlternateColorCodes('&', s); }
}
