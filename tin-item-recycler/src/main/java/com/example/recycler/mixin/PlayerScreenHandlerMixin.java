package com.example.recycler.mixin;
import com.example.recycler.slot.RecycleSlot;
import net.minecraft.entity.player.*;
import net.minecraft.screen.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerScreenHandler.class)
public abstract class PlayerScreenHandlerMixin extends AbstractRecipeScreenHandler {
    protected PlayerScreenHandlerMixin(ScreenHandlerType<?> t, int id) { super(t, id); }
    @Inject(method = "<init>", at = @At("TAIL"))
    private void addRecycleSlot(PlayerInventory inv, boolean srv, PlayerEntity owner, CallbackInfo ci) { this.addSlot(new RecycleSlot(owner, 0, 184, 84)); }
}