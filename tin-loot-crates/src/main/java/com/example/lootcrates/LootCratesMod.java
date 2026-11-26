package com.example.lootcrates;
import com.example.lootcrates.data.*;
import com.example.lootcrates.item.CrateItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.item.*;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.*;
import net.minecraft.util.*;
import java.util.*;

public class LootCratesMod implements ModInitializer {
    public static final String MOD_ID = "tin-loot-crates";
    public static final Identifier SYNC_WALLET_ID = new Identifier(MOD_ID, "sync_wallet");
    public static final Identifier BUY_CRATE_ID = new Identifier(MOD_ID, "buy_crate");
    public static final Identifier OPEN_SHOP_ID = new Identifier(MOD_ID, "open_shop");
    public static final Identifier OPEN_WHEEL_ID = new Identifier(MOD_ID, "open_wheel");
    public static final Map<CrateTier, Item> CRATE_ITEMS = new EnumMap<>(CrateTier.class);
    @Override public void onInitialize() {
        for (CrateTier t : CrateTier.values()) {
            Rarity r = switch (t) { case WOOD -> Rarity.COMMON; case IRON -> Rarity.UNCOMMON; case DIAMOND -> Rarity.RARE; case NETHERITE -> Rarity.EPIC; };
            CRATE_ITEMS.put(t, Registry.register(Registries.ITEM, new Identifier(MOD_ID, t.id), new CrateItem(t, new FabricItemSettings().maxCount(16).rarity(r))));
        }
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTicks() % 20 == 0) syncWalletToAll(s); });
        ServerPlayConnectionEvents.JOIN.register((h, snd, s) -> syncWalletToAll(s));
        ServerPlayNetworking.registerGlobalReceiver(BUY_CRATE_ID, (s, p, h, b, snd) -> {
            CrateTier t = b.readEnumConstant(CrateTier.class);
            s.execute(() -> {
                if (SharedWalletState.get(s).trySpend(t.price)) {
                    ItemStack cs = new ItemStack(CRATE_ITEMS.get(t), 1);
                    if (!p.getInventory().insertStack(cs)) p.dropItem(cs, false);
                    p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.7f, 1.3f);
                    syncWalletToAll(s);
                }
            });
        });
        CommandRegistrationCallback.EVENT.register((d, reg, env) -> d.register(CommandManager.literal("crateshop").executes(c -> {
            ServerPlayerEntity p = c.getSource().getPlayerOrThrow(); syncWalletToAll(c.getSource().getServer());
            ServerPlayNetworking.send(p, OPEN_SHOP_ID, PacketByteBufs.empty()); return 1;
        })));
    }
    public static void syncWalletToAll(MinecraftServer s) {
        long c = SharedWalletState.get(s).getCoins();
        for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) { PacketByteBuf b = PacketByteBufs.create(); b.writeLong(c); ServerPlayNetworking.send(p, SYNC_WALLET_ID, b); }
    }
}