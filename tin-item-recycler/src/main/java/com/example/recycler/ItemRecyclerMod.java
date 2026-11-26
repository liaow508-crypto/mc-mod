package com.example.recycler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.PersistentState;
import java.util.*;

public class ItemRecyclerMod implements ModInitializer {
    public static final String MOD_ID = "tin-item-recycler";
    public static final Identifier SYNC_POINTS_ID = new Identifier(MOD_ID, "sync_points");
    private static final Map<Item, Integer> ITEM_VALUES = new HashMap<>();
    static {
        ITEM_VALUES.put(Items.COBBLESTONE, 1); ITEM_VALUES.put(Items.DIRT, 1); ITEM_VALUES.put(Items.OAK_LOG, 3);
        ITEM_VALUES.put(Items.COAL, 4); ITEM_VALUES.put(Items.BREAD, 5); ITEM_VALUES.put(Items.COOKED_BEEF, 6);
        ITEM_VALUES.put(Items.IRON_INGOT, 15); ITEM_VALUES.put(Items.GOLD_INGOT, 25); ITEM_VALUES.put(Items.EMERALD, 40);
        ITEM_VALUES.put(Items.DIAMOND, 100); ITEM_VALUES.put(Items.NETHERITE_INGOT, 350);
    }
    public static int getStackValue(ItemStack s) { return s.isEmpty() ? 0 : ITEM_VALUES.getOrDefault(s.getItem(), 1) * s.getCount(); }
    @Override public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTicks() % 20 == 0) syncToAll(s); });
        ServerPlayConnectionEvents.JOIN.register((h, snd, s) -> syncToAll(s));
    }
    public static void syncToAll(MinecraftServer s) {
        long pts = SharedWalletState.get(s).getCoins();
        for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) { PacketByteBuf b = PacketByteBufs.create(); b.writeLong(pts); ServerPlayNetworking.send(p, SYNC_POINTS_ID, b); }
    }
    public static class SharedWalletState extends PersistentState {
        private long sharedCoins = 500L; public long getCoins() { return sharedCoins; }
        public void addCoins(long amt) { sharedCoins = Math.max(0L, sharedCoins + amt); markDirty(); }
        public static SharedWalletState get(MinecraftServer s) { return s.getOverworld().getPersistentStateManager().getOrCreate(SharedWalletState::fromNbt, SharedWalletState::new, "tin_shared_wallet"); }
        @Override public NbtCompound writeNbt(NbtCompound n) { n.putLong("sharedCoins", sharedCoins); return n; }
        public static SharedWalletState fromNbt(NbtCompound n) { SharedWalletState s = new SharedWalletState(); s.sharedCoins = n.getLong("sharedCoins"); return s; }
    }
}