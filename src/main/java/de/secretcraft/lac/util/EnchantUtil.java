package de.secretcraft.lac.util;

import org.bukkit.enchantments.Enchantment;

import java.util.HashMap;
import java.util.Map;

public class EnchantUtil {
    private static final Map<String,String> DE = new HashMap<>();
    static {
        // Kampf / Waffen
        DE.put("minecraft:sharpness", "Schärfe");
        DE.put("minecraft:smite", "Bann");
        DE.put("minecraft:bane_of_arthropods", "Nemesis der Gliederfüßer");
        DE.put("minecraft:knockback", "Rückstoß");
        DE.put("minecraft:fire_aspect", "Verbrennung");
        DE.put("minecraft:looting", "Plünderung");
        DE.put("minecraft:sweeping", "Schwungkraft"); // Sweeping Edge

        // Werkzeuge
        DE.put("minecraft:efficiency", "Effizienz");
        DE.put("minecraft:silk_touch", "Behutsamkeit");
        DE.put("minecraft:unbreaking", "Haltbarkeit");
        DE.put("minecraft:fortune", "Glück");
        DE.put("minecraft:mending", "Reparatur");

        // Rüstung allgemein
        DE.put("minecraft:protection", "Schutz");
        DE.put("minecraft:fire_protection", "Feuerschutz");
        DE.put("minecraft:feather_falling", "Federfall");
        DE.put("minecraft:blast_protection", "Explosionsschutz");
        DE.put("minecraft:projectile_protection", "Projektilschutz");
        DE.put("minecraft:thorns", "Dornen");
        DE.put("minecraft:respiration", "Atmung");
        DE.put("minecraft:depth_strider", "Wasserläufer");
        DE.put("minecraft:aqua_affinity", "Wasseraffinität");
        DE.put("minecraft:frost_walker", "Frostläufer");
        DE.put("minecraft:binding_curse", "Fluch der Bindung");
        DE.put("minecraft:vanishing_curse", "Fluch des Verschwindens");
        DE.put("minecraft:soul_speed", "Seelenläufer");
        DE.put("minecraft:swift_sneak", "Flinkschritt");

        // Bögen / Armbrüste
        DE.put("minecraft:power", "Stärke");
        DE.put("minecraft:punch", "Schlag");
        DE.put("minecraft:flame", "Flamme");
        DE.put("minecraft:infinity", "Unendlichkeit");
        DE.put("minecraft:multishot", "Mehrfachschuss");
        DE.put("minecraft:quick_charge", "Schnellladen");
        DE.put("minecraft:piercing", "Durchschuss");

        // Angel
        DE.put("minecraft:luck_of_the_sea", "Glück des Meeres");
        DE.put("minecraft:lure", "Köder");

        // Dreizack
        DE.put("minecraft:loyalty", "Treue");
        DE.put("minecraft:impaling", "Durchbohren");
        DE.put("minecraft:riptide", "Sog");
        DE.put("minecraft:channeling", "Entladung");

        // 1.21 Combat‑Updates
        DE.put("minecraft:density", "Dichte");
        DE.put("minecraft:breach", "Bresche");
        DE.put("minecraft:wind_burst", "Windstoß");
    }

    /**
     * Liefert den deutschen Anzeigenamen einer Verzauberung.
     * Fallbacks:
     *  - bei unbekannter Übersetzung: "pretty" Key (minecraft:foo_bar -> Foo Bar)
     *  - letzter Fallback: namespaceloser Key (e.getKey().getKey())
     */
    public static String germanName(Enchantment e){
        if (e == null || e.getKey() == null) return "Unbekannt";
        String full = e.getKey().toString().toLowerCase(); // z.B. minecraft:sharpness
        String hit = DE.get(full);
        if (hit != null) return hit;

        String raw = e.getKey().getKey(); // z.B. sharpness
        String pretty = prettyKey(raw);
        return (pretty!=null && !pretty.isEmpty()) ? pretty : raw;
    }

    private static String prettyKey(String key){
        if (key == null) return "";
        String[] parts = key.split("[-_]");
        StringBuilder sb = new StringBuilder();
        for (int i=0;i<parts.length;i++){
            String p = parts[i];
            if (p.isEmpty()) continue;
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length()>1) sb.append(p.substring(1));
            if (i < parts.length-1) sb.append(" ");
        }
        return sb.toString();
    }
}
