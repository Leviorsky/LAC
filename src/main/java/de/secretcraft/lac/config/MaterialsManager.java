package de.secretcraft.lac.config;

import de.secretcraft.lac.LACPlugin;
import de.secretcraft.lac.util.TextUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.*;

public class MaterialsManager {
    public enum Scope { TYPE, NAME, LORE, BOTH }
    public enum Target { GUI, PLACE, CONSUME }

    private final LACPlugin plugin;
    private final File file;
    private final Map<String, ItemSnapshot> snapshots = new LinkedHashMap<>();
    private final Map<String, Object> messages = new HashMap<>();

    public MaterialsManager(LACPlugin plugin, File file){
        this.plugin = plugin;
        this.file = file;
    }

    public void load(){
        snapshots.clear();
        if (!file.exists()) {
            save(); return;
        }
        YamlConfiguration y = YamlConfiguration.loadConfiguration(file);
        int schema = y.getInt("schema", 2);
        if (schema != 2) { y.set("schema", 2); }
        var list = y.getMapList("items");
        for (var raw : list) {
            try {
                ItemSnapshot s = new ItemSnapshot();
                s.setId(String.valueOf(raw.get("id")));
                s.setMaterial(Material.valueOf(String.valueOf(raw.get("material"))));
                Object n = raw.get("name");
                s.setName(n==null?null:String.valueOf(n));
                Object lr = raw.get("lores");
                if (lr instanceof List<?>) {
                    List<String> lores = new ArrayList<>();
                    for (Object o : (List<?>) lr) lores.add(String.valueOf(o));
                    s.setLores(lores);
                }
                Map<String,Object> blocked = (Map<String,Object>) raw.get("blocked");
                if (blocked != null) {
                    s.blocked().setAnvil(Boolean.TRUE.equals(blocked.get("anvil")) || "true".equalsIgnoreCase(String.valueOf(blocked.get("anvil"))));
                    s.blocked().setSmithing(Boolean.TRUE.equals(blocked.get("smithing")) || "true".equalsIgnoreCase(String.valueOf(blocked.get("smithing"))));
                    s.blocked().setGrindstone(Boolean.TRUE.equals(blocked.get("grindstone")) || "true".equalsIgnoreCase(String.valueOf(blocked.get("grindstone"))));
                    s.blocked().setPlace(Boolean.TRUE.equals(blocked.get("place")) || "true".equalsIgnoreCase(String.valueOf(blocked.get("place"))));
                    s.blocked().setConsume(Boolean.TRUE.equals(blocked.get("consume")) || "true".equalsIgnoreCase(String.valueOf(blocked.get("consume"))));
                }
                Map<String,Object> meta = (Map<String,Object>) raw.get("meta");
                if (meta != null) {
                    s.meta().setAddedBy(String.valueOf(meta.get("addedBy")));
                    s.meta().setAddedAt(String.valueOf(meta.get("addedAt")));
                }
                snapshots.put(s.id(), s);
            } catch (Exception ignore){}
        }
        // Messages.yml
        try {
            var ymsg = YamlConfiguration.loadConfiguration(plugin.messagesFile());
            for (String k : ymsg.getKeys(false)) messages.put(k, ymsg.get(k));
        } catch (Exception ignored){}
    }

    public void save(){
        YamlConfiguration y = new YamlConfiguration();
        y.set("schema", 2);
        List<Map<String,Object>> list = new ArrayList<>();
        for (ItemSnapshot s : snapshots.values()){
            Map<String,Object> m = new LinkedHashMap<>();
            m.put("id", s.id());
            m.put("material", s.material().name());
            if (s.name()!=null) m.put("name", s.name());
            if (s.lores()!=null) m.put("lores", s.lores());
            Map<String,Object> b = new LinkedHashMap<>();
            b.put("anvil", s.blocked().anvil());
            b.put("smithing", s.blocked().smithing());
            b.put("grindstone", s.blocked().grindstone());
            b.put("place", s.blocked().place());
            b.put("consume", s.blocked().consume());
            m.put("blocked", b);
            Map<String,Object> meta = new LinkedHashMap<>();
            meta.put("addedBy", s.meta().addedBy());
            meta.put("addedAt", s.meta().addedAt());
            m.put("meta", meta);
            list.add(m);
        }
        y.set("items", list);
        try { y.save(file);} catch (IOException e){ e.printStackTrace(); }
    }

    public String buildId(Material mat, String name, String firstLore){
        String n = name==null?"":name;
        String l = firstLore==null?"":firstLore;
        return mat.name()+"|"+n+"|"+l;
    }

    public ItemSnapshotMatch match(ItemStack stack){
        if (stack==null || stack.getType().isAir()) return null;
        ItemMeta meta = stack.getItemMeta();
        String name = (meta!=null && meta.hasDisplayName()) ? TextUtil.color(meta.getDisplayName()) : null;
        String lore0 = null;
        if (meta!=null && meta.hasLore() && !meta.getLore().isEmpty()) lore0 = TextUtil.color(meta.getLore().get(0));
        String id = buildId(stack.getType(), name, lore0);
        ItemSnapshot s = snapshots.get(id);
        if (s != null) return new ItemSnapshotMatch(s);

        // Wildcards: fehlender Name/Lore im Snapshot matcht beliebige Werte
        for (ItemSnapshot snap : snapshots.values()){
            if (snap.material() != stack.getType()) continue;
            boolean nameOk = (snap.name() == null) || snap.name().equals(name);
            boolean loreOk = (snap.lores() == null || snap.lores().isEmpty()) || snap.lores().get(0).equals(lore0);
            if (nameOk && loreOk) return new ItemSnapshotMatch(snap);
        }
        return null;
    }

    public int addFromHand(Player p, ItemStack hand, Scope scope, Target target){
        if (hand==null || hand.getType().isAir()) return 0;
        ItemMeta meta = hand.getItemMeta();
        String name = (meta!=null && meta.hasDisplayName()) ? TextUtil.color(meta.getDisplayName()) : null;
        String lore0 = null;
        if (meta!=null && meta.hasLore() && !meta.getLore().isEmpty()) lore0 = TextUtil.color(meta.getLore().get(0));

        // Scope-Anpassungen
        if (scope == Scope.TYPE) {{ name = null; lore0 = null; }}
        else if (scope == Scope.NAME) {{ lore0 = null; }}
        else if (scope == Scope.LORE) {{ name = null; }}

        String id = buildId(hand.getType(), name, lore0);
        ItemSnapshot s = snapshots.get(id);
        if (s == null) {{
            s = new ItemSnapshot();
            s.setId(id);
            s.setMaterial(hand.getType());
            s.setName(name);
            if (lore0 != null) s.setLores(java.util.List.of(lore0));
            s.meta().setAddedBy(p.getName());
            s.meta().setAddedAt(Instant.now().toString());
            snapshots.put(id, s);
        }}
        // Immer GUI-Flags setzen (Anvil/Smithing/Grindstone), zusätzlich je nach Target place/consume
        s.blocked().setAnvil(true);
        s.blocked().setSmithing(true);
        s.blocked().setGrindstone(true);
        if (target == Target.PLACE) {
            s.blocked().setPlace(true);
        } else if (target == Target.CONSUME) {
            s.blocked().setConsume(true);
        }
        return 1;
    }

    public int removeForHand(ItemStack hand, Scope scopeOrNull){
        if (hand==null || hand.getType().isAir()) return 0;
        ItemMeta meta = hand.getItemMeta();
        String name = (meta!=null && meta.hasDisplayName()) ? TextUtil.color(meta.getDisplayName()) : null;
        String lore0 = null;
        if (meta!=null && meta.hasLore() && !meta.getLore().isEmpty()) lore0 = TextUtil.color(meta.getLore().get(0));

        // Versuche genaue, dann NAME/LORE, dann TYPE
        String idExact = buildId(hand.getType(), name, lore0);
        if (snapshots.remove(idExact) != null) return 1;
        String idName = buildId(hand.getType(), name, null);
        if (snapshots.remove(idName) != null) return 1;
        String idLore = buildId(hand.getType(), null, lore0);
        if (snapshots.remove(idLore) != null) return 1;
        String idType = buildId(hand.getType(), null, null);
        if (snapshots.remove(idType) != null) return 1;
        return 0;
    }

    public java.util.Collection<ItemSnapshot> all(){
        return java.util.Collections.unmodifiableCollection(snapshots.values());
    }

    public String msg(String key){
        Object v = messages.get(key);
        return v==null?key:String.valueOf(v);
    }

    public java.util.List<String> msgList(String key){
        Object v = messages.get(key);
        if (v instanceof java.util.List<?> list){
            java.util.List<String> out = new java.util.ArrayList<>();
            for (Object o : list) out.add(String.valueOf(o));
            return java.util.Collections.unmodifiableList(out);
        }
        return java.util.List.of();
    }
}
