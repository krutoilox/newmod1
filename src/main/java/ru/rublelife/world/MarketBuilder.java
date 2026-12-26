package ru.rublelife.world;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import ru.rublelife.entity.NpcRole;

public class MarketBuilder {
    public static void buildMarket(ServerWorld w, int mx, int my, int mz) {
        int x1 = mx, x2 = mx + 44, z1 = mz - 20, z2 = mz + 20;
        // Cobble & stone-brick plaza paving
        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                Block p = switch (BuildUtils.RNG.nextInt(4)) {
                    case 0 -> Blocks.STONE_BRICKS;
                    case 1 -> Blocks.ANDESITE;
                    case 2 -> Blocks.COBBLESTONE;
                    default -> Blocks.GRAVEL;
                };
                BuildUtils.set(w, x, my - 1, z, p);
                BuildUtils.fill(w, x, my, z, x, my + 12, z, Blocks.AIR);
            }
        }

        // Fence perimeter with 2 exits (west -> farm, east -> city)
        for (int x = x1; x <= x2; x++) {
            BuildUtils.set(w, x, my, z1, Blocks.OAK_FENCE);
            BuildUtils.set(w, x, my, z2, Blocks.OAK_FENCE);
        }
        for (int z = z1; z <= z2; z++) {
            if (Math.abs(z - mz) > 2) {
                BuildUtils.set(w, x1, my, z, Blocks.OAK_FENCE);
                BuildUtils.set(w, x2, my, z, Blocks.OAK_FENCE);
            }
        }

        // 4 main market stalls with colorful awnings & NPC traders
        buildStall(w, mx + 8, my, mz - 10, Blocks.RED_WOOL, Blocks.WHITE_WOOL, NpcRole.MEAT_BUYER);
        buildStall(w, mx + 18, my, mz - 10, Blocks.GREEN_WOOL, Blocks.WHITE_WOOL, NpcRole.ANIMAL_SELLER);
        buildStall(w, mx + 8, my, mz + 6, Blocks.BLUE_WOOL, Blocks.WHITE_WOOL, NpcRole.FISH_BUYER);
        buildStall(w, mx + 18, my, mz + 6, Blocks.YELLOW_WOOL, Blocks.WHITE_WOOL, NpcRole.BUILDER);

        // 6 small wooden villager houses with beds
        int[][] houses = {
            {mx + 28, mz - 16}, {mx + 35, mz - 16},
            {mx + 28, mz - 6},  {mx + 35, mz - 6},
            {mx + 28, mz + 6},  {mx + 35, mz + 6}
        };
        for (int[] h : houses) {
            buildSmallHouse(w, h[0], my, h[1]);
        }

        // Central street lamps
        BuildUtils.placeLampPost(w, mx + 14, my, mz, Blocks.OAK_FENCE, Blocks.STONE_BRICKS);
        BuildUtils.placeLampPost(w, mx + 24, my, mz, Blocks.OAK_FENCE, Blocks.STONE_BRICKS);

        // Road from market -> city
        for (int x = x2; x <= mx + 80; x++) {
            for (int dz = -2; dz <= 2; dz++) {
                BuildUtils.set(w, x, my - 1, mz + dz, Blocks.STONE_BRICKS);
            }
        }
    }

    private static void buildStall(ServerWorld w, int sx, int sy, int sz, Block c1, Block c2, NpcRole role) {
        for (int x = sx; x <= sx + 5; x++) {
            BuildUtils.set(w, x, sy, sz + 3, Blocks.OAK_PLANKS);
            BuildUtils.set(w, x, sy + 3, sz, (x % 2 == 0) ? c1 : c2);
            BuildUtils.set(w, x, sy + 3, sz + 1, (x % 2 == 0) ? c1 : c2);
            BuildUtils.set(w, x, sy + 3, sz + 2, (x % 2 == 0) ? c1 : c2);
            BuildUtils.set(w, x, sy + 3, sz + 3, (x % 2 == 0) ? c1 : c2);
        }
        BuildUtils.set(w, sx, sy, sz, Blocks.OAK_FENCE);
        BuildUtils.set(w, sx, sy + 1, sz, Blocks.OAK_FENCE);
        BuildUtils.set(w, sx, sy + 2, sz, Blocks.OAK_FENCE);
        BuildUtils.set(w, sx + 5, sy, sz, Blocks.OAK_FENCE);
        BuildUtils.set(w, sx + 5, sy + 1, sz, Blocks.OAK_FENCE);
        BuildUtils.set(w, sx + 5, sy + 2, sz, Blocks.OAK_FENCE);
        BuildUtils.set(w, sx + 2, sy + 2, sz + 3, Blocks.LANTERN);
        BuildUtils.set(w, sx + 1, sy, sz + 1, Blocks.BARREL);
        BuildUtils.spawnNpc(w, sx + 2.5, sy, sz + 1.5, role);
    }

    private static void buildSmallHouse(ServerWorld w, int x, int y, int z) {
        BuildUtils.hollowBox(w, x, y, z, x + 5, y + 3, z + 5, Blocks.OAK_PLANKS);
        BuildUtils.fill(w, x, y + 4, z, x + 5, y + 4, z + 5, Blocks.SPRUCE_SLAB);
        BuildUtils.set(w, x + 2, y, z + 5, Blocks.AIR);
        BuildUtils.set(w, x + 2, y + 1, z + 5, Blocks.AIR);
        BuildUtils.set(w, x + 1, y, z + 1, Blocks.RED_BED);
        BuildUtils.set(w, x + 4, y + 2, z + 1, Blocks.LANTERN);
    }
}
