package com.example.slotmachine;
import com.example.slotmachine.client.SlotMachineScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class SlotMachineClient implements ClientModInitializer {
    public static long coins = 500;
    @Override public void onInitializeClient() {
        KeyBinding k = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.tin-slot-machine.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.tin-slot-machine"));
        ClientTickEvents.END_CLIENT_TICK.register(c -> { while (k.wasPressed()) if (c.player != null) c.setScreen(new SlotMachineScreen()); });
        ClientPlayNetworking.registerGlobalReceiver(SlotMachineMod.SYNC_COINS_ID, (c, h, b, s) -> { long v = b.readLong(); c.execute(() -> coins = v); });
        ClientPlayNetworking.registerGlobalReceiver(SlotMachineMod.SPIN_RES_ID, (c, h, b, s) -> {
            List<ItemStack> res = new ArrayList<>(); for (int i = 0; i < 5; i++) res.add(b.readItemStack());
            c.execute(() -> { if (c.currentScreen instanceof SlotMachineScreen sc) sc.startSpinWithResults(res); });
        });
        ClientPlayNetworking.registerGlobalReceiver(SlotMachineMod.OPEN_GUI_ID, (c, h, b, s) -> c.execute(() -> c.setScreen(new SlotMachineScreen())));
    }
}