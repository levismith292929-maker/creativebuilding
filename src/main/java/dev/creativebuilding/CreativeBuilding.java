package dev.creativebuilding;

import net.fabricmc.api.ModInitializer;

public final class CreativeBuilding implements ModInitializer {
    public static final String MOD_ID = "creativebuilding";

    @Override
    public void onInitialize() {
        ModItems.initialize();
    }
}
