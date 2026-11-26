package com.example.lootcrates.item;
import com.example.lootcrates.LootCratesMod;
import com.example.lootcrates.data.CrateTier;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import java.util.*;

public class CrateItem extends Item {
    public final CrateTier tier; private static final Random RANDOM = new Random();
    public CrateItem(CrateTier tier, Settings s) { super(s); this.tier = tier; }
    @Override public TypedActionResult<ItemStack> use(World w, PlayerEntity u, Hand h) {
        ItemStack st = u.getStackInHand(h);
        if (!w.isClient && u instanceof ServerPlayerEntity sp) {
            if (!sp.getAbilities().creativeMode) st.decrement(1);
            ItemStack won = tier.rollReward(RANDOM);
            if (!sp.getInventory().insertStack(won.copy())) sp.dropItem(won.copy(), false);
            w.playSound(null, u.getBlockPos(), SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.PLAYERS, 0.8f, 1.1f);
            PacketByteBuf buf = PacketByteBufs.create(); buf.writeEnumConstant(tier); buf.writeItemStack(won);
            ServerPlayNetworking.send(sp, LootCratesMod.OPEN_WHEEL_ID, buf);
        }
        return TypedActionResult.success(st, w.isClient());
    }
    @Override public void appendTooltip(ItemStack s, @Nullable World w, List<Text> t, TooltipContext c) {
        t.add(Text.literal("§e手持右键点击开启抽奖轮盘")); t.add(Text.literal("§7价值: " + tier.price + " 锡特币"));
    }
}