package com.example.stockmarket;
import com.example.stockmarket.data.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class StockMarketMod implements ModInitializer {
    public static final Identifier SYNC_ID = new Identifier("tin-stock-market", "sync");
    public static final Identifier TRADE_ID = new Identifier("tin-stock-market", "trade");
    public static final Identifier OPEN_GUI_ID = new Identifier("tin-stock-market", "open");
    @Override public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(s -> { MarketState st = MarketState.get(s); if (st.tickMarket() || st.countdownTicks % 20 == 0) syncAll(s); });
        ServerPlayConnectionEvents.JOIN.register((h, snd, s) -> syncPlayer(h.player, s));
        ServerPlayNetworking.registerGlobalReceiver(TRADE_ID, (s, p, h, buf, r) -> {
            String id = buf.readString(); boolean buy = buf.readBoolean(); int mode = buf.readInt();
            s.execute(() -> { if (MarketState.get(s).trade(s, p.getUuid(), id, buy, mode)) syncAll(s); });
        });
        CommandRegistrationCallback.EVENT.register((d, reg, env) -> {
            d.register(CommandManager.literal("stock").executes(c -> {
                ServerPlayerEntity p = c.getSource().getPlayerOrThrow(); syncPlayer(p, c.getSource().getServer());
                ServerPlayNetworking.send(p, OPEN_GUI_ID, PacketByteBufs.empty()); return 1;
            }));
            d.register(CommandManager.literal("stockcoin").requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.argument("amount", IntegerArgumentType.integer()).executes(c -> {
                    SharedWalletState.get(c.getSource().getServer()).addCoins(IntegerArgumentType.getInteger(c, "amount"));
                    syncAll(c.getSource().getServer()); return 1;
                })));
        });
    }
    public static void syncAll(MinecraftServer s) { for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) syncPlayer(p, s); }
    public static void syncPlayer(ServerPlayerEntity p, MinecraftServer s) {
        MarketState st = MarketState.get(s); MarketState.Account acc = st.getAccount(p.getUuid());
        PacketByteBuf buf = PacketByteBufs.create(); buf.writeLong(SharedWalletState.get(s).getCoins());
        buf.writeInt(st.countdownTicks); buf.writeInt(st.stocks.size());
        for (MarketState.Stock sk : st.stocks) {
            buf.writeString(sk.id); buf.writeInt(sk.price); buf.writeInt(sk.delta);
            buf.writeInt(acc.holdings.getOrDefault(sk.id, 0)); buf.writeInt(sk.history.size());
            for (int h : sk.history) buf.writeInt(h);
        }
        ServerPlayNetworking.send(p, SYNC_ID, buf);
    }
}