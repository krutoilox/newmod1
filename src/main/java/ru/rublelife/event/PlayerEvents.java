package ru.rublelife.event;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import ru.rublelife.economy.EconomyService;
import ru.rublelife.economy.EconomyState;
import ru.rublelife.item.ModItems;
import ru.rublelife.world.WorldLayoutGenerator;

public class PlayerEvents {
    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;
            var state = EconomyState.get(server);
            var world = server.getOverworld();

            if (!state.worldGenerated) {
                int ox = 0;
                int oz = 0;
                int oy = world.getTopY() > 64 ? 64 : world.getSeaLevel();
                WorldLayoutGenerator.generateAll(world, ox, oy, oz);
                state.worldGenerated = true;
                state.originX = ox;
                state.originY = oy;
                state.originZ = oz;
                state.markDirty();
                player.requestTeleport(ox + 6, oy + 1, oz + 14);
            }

            var d = state.getPlayer(player.getUuid());
            if (!d.initialized) {
                d.initialized = true;
                d.balance = EconomyState.STARTING_BALANCE;
                state.markDirty();

                player.getInventory().offerOrDrop(new ItemStack(Items.WOODEN_PICKAXE));
                player.getInventory().offerOrDrop(new ItemStack(Items.WOODEN_AXE));
                player.getInventory().offerOrDrop(new ItemStack(Items.WOODEN_SHOVEL));
                player.getInventory().offerOrDrop(new ItemStack(Items.WOODEN_HOE));
                player.getInventory().offerOrDrop(new ItemStack(Items.WOODEN_SWORD));
                player.getInventory().offerOrDrop(new ItemStack(ModItems.FARM_GUIDE));

                player.sendMessage(Text.literal("§6Добро пожаловать в «Жизнь в рублях»!"), false);
                player.sendMessage(Text.literal("§aНачальный капитал: §e500 ₽§a и набор деревянных инструментов."), false);
                player.sendMessage(Text.literal("§7Вокруг — уютная лесная ферма, в 50 блоках — рынок, дальше — европейский город!"), false);
            }

            EconomyService.sync(player);
        });
    }
}
