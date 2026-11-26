package com.example.recycler.slot;
import com.example.recycler.ItemRecyclerMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.*;
import net.minecraft.text.Text;

public class RecycleSlot extends Slot {
    private final PlayerEntity owner;
    public RecycleSlot(PlayerEntity owner, int idx, int x, int y) { super(new SimpleInventory(1), idx, x, y); this.owner = owner; }
    @Override public void setStack(ItemStack st) {
        if (!st.isEmpty() && !owner.getWorld().isClient && owner instanceof ServerPlayerEntity sp) {
            int g = ItemRecyclerMod.getStackValue(st);
            if (g > 0 && sp.getServer() != null) {
                ItemRecyclerMod.SharedWalletState.get(sp.getServer()).addCoins(g); ItemRecyclerMod.syncToAll(sp.getServer());
                sp.getWorld().playSound(null, sp.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.6f, 1.5f);
                sp.sendMessage(Text.literal("§a+" + g + " 积分 §7(已存入共用金库)"), true);
            }
            super.setStack(ItemStack.EMPTY); return;
        }
        super.setStack(st);
    }
}