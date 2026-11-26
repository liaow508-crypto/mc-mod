package com.example.lootcrates.data;
import net.minecraft.item.*;
import java.util.*;

public enum CrateTier {
    WOOD("wood_crate", "§7普通木质补给箱", 50, 0xFFAAAAAA, List.of(new ItemStack(Items.COBBLESTONE, 16), new ItemStack(Items.BREAD, 5), new ItemStack(Items.APPLE, 4), new ItemStack(Items.COAL, 8), new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.COOKED_BEEF, 4))),
    IRON("iron_crate", "§b精良铁制战利箱", 150, 0xFF55FFFF, List.of(new ItemStack(Items.IRON_INGOT, 8), new ItemStack(Items.GOLD_INGOT, 4), new ItemStack(Items.EXPERIENCE_BOTTLE, 3), new ItemStack(Items.TNT, 2), new ItemStack(Items.GOLDEN_CARROT, 6), new ItemStack(Items.DIAMOND, 1))),
    DIAMOND("diamond_crate", "§d史诗钻石秘宝箱", 400, 0xFFFF55FF, List.of(new ItemStack(Items.DIAMOND, 4), new ItemStack(Items.GOLDEN_APPLE, 2), new ItemStack(Items.EMERALD, 6), new ItemStack(Items.ENDER_PEARL, 4), new ItemStack(Items.OBSIDIAN, 8), new ItemStack(Items.NETHERITE_SCRAP, 1))),
    NETHERITE("netherite_crate", "§6传说狱髓至尊箱", 1000, 0xFFFFAA00, List.of(new ItemStack(Items.NETHERITE_INGOT, 1), new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1), new ItemStack(Items.TOTEM_OF_UNDYING, 1), new ItemStack(Items.ELYTRA, 1), new ItemStack(Items.DIAMOND, 12), new ItemStack(Items.BEACON, 1)));
    public final String id, displayName; public final int price, color; public final List<ItemStack> pool;
    CrateTier(String id, String displayName, int price, int color, List<ItemStack> pool) { this.id = id; this.displayName = displayName; this.price = price; this.color = color; this.pool = pool; }
    public ItemStack rollReward(Random r) { return pool.get(r.nextInt(pool.size())).copy(); }
}