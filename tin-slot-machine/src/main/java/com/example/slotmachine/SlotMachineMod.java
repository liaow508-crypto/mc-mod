package com.example.slotmachine;
import com.example.slotmachine.data.SharedWalletState;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.item.*;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import java.util.*;

public class SlotMachineMod implements ModInitializer {
    public static final int SPIN_COST = 50;
    public static final Identifier SYNC_COINS_ID = new Identifier("tin-slot-machine", "sync_coins");
    public static final Identifier SPIN_REQ_ID = new Identifier("tin-slot-machine", "spin_req");
    public static final Identifier SPIN_RES_ID = new Identifier("tin-slot-machine", "spin_res");
    public static final Identifier OPEN_GUI_ID = new Identifier("tin-slot-machine", "open");
    public static final List<ItemStack> POOL = List.of(
        new ItemStack(Items.COBBLESTONE, 7), new ItemStack(Items.STICK, 7), new ItemStack(Items.APPLE, 5),
        new ItemStack(Items.BOOK, 2), new ItemStack(Items.REDSTONE, 2), new ItemStack(Items.BONE, 5),
        new ItemStack(Items.IRON_SWORD, 1), new ItemStack(Items.STRING, 8), new ItemStack(Items.BREAD, 3),
        new ItemStack(Items.LEATHER, 2), new ItemStack(Items.ROTTEN_FLESH, 3), new ItemStack(Items.SNOWBALL, 2),
        new ItemStack(Items.EXPERIENCE_BOTTLE, 1), new ItemStack(Items.POISONOUS_POTATO, 1), new ItemStack(Items.IRON_INGOT, 1),
        new ItemStack(Items.CAKE, 1), new ItemStack(Items.TNT, 1), new ItemStack(Items.WHEAT, 5),
        new ItemStack(Items.DIAMOND, 1), new ItemStack(Items.GOLDEN_APPLE, 1)
    );
    @Override public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTicks() % 20 == 0) syncCoinsToAll(s); });
        ServerPlayConnectionEvents.JOIN.register((h, snd, s) -> syncCoinsToAll(s));
        ServerPlayNetworking.registerGlobalReceiver(SPIN_REQ_ID, (s, p, h, b, snd) -> s.execute(() -> {
            if (!SharedWalletState.get(s).trySpend(SPIN_COST)) return;
            syncCoinsToAll(s); Random r = new Random(); PacketByteBuf res = PacketByteBufs.create();
            for (int i = 0; i < 5; i++) {
                ItemStack won = POOL.get(r.nextInt(POOL.size())).copy(); res.writeItemStack(won);
                if (!p.getInventory().insertStack(won.copy())) p.dropItem(won.copy(), false);
            }
            ServerPlayNetworking.send(p, SPIN_RES_ID, res);
        }));
        CommandRegistrationCallback.EVENT.register((d, reg, env) -> {
            d.register(CommandManager.literal("slot").executes(c -> {
                ServerPlayerEntity p = c.getSource().getPlayerOrThrow(); syncCoinsToAll(c.getSource().getServer());
                ServerPlayNetworking.send(p, OPEN_GUI_ID, PacketByteBufs.empty()); return 1;
            }));
            d.register(CommandManager.literal("tincoin").requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.argument("amount", IntegerArgumentType.integer()).executes(c -> {
                    SharedWalletState.get(c.getSource().getServer()).addCoins(IntegerArgumentType.getInteger(c, "amount"));
                    syncCoinsToAll(c.getSource().getServer()); return 1;
                })));
        });
    }
    public static void syncCoinsToAll(MinecraftServer s) {
        long coins = SharedWalletState.get(s).getCoins();
        for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) {
            PacketByteBuf buf = PacketByteBufs.create(); buf.writeLong(coins); ServerPlayNetworking.send(p, SYNC_COINS_ID, buf);
        }
    }
}