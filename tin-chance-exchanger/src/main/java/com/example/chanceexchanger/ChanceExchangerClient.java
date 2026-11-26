package com.example.chanceexchanger;
import com.example.chanceexchanger.client.ExchangerScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ChanceExchangerClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        HandledScreens.register(ChanceExchangerMod.EXCHANGER_HANDLER, ExchangerScreen::new);
        KeyBinding k = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.tin-chance-exchanger.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_U, "category.tin-chance-exchanger"));
        ClientTickEvents.END_CLIENT_TICK.register(c -> { while (k.wasPressed()) if (c.player != null) ClientPlayNetworking.send(ChanceExchangerMod.OPEN_GUI_ID, PacketByteBufs.empty()); });
    }
}