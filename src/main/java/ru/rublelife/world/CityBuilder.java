package ru.rublelife.world;

import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import ru.rublelife.entity.NpcRole;

public class CityBuilder {
    public static void buildEuropeanCity(ServerWorld w, int ox, int oy, int oz) {
        int cx = ox + 170;
        int cz = oz;

        // Ring-shaped asphalt avenues + sidewalks + central plaza with fountain
        for (int x = cx - 44; x <= cx + 52; x++) {
            for (int z = cz - 40; z <= cz + 40; z++) {
                double dist = Math.hypot(x - cx, z - cz);
                if (dist <= 12) {
                    BuildUtils.set(w, x, oy - 1, z, Blocks.SMOOTH_STONE);
                    BuildUtils.fill(w, x, oy, z, x, oy + 4, z, Blocks.AIR);
                } else if (dist >= 13 && dist <= 19) {
                    BuildUtils.set(w, x, oy - 1, z, Blocks.GRAY_CONCRETE); // inner ring asphalt
                    BuildUtils.fill(w, x, oy, z, x, oy + 4, z, Blocks.AIR);
                } else if (dist > 19 && dist <= 45) {
                    BuildUtils.set(w, x, oy - 1, z, Blocks.POLISHED_ANDESITE);
                }
            }
        }
        // Central fountain
        BuildUtils.fill(w, cx - 2, oy, cz - 2, cx + 2, oy, cz + 2, Blocks.QUARTZ_BLOCK);
        BuildUtils.fill(w, cx - 1, oy, cz - 1, cx + 1, oy, cz + 1, Blocks.WATER);
        BuildUtils.set(w, cx, oy + 1, cz, Blocks.QUARTZ_PILLAR);
        BuildUtils.set(w, cx, oy + 2, cz, Blocks.WATER);

        // Street lamps around plaza
        BuildUtils.placeLampPost(w, cx - 10, oy, cz, Blocks.DEEPSLATE_TILE_WALL, Blocks.LANTERN);
        BuildUtils.placeLampPost(w, cx + 10, oy, cz, Blocks.DEEPSLATE_TILE_WALL, Blocks.LANTERN);
        BuildUtils.placeLampPost(w, cx, oy, cz - 10, Blocks.DEEPSLATE_TILE_WALL, Blocks.LANTERN);
        BuildUtils.placeLampPost(w, cx, oy, cz + 10, Blocks.DEEPSLATE_TILE_WALL, Blocks.LANTERN);

        // Public & Commercial European buildings around the ring
        buildEuropeanBuilding(w, cx - 34, oy, cz - 24, 14, 12, 16, NpcRole.ADMIN, "Администрация");
        buildEuropeanBuilding(w, cx - 34, oy, cz + 8,  14, 12, 16, NpcRole.BANK, "Банк");
        buildEuropeanBuilding(w, cx - 14, oy, cz - 36, 12, 10, 14, NpcRole.HOSPITAL, "Больница");
        buildEuropeanBuilding(w, cx + 2,  oy, cz - 36, 12, 10, 14, NpcRole.GROCERY, "Продуктовый");
        buildEuropeanBuilding(w, cx - 14, oy, cz + 22, 12, 10, 14, NpcRole.CASINO, "Казино");
        buildEuropeanBuilding(w, cx + 2,  oy, cz + 22, 12, 10, 12, NpcRole.CITIZEN, "Кинотеатр/Кафе");

        // Modern purchasable apartment towers
        ApartmentBuilder.buildApartments(w, ox, oy, oz);
    }

    private static void buildEuropeanBuilding(ServerWorld w, int x, int y, int z, int width, int depth, int height, NpcRole role, String label) {
        BuildUtils.hollowBox(w, x, y, z, x + width, y + height, z + depth, Blocks.SMOOTH_SANDSTONE);
        BuildUtils.fill(w, x, y, z, x + width, y, z + depth, Blocks.POLISHED_DIORITE);
        // Dark slate mansard roof
        BuildUtils.fill(w, x - 1, y + height, z - 1, x + width + 1, y + height, z + depth + 1, Blocks.DEEPSLATE_TILES);
        BuildUtils.fill(w, x, y + height + 1, z, x + width, y + height + 1, z + depth, Blocks.BLACKSTONE_SLAB);

        // Tall European windows & French balconies
        for (int fy = y + 2; fy < y + height - 1; fy += 4) {
            for (int wx = x + 2; wx < x + width - 1; wx += 3) {
                BuildUtils.set(w, wx, fy, z, Blocks.GLASS_PANE);
                BuildUtils.set(w, wx, fy + 1, z, Blocks.GLASS_PANE);
                BuildUtils.set(w, wx, fy, z + depth, Blocks.GLASS_PANE);
                BuildUtils.set(w, wx, fy + 1, z + depth, Blocks.GLASS_PANE);
                BuildUtils.set(w, wx, fy, z + depth + 1, Blocks.IRON_BARS);
            }
        }
        // Entrance & interior lights
        BuildUtils.set(w, x + width / 2, y + 1, z + depth, Blocks.AIR);
        BuildUtils.set(w, x + width / 2, y + 2, z + depth, Blocks.AIR);
        BuildUtils.set(w, x + width / 2, y + 3, z + depth / 2, Blocks.LANTERN);

        // Spawn main NPC + 2 residents
        BuildUtils.spawnNpc(w, x + width / 2.0, y + 1, z + depth / 2.0, role);
        BuildUtils.spawnNpc(w, x + 2.5, y + 1, z + 2.5, NpcRole.CITIZEN);
    }
}
