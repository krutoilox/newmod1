package ru.farmlife;

import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;

import java.util.Optional;

/** Vanilla merchant offers: strictly 1 unit per offer where possible. */
public final class FarmMarketTrades {
    private FarmMarketTrades() {}

    public static void addFarmBuyerOffers(VillagerEntity villager) {
        TradeOfferList offers = villager.getOffers();
        if (!offers.isEmpty()) return;

        // Продажа 1 единицы товара за изумруды
        addSellOne(offers, Items.EGG, 1);
        addSellOne(offers, Items.WHEAT, 1);
        addSellOne(offers, Items.POTATO, 1);
        addSellOne(offers, Items.CARROT, 1);
        addSellOne(offers, Items.BEETROOT, 1);
        addSellOne(offers, Items.CHICKEN, 2);
        addSellOne(offers, Items.BEEF, 2);
        addSellOne(offers, Items.MUTTON, 2);
        addSellOne(offers, Items.WHITE_WOOL, 1);
        addSellOne(offers, Items.COD, 1);
        addSellOne(offers, Items.SALMON, 2);
        addSellOne(offers, Items.PUMPKIN, 2);
        addSellOne(offers, Items.MELON_SLICE, 1);
        addSellOne(offers, Items.SWEET_BERRIES, 1);
    }

    public static void addSeedSellerOffers(VillagerEntity villager) {
        TradeOfferList offers = villager.getOffers();
        if (!offers.isEmpty()) return;

        // Покупка 1 единицы товара за изумруды
        addBuyOne(offers, Items.WHEAT_SEEDS, 1);
        addBuyOne(offers, Items.POTATO, 1);
        addBuyOne(offers, Items.CARROT, 1);
        addBuyOne(offers, Items.BEETROOT_SEEDS, 1);
        addBuyOne(offers, Items.PUMPKIN_SEEDS, 1);
        addBuyOne(offers, Items.MELON_SEEDS, 1);
        addBuyOne(offers, Items.BONE_MEAL, 1);
        addBuyOne(offers, Items.OAK_SAPLING, 1);
        addBuyOne(offers, Items.BIRCH_SAPLING, 1);
    }

    private static void addSellOne(TradeOfferList offers, Item item, int emeralds) {
        offers.add(new TradeOffer(
                new TradedItem(item, 1),
                Optional.empty(),
                new ItemStack(Items.EMERALD, emeralds),
                9999, 0, 0.0f
        ));
    }

    private static void addBuyOne(TradeOfferList offers, Item item, int emeralds) {
        offers.add(new TradeOffer(
                new TradedItem(Items.EMERALD, emeralds),
                Optional.empty(),
                new ItemStack(item, 1),
                9999, 0, 0.0f
        ));
    }
}
