package ru.rublelife.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import ru.rublelife.RubleLifeMod;

public class ModItems {
    public static final Item RUBLE_100 = register("ruble_100", new RubleNoteItem(100L, new Item.Settings().maxCount(64)));
    public static final Item RUBLE_500 = register("ruble_500", new RubleNoteItem(500L, new Item.Settings().maxCount(64)));
    public static final Item RUBLE_1000 = register("ruble_1000", new RubleNoteItem(1000L, new Item.Settings().maxCount(64)));
    public static final Item FARM_GUIDE = register("farm_guide", new FarmGuideItem(new Item.Settings().maxCount(1)));

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, RubleLifeMod.id(name), item);
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(FARM_GUIDE);
            entries.add(RUBLE_100);
            entries.add(RUBLE_500);
            entries.add(RUBLE_1000);
        });
    }
}
