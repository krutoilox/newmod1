package ru.rublelife.world;

import net.minecraft.server.world.ServerWorld;
import ru.rublelife.RubleLifeMod;

public class WorldLayoutGenerator {
    public static void generateAll(ServerWorld world, int ox, int oy, int oz) {
        RubleLifeMod.LOGGER.info("Генерация мира RubleLife в точке ({}, {}, {})...", ox, oy, oz);
        FarmBuilder.buildFarm(world, ox, oy, oz);
        RiverBuilder.buildFarmRiverAndBridge(world, ox, oy, oz);
        MarketBuilder.buildMarket(world, ox + 55, oy, oz);
        CityBuilder.buildEuropeanCity(world, ox, oy, oz);
        RiverBuilder.buildCityRiver(world, ox, oy, oz);
        ForestBuilder.buildMixedForestAround(world, ox, oy, oz);
        RubleLifeMod.LOGGER.info("Генерация фермы, рынка, европейского города и леса завершена!");
    }
}
