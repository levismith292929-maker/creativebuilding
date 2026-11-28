package dev.creativebuilding;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponents;

public final class ModItems {
    public static final Item SELECTION_WAND = register("selection_wand");
    public static final Item SCALE_WAND = register("scale_wand");
    public static final Item MOVE_WAND = register("move_wand");

    private ModItems() {}

    private static Item register(String path) {
        Identifier id = Identifier.fromNamespaceAndPath(CreativeBuilding.MOD_ID, path);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        Item item = new Item(new Item.Properties()
                .setId(key)
                .stacksTo(1)
                .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
        return Registry.register(BuiltInRegistries.ITEM, id, item);
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(SELECTION_WAND);
            entries.accept(SCALE_WAND);
            entries.accept(MOVE_WAND);
        });
    }
}
