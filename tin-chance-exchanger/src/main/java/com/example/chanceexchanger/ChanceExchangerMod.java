package com.example.chanceexchanger;
import com.example.chanceexchanger.screen.ExchangerScreenHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.*;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.*;

public class ChanceExchangerMod implements ModInitializer {
    public static final String MOD_ID = "tin-chance-exchanger";
    public static final Identifier OPEN_GUI_ID = new Identifier(MOD_ID, "open_gui");
    public static final Identifier ROLL_EXCHANGE_ID = new Identifier(MOD_ID, "roll_exchange");
    public static final ScreenHandlerType<ExchangerScreenHandler> EXCHANGER_HANDLER = Registry.register(
        Registries.SCREEN_HANDLER, new Identifier(MOD_ID, "exchanger_handler"), new ScreenHandlerType<>(ExchangerScreenHandler::new, FeatureFlags.VANILLA_FEATURES));
    private static final Map<Item, Integer> ITEM_VALUES = new HashMap<>();
    public record TargetOption(ItemStack reward, int targetValue) {}
    public static final List<TargetOption> TARGETS = List.of(
        new TargetOption(new ItemStack(Items.IRON_INGOT, 4), 60), new TargetOption(new ItemStack(Items.GOLD_INGOT, 4), 100),
        new TargetOption(new ItemStack(Items.ENDER_PEARL, 4), 160), new TargetOption(new ItemStack(Items.DIAMOND, 1), 200),
        new TargetOption(new ItemStack(Items.GOLDEN_APPLE, 1), 250), new TargetOption(new ItemStack(Items.NETHERITE_INGOT, 1), 800),
        new TargetOption(new ItemStack(Items.TOTEM_OF_UNDYING, 1), 1000), new TargetOption(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1), 1500),
        new TargetOption(new ItemStack(Items.ELYTRA, 1), 2000)
    );
    static {
        ITEM_VALUES.put(Items.COBBLESTONE, 1); ITEM_VALUES.put(Items.DIRT, 1); ITEM_VALUES.put(Items.OAK_LOG, 3);
        ITEM_VALUES.put(Items.COAL, 4); ITEM_VALUES.put(Items.BREAD, 5); ITEM_VALUES.put(Items.IRON_INGOT, 15);
        ITEM_VALUES.put(Items.GOLD_INGOT, 25); ITEM_VALUES.put(Items.EMERALD, 40); ITEM_VALUES.put(Items.DIAMOND, 200);
        ITEM_VALUES.put(Items.NETHERITE_INGOT, 800);
    }
    public static int getStackValue(ItemStack s) { return s.isEmpty() ? 0 : ITEM_VALUES.getOrDefault(s.getItem(), 1) * s.getCount(); }
    public static double calcSuccessRate(int inVal, int tVal) { return inVal <= 0 ? 0.0 : Math.min(100.0, Math.max(1.0, ((double) inVal / tVal) * 100.0)); }
    @Override public void onInitialize() {
        ServerPlayNetworking.registerGlobalReceiver(OPEN_GUI_ID, (s, p, h, b, snd) -> s.execute(() -> p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, pl) -> new ExchangerScreenHandler(id, inv), Text.literal("3x3 概率兑换机")))));
        ServerPlayNetworking.registerGlobalReceiver(ROLL_EXCHANGE_ID, (s, p, h, b, snd) -> {
            int idx = b.readInt();
            s.execute(() -> {
                if (!(p.currentScreenHandler instanceof ExchangerScreenHandler ex) || idx < 0 || idx >= TARGETS.size()) return;
                int val = ex.getTotalInputValue(); if (val <= 0) return;
                TargetOption opt = TARGETS.get(idx); double chance = calcSuccessRate(val, opt.targetValue()); ex.clearInputGrid();
                if (Math.random() * 100.0 < chance) {
                    ItemStack prize = opt.reward().copy(); if (!p.getInventory().insertStack(prize)) p.dropItem(prize, false);
                    p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.8f, 1.2f);
                    p.sendMessage(Text.literal("§a§l[兑换成功!] §f获得 §e" + opt.reward().getName().getString() + " x" + opt.reward().getCount() + " §7(成功率 " + String.format("%.1f%%", chance) + ")"), false);
                } else {
                    p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 0.8f, 0.8f);
                    p.sendMessage(Text.literal("§c§l[兑换失败!] §7物品已化为灰烬... (成功率 " + String.format("%.1f%%", chance) + ")"), false);
                }
            });
        });
    }
}