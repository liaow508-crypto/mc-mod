package com.example.chanceexchanger.screen;
import com.example.chanceexchanger.ChanceExchangerMod;
import net.minecraft.entity.player.*;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class ExchangerScreenHandler extends ScreenHandler {
    private final SimpleInventory inputGrid = new SimpleInventory(9);
    public ExchangerScreenHandler(int syncId, PlayerInventory inv) {
        super(ChanceExchangerMod.EXCHANGER_HANDLER, syncId);
        for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) this.addSlot(new Slot(inputGrid, c + r * 3, 16 + c * 18, 22 + r * 18));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) this.addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 92 + r * 18));
        for (int c = 0; c < 9; c++) this.addSlot(new Slot(inv, c, 8 + c * 18, 150));
    }
    public int getTotalInputValue() { int s = 0; for (int i = 0; i < 9; i++) s += ChanceExchangerMod.getStackValue(inputGrid.getStack(i)); return s; }
    public void clearInputGrid() { for (int i = 0; i < 9; i++) inputGrid.setStack(i, ItemStack.EMPTY); }
    @Override public ItemStack quickMove(PlayerEntity p, int idx) {
        ItemStack ns = ItemStack.EMPTY; Slot sl = this.slots.get(idx);
        if (sl != null && sl.hasStack()) {
            ItemStack orig = sl.getStack(); ns = orig.copy();
            if (idx < 9) { if (!this.insertItem(orig, 9, 45, true)) return ItemStack.EMPTY; }
            else { if (!this.insertItem(orig, 0, 9, false)) return ItemStack.EMPTY; }
            if (orig.isEmpty()) sl.setStack(ItemStack.EMPTY); else sl.markDirty();
        }
        return ns;
    }
    @Override public void onClosed(PlayerEntity p) { super.onClosed(p); this.dropInventory(p, this.inputGrid); }
    @Override public boolean canUse(PlayerEntity p) { return true; }
}