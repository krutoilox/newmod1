package ru.farmlife;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.StairsBlock;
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

/** Full city district matching photos 2, 3, 4 and 6 with separate interior-equipped buildings. */
public final class FarmCityBuilder {
    private FarmCityBuilder() {}
    private static final Random RNG = new Random(2026L);

    public static void build(ServerWorld w, ServerPlayerEntity player) {
        int x = player.getBlockPos().getX() + 68;
        int y = player.getBlockPos().getY() - 1;
        int z = player.getBlockPos().getZ() - 26;

        // Ровная площадка города
        for (int dx = -6; dx <= 86; dx++) {
            for (int dz = -6; dz <= 62; dz++) {
                set(w, x + dx, y, z + dz, Blocks.GRASS_BLOCK);
                set(w, x + dx, y - 1, z + dz, Blocks.DIRT);
                for (int dy = 1; dy <= 18; dy++) set(w, x + dx, y + dy, z + dz, Blocks.AIR);
            }
        }

        // === ФОТО 3: ЕВРОПЕЙСКАЯ УЛИЦА С ЗЕБРАМИ, ТРОТУАРАМИ И ФОНАРЯМИ ===
        buildEuropeanStreet(w, x, y, z + 22, 82, 7);

        // === СЕВЕРНАЯ СТОРОНА УЛИЦЫ ===
        // 1. ТРЁХЭТАЖНЫЙ КВАРТИРНЫЙ ДОМ 21×15×12 ТОЧЬ-В-ТОЧЬ ПО ЧЕРТЕЖУ (Фото 2 + Фото 6)
        buildConcreteApartment21x15(w, x + 2, y + 1, z + 3);

        // 2. РЯД ИЗ 4 МАГАЗИНОВ В СТИЛЕ ФОТО 4 (ГОРЯЧЕЕ, ПРОДУКТЫ, КНИГИ, ЧАЙ И КОФЕ)
        buildShopRow(w, x + 28, y + 1, z + 5);

        // 3. ОТДЕЛЬНОЕ ЗДАНИЕ: КАЗИНО
        buildCasino(w, x + 64, y + 1, z + 3);

        // === ЮЖНАЯ СТОРОНА УЛИЦЫ ===
        // 4. ОТДЕЛЬНОЕ ЗДАНИЕ: ПОЛИЦИЯ
        buildPoliceStation(w, x + 2, y + 1, z + 33);

        // 5. ОТДЕЛЬНОЕ ЗДАНИЕ: БОЛЬНИЦА
        buildHospital(w, x + 20, y + 1, z + 33);

        // 6. ОТДЕЛЬНОЕ ЗДАНИЕ: АДМИНИСТРАЦИЯ (МЭРИЯ)
        buildCityHall(w, x + 40, y + 1, z + 33);

        // 7. ОТДЕЛЬНОЕ ЗДАНИЕ: БАНК
        buildBank(w, x + 62, y + 1, z + 33);

        // === ГОРОДСКИЕ ДЕРЕВЬЯ И ЦВЕТОЧНЫЕ КЛУМБЫ ===
        int[][] cityTrees = {{1, 20}, {25, 20}, {61, 20}, {80, 20}, {1, 31}, {18, 31}, {38, 31}, {60, 31}, {79, 31}, {10, 52}, {32, 52}, {55, 52}, {74, 52}};
        for (int i = 0; i < cityTrees.length; i++) {
            FarmWorldBuilder.buildTree(w, x + cityTrees[i][0], y + 1, z + cityTrees[i][1], i % 2 == 0);
        }

        // Именные NPC для каждого здания (с чёткими ролями и отдельными меню ПОКУПКА / ПРОДАЖА)
        npc(w, x + 12.5, y + 1, z + 19.5, "§bМарина — недвижимость (ПОКУПКА)");
        npc(w, x + 40.5, y + 1, z + 19.5, "§eДарья — продукты (ПОКУПКА)");
        npc(w, x + 55.5, y + 1, z + 19.5, "§6Дмитрий — кафе (ПОКУПКА)");
        npc(w, x + 71.5, y + 1, z + 19.5, "§dВиктор — казино (СТАВКИ)");
        npc(w, x + 9.5, y + 1, z + 31.5, "§9Сергей — начальник полиции");
        npc(w, x + 28.5, y + 1, z + 31.5, "§cЕлена — регистратура больницы");
        npc(w, x + 49.5, y + 1, z + 31.5, "§6Мэр — администрация города");
        npc(w, x + 69.5, y + 1, z + 31.5, "§bАнна — банк");
    }

    /** Фото 3: Дорога с асфальтом, белой зеброй, бордюрами и высокими чёрными фонарями. */
    private static void buildEuropeanStreet(ServerWorld w, int x, int y, int z, int length, int roadW) {
        // Тротуары с обеих сторон
        fill(w, x, y, z - 3, x + length, y, z - 1, Blocks.STONE_BRICKS);
        fill(w, x, y, z + roadW, x + length, y, z + roadW + 2, Blocks.STONE_BRICKS);
        // Бордюры
        fill(w, x, y, z, x + length, y, z, Blocks.SMOOTH_STONE);
        fill(w, x, y, z + roadW - 1, x + length, y, z + roadW - 1, Blocks.SMOOTH_STONE);
        // Дорога (тёмный бетон)
        fill(w, x, y, z + 1, x + length, y, z + roadW - 2, Blocks.GRAY_CONCRETE);
        // Белые пешеходные переходы (зебры)
        for (int zx : new int[]{x + 12, x + 42, x + 68}) {
            for (int zz = z + 1; zz <= z + roadW - 2; zz++) {
                if (zz % 2 == 0) fill(w, zx, y, zz, zx + 3, y, zz, Blocks.WHITE_CONCRETE);
            }
        }
        // Высокие фонари и клумбы
        for (int xx = x + 4; xx < x + length; xx += 12) {
            streetLamp(w, xx, y + 1, z - 2);
            streetLamp(w, xx + 6, y + 1, z + roadW + 1);
            // Цветочная клумба
            set(w, xx + 3, y + 1, z - 3, Blocks.SPRUCE_TRAPDOOR);
            set(w, xx + 3, y + 1, z - 3, Blocks.GRASS_BLOCK);
            set(w, xx + 3, y + 2, z - 3, (xx % 24 == 0) ? Blocks.POPPY : Blocks.CORNFLOWER);
        }
    }

    private static void streetLamp(ServerWorld w, int x, int y, int z) {
        set(w, x, y, z, Blocks.POLISHED_BLACKSTONE_WALL);
        set(w, x, y + 1, z, Blocks.POLISHED_BLACKSTONE_WALL);
        set(w, x, y + 2, z, Blocks.POLISHED_BLACKSTONE_WALL);
        set(w, x, y + 3, z, Blocks.POLISHED_BLACKSTONE_WALL);
        set(w, x, y + 4, z, Blocks.LANTERN);
    }

    /** Фото 2 + Фото 6: Трёхэтажный бетонный квартирный дом ТОЧЬ-В-ТОЧЬ 21×15×12 (6 квартир, центр — лестница). */
    private static void buildConcreteApartment21x15(ServerWorld w, int x, int y, int z) {
        final int W = 21, D = 15, FLOOR_H = 4, FLOORS = 3;

        // Внешний бетонный корпус (белый/светло-серый/тёмно-серый/чёрный бетон как на чертеже)
        for (int f = 0; f < FLOORS; f++) {
            int fy = y + f * FLOOR_H;
            // Перекрытие пола
            fill(w, x, fy, z, x + W - 1, fy, z + D - 1, Blocks.LIGHT_GRAY_CONCRETE);
            // Стены этажа
            for (int yy = 1; yy < FLOOR_H; yy++) {
                for (int xx = 0; xx < W; xx++) {
                    Block fb = (xx >= 8 && xx <= 12) ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.WHITE_CONCRETE;
                    set(w, x + xx, fy + yy, z, fb);
                    set(w, x + xx, fy + yy, z + D - 1, fb);
                }
                for (int zz = 0; zz < D; zz++) {
                    set(w, x, fy + yy, z + zz, Blocks.LIGHT_GRAY_CONCRETE);
                    set(w, x + W - 1, fy + yy, z + zz, Blocks.LIGHT_GRAY_CONCRETE);
                }
            }
            // Тёмные вертикальные обрамления фасада (как на чертеже фото 2)
            for (int cx : new int[]{0, 6, 7, 13, 14, W - 1}) {
                fill(w, x + cx, fy, z, x + cx, fy + FLOOR_H - 1, z, Blocks.GRAY_CONCRETE);
                fill(w, x + cx, fy, z + D - 1, x + cx, fy + FLOOR_H - 1, z + D - 1, Blocks.GRAY_CONCRETE);
            }
            // Балконы спереди (слева и справа)
            fill(w, x + 1, fy, z + D, x + 5, fy, z + D + 1, Blocks.GRAY_CONCRETE);
            fill(w, x + 1, fy + 1, z + D + 1, x + 5, fy + 1, z + D + 1, Blocks.IRON_BARS);
            fill(w, x + 15, fy, z + D, x + 19, fy, z + D + 1, Blocks.GRAY_CONCRETE);
            fill(w, x + 15, fy + 1, z + D + 1, x + 19, fy + 1, z + D + 1, Blocks.IRON_BARS);

            // Тонированные окна квартир
            for (int wx : new int[]{2, 3, 4, 16, 17, 18}) {
                set(w, x + wx, fy + 1, z + D - 1, Blocks.GRAY_STAINED_GLASS_PANE);
                set(w, x + wx, fy + 2, z + D - 1, Blocks.GRAY_STAINED_GLASS_PANE);
                set(w, x + wx, fy + 1, z, Blocks.GRAY_STAINED_GLASS_PANE);
                set(w, x + wx, fy + 2, z, Blocks.GRAY_STAINED_GLASS_PANE);
            }
            // Центральные окна лестничной клетки
            for (int wx : new int[]{9, 10, 11}) {
                set(w, x + wx, fy + 2, z + D - 1, Blocks.GRAY_STAINED_GLASS_PANE);
                set(w, x + wx, fy + 2, z, Blocks.GRAY_STAINED_GLASS_PANE);
            }

            // Перегородки лестничной клетки по центру (ширина 5 блоков: x+8..x+12)
            fill(w, x + 7, fy + 1, z + 1, x + 7, fy + FLOOR_H - 1, z + D - 2, Blocks.WHITE_CONCRETE);
            fill(w, x + 13, fy + 1, z + 1, x + 13, fy + FLOOR_H - 1, z + D - 2, Blocks.WHITE_CONCRETE);
            // Двери в левую и правую квартиры
            set(w, x + 7, fy + 1, z + 4, Blocks.DARK_OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
            set(w, x + 7, fy + 2, z + 4, Blocks.DARK_OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
            set(w, x + 13, fy + 1, z + 4, Blocks.DARK_OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
            set(w, x + 13, fy + 2, z + 4, Blocks.DARK_OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER));

            // Интерьер левой и правой квартир (Фото 6: гостиная, кухня, спальня, санузел)
            furnishApartment(w, x + 1, fy, z + 1);
            furnishApartment(w, x + 14, fy, z + 1);

            // Лестница на следующий этаж (в центре)
            if (f < FLOORS - 1) {
                for (int s = 0; s < FLOOR_H; s++) {
                    set(w, x + 10, fy + 1 + s, z + 6 + s, stair(Blocks.QUARTZ_STAIRS, Direction.SOUTH, BlockHalf.BOTTOM));
                    set(w, x + 10, fy + FLOOR_H, z + 6 + s, Blocks.AIR); // проём в потолке
                }
            }
            set(w, x + 10, fy + 3, z + 3, Blocks.SEA_LANTERN);
        }

        // Железная входная дверь в подъезд (1 этаж)
        set(w, x + 10, y + 1, z + D - 1, Blocks.IRON_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(w, x + 10, y + 2, z + D - 1, Blocks.IRON_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER));

        // Плоская крыша и тёмный парапет
        int topY = y + FLOORS * FLOOR_H;
        fill(w, x, topY, z, x + W - 1, topY, z + D - 1, Blocks.GRAY_CONCRETE);
        for (int xx = 0; xx < W; xx++) {
            set(w, x + xx, topY + 1, z, Blocks.BLACK_CONCRETE);
            set(w, x + xx, topY + 1, z + D - 1, Blocks.BLACK_CONCRETE);
        }
        for (int zz = 0; zz < D; zz++) {
            set(w, x, topY + 1, z + zz, Blocks.BLACK_CONCRETE);
            set(w, x + W - 1, topY + 1, z + zz, Blocks.BLACK_CONCRETE);
        }
        // Живая изгородь вокруг цоколя
        for (int xx = 0; xx < W; xx++) {
            if (xx != 10) set(w, x + xx, y, z + D + 2, Blocks.OAK_LEAVES);
        }
    }

    /** Фото 6: Полный интерьер квартиры (6×13 внутри бетонного дома). */
    private static void furnishApartment(ServerWorld w, int x, int y, int z) {
        // Паркет в гостиной и спальне
        fill(w, x, y, z, x + 5, y, z + 6, Blocks.DARK_OAK_PLANKS);
        // Светлая плитка на кухне и в ванной
        fill(w, x, y, z + 7, x + 5, y, z + 12, Blocks.SMOOTH_STONE);

        // Гостиная: ТВ, диван, книжные полки, стеклянный столик, свет
        set(w, x + 1, y + 1, z + 1, Blocks.WHITE_CONCRETE);
        set(w, x + 2, y + 1, z + 1, Blocks.WHITE_CONCRETE);
        set(w, x + 1, y + 2, z + 1, Blocks.BLACK_CONCRETE); // ТВ экран
        set(w, x + 2, y + 2, z + 1, Blocks.BLACK_CONCRETE);
        set(w, x + 1, y + 1, z + 4, Blocks.GRAY_WOOL); // Диван
        set(w, x + 2, y + 1, z + 4, Blocks.GRAY_WOOL);
        set(w, x + 3, y + 1, z + 4, Blocks.YELLOW_WOOL);
        set(w, x + 2, y + 1, z + 3, Blocks.GLASS); // Столик
        set(w, x + 4, y + 1, z + 1, Blocks.BOOKSHELF);
        set(w, x + 4, y + 2, z + 1, Blocks.BOOKSHELF);
        set(w, x + 2, y + 3, z + 3, Blocks.SEA_LANTERN);

        // Спальня: синяя кровать, стол, сундук
        set(w, x + 1, y + 1, z + 6, Blocks.BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, BedPart.FOOT).with(HorizontalFacingBlock.FACING, Direction.EAST));
        set(w, x + 2, y + 1, z + 6, Blocks.BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, BedPart.HEAD).with(HorizontalFacingBlock.FACING, Direction.EAST));
        set(w, x + 4, y + 1, z + 5, Blocks.CHEST);

        // Кухня: белые шкафы, холодильник из железа, плита
        set(w, x + 1, y + 1, z + 8, Blocks.IRON_BLOCK);
        set(w, x + 1, y + 2, z + 8, Blocks.IRON_BLOCK);
        set(w, x + 2, y + 1, z + 8, Blocks.SMOKER);
        set(w, x + 3, y + 1, z + 8, Blocks.QUARTZ_BLOCK);
        set(w, x + 4, y + 1, z + 8, Blocks.QUARTZ_BLOCK);
        set(w, x + 2, y + 3, z + 9, Blocks.SEA_LANTERN);

        // Санузел: душевая из синего стекла и раковина
        set(w, x + 1, y + 1, z + 11, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
        set(w, x + 1, y + 2, z + 11, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
        set(w, x + 3, y + 1, z + 11, Blocks.CAULDRON);
        set(w, x + 4, y + 1, z + 11, Blocks.FLOWER_POT);
    }

    /** Фото 4: Ряд из 4 отдельных двухэтажных магазинчиков впритык друг к другу. */
    private static void buildShopRow(ServerWorld w, int x, int y, int z) {
        buildSingleShop(w, x, y, z, Blocks.RED_TERRACOTTA, Blocks.DARK_PRISMARINE_STAIRS, Blocks.RED_WOOL, "ГОРЯЧЕЕ");
        buildSingleShop(w, x + 8, y, z, Blocks.OAK_PLANKS, Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.GREEN_WOOL, "ПРОДУКТЫ");
        buildSingleShop(w, x + 16, y, z, Blocks.SMOOTH_SANDSTONE, Blocks.STONE_BRICK_STAIRS, Blocks.BLUE_WOOL, "КНИГИ");
        buildSingleShop(w, x + 24, y, z, Blocks.BIRCH_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.YELLOW_WOOL, "ЧАЙ/КОФЕ");
    }

    private static void buildSingleShop(ServerWorld w, int x, int y, int z, Block wall, Block roof, Block awning, String label) {
        int W = 8, D = 10, H = 7;
        fill(w, x, y, z, x + W - 1, y, z + D - 1, Blocks.OAK_PLANKS);
        for (int yy = 1; yy <= H; yy++) {
            for (int xx = 0; xx < W; xx++) {
                set(w, x + xx, y + yy, z, wall);
                set(w, x + xx, y + yy, z + D - 1, wall);
            }
            for (int zz = 0; zz < D; zz++) {
                set(w, x, y + yy, z + zz, wall);
                set(w, x + W - 1, y + yy, z + zz, wall);
            }
        }
        // Витрины и вход
        fill(w, x + 1, y + 1, z + D - 1, x + 3, y + 2, z + D - 1, Blocks.GLASS_PANE);
        fill(w, x + 2, y + 5, z + D - 1, x + 5, y + 6, z + D - 1, Blocks.GLASS_PANE);
        set(w, x + 5, y + 1, z + D - 1, Blocks.SPRUCE_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(w, x + 5, y + 2, z + D - 1, Blocks.SPRUCE_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER));

        // Полосатый навес (как на фото 3 и 4)
        for (int xx = 0; xx < W; xx++) {
            set(w, x + xx, y + 3, z + D, (xx % 2 == 0) ? awning : Blocks.WHITE_WOOL);
        }
        // Покатая крыша
        for (int step = 0; step <= 3; step++) {
            for (int xx = 0; xx < W; xx++) {
                set(w, x + xx, y + H + step, z + D - 1 - step, stair(roof, Direction.NORTH, BlockHalf.BOTTOM));
                set(w, x + xx, y + H + step, z + step, stair(roof, Direction.SOUTH, BlockHalf.BOTTOM));
            }
        }
        // Цветочные горшки у входа
        set(w, x + 1, y + 1, z + D, Blocks.OAK_LEAVES);
        set(w, x + 6, y + 1, z + D, Blocks.FLOWER_POT);

        // Внутреннее наполнение магазина
        set(w, x + 2, y + 1, z + 2, Blocks.BARREL);
        set(w, x + 3, y + 1, z + 2, Blocks.CHEST);
        set(w, x + 4, y + 1, z + 2, label.equals("КНИГИ") ? Blocks.BOOKSHELF : Blocks.BARREL);
        set(w, x + 5, y + 1, z + 2, label.equals("КНИГИ") ? Blocks.BOOKSHELF : Blocks.CRAFTING_TABLE);
        fill(w, x + 1, y + 1, z + 5, x + 4, y + 1, z + 5, Blocks.SPRUCE_STAIRS); // прилавок
        set(w, x + 3, y + 4, z + 5, Blocks.LANTERN);
        FarmWorldBuilder.buildSign(w, x + 4, y + 1, z + D + 1, label, "ПОКУПКА", "цена за 1 шт", "");
    }

    /** ОТДЕЛЬНОЕ ЗДАНИЕ: ПОЛИЦИЯ с камерой КПЗ, столами и решётками. */
    private static void buildPoliceStation(ServerWorld w, int x, int y, int z) {
        int W = 14, D = 12, H = 6;
        shell(w, x, y, z, W, D, H, Blocks.BRICKS, Blocks.BLUE_CONCRETE, Blocks.POLISHED_ANDESITE);
        // Дежурная стойка и столы следователей
        fill(w, x + 2, y + 1, z + 3, x + 6, y + 1, z + 3, Blocks.SPRUCE_SLAB);
        set(w, x + 4, y + 1, z + 2, Blocks.LECTERN);
        set(w, x + 2, y + 1, z + 7, Blocks.OAK_STAIRS);
        set(w, x + 2, y + 1, z + 8, Blocks.CRAFTING_TABLE);
        set(w, x + 5, y + 1, z + 7, Blocks.OAK_STAIRS);
        set(w, x + 5, y + 1, z + 8, Blocks.BOOKSHELF);
        // Камера КПЗ за железными решётками
        for (int zz = 4; zz < D - 1; zz++) {
            set(w, x + 9, y + 1, z + zz, Blocks.IRON_BARS);
            set(w, x + 9, y + 2, z + zz, Blocks.IRON_BARS);
            set(w, x + 9, y + 3, z + zz, Blocks.IRON_BARS);
        }
        set(w, x + 9, y + 1, z + 7, Blocks.IRON_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(w, x + 9, y + 2, z + 7, Blocks.IRON_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        set(w, x + 11, y + 1, z + 9, Blocks.GRAY_BED);
        FarmWorldBuilder.buildSign(w, x + 6, y + 1, z - 1, "ПОЛИЦИЯ", "Участок", "Работа: police", "");
    }

    /** ОТДЕЛЬНОЕ ЗДАНИЕ: БОЛЬНИЦА с красным крестом, палатами и лабораторией. */
    private static void buildHospital(ServerWorld w, int x, int y, int z) {
        int W = 16, D = 13, H = 6;
        shell(w, x, y, z, W, D, H, Blocks.WHITE_CONCRETE, Blocks.LIGHT_BLUE_CONCRETE, Blocks.POLISHED_DIORITE);
        // Красный крест на фасаде
        set(w, x + 7, y + 4, z, Blocks.RED_CONCRETE);
        set(w, x + 7, y + 5, z, Blocks.RED_CONCRETE);
        set(w, x + 7, y + 3, z, Blocks.RED_CONCRETE);
        set(w, x + 6, y + 4, z, Blocks.RED_CONCRETE);
        set(w, x + 8, y + 4, z, Blocks.RED_CONCRETE);
        // Регистратура
        fill(w, x + 2, y + 1, z + 3, x + 6, y + 1, z + 3, Blocks.QUARTZ_BLOCK);
        // Палаты с белыми кроватями
        for (int i = 0; i < 3; i++) {
            set(w, x + 2 + i * 4, y + 1, z + 7, Blocks.WHITE_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, BedPart.FOOT).with(HorizontalFacingBlock.FACING, Direction.SOUTH));
            set(w, x + 2 + i * 4, y + 1, z + 8, Blocks.WHITE_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, BedPart.HEAD).with(HorizontalFacingBlock.FACING, Direction.SOUTH));
            set(w, x + 4 + i * 4, y + 1, z + 7, Blocks.IRON_BLOCK);
        }
        // Лаборатория
        set(w, x + 12, y + 1, z + 3, Blocks.BREWING_STAND);
        set(w, x + 13, y + 1, z + 3, Blocks.CAULDRON);
        FarmWorldBuilder.buildSign(w, x + 7, y + 1, z - 1, "БОЛЬНИЦА", "Лечение и помощь", "Работа: doctor", "");
    }

    /** ОТДЕЛЬНОЕ ЗДАНИЕ: АДМИНИСТРАЦИЯ (МЭРИЯ) с колоннами, кабинетом мэра и залом заседаний. */
    private static void buildCityHall(ServerWorld w, int x, int y, int z) {
        int W = 18, D = 14, H = 7;
        shell(w, x, y, z, W, D, H, Blocks.QUARTZ_BLOCK, Blocks.SMOOTH_SANDSTONE, Blocks.POLISHED_DIORITE);
        // Торжественные колонны на входе
        for (int cx : new int[]{3, 6, 11, 14}) {
            fill(w, x + cx, y + 1, z - 1, x + cx, y + H - 1, z - 1, Blocks.QUARTZ_PILLAR);
        }
        // Красная ковровая дорожка
        fill(w, x + 8, y + 1, z + 1, x + 9, y + 1, z + 11, Blocks.RED_CARPET);
        // Кабинет мэра и стол заседаний
        fill(w, x + 2, y + 1, z + 5, x + 6, y + 1, z + 7, Blocks.DARK_OAK_PLANKS);
        fill(w, x + 11, y + 1, z + 5, x + 15, y + 1, z + 7, Blocks.DARK_OAK_PLANKS);
        set(w, x + 8, y + 1, z + 11, Blocks.LECTERN);
        set(w, x + 7, y + 1, z + 12, Blocks.BOOKSHELF);
        set(w, x + 10, y + 1, z + 12, Blocks.BOOKSHELF);
        set(w, x + 8, y + 5, z + 6, Blocks.GLOWSTONE);
        FarmWorldBuilder.buildSign(w, x + 8, y + 1, z - 2, "АДМИНИСТРАЦИЯ", "МЭРИЯ ГОРОДА", "Недвижимость", "");
    }

    /** ОТДЕЛЬНОЕ ЗДАНИЕ: БАНК с сейфом, стойками и золотым хранилищем. */
    private static void buildBank(ServerWorld w, int x, int y, int z) {
        int W = 14, D = 12, H = 6;
        shell(w, x, y, z, W, D, H, Blocks.QUARTZ_BLOCK, Blocks.GRAY_CONCRETE, Blocks.POLISHED_ANDESITE);
        fill(w, x + 2, y + 1, z + 4, x + W - 3, y + 1, z + 4, Blocks.SMOOTH_QUARTZ_SLAB);
        // Хранилище золота в дальней части
        fill(w, x + 3, y + 1, z + 9, x + 10, y + 1, z + 9, Blocks.IRON_BARS);
        set(w, x + 6, y + 1, z + 10, Blocks.GOLD_BLOCK);
        set(w, x + 7, y + 1, z + 10, Blocks.GOLD_BLOCK);
        set(w, x + 5, y + 1, z + 10, Blocks.CHEST);
        set(w, x + 8, y + 1, z + 10, Blocks.CHEST);
        FarmWorldBuilder.buildSign(w, x + 6, y + 1, z - 1, "БАНК", "Кредиты и займы", "/farm loan", "");
    }

    /** ОТДЕЛЬНОЕ ЗДАНИЕ: КАЗИНО с игровыми столами, автоматами, баром и золотыми люстрами. */
    private static void buildCasino(ServerWorld w, int x, int y, int z) {
        int W = 16, D = 14, H = 7;
        shell(w, x, y, z, W, D, H, Blocks.BLACK_CONCRETE, Blocks.RED_CONCRETE, Blocks.RED_CONCRETE);
        // Золотая подсветка фасада
        fill(w, x + 2, y + H, z + D - 1, x + W - 3, y + H, z + D - 1, Blocks.GOLD_BLOCK);
        // Столы рулетки и блэкджека (зелёное сукно)
        fill(w, x + 2, y + 1, z + 3, x + 5, y + 1, z + 5, Blocks.EMERALD_BLOCK);
        fill(w, x + 2, y + 2, z + 3, x + 5, y + 2, z + 5, Blocks.GREEN_CARPET);
        fill(w, x + 9, y + 1, z + 3, x + 12, y + 1, z + 5, Blocks.EMERALD_BLOCK);
        fill(w, x + 9, y + 2, z + 3, x + 12, y + 2, z + 5, Blocks.GREEN_CARPET);
        // «Игровые автоматы» вдоль стены
        for (int xx = 3; xx <= 12; xx += 2) {
            set(w, x + xx, y + 1, z + 1, Blocks.GOLD_BLOCK);
            set(w, x + xx, y + 2, z + 1, Blocks.REDSTONE_LAMP);
        }
        // Люстры
        set(w, x + 5, y + 5, z + 7, Blocks.GLOWSTONE);
        set(w, x + 10, y + 5, z + 7, Blocks.GLOWSTONE);
        FarmWorldBuilder.buildSign(w, x + 7, y + 1, z + D, "КАЗИНО", "Игровой зал", "ПКМ по Виктору", "");
    }

    /** Общая оболочка отдельного административного здания с окнами, дверью и светом. */
    private static void shell(ServerWorld w, int x, int y, int z, int W, int D, int H, Block wall, Block accent, Block floor) {
        fill(w, x, y, z, x + W - 1, y, z + D - 1, floor);
        for (int yy = 1; yy <= H; yy++) {
            for (int xx = 0; xx < W; xx++) {
                Block b = (yy == 1 || yy == H) ? accent : wall;
                set(w, x + xx, y + yy, z, b);
                set(w, x + xx, y + yy, z + D - 1, b);
            }
            for (int zz = 0; zz < D; zz++) {
                Block b = (yy == 1 || yy == H) ? accent : wall;
                set(w, x, y + yy, z + zz, b);
                set(w, x + W - 1, y + yy, z + zz, b);
            }
        }
        fill(w, x, y + H + 1, z, x + W - 1, y + H + 1, z + D - 1, accent);
        for (int xx = 2; xx < W - 2; xx += 3) {
            set(w, x + xx, y + 3, z, Blocks.GLASS_PANE);
            set(w, x + xx, y + 3, z + D - 1, Blocks.GLASS_PANE);
        }
        // Двери с обеих сторон (чтобы было удобно входить с дороги)
        set(w, x + W / 2, y + 1, z, Blocks.DARK_OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(w, x + W / 2, y + 2, z, Blocks.DARK_OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        set(w, x + W / 2, y + 1, z + D - 1, Blocks.DARK_OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(w, x + W / 2, y + 2, z + D - 1, Blocks.DARK_OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        set(w, x + W / 2, y + H, z + D / 2, Blocks.SEA_LANTERN);
    }

    /** Интерьер купленной недвижимости в стиле фото 6. */
    public static void buildPropertyInterior(ServerWorld w, ServerPlayerEntity player, String type) {
        int tier = switch (type) {
            case "apartment_low" -> 0;
            case "apartment_mid" -> 1;
            case "apartment_business" -> 2;
            case "penthouse" -> 3;
            default -> 4;
        };
        int x = player.getBlockPos().getX() + 18 + tier * 16;
        int y = player.getBlockPos().getY() - 1;
        int z = player.getBlockPos().getZ() + 18;
        int W = 12, D = 14, H = 5;
        Block wall = tier == 0 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.WHITE_CONCRETE;
        shell(w, x, y, z, W, D, H, wall, Blocks.GRAY_CONCRETE, Blocks.DARK_OAK_PLANKS);
        furnishApartment(w, x + 2, y, z + 1);
    }

    private static void npc(ServerWorld w, double x, double y, double z, String name) {
        VillagerEntity v = EntityType.VILLAGER.create(w);
        if (v == null) return;
        v.refreshPositionAndAngles(x, y, z, 180, 0);
        v.setCustomName(Text.literal(name));
        v.setCustomNameVisible(true);
        w.spawnEntity(v);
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
