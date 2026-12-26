package ru.rublelife.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.VillagerEntityRenderer;
import ru.rublelife.entity.ModEntities;
import ru.rublelife.network.RubleLifePayloads;

public class RubleLifeClient implements ClientModInitializer {
    public static long clientBalance = 500L;
    public static long clientDebt = 0L;
    public static int clientApartments = 0;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.TOWN_NPC, ctx -> new TownNpcRenderer(ctx));

        ClientPlayNetworking.registerGlobalReceiver(RubleLifePayloads.BalanceSyncPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                clientBalance = payload.balance();
                clientDebt = payload.loanDebt();
                clientApartments = payload.ownedApartments();
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(RubleLifePayloads.OpenShopPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                MinecraftClient.getInstance().setScreen(new TradeMenuScreen(payload.roleId()));
            });
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            var mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            String text = "§eБаланс: §a" + clientBalance + " ₽";
            if (clientDebt > 0) text += "  §cДолг: " + clientDebt + " ₽";
            drawContext.fill(6, 6, 12 + mc.textRenderer.getWidth(text), 20, 0x88000000);
            drawContext.drawTextWithShadow(mc.textRenderer, text, 9, 9, 0xFFFFFF);
        });
    }
}
