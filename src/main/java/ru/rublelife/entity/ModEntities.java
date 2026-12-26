package ru.rublelife.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import ru.rublelife.RubleLifeMod;

public class ModEntities {
    public static final EntityType<TownNpcEntity> TOWN_NPC = Registry.register(
            Registries.ENTITY_TYPE,
            RubleLifeMod.id("town_npc"),
            EntityType.Builder.create(TownNpcEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.95f)
                    .build()
    );

    public static void register() {
        FabricDefaultAttributeRegistry.register(TOWN_NPC, TownNpcEntity.createNpcAttributes());
    }
}
