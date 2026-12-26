package ru.rublelife;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.rublelife.command.RubleLifeCommands;
import ru.rublelife.entity.ModEntities;
import ru.rublelife.event.ApartmentAccessGuard;
import ru.rublelife.event.PlayerEvents;
import ru.rublelife.item.ModItems;
import ru.rublelife.network.RubleLifePayloads;

public class RubleLifeMod implements ModInitializer {
    public static final String MOD_ID = "rublelife";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModItems.register();
        ModEntities.register();
        RubleLifePayloads.registerCommon();
        RubleLifePayloads.registerServerHandlers();
        PlayerEvents.register();
        ApartmentAccessGuard.register();
        RubleLifeCommands.register();
        LOGGER.info("Мод «Жизнь в рублях» (RubleLife) успешно загружен для Minecraft 1.21.1!");
    }
}
