package com.example.recycler.mixin;
import com.example.recycler.ItemRecyclerClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.*;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractInventoryScreen<PlayerScreenHandler> {
    public InventoryScreenMixin(PlayerScreenHandler h, PlayerInventory inv, Text t) { super(h, inv, t); }
    @Inject(method = "drawBackground", at = @At("TAIL"))
    private void renderRecycleBox(DrawContext ctx, float d, int mx, int my, CallbackInfo ci) {
        int bx = this.x + 178, by = this.y + 68; ctx.fill(bx, by, bx + 34, by + 46, 0xFFC6C6C6); ctx.drawBorder(bx, by, 34, 46, 0xFF373737);
        int sx = this.x + 183, sy = this.y + 83; ctx.fill(sx, sy, sx + 18, sy + 18, 0xFF8B8B8B); ctx.drawBorder(sx, sy, 18, 18, 0xFF373737);
        ctx.drawText(this.textRenderer, "兑换", bx + 6, by + 4, 0xFF3F3F3F, false);
        ctx.drawText(this.textRenderer, String.valueOf(ItemRecyclerClient.sharedPoints), bx + 4, by + 35, 0xFFAA6600, false);
    }
    @Inject(method = "isClickOutsideBounds", at = @At("HEAD"), cancellable = true)
    private void allowClickOnRecycleBox(double mx, double my, int l, int t, int b, CallbackInfoReturnable<Boolean> cir) {
        if (mx >= l + 178 && mx <= l + 212 && my >= t + 68 && my <= t + 114) cir.setReturnValue(false);
    }
}