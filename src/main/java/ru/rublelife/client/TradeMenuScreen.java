package ru.rublelife.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import ru.rublelife.economy.ApartmentTier;
import ru.rublelife.economy.FarmUpgrade;
import ru.rublelife.entity.NpcRole;
import ru.rublelife.network.RubleLifePayloads;

public class TradeMenuScreen extends Screen {
    private final NpcRole role;

    public TradeMenuScreen(String roleId) {
        super(Text.literal(NpcRole.byId(roleId).title));
        this.role = NpcRole.byId(roleId);
    }

    private void send(String action, String arg, long amount) {
        ClientPlayNetworking.send(new RubleLifePayloads.ShopActionPayload(action, arg, amount));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 52;
        int bw = 240;

        switch (role) {
            case MEAT_BUYER -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Продать всё мясо, яйца, шерсть и молоко"), b -> send("sell_meat", "", 0))
                        .dimensions(cx - bw / 2, y, bw, 22).build());
            }
            case FISH_BUYER -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Продать всю рыбу из инвентаря"), b -> send("sell_fish", "", 0))
                        .dimensions(cx - bw / 2, y, bw, 22).build());
            }
            case ANIMAL_SELLER -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Купить курицу — 1500 ₽"), b -> send("buy_animal", "chicken", 0))
                        .dimensions(cx - bw / 2, y, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Купить свинью — 1800 ₽"), b -> send("buy_animal", "pig", 0))
                        .dimensions(cx - bw / 2, y + 24, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Купить овцу — 2200 ₽"), b -> send("buy_animal", "sheep", 0))
                        .dimensions(cx - bw / 2, y + 48, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Купить корову — 3500 ₽"), b -> send("buy_animal", "cow", 0))
                        .dimensions(cx - bw / 2, y + 72, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Купить лошадь — 6000 ₽"), b -> send("buy_animal", "horse", 0))
                        .dimensions(cx - bw / 2, y + 96, bw, 20).build());
            }
            case BUILDER -> {
                int i = 0;
                for (FarmUpgrade u : FarmUpgrade.values()) {
                    addDrawableChild(ButtonWidget.builder(Text.literal(u.displayName + " — " + u.price + " ₽"),
                                    b -> send("buy_upgrade", u.id, 0))
                            .dimensions(cx - bw / 2, y + i * 24, bw, 20).build());
                    i++;
                }
            }
            case GROCERY -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Работать смену (+350–600 ₽)"), b -> send("work_grocery", "", 0))
                        .dimensions(cx - bw / 2, y, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Яблоко (2 шт.) — 55 ₽"), b -> send("buy_grocery", "apple", 0))
                        .dimensions(cx - bw / 2, y + 26, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Морковь (2 шт.) — 50 ₽"), b -> send("buy_grocery", "carrot", 0))
                        .dimensions(cx - bw / 2, y + 50, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Хлеб (2 шт.) — 75 ₽"), b -> send("buy_grocery", "bread", 0))
                        .dimensions(cx - bw / 2, y + 74, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Жареная курица (2 шт.) — 95 ₽"), b -> send("buy_grocery", "cooked_chicken", 0))
                        .dimensions(cx - bw / 2, y + 98, bw, 20).build());
            }
            case HOSPITAL -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Купить лекарство и вылечиться — 250 ₽"), b -> send("heal", "", 0))
                        .dimensions(cx - bw / 2, y, bw, 22).build());
            }
            case CASINO -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Крутить слоты: 100 ₽"), b -> send("casino_spin", "", 100))
                        .dimensions(cx - bw / 2, y, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Крутить слоты: 500 ₽"), b -> send("casino_spin", "", 500))
                        .dimensions(cx - bw / 2, y + 24, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Крутить слоты: 2000 ₽"), b -> send("casino_spin", "", 2000))
                        .dimensions(cx - bw / 2, y + 48, bw, 20).build());
            }
            case ADMIN, BANK -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Взять кредит: 10 000 ₽ (+10%)"), b -> send("take_credit", "", 10_000))
                        .dimensions(cx - bw / 2, y, bw, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Оплатить кредит: 5 000 ₽"), b -> send("repay_credit", "", 5_000))
                        .dimensions(cx - bw / 2, y + 24, bw, 20).build());
                int i = 0;
                for (ApartmentTier t : ApartmentTier.values()) {
                    addDrawableChild(ButtonWidget.builder(Text.literal(t.displayName + " — " + t.price + " ₽"),
                                    b -> send("buy_apartment", t.id, 0))
                            .dimensions(cx - 135, y + 54 + i * 22, 270, 20).build());
                    i++;
                }
            }
            default -> {}
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> this.close())
                .dimensions(cx - 60, this.height - 34, 120, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0xFFD700);
        String bal = "Баланс: " + RubleLifeClient.clientBalance + " ₽  |  Долг: " + RubleLifeClient.clientDebt + " ₽";
        context.drawCenteredTextWithShadow(this.textRenderer, bal, this.width / 2, 34, 0x55FF55);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
