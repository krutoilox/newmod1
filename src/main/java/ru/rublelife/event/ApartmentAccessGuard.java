package ru.rublelife.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import ru.rublelife.economy.ApartmentTier;
import ru.rublelife.economy.EconomyState;
import ru.rublelife.world.ApartmentBuilder;

public class ApartmentAccessGuard {
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 10 != 0) return;
            EconomyState state = EconomyState.get(server);
            if (!state.worldGenerated) return;

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (player.isCreative() || player.isSpectator()) continue;
                var d = state.getPlayer(player.getUuid());

                for (ApartmentBuilder.BuildingZone zone : ApartmentBuilder.getZones(state.originX, state.originY, state.originZ)) {
                    if (zone.contains(player.getX(), player.getY(), player.getZ())) {
                        boolean allowed = false;
                        for (ApartmentTier t : zone.tiers) {
                            if (d.ownedApartments.contains(t.id)) {
                                allowed = true;
                                break;
                            }
                        }
                        if (!allowed) {
                            player.requestTeleport(zone.minX - 2.5, state.originY + 1, (zone.minZ + zone.maxZ) / 2.0);
                            player.sendMessage(Text.literal("§cВход закрыт! Сначала купите квартиру в здании Администрации."), true);
                        }
                    }
                }
            }
        });
    }
}
