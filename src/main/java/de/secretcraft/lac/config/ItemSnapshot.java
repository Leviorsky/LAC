package de.secretcraft.lac.config;

import org.bukkit.Material;

import java.util.List;

public class ItemSnapshot {
    public static class Blocked {
        private boolean anvil;
        private boolean smithing;
        private boolean grindstone;
        private boolean place;
        private boolean consume;
        public boolean anvil(){ return anvil; }
        public boolean smithing(){ return smithing; }
        public boolean grindstone(){ return grindstone; }
        public boolean place(){ return place; }
        public boolean consume(){ return consume; }
        public void setAnvil(boolean v){ this.anvil=v; }
        public void setSmithing(boolean v){ this.smithing=v; }
        public void setGrindstone(boolean v){ this.grindstone=v; }
        public void setPlace(boolean v){ this.place=v; }
        public void setConsume(boolean v){ this.consume=v; }
    }
    public static class Meta {
        private String addedBy;
        private String addedAt;
        public String addedBy(){ return addedBy; }
        public String addedAt(){ return addedAt; }
        public void setAddedBy(String s){ this.addedBy=s; }
        public void setAddedAt(String s){ this.addedAt=s; }
    }

    private String id;
    private Material material;
    private String name;           // colorized (&-Codes)
    private List<String> lores;    // first lore used for id
    private Blocked blocked = new Blocked();
    private Meta meta = new Meta();

    public String id(){ return id; }
    public void setId(String s){ this.id=s; }
    public Material material(){ return material; }
    public void setMaterial(Material m){ this.material=m; }
    public String name(){ return name; }
    public void setName(String s){ this.name=s; }
    public List<String> lores(){ return lores; }
    public void setLores(List<String> l){ this.lores=l; }
    public Blocked blocked(){ return blocked; }
    public Meta meta(){ return meta; }
}
