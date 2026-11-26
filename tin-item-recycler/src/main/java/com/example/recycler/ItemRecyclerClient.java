package com.example.recycler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
public class ItemRecyclerClient implements ClientModInitializer {
    public static long sharedPoints = 500L;
    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ItemRecyclerMod.SYNC_POINTS_ID, (c, h, b, s) -> { long pts = b.readLong(); c.execute(() -> sharedPoints = pts); });
    }
}