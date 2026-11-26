package com.example.stockmarket.data;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import java.util.*;

public class MarketState extends PersistentState {
    public static class Stock {
        public final String id, name; public final Item icon; public int price, delta;
        public final LinkedList<Integer> history = new LinkedList<>();
        public Stock(String id, String name, Item icon, int initPrice) {
            this.id = id; this.name = name; this.icon = icon; this.price = initPrice;
            for (int i = 0; i < 30; i++) history.add(initPrice);
        }
        public void update(Random r) {
            int change = (int) Math.round(price * (r.nextDouble() * 0.18 - 0.085));
            if (change == 0) change = r.nextBoolean() ? 1 : -1;
            int next = Math.max(10, price + change);
            this.delta = next - price; this.price = next;
            history.addLast(next); if (history.size() > 30) history.removeFirst();
        }
    }
    public static class Account { public Map<String, Integer> holdings = new HashMap<>(); }
    public final List<Stock> stocks = List.of(
        new Stock("diamond", "钻石", Items.DIAMOND, 347), new Stock("iron", "铁锭", Items.IRON_INGOT, 120),
        new Stock("gold", "金锭", Items.GOLD_INGOT, 185), new Stock("coal", "煤炭", Items.COAL, 45),
        new Stock("flint", "燧石", Items.FLINT, 30), new Stock("beef", "牛排", Items.COOKED_BEEF, 62),
        new Stock("log", "橡木原木", Items.OAK_LOG, 28), new Stock("obsidian", "黑曜石", Items.OBSIDIAN, 210)
    );
    public final Map<UUID, Account> accounts = new HashMap<>();
    public int countdownTicks = 600; private final Random random = new Random();
    public Account getAccount(UUID uuid) { return accounts.computeIfAbsent(uuid, k -> new Account()); }
    public boolean tickMarket() {
        if (--countdownTicks <= 0) { countdownTicks = 600; stocks.forEach(s -> s.update(random)); markDirty(); return true; }
        return false;
    }
    public boolean trade(MinecraftServer server, UUID uuid, String stockId, boolean isBuy, int amountMode) {
        Stock stock = stocks.stream().filter(s -> s.id.equals(stockId)).findFirst().orElse(null);
        if (stock == null) return false;
        SharedWalletState wallet = SharedWalletState.get(server); Account acc = getAccount(uuid);
        int owned = acc.holdings.getOrDefault(stockId, 0);
        if (isBuy) {
            int shares = (amountMode == -1) ? (int) (wallet.getCoins() / stock.price) : amountMode;
            if (shares <= 0 || !wallet.trySpend((long) shares * stock.price)) return false;
            acc.holdings.put(stockId, owned + shares);
        } else {
            int shares = (amountMode == -1) ? owned : amountMode;
            if (shares <= 0 || owned < shares) return false;
            acc.holdings.put(stockId, owned - shares); wallet.addCoins((long) shares * stock.price);
        }
        markDirty(); return true;
    }
    public static MarketState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(MarketState::fromNbt, MarketState::new, "tin_stock_market");
    }
    @Override public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound accNbt = new NbtCompound();
        accounts.forEach((u, a) -> { NbtCompound h = new NbtCompound(); a.holdings.forEach(h::putInt); accNbt.put(u.toString(), h); });
        nbt.put("accounts", accNbt);
        NbtCompound sNbt = new NbtCompound();
        for (Stock s : stocks) {
            NbtCompound t = new NbtCompound(); t.putInt("price", s.price); t.putInt("delta", s.delta);
            t.put("hist", new NbtIntArray(s.history.stream().mapToInt(i -> i).toArray())); sNbt.put(s.id, t);
        }
        nbt.put("stocks", sNbt); return nbt;
    }
    public static MarketState fromNbt(NbtCompound nbt) {
        MarketState st = new MarketState(); NbtCompound aNbt = nbt.getCompound("accounts");
        for (String k : aNbt.getKeys()) {
            NbtCompound h = aNbt.getCompound(k); Account a = new Account();
            for (String sId : h.getKeys()) a.holdings.put(sId, h.getInt(sId));
            st.accounts.put(UUID.fromString(k), a);
        }
        NbtCompound sNbt = nbt.getCompound("stocks");
        for (Stock s : st.stocks) if (sNbt.contains(s.id)) {
            NbtCompound t = sNbt.getCompound(s.id); s.price = t.getInt("price"); s.delta = t.getInt("delta");
            s.history.clear(); for (int v : t.getIntArray("hist")) s.history.add(v);
        }
        return st;
    }
}