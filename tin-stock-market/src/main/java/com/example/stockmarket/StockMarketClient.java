package com.example.stockmarket;
import com.example.stockmarket.client.StockMarketScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class StockMarketClient implements ClientModInitializer {
    public static long coins = 500; public static int countdownTicks = 600;
    public static final Map<String, ClientStockData> CLIENT_STOCKS = new LinkedHashMap<>();
    public static class ClientStockData { public int price, delta, owned; public List<Integer> history = new ArrayList<>(); }
    @Override public void onInitializeClient() {
        KeyBinding k = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.tin-stock-market.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.tin-stock-market"));
        ClientTickEvents.END_CLIENT_TICK.register(c -> { while (k.wasPressed()) if (c.player != null) c.setScreen(new StockMarketScreen()); });
        ClientPlayNetworking.registerGlobalReceiver(StockMarketMod.SYNC_ID, (c, h, buf, snd) -> {
            long nc = buf.readLong(); int tk = buf.readInt(); int cnt = buf.readInt();
            Map<String, ClientStockData> map = new LinkedHashMap<>();
            for (int i = 0; i < cnt; i++) {
                String id = buf.readString(); ClientStockData d = new ClientStockData();
                d.price = buf.readInt(); d.delta = buf.readInt(); d.owned = buf.readInt();
                int hs = buf.readInt(); for (int j = 0; j < hs; j++) d.history.add(buf.readInt());
                map.put(id, d);
            }
            c.execute(() -> { coins = nc; countdownTicks = tk; CLIENT_STOCKS.clear(); CLIENT_STOCKS.putAll(map); });
        });
        ClientPlayNetworking.registerGlobalReceiver(StockMarketMod.OPEN_GUI_ID, (c, h, b, s) -> c.execute(() -> c.setScreen(new StockMarketScreen())));
    }
}