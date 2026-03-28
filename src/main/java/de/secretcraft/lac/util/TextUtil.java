package de.secretcraft.lac.util;

import org.bukkit.ChatColor;

public class TextUtil {
    public static String color(String s){
        if (s == null) return null;
        return ChatColor.translateAlternateColorCodes('&', s);
    }
}
