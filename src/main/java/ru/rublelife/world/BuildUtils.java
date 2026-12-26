package ru.rublelife.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import ru.rublelife.entity.ModEntities;
import ru.rublelife.entity.NpcRole;
import ru.rublelife.entity.TownNpcEntity;

import java.util.Random;

public class BuildUtils {
    public static final Random RNG = new Random(1211L);

    public static void set(ServerWorld w, int x, int y, int z, Block b) {
        w.setBlockState(new BlockPos(x, y, z), b.getDefaultState(), Block.NOTIFY_LISTENERS);
    }

    public static void setState(ServerWorld w, int x, int y, int z, BlockState st) {
        w.setBlockState(new BlockPos(x, y, z), st, Block.NOTIFY_LISTENERS);
    }

    public static void fill(ServerWorld w, int x1, int y1, int z1, int x2, int y2, int z2, Block b) {
        int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    set(w, x, y, z, b);
                }
            }
        }
    }

    public static void hollowBox(ServerWorld w, int x1, int y1, int z1, int x2, int y2, int z2, Block wall) {
        int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (x == minX || x == maxX || z == minZ || z == maxZ) {
                        set(w, x, y, z, wall);
                    } else {
                        set(w, x, y, z, Blocks.AIR);
                    }
                }
            }
        }
    }

    public static void placeChest(ServerWorld w, int x, int y, int z, ItemStack... items) {
        set(w, x, y, z, Blocks.CHEST);
        if (w.getBlockEntity(new BlockPos(x, y, z)) instanceof ChestBlockEntity chest) {
            for (int i = 0; i < Math.min(items.length, chest.size()); i++) {
                chest.setStack(i, items[i]);
            }
        }
    }

    public static void placeLampPost(ServerWorld w, int x, int y, int z, Block post, Block top) {
        set(w, x, y, z, post);
        set(w, x, y + 1, z, post);
        set(w, x, y + 2, z, post);
        set(w, x, y + 3, z, top);
        set(w, x, y + 4, z, Blocks.LANTERN);
    }

    public static void spawnNpc(ServerWorld w, double x, double y, double z, NpcRole role) {
        TownNpcEntity npc = ModEntities.TOWN_NPC.create(w);
        if (npc != null) {
            npc.refreshPositionAndAngles(x, y, z, 0, 0);
            npc.setRole(role);
            w.spawnEntity(npc);
        }
    }

    public static Block randomPathBlock() {
        return switch (RNG.nextInt(7)) {
            case 0, 1 -> Blocks.DIRT_PATH;
            case 2 -> Blocks.PODZOL;
            case 3 -> Blocks.COARSE_DIRT;
            case 4 -> Blocks.GRAVEL;
            case 5 -> Blocks.COBBLESTONE;
            default -> Blocks.MOSSY_STONE_BRICKS;
        };
    }
}
