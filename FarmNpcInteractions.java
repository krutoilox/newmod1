package ru.farmlife;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

/** Server-side interaction menus for Farm Life villagers (strictly separating BUY and SELL). */
public final class FarmNpcInteractions {
    private FarmNpcInteractions() {}

    public static void register() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity serverPlayer)
                    || !(entity instanceof VillagerEntity villager) || !villager.hasCustomName()) {
                return ActionResult.PASS;
            }
            String name = villager.getCustomName().getString().toLowerCase();

            // СКУПКА (продаём мы -> получаем рубли за 1 ед.)
            if (name.contains("скупщик") || name.contains("иван") || name.contains("скупка")) {
                FarmGui.openSell(serverPlayer);
                return ActionResult.SUCCESS;
            }
            // ПОКУПКА СЕМЯН (платим мы за 1 ед.)
            if (name.contains("семена") || name.contains("алексей")) {
                FarmGui.openBuyShop(serverPlayer, "seeds");
                return ActionResult.SUCCESS;
            }
            // ПОКУПКА ПРОДУКТОВ (платим мы за 1 ед.)
            if (name.contains("продукты") || name.contains("мария") || name.contains("игорь") || name.contains("дарья") || name.contains("продавец еды")) {
                FarmGui.openBuyShop(serverPlayer, "food");
                return ActionResult.SUCCESS;
            }
            // КАЗИНО
            if (name.contains("казино") || name.contains("виктор") || name.contains("крупье")) {
                FarmGui.openCasino(serverPlayer);
                return ActionResult.SUCCESS;
            }
            // НЕДВИЖИМОСТЬ / АДМИНИСТРАЦИЯ
            if (name.contains("марина") || name.contains("недвижимост") || name.contains("администрация") || name.contains("мэр")) {
                FarmGui.openProperties(serverPlayer);
                return ActionResult.SUCCESS;
            }
            // ПОЛИЦИЯ
            if (name.contains("полици") || name.contains("сергей")) {
                say(serverPlayer,
                        "§9Сергей, начальник полиции: §fОтделение работает в штатном режиме.",
                        "§eУстроиться: /farm job join police • Смена: /farm work",
                        "§7Все профессии: /farm job list");
                return ActionResult.SUCCESS;
            }
            // БОЛЬНИЦА
            if (name.contains("больниц") || name.contains("елена") || name.contains("регистратура")) {
                serverPlayer.setHealth(serverPlayer.getMaxHealth());
                serverPlayer.getHungerManager().setFoodLevel(20);
                say(serverPlayer,
                        "§cЕлена, главврач: §fВаше здоровье и силы восстановлены!",
                        "§eПрофессия медика: /farm job join doctor • Смена: /farm work");
                return ActionResult.SUCCESS;
            }
            // БАНК
            if (name.contains("банк") || name.contains("анна")) {
                say(serverPlayer,
                        "§bАнна, банковский консультант: §fБанк выдаёт займы на развитие фермы и города.",
                        "§eКредиты: micro (5 000 ₽), consumer (25 000 ₽), farm (100 000 ₽).",
                        "§7Взять: /farm loan take <тип> • Статус: /farm loan status • Вернуть: /farm loan repay <сумма>");
                return ActionResult.SUCCESS;
            }
            // КИНОТЕАТР / КАФЕ
            if (name.contains("кинотеатр") || name.contains("дмитрий") || name.contains("кафе") || name.contains("официант")) {
                FarmGui.openBuyShop(serverPlayer, "food");
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    private static void say(ServerPlayerEntity player, String... lines) {
        for (String line : lines) player.sendMessage(Text.literal(line), false);
    }
}
