package com.example.chanceexchanger.client;
import com.example.chanceexchanger.ChanceExchangerMod;
import com.example.chanceexchanger.screen.ExchangerScreenHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

public class ExchangerScreen extends HandledScreen<ExchangerScreenHandler> {
    private int selectedTargetIndex = 0; private ButtonWidget exchangeBtn;
    public ExchangerScreen(ExchangerScreenHandler h, PlayerInventory inv, Text t) { super(h, inv, t); this.backgroundWidth = 176; this.backgroundHeight = 174; this.playerInventoryTitleY = 80; }
    @Override protected void init() {
        super.init(); int x = this.x, y = this.y;
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> selectedTargetIndex = (selectedTargetIndex - 1 + ChanceExchangerMod.TARGETS.size()) % ChanceExchangerMod.TARGETS.size()).dimensions(x + 92, y + 26, 14, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> selectedTargetIndex = (selectedTargetIndex + 1) % ChanceExchangerMod.TARGETS.size()).dimensions(x + 150, y + 26, 14, 20).build());
        exchangeBtn = addDrawableChild(ButtonWidget.builder(Text.literal("概率兑换"), b -> { PacketByteBuf buf = PacketByteBufs.create(); buf.writeInt(selectedTargetIndex); ClientPlayNetworking.send(ChanceExchangerMod.ROLL_EXCHANGE_ID, buf); }).dimensions(x + 92, y + 58, 72, 18).build());
    }
    @Override protected void drawBackground(DrawContext ctx, float d, int mx, int my) {
        int x = this.x, y = this.y; ctx.fill(x, y, x + 176, y + 174, 0xFFC6C6C6); ctx.drawBorder(x, y, 176, 174, 0xFF373737);
        for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) drawSlotBox(ctx, x + 15 + c * 18, y + 21 + r * 18);
        ctx.drawText(textRenderer, "➡", x + 74, y + 36, 0xFF3F3F3F, false);
        ctx.fill(x + 109, y + 22, x + 147, y + 48, 0xFF2B2B2B); ctx.drawBorder(x + 109, y + 22, 38, 26, 0xFFFFAA00);
        ChanceExchangerMod.TargetOption target = ChanceExchangerMod.TARGETS.get(selectedTargetIndex);
        ctx.drawItem(target.reward(), x + 120, y + 26); ctx.drawItemInSlot(textRenderer, target.reward(), x + 120, y + 26);
        int iv = this.handler.getTotalInputValue(); double rate = ChanceExchangerMod.calcSuccessRate(iv, target.targetValue());
        ctx.drawCenteredTextWithShadow(textRenderer, "成功率: " + String.format("%.1f%%", rate), x + 128, y + 49, rate >= 70 ? 0xFF00AA00 : (rate >= 30 ? 0xFFCC7700 : 0xFFCC0000));
        if (exchangeBtn != null) exchangeBtn.active = iv > 0;
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) drawSlotBox(ctx, x + 7 + c * 18, y + 91 + r * 18);
        for (int c = 0; c < 9; c++) drawSlotBox(ctx, x + 7 + c * 18, y + 149);
    }
    private void drawSlotBox(DrawContext ctx, int sx, int sy) { ctx.fill(sx, sy, sx + 18, sy + 18, 0xFF8B8B8B); ctx.drawBorder(sx, sy, 18, 18, 0xFF373737); }
    @Override public void render(DrawContext ctx, int mx, int my, float d) {
        this.renderBackground(ctx); super.render(ctx, mx, my, d); this.drawMouseoverTooltip(ctx, mx, my);
        if (mx >= this.x + 109 && mx <= this.x + 147 && my >= this.y + 22 && my <= this.y + 48) {
            ChanceExchangerMod.TargetOption t = ChanceExchangerMod.TARGETS.get(selectedTargetIndex);
            ctx.drawTooltip(textRenderer, Text.literal("§e目标: §f" + t.reward().getName().getString() + " x" + t.reward().getCount()), mx, my);
        }
    }
}