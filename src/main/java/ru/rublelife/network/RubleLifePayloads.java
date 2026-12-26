package ru.rublelife.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.rublelife.RubleLifeMod;
import ru.rublelife.economy.EconomyService;

public class RubleLifePayloads {
    public record BalanceSyncPayload(long balance, long loanDebt, int ownedApartments) implements CustomPayload {
        public static final Id<BalanceSyncPayload> ID = new Id<>(RubleLifeMod.id("balance_sync"));
        public static final PacketCodec<RegistryByteBuf, BalanceSyncPayload> CODEC = PacketCodec.tuple(
                PacketCodecs.VAR_LONG, BalanceSyncPayload::balance,
                PacketCodecs.VAR_LONG, BalanceSyncPayload::loanDebt,
                PacketCodecs.VAR_INT, BalanceSyncPayload::ownedApartments,
                BalanceSyncPayload::new
        );
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record OpenShopPayload(String roleId) implements CustomPayload {
        public static final Id<OpenShopPayload> ID = new Id<>(RubleLifeMod.id("open_shop"));
        public static final PacketCodec<RegistryByteBuf, OpenShopPayload> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, OpenShopPayload::roleId,
                OpenShopPayload::new
        );
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record ShopActionPayload(String action, String arg, long amount) implements CustomPayload {
        public static final Id<ShopActionPayload> ID = new Id<>(RubleLifeMod.id("shop_action"));
        public static final PacketCodec<RegistryByteBuf, ShopActionPayload> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, ShopActionPayload::action,
                PacketCodecs.STRING, ShopActionPayload::arg,
                PacketCodecs.VAR_LONG, ShopActionPayload::amount,
                ShopActionPayload::new
        );
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public static void registerCommon() {
        PayloadTypeRegistry.playS2C().register(BalanceSyncPayload.ID, BalanceSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenShopPayload.ID, OpenShopPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ShopActionPayload.ID, ShopActionPayload.CODEC);
    }

    public static void registerServerHandlers() {
        ServerPlayNetworking.registerGlobalReceiver(ShopActionPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                switch (payload.action()) {
                    case "sell_meat" -> EconomyService.sellAllMatching(player, EconomyService.MEAT_FARM_PRICES, "Мясо/Ферма");
                    case "sell_fish" -> EconomyService.sellAllMatching(player, EconomyService.FISH_PRICES, "Рыба");
                    case "buy_animal" -> EconomyService.buyAnimal(player, payload.arg());
                    case "buy_upgrade" -> EconomyService.buyFarmUpgrade(player, payload.arg());
                    case "buy_grocery" -> EconomyService.buyGrocery(player, payload.arg());
                    case "work_grocery" -> EconomyService.workGroceryShift(player);
                    case "heal" -> EconomyService.healAtHospital(player);
                    case "casino_spin" -> EconomyService.spinCasino(player, payload.amount());
                    case "take_credit" -> EconomyService.takeCredit(player, payload.amount());
                    case "repay_credit" -> EconomyService.repayCredit(player, payload.amount());
                    case "buy_apartment" -> EconomyService.buyApartment(player, payload.arg());
                    default -> {}
                }
            });
        });
    }

    public static void sendBalanceSync(ServerPlayerEntity player, long balance, long debt, int apartments) {
        ServerPlayNetworking.send(player, new BalanceSyncPayload(balance, debt, apartments));
    }

    public static void sendOpenShop(ServerPlayerEntity player, String roleId) {
        ServerPlayNetworking.send(player, new OpenShopPayload(roleId));
    }
}
