package com.mrerenk.mapdistancefix.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class ClothConfigIntegration {

    private ClothConfigIntegration() {}

    public static void register(ModContainer modContainer) {
        modContainer.registerExtensionPoint(
            IConfigScreenFactory.class,
            (client, parent) -> ModConfigScreen.create(parent)
        );
    }
}
