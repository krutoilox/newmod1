package ru.rublelife.economy;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import ru.rublelife.network.RubleLifePayloads;
import ru.rublelife.world.FarmBuilder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class EconomyService {
    private static final Random RANDOM = new Random();
    public static final long MAX_CREDIT = 100_000L;
    public static final double CREDIT_INTEREST = 0.10; // 10% commission

    // Item sell prices (Meat / Farm products buyer)
    public static final Map<Item, Long> MEAT_FARM_PRICES = new LinkedHashMap<>();
    // Fish buyer prices
    public static final Map<Item, Long> FISH_PRICES = new LinkedHashMap<>();
    // Grocery store food prices (50-100 rubles)
    public static final Map<Item, Long> GROCERY_PRICES = new LinkedHashMap<>();

    static {
        MEAT_FARM_PRICES.put(Items.BEEF, 120L);
        MEAT_FARM_PRICES.put(Items.COOKED_BEEF, 160L);
        MEAT_FARM_PRICES.put(Items.PORKCHOP, 110L);
        MEAT_FARM_PRICES.put(Items.CHICKEN, 90L);
        MEAT_FARM_PRICES.put(Items.MUTTON, 100L);
        MEAT_FARM_PRICES.put(Items.EGG, 45L);
        MEAT_FARM_PRICES.put(Items.WHITE_WOOL, 80L);
        MEAT_FARM_PRICES.put(Items.MILK_BUCKET, 180L);
        MEAT_FARM_PRICES.put(Items.WHEAT, 35L);
        MEAT_FARM_PRICES.put(Items.LEATHER, 95L);

        FISH_PRICES.put(Items.COD, 110L);
        FISH_PRICES.put(Items.SALMON, 140L);
        FISH_PRICES.put(Items.TROPICAL_FISH, 220L);
        FISH_PRICES.put(Items.PUFFERFISH, 260L);
        FISH_PRICES.put(Items.COOKED_COD, 150L);
        FISH_PRICES.put(Items.COOKED_SALMON, 185L);

        GROCERY_PRICES.put(Items.APPLE, 55L);
        GROCERY_PRICES.put(Items.CARROT, 50L);
        GROCERY_PRICES.put(Items.BREAD, 75L);
        GROCERY_PRICES.put(Items.POTATO, 50L);
        GROCERY_PRICES.put(Items.BAKED_POTATO, 70L);
        GROCERY_PRICES.put(Items.COOKED_CHICKEN, 95L);
        GROCERY_PRICES.put(Items.COOKIE, 60L);
        GROCERY_PRICES.put(Items.MELON_SLICE, 50L);
    }

    public static EconomyState.PlayerData data(ServerPlayerEntity player) {
        return EconomyState.get(player.getServer()).getPlayer(player.getUuid());
    }

    public static void sync(ServerPlayerEntity player) {
        var state = EconomyState.get(player.getServer());
        var d = state.getPlayer(player.getUuid());
        RubleLifePayloads.sendBalanceSync(player, d.balance, d.loanDebt, d.ownedApartments.size());
    }

    public static void addRubles(ServerPlayerEntity player, long amount) {
        var state = EconomyState.get(player.getServer());
        var d = state.getPlayer(player.getUuid());
        d.balance += amount;
        state.markDirty();
        sync(player);
    }

    public static boolean spendRubles(ServerPlayerEntity player, long amount) {
        var state = EconomyState.get(player.getServer());
        var d = state.getPlayer(player.getUuid());
        if (d.balance < amount) {
            player.sendMessage(Text.literal("§cНедостаточно рублей! Нужно: " + amount + " ₽, у вас: " + d.balance + " ₽"), false);
            return false;
        }
        d.balance -= amount;
        state.markDirty();
        sync(player);
        return true;
    }

    public static long sellAllMatching(ServerPlayerEntity player, Map<Item, Long> prices, String category) {
        long earned = 0L;
        int soldCount = 0;
        var inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && prices.containsKey(stack.getItem())) {
                long unit = prices.get(stack.getItem());
                int cnt = stack.getCount();
                earned += unit * cnt;
                soldCount += cnt;
                inv.setStack(i, ItemStack.EMPTY);
            }
        }
        if (earned > 0) {
            addRubles(player, earned);
            player.sendMessage(Text.literal("§aПродано (" + category + "): " + soldCount + " шт. за §e" + earned + " ₽§a!"), false);
        } else {
            player.sendMessage(Text.literal("§7У вас нет подходящих товаров для продажи (" + category + ")."), false);
        }
        return earned;
    }

    public static void buyAnimal(ServerPlayerEntity player, String animalId) {
        long price;
        EntityType<?> type;
        String name;
        switch (animalId) {
            case "chicken" -> { price = 1500L; type = EntityType.CHICKEN; name = "Курица"; }
            case "sheep"   -> { price = 2200L; type = EntityType.SHEEP; name = "Овца"; }
            case "cow"     -> { price = 3500L; type = EntityType.COW; name = "Корова"; }
            case "pig"     -> { price = 1800L; type = EntityType.PIG; name = "Свинья"; }
            case "horse"   -> { price = 6000L; type = EntityType.HORSE; name = "Лошадь"; }
            default -> { return; }
        }
        if (!spendRubles(player, price)) return;
        var entity = type.create(player.getServerWorld());
        if (entity != null) {
            entity.refreshPositionAndAngles(player.getX() + 1.5, player.getY(), player.getZ(), 0, 0);
            player.getServerWorld().spawnEntity(entity);
        }
        player.sendMessage(Text.literal("§aВы купили животное: §e" + name + " §aза " + price + " ₽!"), false);
    }

    public static void buyGrocery(ServerPlayerEntity player, String itemId) {
        Item item = switch (itemId) {
            case "apple" -> Items.APPLE;
            case "carrot" -> Items.CARROT;
            case "bread" -> Items.BREAD;
            case "potato" -> Items.POTATO;
            case "baked_potato" -> Items.BAKED_POTATO;
            case "cooked_chicken" -> Items.COOKED_CHICKEN;
            case "cookie" -> Items.COOKIE;
            case "melon" -> Items.MELON_SLICE;
            default -> null;
        };
        if (item == null) return;
        long price = GROCERY_PRICES.getOrDefault(item, 60L);
        if (!spendRubles(player, price)) return;
        player.getInventory().offerOrDrop(new ItemStack(item, 2));
        player.sendMessage(Text.literal("§aКуплено в продуктовом: 2 шт. за §e" + price + " ₽"), false);
    }

    public static void workGroceryShift(ServerPlayerEntity player) {
        long wage = 350L + RANDOM.nextInt(251); // 350–600 ₽ per shift
        addRubles(player, wage);
        player.sendMessage(Text.literal("§aВы отработали смену в продуктовом магазине и заработали §e" + wage + " ₽§a!"), false);
    }

    public static void healAtHospital(ServerPlayerEntity player) {
        long price = 250L;
        if (!spendRubles(player, price)) return;
        player.setHealth(player.getMaxHealth());
        player.getHungerManager().add(20, 1.0f);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 1));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.INSTANT_HEALTH, 1, 1));
        player.sendMessage(Text.literal("§bВрач выдал лекарство: здоровье полностью восстановлено! (-" + price + " ₽)"), false);
    }

    public static void spinCasino(ServerPlayerEntity player, long bet) {
        if (bet < 50L || bet > 50_000L) {
            player.sendMessage(Text.literal("§cСтавка должна быть от 50 до 50 000 ₽."), false);
            return;
        }
        if (!spendRubles(player, bet)) return;
        int roll = RANDOM.nextInt(100);
        if (roll < 5) {
            long win = bet * 5;
            addRubles(player, win);
            player.sendMessage(Text.literal("§6[ДЖЕКПОТ 777!] Вы выиграли §e" + win + " ₽§6!"), false);
        } else if (roll < 32) {
            long win = bet * 2;
            addRubles(player, win);
            player.sendMessage(Text.literal("§a[Слоты] Победа! Вы выиграли §e" + win + " ₽§a!"), false);
        } else if (roll < 42) {
            addRubles(player, bet);
            player.sendMessage(Text.literal("§e[Слоты] Ничья — ставка возвращена: " + bet + " ₽."), false);
        } else {
            player.sendMessage(Text.literal("§c[Слоты] Не повезло. Проигрыш: -" + bet + " ₽."), false);
        }
    }

    public static void takeCredit(ServerPlayerEntity player, long amount) {
        var state = EconomyState.get(player.getServer());
        var d = state.getPlayer(player.getUuid());
        if (amount <= 0 || d.loanDebt + amount > MAX_CREDIT) {
            player.sendMessage(Text.literal("§cЛимит кредита превышен (макс. " + MAX_CREDIT + " ₽)."), false);
            return;
        }
        long debtAdded = Math.round(amount * (1.0 + CREDIT_INTEREST));
        d.balance += amount;
        d.loanDebt += debtAdded;
        state.markDirty();
        sync(player);
        player.sendMessage(Text.literal("§aВыдан кредит §e" + amount + " ₽§a. К возврату (+10%): §c" + d.loanDebt + " ₽"), false);
    }

    public static void repayCredit(ServerPlayerEntity player, long amount) {
        var state = EconomyState.get(player.getServer());
        var d = state.getPlayer(player.getUuid());
        if (d.loanDebt <= 0) {
            player.sendMessage(Text.literal("§7У вас нет активного кредита."), false);
            return;
        }
        long pay = Math.min(amount, d.loanDebt);
        if (!spendRubles(player, pay)) return;
        d.loanDebt -= pay;
        state.markDirty();
        sync(player);
        player.sendMessage(Text.literal("§aПогашено §e" + pay + " ₽§a. Остаток долга: §c" + d.loanDebt + " ₽"), false);
    }

    public static void buyApartment(ServerPlayerEntity player, String tierId) {
        ApartmentTier tier = ApartmentTier.byId(tierId);
        if (tier == null) return;
        var state = EconomyState.get(player.getServer());
        var d = state.getPlayer(player.getUuid());
        if (d.ownedApartments.contains(tier.id)) {
            player.sendMessage(Text.literal("§eЭта квартира уже в вашей собственности!"), false);
            return;
        }
        if (!spendRubles(player, tier.price)) return;
        d.ownedApartments.add(tier.id);
        state.markDirty();
        sync(player);
        player.sendMessage(Text.literal("§6Поздравляем! Вы купили: §e" + tier.displayName + " §6за " + tier.price + " ₽! Теперь вход в неё открыт."), false);
    }

    public static void buyFarmUpgrade(ServerPlayerEntity player, String upgradeId) {
        FarmUpgrade upg = FarmUpgrade.byId(upgradeId);
        if (upg == null) return;
        var state = EconomyState.get(player.getServer());
        var d = state.getPlayer(player.getUuid());
        if (d.appliedUpgrades.contains(upg.id)) {
            player.sendMessage(Text.literal("§eЭто улучшение уже построено!"), false);
            return;
        }
        if (!spendRubles(player, upg.price)) return;
        d.appliedUpgrades.add(upg.id);
        switch (upg) {
            case HOUSE_ROOM -> d.houseLevel++;
            case EXPAND_PLOT -> d.plotLevel++;
            case EXPAND_PEN -> d.penLevel++;
            case BUILD_STABLE -> d.hasStable = true;
            case BUILD_GREENHOUSE -> d.hasGreenhouse = true;
        }
        state.markDirty();
        sync(player);
        FarmBuilder.applyUpgrade(player.getServerWorld(), state.originX, state.originY, state.originZ, upg);
        player.sendMessage(Text.literal("§aСтроитель выполнил заказ: §e" + upg.displayName + "§a!"), false);
    }
}
