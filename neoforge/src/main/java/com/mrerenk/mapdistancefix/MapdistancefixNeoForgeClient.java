package com.mrerenk.mapdistancefix;

import com.mrerenk.mapdistancefix.config.ClothConfigIntegration;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

@Mod(value = MapdistancefixNeoForge.MOD_ID, dist = Dist.CLIENT)
public class MapdistancefixNeoForgeClient {

    public MapdistancefixNeoForgeClient(ModContainer modContainer) {
        if (ModList.get().isLoaded("cloth_config")) {
            ClothConfigIntegration.register(modContainer);
        }
    }
}
