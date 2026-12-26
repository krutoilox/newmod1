package ru.rublelife.world;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;

public class RiverBuilder {
    public static void buildFarmRiverAndBridge(ServerWorld w, int ox, int oy, int oz) {
        // Winding river in front of the farm
        for (int x = ox - 28; x <= ox + 36; x++) {
            int centerZ = oz + 22 + (int) Math.round(Math.sin(x * 0.14) * 2.5);
            for (int dz = -3; dz <= 3; dz++) {
                int z = centerZ + dz;
                if (Math.abs(dz) <= 2) {
                    Block bed = switch (BuildUtils.RNG.nextInt(5)) {
                        case 0 -> Blocks.GRAVEL;
                        case 1 -> Blocks.SAND;
                        case 2 -> Blocks.CLAY;
                        case 3 -> Blocks.COBBLESTONE;
                        default -> Blocks.MOSSY_COBBLESTONE;
                    };
                    BuildUtils.set(w, x, oy - 3, z, bed);
                    BuildUtils.set(w, x, oy - 2, z, Blocks.WATER);
                    BuildUtils.set(w, x, oy - 1, z, Blocks.WATER);
                    BuildUtils.set(w, x, oy, z, Blocks.AIR);
                    if (BuildUtils.RNG.nextInt(4) == 0) {
                        BuildUtils.set(w, x, oy - 2, z, Blocks.SEAGRASS);
                    }
                } else {
                    BuildUtils.set(w, x, oy - 1, z, BuildUtils.RNG.nextBoolean() ? Blocks.GRAVEL : Blocks.SAND);
                    if (BuildUtils.RNG.nextInt(3) == 0) {
                        BuildUtils.set(w, x, oy, z, BuildUtils.RNG.nextBoolean() ? Blocks.TALL_GRASS : Blocks.POPPY);
                    }
                }
            }
        }

        // Arched wooden bridge (3-4 blocks wide) leading straight to farm entrance
        int bx = ox + 5;
        for (int z = oz + 18; z <= oz + 26; z++) {
            int distFromMid = Math.abs(z - (oz + 22));
            int bridgeY = distFromMid <= 1 ? oy + 1 : oy;
            for (int dx = 0; dx <= 3; dx++) {
                BuildUtils.set(w, bx + dx, bridgeY - 1, z, Blocks.OAK_PLANKS);
                if (dx == 0 || dx == 3) {
                    BuildUtils.set(w, bx + dx, bridgeY, z, Blocks.OAK_FENCE);
                } else {
                    BuildUtils.set(w, bx + dx, bridgeY, z, Blocks.AIR);
                }
            }
        }
        BuildUtils.placeLampPost(w, bx, oy, oz + 18, Blocks.SPRUCE_FENCE, Blocks.STONE_BRICKS);
        BuildUtils.placeLampPost(w, bx + 3, oy, oz + 26, Blocks.SPRUCE_FENCE, Blocks.STONE_BRICKS);
    }

    public static void buildCityRiver(ServerWorld w, int ox, int oy, int oz) {
        for (int z = oz - 45; z <= oz + 45; z++) {
            int centerX = ox + 240 + (int) Math.round(Math.cos(z * 0.1) * 3.0);
            for (int dx = -4; dx <= 4; dx++) {
                BuildUtils.set(w, centerX + dx, oy - 3, z, dx % 2 == 0 ? Blocks.SAND : Blocks.GRAVEL);
                BuildUtils.set(w, centerX + dx, oy - 2, z, Blocks.WATER);
                BuildUtils.set(w, centerX + dx, oy - 1, z, Blocks.WATER);
                BuildUtils.set(w, centerX + dx, oy, z, Blocks.AIR);
            }
        }
    }
}
