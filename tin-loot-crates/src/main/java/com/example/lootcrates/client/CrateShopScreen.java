package com.example.lootcrates.client;
import com.example.lootcrates.*;
import com.example.lootcrates.data.CrateTier;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import java.util.*;

public class CrateShopScreen extends Screen {
    private final List<ButtonWidget> buyButtons = new ArrayList<>();
    public CrateShopScreen() { super(Text.literal("神秘宝箱商店")); }
    @Override protected void init() {
        buyButtons.clear(); int x = (this.width - 240) / 2, y = (this.height - 170) / 2;
        CrateTier[] tiers = CrateTier.values();
        for (int i = 0; i < tiers.length; i++) {
            CrateTier t = tiers[i]; int ry = y + 32 + i * 32;
            buyButtons.add(addDrawableChild(ButtonWidget.builder(Text.literal("购买 (" + t.price + "币)"), b -> {
                PacketByteBuf buf = PacketByteBufs.create(); buf.writeEnumConstant(t); ClientPlayNetworking.send(LootCratesMod.BUY_CRATE_ID, buf);
            }).dimensions(x + 155, ry + 3, 76, 20).build()));
        }
    }
    @Override public void tick() { CrateTier[] ts = CrateTier.values(); for (int i = 0; i < ts.length; i++) buyButtons.get(i).active = LootCratesClient.sharedCoins >= ts[i].price; }
    @Override public void render(DrawContext ctx, int mx, int my, float d) {
        this.renderBackground(ctx); int x = (this.width - 240) / 2, y = (this.height - 170) / 2;
        ctx.fill(x, y, x + 240, y + 170, 0xFFC6C6C6); ctx.drawBorder(x, y, 240, 170, 0xFF373737);
        ctx.drawText(textRenderer, "神秘宝箱商店", x + 10, y + 10, 0xFF222222, false);
        ctx.drawText(textRenderer, "共用金库: " + LootCratesClient.sharedCoins + " 币", x + 135, y + 10, 0xFFAA6600, false);
        CrateTier[] ts = CrateTier.values();
        for (int i = 0; i < ts.length; i++) {
            CrateTier t = ts[i]; int ry = y + 32 + i * 32;
            ctx.fill(x + 8, ry, x + 232, ry + 26, 0xFF333333); ctx.drawBorder(x + 8, ry, 232, 26, t.color);
            ctx.drawItem(new ItemStack(LootCratesMod.CRATE_ITEMS.get(t)), x + 13, ry + 5);
            ctx.drawText(textRenderer, t.displayName, x + 35, ry + 4, 0xFFFFFFFF, false);
            ctx.drawText(textRenderer, "右键手持开启", x + 35, ry + 15, 0xFFAAAAAA, false);
        }
        super.render(ctx, mx, my, d);
    }
}