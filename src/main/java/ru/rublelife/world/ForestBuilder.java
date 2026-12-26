package ru.rublelife.world;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;

public class ForestBuilder {
    public static void buildMixedForestAround(ServerWorld w, int ox, int oy, int oz) {
        // Dense mixed forest frame around farm, market, and city
        Block[] ground = {Blocks.GRASS_BLOCK, Blocks.PODZOL, Blocks.MOSS_BLOCK, Blocks.COARSE_DIRT};
        Block[] flowers = {Blocks.POPPY, Blocks.OXEYE_DAISY, Blocks.DANDELION, Blocks.CORNFLOWER, Blocks.FERN, Blocks.SHORT_GRASS, Blocks.LILY_OF_THE_VALLEY};

        for (int x = ox - 38; x <= ox + 255; x += 2) {
            for (int z = oz - 48; z <= oz + 65; z += 2) {
                boolean insideFarm = (x >= ox - 24 && x <= ox + 32 && z >= oz - 24 && z <= oz + 28);
                boolean insideMarket = (x >= ox + 45 && x <= ox + 98 && z >= oz - 26 && z <= oz + 26);
                boolean insideCity = (x >= ox + 125 && x <= ox + 235 && z >= oz - 40 && z <= oz + 45);
                boolean insideRoad = (Math.abs(z - oz) <= 3 && x >= ox + 28 && x <= ox + 135);
                if (insideFarm || insideMarket || insideCity || insideRoad) continue;

                setGroundPatch(w, x, oy - 1, z, ground[BuildUtils.RNG.nextInt(ground.length)]);
                if (BuildUtils.RNG.nextInt(100) < 22) {
                    buildTree(w, x, oy, z, BuildUtils.RNG.nextInt(4));
                } else if (BuildUtils.RNG.nextInt(100) < 35) {
                    BuildUtils.set(w, x, oy, z, flowers[BuildUtils.RNG.nextInt(flowers.length)]);
                } else if (BuildUtils.RNG.nextInt(100) < 4) {
                    // Fallen log / stump / mushrooms
                    BuildUtils.set(w, x, oy, z, Blocks.OAK_LOG);
                    BuildUtils.set(w, x + 1, oy, z, Blocks.OAK_LOG);
                    BuildUtils.set(w, x, oy + 1, z, BuildUtils.RNG.nextBoolean() ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM);
                }
            }
        }
    }

    private static void setGroundPatch(ServerWorld w, int x, int y, int z, Block b) {
        BuildUtils.set(w, x, y, z, b);
        if (BuildUtils.RNG.nextBoolean()) BuildUtils.set(w, x + 1, y, z, b);
        if (BuildUtils.RNG.nextBoolean()) BuildUtils.set(w, x, y, z + 1, b);
    }

    private static void buildTree(ServerWorld w, int x, int y, int z, int type) {
        Block log;
        Block leaves;
        int height;
        switch (type) {
            case 0 -> { log = Blocks.OAK_LOG; leaves = Blocks.OAK_LEAVES; height = 5 + BuildUtils.RNG.nextInt(2); }
            case 1 -> { log = Blocks.BIRCH_LOG; leaves = Blocks.BIRCH_LEAVES; height = 5 + BuildUtils.RNG.nextInt(3); }
            case 2 -> { log = Blocks.SPRUCE_LOG; leaves = Blocks.SPRUCE_LEAVES; height = 7 + BuildUtils.RNG.nextInt(3); }
            default -> { log = Blocks.DARK_OAK_LOG; leaves = Blocks.DARK_OAK_LEAVES; height = 6 + BuildUtils.RNG.nextInt(2); }
        }
        for (int i = 0; i < height; i++) {
            BuildUtils.set(w, x, y + i, z, log);
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = height - 2; dy <= height + 1; dy++) {
                    if (Math.abs(dx) + Math.abs(dz) <= (dy == height + 1 ? 1 : 3)) {
                        BuildUtils.set(w, x + dx, y + dy, z + dz, leaves);
                    }
                }
            }
        }
    }
}
