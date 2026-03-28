package de.secretcraft.lac;

import de.secretcraft.lac.cmd.LACCommand;
import de.secretcraft.lac.config.MaterialsManager;
import de.secretcraft.lac.listener.BlockPlaceBlocker;
import de.secretcraft.lac.listener.ConsumeBlocker;
import de.secretcraft.lac.listener.GuiBlockListener;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class LACPlugin extends JavaPlugin {
    private MaterialsManager materials;
    private File messagesFile;
    private String prefix;
    private boolean closeInventoryOnBlock;
    private boolean debug;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!new File(getDataFolder(), "messages.yml").exists()) saveResource("messages.yml", false);
        if (!new File(getDataFolder(), "materials.yml").exists()) saveResource("materials.yml", false);

        reloadAll();

        var cmd = new LACCommand(this);
        getCommand("lac").setExecutor(cmd);
        getCommand("lac").setTabCompleter(cmd);

        getServer().getPluginManager().registerEvents(new GuiBlockListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockPlaceBlocker(this), this);
        getServer().getPluginManager().registerEvents(new ConsumeBlocker(this), this);
    }

    public void reloadAll() {
        reloadConfig();
        FileConfiguration cfg = getConfig();
        this.prefix = cfg.getString("prefix", "&7[&6S&2C&eLAC&7] ");
        this.closeInventoryOnBlock = cfg.getBoolean("close-inventory-on-block", true);
        this.debug = cfg.getBoolean("debug", false);
        this.messagesFile = new File(getDataFolder(), cfg.getString("messages-file", "messages.yml"));
        File materialsFile = new File(getDataFolder(), cfg.getString("materials-file", "materials.yml"));
        this.materials = new MaterialsManager(this, materialsFile);
        this.materials.load();
    }

    public MaterialsManager materials() { return materials; }
    public String prefix() { return prefix; }
    public boolean isCloseInventoryOnBlock() { return closeInventoryOnBlock; }
    public boolean isDebug() { return debug; }

    public String msg(String key) { return materials.msg(key); }

    public File messagesFile() { return messagesFile; }
}
