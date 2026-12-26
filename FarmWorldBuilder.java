package ru.farmlife;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.Random;

/** Builds the starter farm (photo 1) and village with central market plaza (photo 5). */
public final class FarmWorldBuilder {
    private FarmWorldBuilder() {}
    private static final Random RNG = new Random(1211L);

    public static void build(ServerWorld world, ServerPlayerEntity owner) {
        BlockPos origin = owner.getBlockPos().down();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        // Подготовка ровной зелёной поляны для фермы и деревни с рынком в центре
        for (int dx = -22; dx <= 64; dx++) {
            for (int dz = -28; dz <= 32; dz++) {
                for (int dy = 1; dy <= 16; dy++) set(world, x + dx, y + dy, z + dz, Blocks.AIR);
                set(world, x + dx, y, z + dz, Blocks.GRASS_BLOCK);
                set(world, x + dx, y - 1, z + dz, Blocks.DIRT);
            }
        }

        // === ФОТО 1: СТАРТОВЫЙ ДОМИК, САРАЙ С СЕНОМ, ЗАГОН, ГРЯДКИ, РУЧЕЙ И МОСТ ===
        buildRiverAndBridge(world, x - 14, y, z - 24, z + 28, x - 5, z + 4);
        buildStarterCabin(world, x - 9, y + 1, z - 11);
        buildBarnAndPen(world, x + 5, y + 1, z - 12);
        buildGarden(world, x - 9, y + 1, z + 6, true);
        buildGarden(world, x + 3, y + 1, z + 6, false);

        // Живописный путь из крупной земли и булыжника от домика к центру рынка
        buildNaturalPath(world, x - 3, y, z + 2, x + 34, z + 2);
        buildSign(world, x - 2, y + 1, z + 4, "Farm Life", "Ваша ферма", "<- Дом | Рынок ->", "");

        // Животные в загоне (как на фото 1)
        spawnAnimal(world, EntityType.SHEEP, x + 7.5, y + 1, z - 5.5);
        spawnAnimal(world, EntityType.COW, x + 10.5, y + 1, z - 5.5);
        spawnAnimal(world, EntityType.PIG, x + 8.5, y + 1, z - 3.5);
        spawnAnimal(world, EntityType.CHICKEN, x + 11.5, y + 1, z - 3.5);

        // === ФОТО 5: РЫНОК В ЦЕНТРЕ ДЕРЕВНИ + КРАСИВЫЕ ДОМА ЖИТЕЛЕЙ ВОКРУГ ===
        int mx = x + 30;
        int mz = z - 7;
        buildCentralMarket(world, mx, y, mz);

        // Красивые дома жителей вокруг рыночной площади (8 домов по периметру)
        buildVillageHouse(world, mx - 13, y + 1, mz - 14, Blocks.WHITE_TERRACOTTA, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_LOG, Direction.SOUTH);
        buildVillageHouse(world, mx + 2, y + 1, mz - 15, Blocks.CALCITE, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_LOG, Direction.SOUTH);
        buildVillageHouse(world, mx + 17, y + 1, mz - 14, Blocks.WHITE_TERRACOTTA, Blocks.BRICK_STAIRS, Blocks.SPRUCE_LOG, Direction.SOUTH);
        buildVillageHouse(world, mx - 14, y + 1, mz + 19, Blocks.CALCITE, Blocks.SPRUCE_STAIRS, Blocks.OAK_LOG, Direction.NORTH);
        buildVillageHouse(world, mx + 2, y + 1, mz + 20, Blocks.WHITE_TERRACOTTA, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_LOG, Direction.NORTH);
        buildVillageHouse(world, mx + 17, y + 1, mz + 19, Blocks.CALCITE, Blocks.BRICK_STAIRS, Blocks.SPRUCE_LOG, Direction.NORTH);
        buildVillageHouse(world, mx + 22, y + 1, mz - 1, Blocks.WHITE_TERRACOTTA, Blocks.SPRUCE_STAIRS, Blocks.DARK_OAK_LOG, Direction.WEST);
        buildVillageHouse(world, mx + 22, y + 1, mz + 10, Blocks.CALCITE, Blocks.DARK_OAK_STAIRS, Blocks.SPRUCE_LOG, Direction.WEST);

        // Именные продавцы на рынке (строгое разделение ПОКУПКА / ПРОДАЖА)
        spawnVillager(world, mx + 4.5, y + 1, mz + 4.5, "§eМария — продукты (ПОКУПКА)");
        spawnVillager(world, mx + 11.5, y + 1, mz + 4.5, "§aИван — скупщик (ПРОДАЖА)");
        spawnVillager(world, mx + 4.5, y + 1, mz + 11.5, "§bАлексей — семена (ПОКУПКА)");
        spawnVillager(world, mx + 11.5, y + 1, mz + 11.5, "§6Игорь — продавец еды (ПОКУПКА)");

        // === МНОГО ДЕРЕВЬЕВ И РАСТИТЕЛЬНОСТИ (дубы, берёзы, кусты, цветы, папоротник) ===
        int[][] treeCoords = {
            {-19, -20}, {-18, -10}, {-19, 2}, {-18, 16}, {-12, -22}, {-2, -22}, {8, -22}, {16, -21},
            {-12, 20}, {-2, 21}, {8, 22}, {15, 22}, {55, -21}, {60, -14}, {61, 0}, {60, 12},
            {58, 24}, {48, 28}, {32, 28}, {18, 26}, {-17, 25}, {25, -24}, {38, -24}, {52, -24}
        };
        for (int i = 0; i < treeCoords.length; i++) {
            boolean birch = (i % 3 == 1);
            buildTree(world, x + treeCoords[i][0], y + 1, z + treeCoords[i][1], birch);
        }
        scatterVegetation(world, x - 21, z - 27, x + 63, z + 31, y);
    }

    /** Фото 1: Уютный бревенчатый домик с трубой и дымом от костра, двускатной крышей и крыльцом. */
    private static void buildStarterCabin(ServerWorld w, int x, int y, int z) {
        int W = 11, D = 9;
        // Фундамент из булыжника
        fill(w, x, y, z, x + W - 1, y, z + D - 1, Blocks.COBBLESTONE);
        fill(w, x + 1, y, z + 1, x + W - 2, y, z + D - 2, Blocks.SPRUCE_PLANKS);

        // Стены из еловых досок и углы из брёвен
        for (int yy = 1; yy <= 4; yy++) {
            for (int xx = 0; xx < W; xx++) {
                set(w, x + xx, y + yy, z, Blocks.SPRUCE_PLANKS);
                set(w, x + xx, y + yy, z + D - 1, Blocks.SPRUCE_PLANKS);
            }
            for (int zz = 0; zz < D; zz++) {
                set(w, x, y + yy, z + zz, Blocks.SPRUCE_PLANKS);
                set(w, x + W - 1, y + yy, z + zz, Blocks.SPRUCE_PLANKS);
            }
        }
        for (int[] c : new int[][]{{0, 0}, {W - 1, 0}, {0, D - 1}, {W - 1, D - 1}}) {
            fill(w, x + c[0], y, z + c[1], x + c[0], y + 4, z + c[1], Blocks.SPRUCE_LOG);
        }

        // Дверь и крыльцо
        set(w, x + 5, y + 1, z + D - 1, Blocks.SPRUCE_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(w, x + 5, y + 2, z + D - 1, Blocks.SPRUCE_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        fill(w, x + 4, y, z + D, x + 6, y, z + D, Blocks.SPRUCE_SLAB);
        set(w, x + 4, y + 1, z + D, Blocks.LANTERN);
        set(w, x + 6, y + 1, z + D, Blocks.FLOWER_POT);

        // Окна и цветочные ящики
        for (int wx : new int[]{2, 3, 7, 8}) {
            set(w, x + wx, y + 2, z + D - 1, Blocks.GLASS_PANE);
            set(w, x + wx, y + 2, z, Blocks.GLASS_PANE);
        }
        set(w, x + 2, y + 1, z + D, Blocks.GRASS_BLOCK);
        set(w, x + 3, y + 1, z + D, Blocks.GRASS_BLOCK);
        set(w, x + 2, y + 2, z + D, Blocks.POPPY);
        set(w, x + 3, y + 2, z + D, Blocks.OXEYE_DAISY);
        set(w, x + 7, y + 1, z + D, Blocks.GRASS_BLOCK);
        set(w, x + 8, y + 1, z + D, Blocks.GRASS_BLOCK);
        set(w, x + 7, y + 2, z + D, Blocks.DANDELION);
        set(w, x + 8, y + 2, z + D, Blocks.POPPY);

        // Двускатная крыша с вылетом из ступенек
        for (int step = 0; step <= 4; step++) {
            int zz1 = z - 1 + step;
            int zz2 = z + D - step;
            for (int xx = x - 1; xx <= x + W; xx++) {
                if (zz1 < zz2) {
                    set(w, xx, y + 4 + step, zz1, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, BlockHalf.BOTTOM));
                    set(w, xx, y + 4 + step, zz2, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, BlockHalf.BOTTOM));
                } else {
                    set(w, xx, y + 4 + step, zz1, Blocks.DARK_OAK_SLAB);
                }
            }
            // Заполнение фронтонов
            if (zz1 + 1 <= zz2 - 1) {
                for (int zz = zz1 + 1; zz <= zz2 - 1; zz++) {
                    set(w, x, y + 4 + step, zz, Blocks.SPRUCE_PLANKS);
                    set(w, x + W - 1, y + 4 + step, zz, Blocks.SPRUCE_PLANKS);
                }
            }
        }
        set(w, x + 5, y + 6, z + D - 1, Blocks.GLASS_PANE);

        // Дымовая труба из булыжника с дымящимся костром наверху
        fill(w, x + 8, y + 1, z + 2, x + 8, y + 9, z + 2, Blocks.COBBLESTONE);
        set(w, x + 8, y + 10, z + 2, Blocks.CAMPFIRE.getDefaultState());

        // Уютный интерьер
        set(w, x + 2, y + 1, z + 2, Blocks.CRAFTING_TABLE);
        set(w, x + 3, y + 1, z + 2, Blocks.CHEST);
        set(w, x + 4, y + 1, z + 2, Blocks.BARREL);
        set(w, x + 7, y + 1, z + 2, Blocks.FURNACE);
        set(w, x + 6, y + 1, z + 2, Blocks.BOOKSHELF);
        set(w, x + 2, y + 1, z + 5, Blocks.RED_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, BedPart.FOOT).with(HorizontalFacingBlock.FACING, Direction.NORTH));
        set(w, x + 2, y + 1, z + 4, Blocks.RED_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, BedPart.HEAD).with(HorizontalFacingBlock.FACING, Direction.NORTH));
        set(w, x + 8, y + 1, z + 5, Blocks.BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, BedPart.FOOT).with(HorizontalFacingBlock.FACING, Direction.NORTH));
        set(w, x + 8, y + 1, z + 4, Blocks.BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, BedPart.HEAD).with(HorizontalFacingBlock.FACING, Direction.NORTH));
        fill(w, x + 4, y + 1, z + 4, x + 6, y + 1, z + 6, Blocks.RED_CARPET);
        set(w, x + 5, y + 4, z + 4, Blocks.LANTERN);
    }

    /** Фото 1: Сарай с сеном + пристроенный крытый загон для животных. */
    private static void buildBarnAndPen(ServerWorld w, int x, int y, int z) {
        // Сарай 7×6
        fill(w, x, y - 1, z, x + 6, y - 1, z + 5, Blocks.COARSE_DIRT);
        for (int yy = 0; yy <= 4; yy++) {
            set(w, x, y + yy, z, Blocks.SPRUCE_LOG);
            set(w, x + 6, y + yy, z, Blocks.SPRUCE_LOG);
            set(w, x, y + yy, z + 5, Blocks.SPRUCE_LOG);
            set(w, x + 6, y + yy, z + 5, Blocks.SPRUCE_LOG);
        }
        fill(w, x + 1, y, z, x + 5, y + 3, z, Blocks.SPRUCE_PLANKS);
        fill(w, x, y, z + 1, x, y + 3, z + 4, Blocks.SPRUCE_PLANKS);
        fill(w, x + 6, y, z + 1, x + 6, y + 3, z + 4, Blocks.SPRUCE_PLANKS);
        fill(w, x - 1, y + 4, z - 1, x + 7, y + 4, z + 6, Blocks.SPRUCE_SLAB);
        // Тюки сена внутри сарая
        set(w, x + 2, y, z + 1, Blocks.HAY_BLOCK);
        set(w, x + 3, y, z + 1, Blocks.HAY_BLOCK);
        set(w, x + 4, y, z + 1, Blocks.HAY_BLOCK);
        set(w, x + 2, y + 1, z + 1, Blocks.HAY_BLOCK);
        set(w, x + 4, y, z + 2, Blocks.HAY_BLOCK);
        set(w, x + 3, y + 3, z + 4, Blocks.LANTERN);

        // Пристроенный загон с навесом справа
        fill(w, x, y - 1, z + 6, x + 8, y - 1, z + 11, Blocks.COARSE_DIRT);
        fenceRect(w, x, y, z + 6, x + 8, z + 11, Blocks.SPRUCE_FENCE);
        set(w, x + 4, y, z + 11, Blocks.SPRUCE_FENCE_GATE);
        // Частичный навес над загоном
        for (int xx : new int[]{0, 4, 8}) set(w, x + xx, y + 1, z + 6, Blocks.SPRUCE_FENCE);
        for (int xx : new int[]{0, 4, 8}) set(w, x + xx, y + 2, z + 6, Blocks.SPRUCE_FENCE);
        fill(w, x, y + 3, z + 6, x + 8, y + 3, z + 8, Blocks.SPRUCE_SLAB);
        set(w, x + 1, y, z + 7, Blocks.HAY_BLOCK);
        set(w, x + 6, y, z + 7, Blocks.WATER);
        set(w, x, y + 1, z + 11, Blocks.LANTERN);
        set(w, x + 8, y + 1, z + 11, Blocks.LANTERN);
    }

    /** Огороженная грядка с фонарями по углам. */
    private static void buildGarden(ServerWorld w, int x, int y, int z, boolean leftPlot) {
        fill(w, x, y - 1, z, x + 8, y - 1, z + 6, Blocks.DIRT);
        for (int col = 1; col <= 7; col++) {
            set(w, x + col, y - 1, z + 3, Blocks.WATER);
            set(w, x + col, y - 1, z + 1, Blocks.FARMLAND);
            set(w, x + col, y - 1, z + 2, Blocks.FARMLAND);
            set(w, x + col, y - 1, z + 4, Blocks.FARMLAND);
            set(w, x + col, y - 1, z + 5, Blocks.FARMLAND);
            set(w, x + col, y, z + 1, leftPlot ? Blocks.WHEAT : Blocks.CARROTS);
            set(w, x + col, y, z + 2, leftPlot ? Blocks.POTATOES : Blocks.WHEAT);
            set(w, x + col, y, z + 4, leftPlot ? Blocks.CARROTS : Blocks.BEETROOTS);
            set(w, x + col, y, z + 5, leftPlot ? Blocks.WHEAT : Blocks.POTATOES);
        }
        fenceRect(w, x, y, z, x + 8, z + 6, Blocks.SPRUCE_FENCE);
        set(w, x + 4, y, z, Blocks.SPRUCE_FENCE_GATE);
        set(w, x, y + 1, z, Blocks.LANTERN);
        set(w, x + 8, y + 1, z, Blocks.LANTERN);
        set(w, x, y + 1, z + 6, Blocks.LANTERN);
        set(w, x + 8, y + 1, z + 6, Blocks.LANTERN);
    }

    /** Ручей с камышом и деревянный мостик с перилами (как на фото 1). */
    private static void buildRiverAndBridge(ServerWorld w, int riverX, int y, int zStart, int zEnd, int bridgeX, int bridgeZ) {
        for (int zz = zStart; zz <= zEnd; zz++) {
            int cx = riverX + (int) Math.round(Math.sin(zz * 0.14) * 2.0);
            for (int dx = -2; dx <= 2; dx++) {
                set(w, cx + dx, y, zz, Blocks.WATER);
                set(w, cx + dx, y - 1, zz, Blocks.GRAVEL);
            }
            if (RNG.nextInt(5) == 0) {
                set(w, cx + 3, y + 1, zz, Blocks.SUGAR_CANE);
                set(w, cx + 3, y + 2, zz, Blocks.SUGAR_CANE);
            }
        }
        // Мостик
        int bx = riverX + (int) Math.round(Math.sin(bridgeZ * 0.14) * 2.0);
        for (int xx = bx - 3; xx <= bx + 3; xx++) {
            for (int dz = -1; dz <= 1; dz++) {
                set(w, xx, y + 1, bridgeZ + dz, Blocks.SPRUCE_SLAB);
            }
            set(w, xx, y + 2, bridgeZ - 2, Blocks.SPRUCE_FENCE);
            set(w, xx, y + 2, bridgeZ + 2, Blocks.SPRUCE_FENCE);
        }
        set(w, bx - 3, y + 3, bridgeZ - 2, Blocks.LANTERN);
        set(w, bx + 3, y + 3, bridgeZ + 2, Blocks.LANTERN);
    }

    /** Фото 5: Центральная площадь рынка в окружении домов. */
    private static void buildCentralMarket(ServerWorld w, int x, int y, int z) {
        int S = 17;
        for (int xx = 0; xx < S; xx++) {
            for (int zz = 0; zz < S; zz++) {
                Block b = ((xx + zz) % 3 == 0) ? Blocks.COBBLESTONE : (((xx * zz) % 2 == 0) ? Blocks.STONE_BRICKS : Blocks.ANDESITE);
                set(w, x + xx, y, z + zz, b);
            }
        }
        // Небольшой декоративный фонтан по самому центру рынка
        fill(w, x + 7, y, z + 7, x + 9, y, z + 9, Blocks.STONE_BRICKS);
        set(w, x + 8, y, z + 8, Blocks.WATER);
        set(w, x + 8, y + 1, z + 8, Blocks.STONE_BRICK_WALL);
        set(w, x + 8, y + 2, z + 8, Blocks.LANTERN);

        // 4 больших полосатых торговых прилавка (красно-белый, зелёно-белый, сине-белый, оранжево-белый)
        marketStall(w, x + 2, y + 1, z + 2, Blocks.RED_WOOL, Blocks.WHITE_WOOL, "ПРОДУКТЫ", "ПОКУПКА (1 шт)");
        marketStall(w, x + 11, y + 1, z + 2, Blocks.GREEN_WOOL, Blocks.WHITE_WOOL, "СКУПКА", "ПРОДАЖА (1 шт)");
        marketStall(w, x + 2, y + 1, z + 11, Blocks.BLUE_WOOL, Blocks.WHITE_WOOL, "СЕМЕНА", "ПОКУПКА (1 шт)");
        marketStall(w, x + 11, y + 1, z + 11, Blocks.ORANGE_WOOL, Blocks.WHITE_WOOL, "ГОТОВАЯ ЕДА", "ПОКУПКА (1 шт)");

        // Уличные фонари по углам площади
        for (int[] c : new int[][]{{0, 0}, {S - 1, 0}, {0, S - 1}, {S - 1, S - 1}}) {
            set(w, x + c[0], y + 1, z + c[1], Blocks.SPRUCE_FENCE);
            set(w, x + c[0], y + 2, z + c[1], Blocks.SPRUCE_FENCE);
            set(w, x + c[0], y + 3, z + c[1], Blocks.LANTERN);
        }
        buildSign(w, x + 8, y + 1, z, "ЦЕНТРАЛЬНЫЙ", "РЫНОК", "Покупка и продажа", "за 1 единицу");
    }

    private static void marketStall(ServerWorld w, int x, int y, int z, Block stripeA, Block stripeB, String title, String sub) {
        // Столешница и ящики
        for (int xx = 0; xx < 4; xx++) {
            set(w, x + xx, y, z + 1, Blocks.SPRUCE_PLANKS);
            set(w, x + xx, y, z + 2, xx % 2 == 0 ? Blocks.BARREL : Blocks.COMPOSTER);
        }
        // Стойки
        for (int dx : new int[]{0, 3}) {
            for (int dz : new int[]{0, 2}) {
                set(w, x + dx, y, z + dz, Blocks.SPRUCE_FENCE);
                set(w, x + dx, y + 1, z + dz, Blocks.SPRUCE_FENCE);
                set(w, x + dx, y + 2, z + dz, Blocks.SPRUCE_FENCE);
            }
        }
        // Полосатый навес
        for (int xx = 0; xx < 4; xx++) {
            Block wool = (xx % 2 == 0) ? stripeA : stripeB;
            for (int zz = 0; zz < 3; zz++) set(w, x + xx, y + 3, z + zz, wool);
        }
        buildSign(w, x + 1, y + 1, z - 1, title, sub, "ПКМ по жителю", "");
    }

    /** Красивый деревенский дом вокруг рынка (светлые стены + деревянный каркас + крыша из ступенек). */
    private static void buildVillageHouse(ServerWorld w, int x, int y, int z, Block wall, Block roofStair, Block log, Direction doorDir) {
        int W = 9, D = 8;
        fill(w, x, y - 1, z, x + W - 1, y - 1, z + D - 1, Blocks.COBBLESTONE);
        fill(w, x + 1, y - 1, z + 1, x + W - 2, y - 1, z + D - 2, Blocks.OAK_PLANKS);

        for (int yy = 0; yy <= 3; yy++) {
            for (int xx = 0; xx < W; xx++) {
                set(w, x + xx, y + yy, z, wall);
                set(w, x + xx, y + yy, z + D - 1, wall);
            }
            for (int zz = 0; zz < D; zz++) {
                set(w, x, y + yy, z + zz, wall);
                set(w, x + W - 1, y + yy, z + zz, wall);
            }
        }
        for (int[] c : new int[][]{{0, 0}, {W - 1, 0}, {0, D - 1}, {W - 1, D - 1}}) {
            fill(w, x + c[0], y, z + c[1], x + c[0], y + 3, z + c[1], log);
        }
        // Двускатная крыша из ступенек
        for (int step = 0; step <= 3; step++) {
            for (int xx = x - 1; xx <= x + W; xx++) {
                set(w, xx, y + 3 + step, z - 1 + step, stair(roofStair, Direction.SOUTH, BlockHalf.BOTTOM));
                set(w, xx, y + 3 + step, z + D - step, stair(roofStair, Direction.NORTH, BlockHalf.BOTTOM));
            }
        }
        fill(w, x - 1, y + 7, z + 3, x + W, y + 7, z + 4, Blocks.SPRUCE_SLAB);

        // Дверь и окна
        int dx = x + W / 2, dz = (doorDir == Direction.NORTH) ? z : z + D - 1;
        set(w, dx, y, dz, Blocks.SPRUCE_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(w, dx, y + 1, dz, Blocks.SPRUCE_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        set(w, x + 2, y + 1, z, Blocks.GLASS_PANE);
        set(w, x + W - 3, y + 1, z, Blocks.GLASS_PANE);
        set(w, x + 2, y + 1, z + D - 1, Blocks.GLASS_PANE);
        set(w, x + W - 3, y + 1, z + D - 1, Blocks.GLASS_PANE);
        set(w, dx + 1, y + 1, (doorDir == Direction.NORTH) ? z - 1 : z + D, Blocks.LANTERN);

        // Простой уютный интерьер
        set(w, x + 2, y, z + 2, Blocks.RED_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, BedPart.FOOT).with(HorizontalFacingBlock.FACING, Direction.SOUTH));
        set(w, x + 2, y, z + 3, Blocks.RED_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, BedPart.HEAD).with(HorizontalFacingBlock.FACING, Direction.SOUTH));
        set(w, x + W - 3, y, z + 2, Blocks.CRAFTING_TABLE);
        set(w, x + W - 3, y, z + 3, Blocks.CHEST);
        set(w, x + W / 2, y + 2, z + D / 2, Blocks.LANTERN);
    }

    private static void buildNaturalPath(ServerWorld w, int x1, int y, int z, int x2, int z2) {
        for (int xx = Math.min(x1, x2); xx <= Math.max(x1, x2); xx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Block b = (RNG.nextInt(4) == 0) ? Blocks.COBBLESTONE : ((RNG.nextInt(2) == 0) ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH);
                set(w, xx, y, z + dz, b);
            }
        }
    }

    public static void buildTree(ServerWorld w, int x, int y, int z, boolean birch) {
        Block log = birch ? Blocks.BIRCH_LOG : Blocks.OAK_LOG;
        Block leaves = birch ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES;
        int h = 4 + RNG.nextInt(3);
        for (int yy = 0; yy < h; yy++) set(w, x, y + yy, z, log);
        for (int dy = h - 2; dy <= h + 1; dy++) {
            int r = (dy == h + 1) ? 1 : 2;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) == r && Math.abs(dz) == r && RNG.nextBoolean()) continue;
                    BlockPos p = new BlockPos(x + dx, y + dy, z + dz);
                    if (w.getBlockState(p).isAir()) w.setBlockState(p, leaves.getDefaultState(), Block.NOTIFY_ALL);
                }
            }
        }
    }

    private static void scatterVegetation(ServerWorld w, int x1, int z1, int x2, int z2, int y) {
        Block[] flowers = {Blocks.POPPY, Blocks.DANDELION, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.SHORT_GRASS, Blocks.FERN};
        for (int xx = x1; xx <= x2; xx++) {
            for (int zz = z1; zz <= z2; zz++) {
                if (!w.getBlockState(new BlockPos(xx, y, zz)).isOf(Blocks.GRASS_BLOCK)) continue;
                if (!w.getBlockState(new BlockPos(xx, y + 1, zz)).isAir()) continue;
                int roll = RNG.nextInt(14);
                if (roll == 0) set(w, xx, y + 1, zz, Blocks.OAK_LEAVES); // куст
                else if (roll <= 3) set(w, xx, y + 1, zz, flowers[RNG.nextInt(flowers.length)]);
            }
        }
    }

    private static void spawnVillager(ServerWorld w, double x, double y, double z, String name) {
        VillagerEntity v = EntityType.VILLAGER.create(w);
        if (v == null) return;
        v.refreshPositionAndAngles(x, y, z, 180, 0);
        v.setCustomName(Text.literal(name));
        v.setCustomNameVisible(true);
        w.spawnEntity(v);
    }

    private static void spawnAnimal(ServerWorld w, EntityType<?> type, double x, double y, double z) {
        var e = type.create(w);
        if (e == null) return;
        e.refreshPositionAndAngles(x, y, z, RNG.nextFloat() * 360f, 0);
        w.spawnEntity(e);
    }

    private static void fenceRect(ServerWorld w, int x1, int y, int z1, int x2, int z2, Block fence) {
        for (int xx = x1; xx <= x2; xx++) {
            set(w, xx, y, z1, fence);
            set(w, xx, y, z2, fence);
        }
        for (int zz = z1; zz <= z2; zz++) {
            set(w, x1, y, zz, fence);
            set(w, x2, y, zz, fence);
        }
    }

    public static void buildSign(ServerWorld w, int x, int y, int z, String l1, String l2, String l3, String l4) {
        BlockPos pos = new BlockPos(x, y, z);
        w.setBlockState(pos, Blocks.OAK_SIGN.getDefaultState(), Block.NOTIFY_ALL);
        BlockEntity be = w.getBlockEntity(pos);
        if (be instanceof SignBlockEntity sign) {
            SignText text = sign.getFrontText()
                    .withMessage(0, Text.literal(l1))
                    .withMessage(1, Text.literal(l2))
                    .withMessage(2, Text.literal(l3))
                    .withMessage(3, Text.literal(l4));
            sign.setText(text, true);
            sign.markDirty();
        }
    }

    private static BlockState stair(Block b, Direction facing, BlockHalf half) {
        return b.getDefaultState().with(StairsBlock.FACING, facing).with(StairsBlock.HALF, half);
    }

    private static void fill(ServerWorld w, int x1, int y1, int z1, int x2, int y2, int z2, Block b) {
        for (int xx = Math.min(x1, x2); xx <= Math.max(x1, x2); xx++)
            for (int yy = Math.min(y1, y2); yy <= Math.max(y1, y2); yy++)
                for (int zz = Math.min(z1, z2); zz <= Math.max(z1, z2); zz++)
                    set(w, xx, yy, zz, b);
    }

    private static void set(ServerWorld w, int x, int y, int z, Block b) {
        w.setBlockState(new BlockPos(x, y, z), b.getDefaultState(), Block.NOTIFY_ALL);
    }

    private static void set(ServerWorld w, int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, y, z), s, Block.NOTIFY_ALL);
    }
}
