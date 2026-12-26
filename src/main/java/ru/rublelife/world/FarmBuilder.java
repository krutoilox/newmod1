package ru.rublelife.world;

import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import ru.rublelife.economy.FarmUpgrade;

public class FarmBuilder {
    public static void buildFarm(ServerWorld w, int ox, int oy, int oz) {
        // 1. Natural terrain flattening & textured ground
        for (int x = ox - 24; x <= ox + 30; x++) {
            for (int z = oz - 22; z <= oz + 20; z++) {
                BuildUtils.set(w, x, oy - 1, z, Blocks.GRASS_BLOCK);
                BuildUtils.fill(w, x, oy, z, x, oy + 14, z, Blocks.AIR);
            }
        }

        // 2. Main cozy 2-story farm house (12x11, raised stone foundation, oak/spruce logs, dark spruce roof, chimney)
        buildMainHouse(w, ox, oy, oz);

        // 3. Open-type barn left of house (11x8)
        buildOpenBarn(w, ox - 15, oy, oz + 1);

        // 4. Chicken coop + 5x5 fenced pen with 1 chicken + empty pen (10 blocks from house)
        buildCoopAndPens(w, ox + 15, oy, oz - 10);

        // 5. Garden beds (5 blocks from door, 6-9 blocks long, irrigation ditches, farmer's corner, awning)
        buildGarden(w, ox + 2, oy, oz + 11);

        // 6. Tool shed, well, woodshed, greenhouse, outdoor campfire seating
        buildFarmExtras(w, ox - 14, oy, oz - 14);

        // 7. Spruce fence perimeter + ornate gate + multi-stone paths + stone lanterns
        buildPerimeterAndPaths(w, ox, oy, oz);
    }

    private static void buildMainHouse(ServerWorld w, int ox, int oy, int oz) {
        int x1 = ox, z1 = oz, x2 = ox + 11, z2 = oz + 10;
        // Stone brick & cobble raised foundation
        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                BuildUtils.set(w, x, oy - 1, z, (x + z) % 2 == 0 ? Blocks.STONE_BRICKS : Blocks.COBBLESTONE);
                BuildUtils.set(w, x, oy, z, Blocks.OAK_PLANKS);
            }
        }
        // Walls: floor 1 + floor 2
        BuildUtils.hollowBox(w, x1, oy + 1, z1, x2, oy + 4, z2, Blocks.OAK_PLANKS);
        BuildUtils.fill(w, x1 + 1, oy + 4, z1 + 1, x2 - 1, oy + 4, z2 - 1, Blocks.SPRUCE_PLANKS);
        BuildUtils.hollowBox(w, x1, oy + 5, z1, x2, oy + 8, z2, Blocks.OAK_PLANKS);

        // Oak & spruce corner logs
        for (int y = oy; y <= oy + 8; y++) {
            BuildUtils.set(w, x1, y, z1, Blocks.OAK_LOG);
            BuildUtils.set(w, x2, y, z1, Blocks.OAK_LOG);
            BuildUtils.set(w, x1, y, z2, Blocks.OAK_LOG);
            BuildUtils.set(w, x2, y, z2, Blocks.OAK_LOG);
        }
        // Steep dark spruce gable roof with overhang
        for (int step = 0; step <= 6; step++) {
            BuildUtils.fill(w, x1 - 1, oy + 8 + step, z1 + step - 1, x2 + 1, oy + 8 + step, z1 + step - 1, Blocks.DARK_OAK_STAIRS);
            BuildUtils.fill(w, x1 - 1, oy + 8 + step, z2 - step + 1, x2 + 1, oy + 8 + step, z2 - step + 1, Blocks.DARK_OAK_STAIRS);
        }
        BuildUtils.fill(w, x1 - 1, oy + 14, z1 + 5, x2 + 1, oy + 14, z2 - 5, Blocks.DARK_OAK_SLAB);

        // Chimney with campfire smoke
        BuildUtils.fill(w, x2 - 2, oy + 1, z1 + 1, x2 - 2, oy + 15, z1 + 1, Blocks.COBBLESTONE);
        BuildUtils.set(w, x2 - 2, oy + 15, z1 + 1, Blocks.CAMPFIRE);
        BuildUtils.set(w, x2 - 2, oy + 16, z1 + 1, Blocks.SPRUCE_TRAPDOOR);

        // Vines, porch, door, windows, lanterns & flower boxes
        BuildUtils.set(w, x1 + 5, oy + 1, z2, Blocks.AIR);
        BuildUtils.set(w, x1 + 5, oy + 2, z2, Blocks.AIR);
        BuildUtils.set(w, x1 + 5, oy + 1, z2, Blocks.OAK_DOOR);
        BuildUtils.set(w, x1 + 4, oy + 2, z2 + 1, Blocks.LANTERN);
        BuildUtils.set(w, x1 + 6, oy + 2, z2 + 1, Blocks.LANTERN);
        BuildUtils.set(w, x1 + 5, oy, z2 + 1, Blocks.OAK_STAIRS);
        BuildUtils.set(w, x1 + 2, oy + 2, z2, Blocks.GLASS_PANE);
        BuildUtils.set(w, x1 + 3, oy + 2, z2, Blocks.GLASS_PANE);
        BuildUtils.set(w, x1 + 8, oy + 2, z2, Blocks.GLASS_PANE);
        BuildUtils.set(w, x1 + 9, oy + 2, z2, Blocks.GLASS_PANE);
        BuildUtils.set(w, x1 + 2, oy + 1, z2 + 1, Blocks.POTTED_POPPY);
        BuildUtils.set(w, x1 + 8, oy + 1, z2 + 1, Blocks.POTTED_OXEYE_DAISY);
        BuildUtils.set(w, x1, oy + 5, z1 + 4, Blocks.VINE);
        BuildUtils.set(w, x1, oy + 4, z1 + 4, Blocks.VINE);

        // Interior rooms: Kitchen (fridge + furnaces), Living room (fireplace + sofa), Pantry (chests), Bathroom, Bedroom (2 beds)
        // Kitchen
        BuildUtils.set(w, x1 + 1, oy + 1, z1 + 1, Blocks.IRON_BLOCK); // fridge
        BuildUtils.set(w, x1 + 1, oy + 2, z1 + 1, Blocks.IRON_BLOCK);
        BuildUtils.set(w, x1 + 2, oy + 1, z1 + 1, Blocks.FURNACE);
        BuildUtils.set(w, x1 + 3, oy + 1, z1 + 1, Blocks.SMOKER);
        BuildUtils.set(w, x1 + 4, oy + 1, z1 + 1, Blocks.BARREL);
        BuildUtils.set(w, x1 + 2, oy + 1, z1 + 3, Blocks.OAK_PLANKS); // dining table
        // Pantry chests
        BuildUtils.placeChest(w, x2 - 1, oy + 1, z1 + 2, new ItemStack(Items.BREAD, 4), new ItemStack(Items.WHEAT_SEEDS, 12));
        BuildUtils.placeChest(w, x2 - 1, oy + 1, z1 + 3, new ItemStack(Items.APPLE, 4), new ItemStack(Items.TORCH, 16));
        // Living room sofa & carpet
        BuildUtils.fill(w, x1 + 6, oy + 1, z2 - 2, x1 + 8, oy + 1, z2 - 2, Blocks.RED_CARPET);
        BuildUtils.set(w, x1 + 6, oy + 1, z2 - 3, Blocks.SPRUCE_STAIRS);
        BuildUtils.set(w, x1 + 7, oy + 1, z2 - 3, Blocks.SPRUCE_STAIRS);
        // Bathroom (tub + sink)
        BuildUtils.set(w, x2 - 1, oy + 1, z2 - 1, Blocks.WATER_CAULDRON);
        BuildUtils.set(w, x2 - 2, oy + 1, z2 - 1, Blocks.QUARTZ_STAIRS);
        // Second floor bedroom with 2 beds
        BuildUtils.set(w, x1 + 2, oy + 5, z1 + 2, Blocks.RED_BED);
        BuildUtils.set(w, x1 + 4, oy + 5, z1 + 2, Blocks.BLUE_BED);
        BuildUtils.set(w, x1 + 6, oy + 5, z1 + 2, Blocks.BOOKSHELF);
        BuildUtils.set(w, x1 + 7, oy + 5, z1 + 2, Blocks.LANTERN);
        BuildUtils.set(w, x1 + 8, oy + 5, z1 + 2, Blocks.CRAFTING_TABLE);
        // Ladder between floors
        for (int y = oy + 1; y <= oy + 5; y++) {
            BuildUtils.set(w, x1 + 1, y, z2 - 2, Blocks.LADDER);
        }
    }

    private static void buildOpenBarn(ServerWorld w, int bx, int by, int bz) {
        int x2 = bx + 11, z2 = bz + 8;
        BuildUtils.fill(w, bx, by - 1, bz, x2, by - 1, z2, Blocks.COARSE_DIRT);
        for (int y = by; y <= by + 4; y++) {
            BuildUtils.set(w, bx, y, bz, Blocks.SPRUCE_LOG);
            BuildUtils.set(w, x2, y, bz, Blocks.SPRUCE_LOG);
            BuildUtils.set(w, bx, y, z2, Blocks.SPRUCE_LOG);
            BuildUtils.set(w, x2, y, z2, Blocks.SPRUCE_LOG);
        }
        BuildUtils.fill(w, bx, by, bz, x2, by + 3, bz, Blocks.OAK_PLANKS); // back wall
        BuildUtils.fill(w, bx - 1, by + 4, bz - 1, x2 + 1, by + 4, z2 + 1, Blocks.SPRUCE_SLAB);
        // Hay bales, feed barrels, workbench, grindstone, tool chests
        BuildUtils.fill(w, bx + 2, by, bz + 2, bx + 3, by + 1, bz + 3, Blocks.HAY_BLOCK);
        BuildUtils.set(w, bx + 5, by, bz + 2, Blocks.BARREL);
        BuildUtils.set(w, bx + 6, by, bz + 2, Blocks.GRINDSTONE);
        BuildUtils.set(w, bx + 7, by, bz + 2, Blocks.CRAFTING_TABLE);
        BuildUtils.placeChest(w, bx + 9, by, bz + 2, new ItemStack(Items.WHEAT, 8), new ItemStack(Items.IRON_HOE, 1));
        BuildUtils.set(w, bx + 5, by + 3, bz + 5, Blocks.LANTERN);
    }

    private static void buildCoopAndPens(ServerWorld w, int px, int py, int pz) {
        // 5x5 fenced pen with 1 chicken
        for (int x = px; x <= px + 5; x++) {
            for (int z = pz; z <= pz + 5; z++) {
                if (x == px || x == px + 5 || z == pz || z == pz + 5) {
                    BuildUtils.set(w, x, py, z, Blocks.OAK_FENCE);
                }
            }
        }
        BuildUtils.set(w, px + 2, py, pz + 5, Blocks.OAK_FENCE_GATE);
        // Small wooden coop corner
        BuildUtils.fill(w, px + 1, py, pz + 1, px + 2, py + 1, pz + 2, Blocks.SPRUCE_PLANKS);
        BuildUtils.set(w, px + 1, py + 2, pz + 1, Blocks.SPRUCE_SLAB);
        var chicken = EntityType.CHICKEN.create(w);
        if (chicken != null) {
            chicken.refreshPositionAndAngles(px + 3.5, py, pz + 3.5, 0, 0);
            w.spawnEntity(chicken);
        }

        // Adjacent empty fenced pen (5x5)
        int ex = px + 7;
        for (int x = ex; x <= ex + 5; x++) {
            for (int z = pz; z <= pz + 5; z++) {
                if (x == ex || x == ex + 5 || z == pz || z == pz + 5) {
                    BuildUtils.set(w, x, py, z, Blocks.SPRUCE_FENCE);
                }
            }
        }
        BuildUtils.set(w, ex + 2, py, pz + 5, Blocks.SPRUCE_FENCE_GATE);
        BuildUtils.set(w, ex + 1, py, pz + 1, Blocks.HAY_BLOCK);
        BuildUtils.set(w, ex + 4, py, pz + 1, Blocks.WATER_CAULDRON);
    }

    private static void buildGarden(ServerWorld w, int gx, int gy, int gz) {
        // 7x5 fenced garden with awning & irrigation canal
        for (int x = gx; x <= gx + 8; x++) {
            for (int z = gz; z <= gz + 5; z++) {
                if (x == gx || x == gx + 8 || z == gz || z == gz + 5) {
                    BuildUtils.set(w, x, gy, z, Blocks.OAK_FENCE);
                } else if (z == gz + 2) {
                    BuildUtils.set(w, x, gy - 1, z, Blocks.WATER);
                } else {
                    BuildUtils.set(w, x, gy - 1, z, Blocks.FARMLAND);
                    BuildUtils.setState(w, x, gy, z, Blocks.WHEAT.getDefaultState().with(CropBlock.AGE, BuildUtils.RNG.nextInt(8)));
                }
            }
        }
        BuildUtils.set(w, gx + 4, gy, gz, Blocks.OAK_FENCE_GATE);
        // Farmer's corner with chests & hay bale + awning
        BuildUtils.placeChest(w, gx + 9, gy, gz + 1, new ItemStack(Items.WHEAT_SEEDS, 16), new ItemStack(Items.BONE_MEAL, 8));
        BuildUtils.set(w, gx + 9, gy, gz + 2, Blocks.HAY_BLOCK);
        BuildUtils.set(w, gx + 9, gy, gz + 3, Blocks.COMPOSTER);
        BuildUtils.set(w, gx + 9, gy, gz + 4, Blocks.BARREL);
        BuildUtils.fill(w, gx + 8, gy + 2, gz + 1, gx + 10, gy + 2, gz + 4, Blocks.OAK_SLAB);
        BuildUtils.placeLampPost(w, gx, gy, gz, Blocks.OAK_FENCE, Blocks.OAK_PLANKS);
    }

    private static void buildFarmExtras(ServerWorld w, int ex, int ey, int ez) {
        // Tool shed
        BuildUtils.hollowBox(w, ex, ey, ez, ex + 5, ey + 3, ez + 4, Blocks.SPRUCE_PLANKS);
        BuildUtils.fill(w, ex, ey + 3, ez, ex + 5, ey + 3, ez + 4, Blocks.SPRUCE_SLAB);
        BuildUtils.set(w, ex + 2, ey, ez + 4, Blocks.AIR);
        BuildUtils.set(w, ex + 2, ey + 1, ez + 4, Blocks.AIR);
        BuildUtils.set(w, ex + 1, ey, ez + 1, Blocks.CRAFTING_TABLE);
        BuildUtils.placeChest(w, ex + 3, ey, ez + 1, new ItemStack(Items.STONE_AXE), new ItemStack(Items.IRON_PICKAXE));

        // Well with wooden roof
        BuildUtils.fill(w, ex + 8, ey, ez + 1, ex + 10, ey, ez + 3, Blocks.COBBLESTONE);
        BuildUtils.set(w, ex + 9, ey - 1, ez + 2, Blocks.WATER);
        BuildUtils.set(w, ex + 9, ey, ez + 2, Blocks.AIR);
        BuildUtils.set(w, ex + 8, ey + 1, ez + 1, Blocks.OAK_FENCE);
        BuildUtils.set(w, ex + 10, ey + 1, ez + 3, Blocks.OAK_FENCE);
        BuildUtils.fill(w, ex + 8, ey + 2, ez + 1, ex + 10, ey + 2, ez + 3, Blocks.OAK_SLAB);

        // Campfire seating
        BuildUtils.set(w, ex + 14, ey, ez + 2, Blocks.CAMPFIRE);
        BuildUtils.set(w, ex + 12, ey, ez + 2, Blocks.OAK_STAIRS);
        BuildUtils.set(w, ex + 16, ey, ez + 2, Blocks.OAK_STAIRS);
    }

    private static void buildPerimeterAndPaths(ServerWorld w, int ox, int oy, int oz) {
        int x1 = ox - 20, x2 = ox + 29, z1 = oz - 19, z2 = oz + 18;
        for (int x = x1; x <= x2; x++) {
            BuildUtils.set(w, x, oy, z1, Blocks.SPRUCE_FENCE);
            BuildUtils.set(w, x, oy, z2, Blocks.SPRUCE_FENCE);
        }
        for (int z = z1; z <= z2; z++) {
            BuildUtils.set(w, x1, oy, z, Blocks.SPRUCE_FENCE);
            BuildUtils.set(w, x2, oy, z, Blocks.SPRUCE_FENCE);
        }
        // Ornate gates: south (to bridge) and east (to market)
        BuildUtils.set(w, ox + 6, oy, z2, Blocks.SPRUCE_FENCE_GATE);
        BuildUtils.set(w, ox + 7, oy, z2, Blocks.SPRUCE_FENCE_GATE);
        BuildUtils.placeLampPost(w, ox + 5, oy, z2, Blocks.STONE_BRICK_WALL, Blocks.STONE_BRICKS);
        BuildUtils.placeLampPost(w, ox + 8, oy, z2, Blocks.STONE_BRICK_WALL, Blocks.STONE_BRICKS);

        BuildUtils.set(w, x2, oy, oz, Blocks.SPRUCE_FENCE_GATE);
        BuildUtils.set(w, x2, oy, oz + 1, Blocks.SPRUCE_FENCE_GATE);

        // Textured stone & dirt paths connecting farm -> market
        for (int x = ox + 2; x <= ox + 52; x++) {
            for (int dz = -1; dz <= 1; dz++) {
                BuildUtils.set(w, x, oy - 1, oz + dz, BuildUtils.randomPathBlock());
            }
        }
    }

    public static void applyUpgrade(ServerWorld w, int ox, int oy, int oz, FarmUpgrade upgrade) {
        switch (upgrade) {
            case HOUSE_ROOM -> {
                BuildUtils.hollowBox(w, ox + 12, oy + 1, oz + 1, ox + 17, oy + 4, oz + 7, Blocks.OAK_PLANKS);
                BuildUtils.fill(w, ox + 12, oy + 4, oz + 1, ox + 17, oy + 4, oz + 7, Blocks.DARK_OAK_SLAB);
                BuildUtils.set(w, ox + 11, oy + 1, oz + 4, Blocks.AIR);
                BuildUtils.set(w, ox + 11, oy + 2, oz + 4, Blocks.AIR);
                BuildUtils.set(w, ox + 15, oy + 1, oz + 4, Blocks.LANTERN);
            }
            case EXPAND_PLOT -> {
                for (int x = ox + 1; x <= ox + 10; x++) {
                    for (int z = oz + 16; z <= oz + 19; z++) {
                        BuildUtils.set(w, x, oy - 1, z, Blocks.FARMLAND);
                        BuildUtils.setState(w, x, oy, z, Blocks.WHEAT.getDefaultState().with(CropBlock.AGE, 3));
                    }
                }
            }
            case EXPAND_PEN -> {
                for (int x = ox + 15; x <= ox + 27; x++) {
                    BuildUtils.set(w, x, oy, oz - 16, Blocks.OAK_FENCE);
                }
            }
            case BUILD_STABLE -> {
                BuildUtils.hollowBox(w, ox - 20, oy, oz + 10, ox - 10, oy + 3, oz + 16, Blocks.SPRUCE_PLANKS);
                BuildUtils.fill(w, ox - 20, oy + 3, oz + 10, ox - 10, oy + 3, oz + 16, Blocks.DARK_OAK_SLAB);
                BuildUtils.set(w, ox - 15, oy, oz + 16, Blocks.HAY_BLOCK);
                var horse = EntityType.HORSE.create(w);
                if (horse != null) {
                    horse.refreshPositionAndAngles(ox - 15.5, oy + 1, oz + 13.5, 0, 0);
                    w.spawnEntity(horse);
                }
            }
            case BUILD_GREENHOUSE -> {
                BuildUtils.hollowBox(w, ox - 12, oy, oz + 11, ox - 4, oy + 3, oz + 16, Blocks.GLASS);
                BuildUtils.fill(w, ox - 12, oy + 3, oz + 11, ox - 4, oy + 3, oz + 16, Blocks.GLASS);
            }
        }
    }
}
