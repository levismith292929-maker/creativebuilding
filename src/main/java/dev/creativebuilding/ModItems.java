package dev.creativebuilding;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;

public final class ModItems {
    public static final Item SELECTION_WAND = register("selection_wand");
    public static final Item SCALE_WAND = register("scale_wand");
    public static final Item MOVE_WAND = register("move_wand");

    private static final ResourceKey<CreativeModeTab> CREATIVE_TAB_KEY =
            ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(),
                    Identifier.fromNamespaceAndPath(CreativeBuilding.MOD_ID, "creative_building"));

    private static final CreativeModeTab CREATIVE_TAB = FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.creativebuilding"))
            .icon(() -> new ItemStack(SELECTION_WAND))
            .displayItems((parameters, output) -> {
                output.accept(SELECTION_WAND);
                output.accept(SCALE_WAND);
                output.accept(MOVE_WAND);
            })
            .build();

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
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CREATIVE_TAB_KEY, CREATIVE_TAB);
    }
}
