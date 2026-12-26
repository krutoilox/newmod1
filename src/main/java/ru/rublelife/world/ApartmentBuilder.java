package ru.rublelife.world;

import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import ru.rublelife.economy.ApartmentTier;

import java.util.List;

public class ApartmentBuilder {
    public static class BuildingZone {
        public final int minX, minY, minZ, maxX, maxY, maxZ;
        public final List<ApartmentTier> tiers;

        public BuildingZone(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, List<ApartmentTier> tiers) {
            this.minX = minX; this.minY = minY; this.minZ = minZ;
            this.maxX = maxX; this.maxY = maxY; this.maxZ = maxZ;
            this.tiers = tiers;
        }

        public boolean contains(double x, double y, double z) {
            return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
        }
    }

    public static List<BuildingZone> getZones(int ox, int oy, int oz) {
        int cx = ox + 170;
        return List.of(
                new BuildingZone(cx + 22, oy, oz - 32, cx + 43, oy + 24, oz - 17, List.of(ApartmentTier.APT_5F_1R)),
                new BuildingZone(cx + 22, oy, oz - 10, cx + 43, oy + 38, oz + 5, List.of(ApartmentTier.APT_10F_1R, ApartmentTier.APT_10F_2R)),
                new BuildingZone(cx + 22, oy, oz + 12, cx + 43, oy + 62, oz + 27, List.of(ApartmentTier.APT_20F_3R, ApartmentTier.APT_20F_4R))
        );
    }

    public static void buildApartments(ServerWorld w, int ox, int oy, int oz) {
        int cx = ox + 170;
        buildModernTower(w, cx + 22, oy, oz - 32, 5);
        buildModernTower(w, cx + 22, oy, oz - 10, 10);
        buildModernTower(w, cx + 22, oy, oz + 12, 20);
    }

    private static void buildModernTower(ServerWorld w, int x, int y, int z, int floors) {
        int width = 21;
        int depth = 15;
        int floorH = 3;
        int topY = y + floors * floorH;

        for (int f = 0; f < floors; f++) {
            int fy = y + f * floorH;
            BuildUtils.hollowBox(w, x, fy, z, x + width, fy + floorH - 1, z + depth, Blocks.WHITE_CONCRETE);
            BuildUtils.fill(w, x, fy, z, x + width, fy, z + depth, Blocks.LIGHT_GRAY_CONCRETE);
            // Dark gray corners & floor dividers
            BuildUtils.fill(w, x, fy, z, x, fy + floorH - 1, z, Blocks.GRAY_CONCRETE);
            BuildUtils.fill(w, x + width, fy, z, x + width, fy + floorH - 1, z, Blocks.GRAY_CONCRETE);
            BuildUtils.fill(w, x, fy, z + depth, x, fy + floorH - 1, z + depth, Blocks.GRAY_CONCRETE);
            BuildUtils.fill(w, x + width, fy, z + depth, x + width, fy + floorH - 1, z + depth, Blocks.GRAY_CONCRETE);
            // Large windows
            for (int wx = x + 3; wx <= x + width - 3; wx += 4) {
                BuildUtils.set(w, wx, fy + 1, z, Blocks.GLASS_PANE);
                BuildUtils.set(w, wx + 1, fy + 1, z, Blocks.GLASS_PANE);
                BuildUtils.set(w, wx, fy + 1, z + depth, Blocks.GLASS_PANE);
                BuildUtils.set(w, wx + 1, fy + 1, z + depth, Blocks.GLASS_PANE);
            }
            // Central stairwell + furnished apartment beds/lighting
            BuildUtils.set(w, x + width / 2, fy + 1, z + depth / 2, Blocks.LANTERN);
            BuildUtils.set(w, x + 3, fy + 1, z + 3, Blocks.WHITE_BED);
            BuildUtils.set(w, x + width - 3, fy + 1, z + depth - 3, Blocks.BLUE_BED);
        }
        // Flat roof with parapet
        BuildUtils.fill(w, x, topY, z, x + width, topY, z + depth, Blocks.GRAY_CONCRETE);
        BuildUtils.hollowBox(w, x, topY + 1, z, x + width, topY + 1, z + depth, Blocks.BLACK_CONCRETE);
        // Entrance door
        BuildUtils.set(w, x, y + 1, z + depth / 2, Blocks.IRON_DOOR);
        BuildUtils.set(w, x, y + 2, z + depth / 2, Blocks.AIR);
    }
}
