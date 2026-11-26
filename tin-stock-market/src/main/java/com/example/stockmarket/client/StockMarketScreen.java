package com.example.stockmarket.client;
import com.example.stockmarket.*;
import com.example.stockmarket.data.MarketState;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import java.util.List;

public class StockMarketScreen extends Screen {
    private static final MarketState TEMPLATE = new MarketState();
    private int selectedIndex = 0, tradeMode = 1;
    public StockMarketScreen() { super(Text.literal("物資交易所")); }
    @Override protected void init() {
        int x = (this.width - 280) / 2, y = (this.height - 170) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("1股"), b -> tradeMode = 1).dimensions(x + 115, y + 122, 48, 16).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("10股"), b -> tradeMode = 10).dimensions(x + 167, y + 122, 48, 16).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("ALL"), b -> tradeMode = -1).dimensions(x + 219, y + 122, 48, 16).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("买入"), b -> sendTrade(true)).dimensions(x + 115, y + 143, 74, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("卖出"), b -> sendTrade(false)).dimensions(x + 193, y + 143, 74, 18).build());
    }
    private void sendTrade(boolean isBuy) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(TEMPLATE.stocks.get(selectedIndex).id); buf.writeBoolean(isBuy); buf.writeInt(tradeMode);
        ClientPlayNetworking.send(StockMarketMod.TRADE_ID, buf);
    }
    @Override public boolean mouseClicked(double mx, double my, int btn) {
        int x = (this.width - 280) / 2, y = (this.height - 170) / 2;
        for (int i = 0; i < TEMPLATE.stocks.size(); i++) {
            int ry = y + 18 + i * 18;
            if (mx >= x + 6 && mx <= x + 104 && my >= ry && my <= ry + 17) { selectedIndex = i; return true; }
        }
        return super.mouseClicked(mx, my, btn);
    }
    @Override public void render(DrawContext ctx, int mx, int my, float d) {
        this.renderBackground(ctx);
        int x = (this.width - 280) / 2, y = (this.height - 170) / 2;
        ctx.fill(x, y, x + 280, y + 170, 0xFFC6C6C6); ctx.drawBorder(x, y, 280, 170, 0xFF373737);
        ctx.drawText(textRenderer, "金库: " + StockMarketClient.coins, x + 8, y + 6, 0xFF3F3F3F, false);
        ctx.drawText(textRenderer, (StockMarketClient.countdownTicks / 20) + " 秒后刷新", x + 85, y + 6, 0xFF3F3F3F, false);
        for (int i = 0; i < TEMPLATE.stocks.size(); i++) {
            MarketState.Stock meta = TEMPLATE.stocks.get(i); StockMarketClient.ClientStockData data = StockMarketClient.CLIENT_STOCKS.get(meta.id);
            int ry = y + 18 + i * 18;
            ctx.fill(x + 6, ry, x + 104, ry + 17, (i == selectedIndex) ? 0xFF555555 : 0xFF8B8B8B);
            ctx.drawItem(new ItemStack(meta.icon), x + 7, ry + 1);
            if (data != null) {
                boolean up = data.delta >= 0;
                ctx.drawText(textRenderer, (up ? "+" : "") + data.delta + (up ? "▲" : "▼"), x + 26, ry + 5, up ? 0xFF55FF55 : 0xFFFF5555, false);
                drawSparkline(ctx, data.history, x + 64, ry + 2, 38, 13, up);
            }
        }
        MarketState.Stock cur = TEMPLATE.stocks.get(selectedIndex); StockMarketClient.ClientStockData cd = StockMarketClient.CLIENT_STOCKS.get(cur.id);
        int price = cd != null ? cd.price : cur.price, owned = cd != null ? cd.owned : 0; boolean up = cd == null || cd.delta >= 0;
        ctx.fill(x + 112, y + 18, x + 272, y + 50, 0xFF222222); ctx.drawItem(new ItemStack(cur.icon), x + 118, y + 26);
        ctx.drawText(textRenderer, cur.name, x + 142, y + 22, 0xFFFFFFFF, false); ctx.drawText(textRenderer, "股价: " + price, x + 142, y + 35, 0xFFFFD700, false);
        ctx.fill(x + 112, y + 54, x + 272, y + 106, 0xFF1A1A1A);
        if (cd != null) drawSparkline(ctx, cd.history, x + 135, y + 58, 132, 44, up);
        int shares = (tradeMode == -1) ? (int) (StockMarketClient.coins / price) : tradeMode;
        ctx.drawText(textRenderer, "预计花费: " + (shares * price), x + 114, y + 110, 0xFF3F3F3F, false);
        ctx.drawText(textRenderer, owned > 0 ? "持有: " + owned + "股" : "还没持有", x + 215, y + 110, 0xFF3F3F3F, false);
        super.render(ctx, mx, my, d);
    }
    private void drawSparkline(DrawContext ctx, List<Integer> hist, int gx, int gy, int gw, int gh, boolean up) {
        if (hist.size() < 2) return;
        int min = hist.stream().min(Integer::compare).orElse(0), max = hist.stream().max(Integer::compare).orElse(1), range = Math.max(1, max - min);
        int line = up ? 0xFF33FF33 : 0xFFFF3333, fill = up ? 0x4433FF33 : 0x44FF3333;
        for (int i = 0; i < hist.size() - 1; i++) {
            int x1 = gx + (i * gw) / (hist.size() - 1), y1 = gy + gh - ((hist.get(i) - min) * gh) / range;
            int x2 = gx + ((i + 1) * gw) / (hist.size() - 1), y2 = gy + gh - ((hist.get(i + 1) - min) * gh) / range;
            ctx.fill(x1, Math.min(y1, y2), x2 + 1, gy + gh, fill); ctx.fill(x1, y1, x2 + 1, y2 + 1, line);
        }
    }
}