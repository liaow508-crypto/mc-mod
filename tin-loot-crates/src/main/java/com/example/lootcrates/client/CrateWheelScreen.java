package com.example.lootcrates.client;
import com.example.lootcrates.data.CrateTier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import java.util.*;

public class CrateWheelScreen extends Screen {
    private static final int TOTAL_SLOTS = 45, WIN_INDEX = 38, SLOT_WIDTH = 32, MAX_TICKS = 90;
    private final CrateTier tier; private final ItemStack finalReward;
    private final List<ItemStack> strip = new ArrayList<>();
    private int animTicks = 0, lastTickSlot = -1; private ButtonWidget closeBtn;
    public CrateWheelScreen(CrateTier tier, ItemStack finalReward) {
        super(Text.literal("开启宝箱")); this.tier = tier; this.finalReward = finalReward; Random r = new Random();
        for (int i = 0; i < TOTAL_SLOTS; i++) strip.add(i == WIN_INDEX ? finalReward.copy() : tier.rollReward(r));
    }
    @Override protected void init() {
        int x = (this.width - 240) / 2, y = (this.height - 110) / 2;
        closeBtn = addDrawableChild(ButtonWidget.builder(Text.literal("收下奖品"), b -> this.close()).dimensions(x + 80, y + 82, 80, 20).build());
        closeBtn.visible = false;
    }
    @Override public void tick() {
        if (animTicks < MAX_TICKS) {
            animTicks++; double p = (double) animTicks / MAX_TICKS;
            int cs = (int) ((1.0 - Math.pow(1.0 - p, 3)) * WIN_INDEX);
            if (cs != lastTickSlot) { lastTickSlot = cs; if (client != null && client.player != null) client.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), 0.6f, 1.5f); }
            if (animTicks == MAX_TICKS) { closeBtn.visible = true; if (client != null && client.player != null) client.player.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.1f); }
        }
    }
    @Override public void render(DrawContext ctx, int mx, int my, float d) {
        this.renderBackground(ctx); int x = (this.width - 240) / 2, y = (this.height - 110) / 2;
        ctx.fill(x, y, x + 240, y + 110, 0xFFC6C6C6); ctx.drawBorder(x, y, 240, 110, 0xFF373737);
        ctx.drawCenteredTextWithShadow(textRenderer, "正在开启: " + tier.displayName, x + 120, y + 8, 0xFFFFFFFF);
        int vx = x + 12, vy = y + 24, vw = 216, vh = 38; ctx.fill(vx, vy, vx + vw, vy + vh, 0xFF1E1E1E); ctx.enableScissor(vx, vy, vx + vw, vy + vh);
        double p = Math.min(1.0, (double) animTicks / MAX_TICKS), off = (1.0 - Math.pow(1.0 - p, 3)) * (WIN_INDEX * SLOT_WIDTH);
        int cx = vx + vw / 2;
        for (int i = 0; i < TOTAL_SLOTS; i++) {
            int bx = (int) (cx - 16 + i * SLOT_WIDTH - off); if (bx + 30 < vx || bx > vx + vw) continue;
            ctx.fill(bx + 1, vy + 3, bx + 31, vy + 35, 0xFF2E2E2E); ctx.drawBorder(bx + 1, vy + 3, 30, 32, tier.color);
            ctx.drawItem(strip.get(i), bx + 8, vy + 11); ctx.drawItemInSlot(textRenderer, strip.get(i), bx + 8, vy + 11);
        }
        ctx.fill(cx - 1, vy, cx + 1, vy + vh, 0xFFFFD700); ctx.disableScissor();
        if (animTicks >= MAX_TICKS) ctx.drawCenteredTextWithShadow(textRenderer, "§a恭喜获得: §f" + finalReward.getName().getString() + " x" + finalReward.getCount(), x + 120, y + 67, 0xFFFFFFFF);
        super.render(ctx, mx, my, d);
    }
}