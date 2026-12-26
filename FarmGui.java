package ru.farmlife;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Server-authoritative menus with clear separation of BUY and SELL per 1 unit. */
public final class FarmGui {
    private FarmGui() {}

    private static final Random RANDOM = new Random();

    private static final Map<Item, Product> SELL_PRODUCTS = new LinkedHashMap<>();
    private static final List<ShopItem> FOOD_SHOP = new ArrayList<>();
    private static final List<ShopItem> SEED_SHOP = new ArrayList<>();

    private static final String[] PROPERTY_IDS = {"apartment_low", "apartment_mid", "apartment_business", "penthouse", "mansion"};
    private static final String[] PROPERTY_NAMES = {"Квартира эконом-класса", "Стандартная квартира", "Бизнес-квартира", "Пентхаус", "Особняк"};
    private static final int[] PROPERTY_PRICES = {15_000, 50_000, 120_000, 300_000, 500_000};

    static {
        // Скупка (продаём мы -> получаем рубли за 1 ед.)
        addSell(Items.EGG, 100, "Яйцо");
        addSell(Items.WHEAT, 25, "Пшеница");
        addSell(Items.POTATO, 20, "Картофель");
        addSell(Items.CARROT, 20, "Морковь");
        addSell(Items.BEETROOT, 20, "Свёкла");
        addSell(Items.CHICKEN, 150, "Сырая курятина");
        addSell(Items.COOKED_CHICKEN, 220, "Жареная курятина");
        addSell(Items.BEEF, 200, "Сырая говядина");
        addSell(Items.COOKED_BEEF, 280, "Стейк");
        addSell(Items.MUTTON, 150, "Сырая баранина");
        addSell(Items.COOKED_MUTTON, 220, "Жареная баранина");
        addSell(Items.WHITE_WOOL, 75, "Белая шерсть");
        addSell(Items.COD, 100, "Треска");
        addSell(Items.SALMON, 150, "Лосось");
        addSell(Items.PUMPKIN, 200, "Тыква");
        addSell(Items.MELON_SLICE, 25, "Долька арбуза");
        addSell(Items.SWEET_BERRIES, 10, "Сладкие ягоды");

        // Продуктовый магазин (покупаем мы -> платим рубли за 1 ед.)
        FOOD_SHOP.add(new ShopItem(Items.BREAD, 45, "Хлеб"));
        FOOD_SHOP.add(new ShopItem(Items.APPLE, 35, "Яблоко"));
        FOOD_SHOP.add(new ShopItem(Items.COOKED_BEEF, 320, "Стейк"));
        FOOD_SHOP.add(new ShopItem(Items.COOKED_CHICKEN, 250, "Жареная курятина"));
        FOOD_SHOP.add(new ShopItem(Items.COOKED_MUTTON, 250, "Жареная баранина"));
        FOOD_SHOP.add(new ShopItem(Items.COOKED_SALMON, 190, "Жареный лосось"));
        FOOD_SHOP.add(new ShopItem(Items.MILK_BUCKET, 180, "Молоко"));
        FOOD_SHOP.add(new ShopItem(Items.COOKIE, 25, "Печенье"));
        FOOD_SHOP.add(new ShopItem(Items.PUMPKIN_PIE, 240, "Тыквенный пирог"));
        FOOD_SHOP.add(new ShopItem(Items.GOLDEN_APPLE, 1200, "Золотое яблоко"));

        // Семена, саженцы и хозтовары (покупка за 1 ед.)
        SEED_SHOP.add(new ShopItem(Items.WHEAT_SEEDS, 15, "Семена пшеницы"));
        SEED_SHOP.add(new ShopItem(Items.POTATO, 30, "Картофель (посадка)"));
        SEED_SHOP.add(new ShopItem(Items.CARROT, 30, "Морковь (посадка)"));
        SEED_SHOP.add(new ShopItem(Items.BEETROOT_SEEDS, 20, "Семена свёклы"));
        SEED_SHOP.add(new ShopItem(Items.PUMPKIN_SEEDS, 50, "Семена тыквы"));
        SEED_SHOP.add(new ShopItem(Items.MELON_SEEDS, 50, "Семена арбуза"));
        SEED_SHOP.add(new ShopItem(Items.SWEET_BERRIES, 20, "Сладкие ягоды"));
        SEED_SHOP.add(new ShopItem(Items.BONE_MEAL, 35, "Костная мука"));
        SEED_SHOP.add(new ShopItem(Items.OAK_SAPLING, 60, "Саженец дуба"));
        SEED_SHOP.add(new ShopItem(Items.BIRCH_SAPLING, 60, "Саженец берёзы"));
        SEED_SHOP.add(new ShopItem(Items.IRON_HOE, 350, "Железная мотыга"));
        SEED_SHOP.add(new ShopItem(Items.SHEARS, 220, "Ножницы"));
    }

    private static void addSell(Item item, int price, String name) {
        SELL_PRODUCTS.put(item, new Product(price, name));
    }

    /** Меню ПРОДАЖИ (мы сдаём товары за рубли). */
    public static void openSell(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        FarmEconomyState state = FarmEconomyState.get(world);
        SellInventory inventory = new SellInventory();

        // Подписанный прайс-лист прямо в верхних двух рядах (нельзя забрать)
        int slot = 0;
        for (Map.Entry<Item, Product> e : SELL_PRODUCTS.entrySet()) {
            if (slot >= 17) break;
            Product p = e.getValue();
            inventory.setStack(slot, namedLore(
                    e.getKey(),
                    "§e" + p.name(),
                    "§aПРОДАТЬ: 1 шт = " + p.price() + " ₽",
                    "§7Положите товар в нижний ряд"
            ));
            slot++;
        }

        inventory.setStack(24, namedLore(Items.PAPER, "§6ПРАЙС СКУПКИ (ЗА 1 ШТ)", "§7Нижний ряд (слоты 1–6) —", "§7для ваших товаров на продажу."));
        inventory.setStack(25, namedLore(Items.GOLD_INGOT, "§eБАЛАНС: " + state.getBalance() + " ₽", "§7Общий счёт фермы"));
        inventory.setStack(26, namedLore(Items.EMERALD, "§a§lПРОДАТЬ ВСЁ", "§7Нажмите ЛКМ для расчёта"));

        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, p) -> new SellHandler(syncId, playerInventory, inventory, player),
                Text.literal("Скупка • ПРОДАЖА за 1 шт")));
    }

    /** Меню ПОКУПКИ (мы покупаем по 1 шт. за рубли). */
    public static void openBuyShop(ServerPlayerEntity player, String category) {
        boolean isSeeds = "seeds".equals(category);
        List<ShopItem> items = isSeeds ? SEED_SHOP : FOOD_SHOP;
        String title = isSeeds ? "Магазин семян • ПОКУПКА (1 шт)" : "Продуктовый • ПОКУПКА (1 шт)";

        FarmEconomyState state = FarmEconomyState.get(player.getServerWorld());
        SimpleInventory inventory = new SimpleInventory(27);

        for (int i = 0; i < items.size() && i < 18; i++) {
            ShopItem s = items.get(i);
            inventory.setStack(i, namedLore(
                    s.item(),
                    "§f" + s.name(),
                    "§cКУПИТЬ: 1 шт = " + s.price() + " ₽",
                    "§7ЛКМ — купить 1 шт."
            ));
        }
        inventory.setStack(25, namedLore(Items.GOLD_INGOT, "§eБАЛАНС: " + state.getBalance() + " ₽", "§7Общий счёт фермы"));
        inventory.setStack(26, named(Items.BARRIER, "§cЗАКРЫТЬ (Esc)"));

        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, p) -> new BuyHandler(syncId, playerInventory, inventory, player, items),
                Text.literal(title)));
    }

    /** Меню КАЗИНО. */
    public static void openCasino(ServerPlayerEntity player) {
        FarmEconomyState state = FarmEconomyState.get(player.getServerWorld());
        SimpleInventory inv = new SimpleInventory(9);
        inv.setStack(1, namedLore(Items.RED_WOOL, "§cКРАСНОЕ — 500 ₽", "§7Шанс 50% • Выигрыш: 1 000 ₽"));
        inv.setStack(3, namedLore(Items.BLACK_WOOL, "§8ЧЁРНОЕ — 500 ₽", "§7Шанс 50% • Выигрыш: 1 000 ₽"));
        inv.setStack(5, namedLore(Items.GOLD_BLOCK, "§6ДЖЕКПОТ — 1 000 ₽", "§7Шанс 15% • Выигрыш: 5 000 ₽"));
        inv.setStack(7, namedLore(Items.GOLD_INGOT, "§eБАЛАНС: " + state.getBalance() + " ₽", "§7Общий счёт фермы"));
        inv.setStack(8, named(Items.BARRIER, "§cЗАКРЫТЬ"));

        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, pi, p) -> new CasinoHandler(syncId, pi, inv, player),
                Text.literal("Казино • ставки в рублях")));
    }

    public static void openProperties(ServerPlayerEntity player) {
        FarmEconomyState state = FarmEconomyState.get(player.getServerWorld());
        SimpleInventory inventory = new SimpleInventory(9);
        for (int i = 0; i < PROPERTY_IDS.length; i++) {
            boolean owned = state.hasProperty(PROPERTY_IDS[i]);
            inventory.setStack(i, namedLore(
                    owned ? Items.LIME_STAINED_GLASS_PANE : propertyIcon(i),
                    (owned ? "§aКУПЛЕНО: " : "§eКУПИТЬ: ") + PROPERTY_NAMES[i],
                    owned ? "§7Уже принадлежит ферме" : "§cЦена: " + PROPERTY_PRICES[i] + " ₽"
            ));
        }
        inventory.setStack(5, namedLore(Items.GOLD_INGOT, "§eБАЛАНС: " + state.getBalance() + " ₽", "§7Общий счёт фермы"));
        inventory.setStack(6, named(Items.BOOK, "§fНажми на недвижимость для покупки"));
        inventory.setStack(8, named(Items.BARRIER, "§cЗАКРЫТЬ (Esc)"));
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, p) -> new PropertyHandler(syncId, playerInventory, inventory, player),
                Text.literal("Недвижимость • покупка за рубли")));
    }

    private static Item propertyIcon(int index) {
        return switch (index) {
            case 0 -> Items.BRICK;
            case 1 -> Items.OAK_DOOR;
            case 2 -> Items.QUARTZ_BLOCK;
            case 3 -> Items.GOLD_BLOCK;
            default -> Items.DIAMOND_BLOCK;
        };
    }

    private static ItemStack named(Item item, String name) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));
        return stack;
    }

    private static ItemStack namedLore(Item item, String name, String... loreLines) {
        ItemStack stack = named(item, name);
        List<Text> lore = new ArrayList<>();
        for (String line : loreLines) lore.add(Text.literal(line));
        stack.set(DataComponentTypes.LORE, new LoreComponent(lore));
        return stack;
    }

    private record Product(int price, String name) {}
    private record ShopItem(Item item, int price, String name) {}

    private static final class SellInventory extends SimpleInventory {
        SellInventory() { super(27); }
        @Override public boolean isValid(int slot, ItemStack stack) {
            return slot >= 18 && slot <= 23 && SELL_PRODUCTS.containsKey(stack.getItem());
        }
    }

    private static final class SellHandler extends GenericContainerScreenHandler {
        private final SimpleInventory marketInventory;
        private final ServerPlayerEntity player;

        SellHandler(int syncId, PlayerInventory playerInventory, SimpleInventory inventory, ServerPlayerEntity player) {
            super(ScreenHandlerType.GENERIC_9X3, syncId, playerInventory, inventory, 3);
            this.marketInventory = inventory;
            this.player = player;
        }

        @Override public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity clicker) {
            if (slotIndex == 26) {
                if (actionType == SlotActionType.PICKUP && button == 0) sellContents();
                return;
            }
            if (slotIndex >= 0 && slotIndex < 18) return;
            if (slotIndex == 24 || slotIndex == 25) return;
            super.onSlotClick(slotIndex, button, actionType, clicker);
        }

        private void sellContents() {
            int total = 0, units = 0;
            StringBuilder summary = new StringBuilder();
            for (int slot = 18; slot <= 23; slot++) {
                ItemStack stack = marketInventory.getStack(slot);
                if (stack.isEmpty()) continue;
                Product product = SELL_PRODUCTS.get(stack.getItem());
                if (product == null) continue;
                int count = stack.getCount();
                int sub = count * product.price();
                total += sub;
                units += count;
                if (summary.length() > 0) summary.append(", ");
                summary.append(product.name()).append(" ×").append(count).append(" (").append(product.price()).append(" ₽/шт)");
            }
            if (units == 0) {
                player.sendMessage(Text.literal("§cПоложите товары в нижний ряд (ячейки 1–6), чтобы продать их."), false);
                return;
            }
            FarmEconomyState state = FarmEconomyState.get(player.getServerWorld());
            if (!state.deposit(total)) {
                player.sendMessage(Text.literal("§cНе удалось зачислить оплату: превышен допустимый баланс."), false);
                return;
            }
            for (int slot = 18; slot <= 23; slot++) marketInventory.setStack(slot, ItemStack.EMPTY);
            marketInventory.setStack(25, namedLore(Items.GOLD_INGOT, "§eБАЛАНС: " + state.getBalance() + " ₽", "§7Общий счёт фермы"));
            player.sendMessage(Text.literal("§aПродано: " + summary + ". Итого: +" + total + " ₽. Баланс: " + state.getBalance() + " ₽."), false);
            sendContentUpdates();
        }
    }

    private static final class BuyHandler extends GenericContainerScreenHandler {
        private final SimpleInventory shopInventory;
        private final ServerPlayerEntity player;
        private final List<ShopItem> items;

        BuyHandler(int syncId, PlayerInventory playerInventory, SimpleInventory inventory, ServerPlayerEntity player, List<ShopItem> items) {
            super(ScreenHandlerType.GENERIC_9X3, syncId, playerInventory, inventory, 3);
            this.shopInventory = inventory;
            this.player = player;
            this.items = items;
        }

        @Override public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity clicker) {
            if (slotIndex >= 0 && slotIndex < items.size() && slotIndex < 18) {
                if (actionType == SlotActionType.PICKUP && button == 0) buyOne(slotIndex);
                return;
            }
            if (slotIndex >= 0 && slotIndex < 27) {
                if (slotIndex == 26) player.closeHandledScreen();
                return;
            }
            super.onSlotClick(slotIndex, button, actionType, clicker);
        }

        private void buyOne(int index) {
            ShopItem s = items.get(index);
            FarmEconomyState state = FarmEconomyState.get(player.getServerWorld());
            if (!state.withdraw(s.price())) {
                player.sendMessage(Text.literal("§cНедостаточно средств для покупки «" + s.name() + "». Нужно " + s.price() + " ₽ за 1 шт."), false);
                return;
            }
            ItemStack bought = new ItemStack(s.item(), 1);
            if (!player.getInventory().insertStack(bought)) {
                player.dropItem(bought, false);
            }
            shopInventory.setStack(25, namedLore(Items.GOLD_INGOT, "§eБАЛАНС: " + state.getBalance() + " ₽", "§7Общий счёт фермы"));
            player.sendMessage(Text.literal("§aКуплено: " + s.name() + " ×1 за " + s.price() + " ₽. Остаток: " + state.getBalance() + " ₽."), false);
            sendContentUpdates();
        }
    }

    private static final class CasinoHandler extends GenericContainerScreenHandler {
        private final SimpleInventory inv;
        private final ServerPlayerEntity player;

        CasinoHandler(int syncId, PlayerInventory pi, SimpleInventory inv, ServerPlayerEntity player) {
            super(ScreenHandlerType.GENERIC_9X1, syncId, pi, inv, 1);
            this.inv = inv;
            this.player = player;
        }

        @Override public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity clicker) {
            if (slotIndex == 8) { player.closeHandledScreen(); return; }
            if (slotIndex == 1 || slotIndex == 3) {
                if (actionType == SlotActionType.PICKUP && button == 0) play(500, 50, 1000, slotIndex == 1 ? "КРАСНОЕ" : "ЧЁРНОЕ");
                return;
            }
            if (slotIndex == 5) {
                if (actionType == SlotActionType.PICKUP && button == 0) play(1000, 15, 5000, "ДЖЕКПОТ");
                return;
            }
            if (slotIndex >= 0 && slotIndex < 9) return;
            super.onSlotClick(slotIndex, button, actionType, clicker);
        }

        private void play(int bet, int winChancePercent, int payout, String label) {
            FarmEconomyState state = FarmEconomyState.get(player.getServerWorld());
            if (!state.withdraw(bet)) {
                player.sendMessage(Text.literal("§cНедостаточно средств для ставки " + bet + " ₽."), false);
                return;
            }
            boolean win = RANDOM.nextInt(100) < winChancePercent;
            if (win) {
                state.deposit(payout);
                player.sendMessage(Text.literal("§6[Казино] §aСтавка «" + label + "» СЫГРАЛА! Выигрыш: +" + payout + " ₽. Баланс: " + state.getBalance() + " ₽."), false);
            } else {
                player.sendMessage(Text.literal("§6[Казино] §cСтавка «" + label + "» не сыграла (-" + bet + " ₽). Баланс: " + state.getBalance() + " ₽."), false);
            }
            inv.setStack(7, namedLore(Items.GOLD_INGOT, "§eБАЛАНС: " + state.getBalance() + " ₽", "§7Общий счёт фермы"));
            sendContentUpdates();
        }
    }

    private static final class PropertyHandler extends GenericContainerScreenHandler {
        private final SimpleInventory propertyInventory;
        private final ServerPlayerEntity player;

        PropertyHandler(int syncId, PlayerInventory playerInventory, SimpleInventory inventory, ServerPlayerEntity player) {
            super(ScreenHandlerType.GENERIC_9X1, syncId, playerInventory, inventory, 1);
            this.propertyInventory = inventory;
            this.player = player;
        }

        @Override public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity clicker) {
            if (slotIndex >= 0 && slotIndex < 5) {
                if (actionType == SlotActionType.PICKUP && button == 0) purchase(slotIndex);
                return;
            }
            if (slotIndex == 8) { player.closeHandledScreen(); return; }
            if (slotIndex >= 5 && slotIndex < 9) return;
            super.onSlotClick(slotIndex, button, actionType, clicker);
        }

        private void purchase(int index) {
            String id = PROPERTY_IDS[index];
            FarmEconomyState state = FarmEconomyState.get(player.getServerWorld());
            if (state.hasProperty(id)) {
                player.sendMessage(Text.literal("§eЭта недвижимость уже принадлежит вашей ферме."), false);
                sendContentUpdates();
                return;
            }
            int price = PROPERTY_PRICES[index];
            if (!state.withdraw(price)) {
                player.sendMessage(Text.literal("§cНедостаточно средств. Нужно " + price + " ₽; на общем счёте " + state.getBalance() + " ₽."), false);
                sendContentUpdates();
                return;
            }
            state.addProperty(id);
            FarmCityBuilder.buildPropertyInterior(player.getServerWorld(), player, id);
            propertyInventory.setStack(index, namedLore(Items.LIME_STAINED_GLASS_PANE, "§aКУПЛЕНО: " + PROPERTY_NAMES[index], "§7Интерьер построен рядом с городом"));
            propertyInventory.setStack(5, namedLore(Items.GOLD_INGOT, "§eБАЛАНС: " + state.getBalance() + " ₽", "§7Общий счёт фермы"));
            player.sendMessage(Text.literal("§aПриобретено: " + PROPERTY_NAMES[index] + " за " + price + " ₽. Остаток: " + state.getBalance() + " ₽."), false);
            sendContentUpdates();
        }
    }
}
