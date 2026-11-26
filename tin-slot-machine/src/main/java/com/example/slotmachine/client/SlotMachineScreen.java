package com.example.slotmachine.client;
import com.example.slotmachine.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import java.util.*;

public class SlotMachineScreen extends Screen {
    private boolean spinning = false; private int spinTicks = 0; private ButtonWidget spinButton;
    private List<ItemStack> targetRewards = new ArrayList<>();
    private final List<List<ItemStack>> reels = new ArrayList<>();
    public SlotMachineScreen() {
        super(Text.literal("物资转盘")); Random r = new Random();
        for (int col = 0; col < 5; col++) {
            List<ItemStack> strip = new ArrayList<>();
            for (int row = 0; row < 7; row++) strip.add(SlotMachineMod.POOL.get(r.nextInt(SlotMachineMod.POOL.size())).copy());
            reels.add(strip);
        }
    }
    @Override protected void init() {
        int x = (this.width - 176) / 2, y = (this.height - 196) / 2;
        spinButton = addDrawableChild(ButtonWidget.builder(Text.literal("开始抽奖"), b -> {
            if (!spinning && SlotMachineClient.coins >= SlotMachineMod.SPIN_COST) ClientPlayNetworking.send(SlotMachineMod.SPIN_REQ_ID, PacketByteBufs.empty());
        }).dimensions(x + 38, y + 158, 100, 20).build());
    }
    public void startSpinWithResults(List<ItemStack> rewards) { this.targetRewards = rewards; this.spinning = true; this.spinTicks = 60; }
    @Override public void tick() {
        if (spinButton != null) {
            if (spinning) { spinButton.active = false; spinButton.setMessage(Text.literal("抽奖中...")); }
            else if (SlotMachineClient.coins < SlotMachineMod.SPIN_COST) { spinButton.active = false; spinButton.setMessage(Text.literal("锡特币不够")); }
            else { spinButton.active = true; spinButton.setMessage(Text.literal("开始抽奖 (余:" + SlotMachineClient.coins + ")")); }
        }
        if (spinning) {
            spinTicks--; Random r = new Random();
            for (int col = 0; col < 5; col++) {
                int stopTick = (4 - col) * 8;
                if (spinTicks > stopTick && spinTicks % 2 == 0) {
                    List<ItemStack> strip = reels.get(col); strip.remove(6);
                    strip.add(0, SlotMachineMod.POOL.get(r.nextInt(SlotMachineMod.POOL.size())).copy());
                    if (client != null && client.player != null) client.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), 0.5f, 1.4f);
                } else if (spinTicks == stopTick && targetRewards.size() == 5) {
                    reels.get(col).set(3, targetRewards.get(col).copy());
                    if (client != null && client.player != null) client.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.2f);
                }
            }
            if (spinTicks <= 0) spinning = false;
        }
    }
    @Override public void render(DrawContext ctx, int mx, int my, float d) {
        this.renderBackground(ctx); int x = (this.width - 176) / 2, y = (this.height - 196) / 2;
        ctx.fill(x, y, x + 176, y + 196, 0xFFC6C6C6); ctx.drawBorder(x, y, 176, 196, 0xFF373737);
        for (int col = 0; col < 5; col++) {
            int cx = x + 18 + col * 29; ctx.fill(cx, y + 12, cx + 25, y + 148, 0xFF2B2B2B);
            for (int row = 0; row < 7; row++) {
                ItemStack st = reels.get(col).get(row); int iy = y + 15 + row * 19;
                ctx.drawItem(st, cx + 4, iy); ctx.drawItemInSlot(textRenderer, st, cx + 4, iy);
            }
        }
        int winY = y + 13 + 3 * 19; ctx.drawBorder(x + 15, winY, 146, 21, 0xFFFFCC00); ctx.drawBorder(x + 16, winY + 1, 144, 19, 0xFFFFAA00);
        super.render(ctx, mx, my, d);
        ctx.drawCenteredTextWithShadow(textRenderer, SlotMachineMod.SPIN_COST + " 锡特币/次", x + 88, y + 182, 0xFF3F3F3F);
    }
}