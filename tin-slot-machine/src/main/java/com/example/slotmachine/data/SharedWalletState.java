package com.example.slotmachine.data;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

public class SharedWalletState extends PersistentState {
    private long sharedCoins = 500L;
    public long getCoins() { return sharedCoins; }
    public boolean trySpend(long amount) {
        if (amount <= 0 || sharedCoins < amount) return false;
        sharedCoins -= amount; markDirty(); return true;
    }
    public void addCoins(long amount) { sharedCoins = Math.max(0L, sharedCoins + amount); markDirty(); }
    public static SharedWalletState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(SharedWalletState::fromNbt, SharedWalletState::new, "tin_shared_wallet");
    }
    @Override public NbtCompound writeNbt(NbtCompound nbt) { nbt.putLong("sharedCoins", sharedCoins); return nbt; }
    public static SharedWalletState fromNbt(NbtCompound nbt) {
        SharedWalletState s = new SharedWalletState(); s.sharedCoins = nbt.getLong("sharedCoins"); return s;
    }
}