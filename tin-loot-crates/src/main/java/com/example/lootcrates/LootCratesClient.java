package com.example.lootcrates;
import com.example.lootcrates.client.*;
import com.example.lootcrates.data.CrateTier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class LootCratesClient implements ClientModInitializer {
    public static long sharedCoins = 500;
    @Override public void onInitializeClient() {
        KeyBinding k = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.tin-loot-crates.shop", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.tin-loot-crates"));
        ClientTickEvents.END_CLIENT_TICK.register(c -> { while (k.wasPressed()) if (c.player != null) c.setScreen(new CrateShopScreen()); });
        ClientPlayNetworking.registerGlobalReceiver(LootCratesMod.SYNC_WALLET_ID, (c, h, b, s) -> { long v = b.readLong(); c.execute(() -> sharedCoins = v); });
        ClientPlayNetworking.registerGlobalReceiver(LootCratesMod.OPEN_SHOP_ID, (c, h, b, s) -> c.execute(() -> c.setScreen(new CrateShopScreen())));
        ClientPlayNetworking.registerGlobalReceiver(LootCratesMod.OPEN_WHEEL_ID, (c, h, b, s) -> {
            CrateTier t = b.readEnumConstant(CrateTier.class); ItemStack r = b.readItemStack();
            c.execute(() -> c.setScreen(new CrateWheelScreen(t, r)));
        });
    }
}