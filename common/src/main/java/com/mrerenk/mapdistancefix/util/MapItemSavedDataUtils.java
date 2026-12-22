package com.mrerenk.mapdistancefix.util;

import com.mrerenk.mapdistancefix.config.ModConfig;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;

public final class MapItemSavedDataUtils {

    private static final Set<Identifier> SUPPORTED_STRUCTURES = Set.of(
        Identifier.withDefaultNamespace("mansion"),
        Identifier.withDefaultNamespace("monument"),
        Identifier.withDefaultNamespace("red_x"),
        Identifier.withDefaultNamespace("village_desert"),
        Identifier.withDefaultNamespace("village_plains"),
        Identifier.withDefaultNamespace("village_savanna"),
        Identifier.withDefaultNamespace("village_snowy"),
        Identifier.withDefaultNamespace("village_taiga"),
        Identifier.withDefaultNamespace("jungle_temple"),
        Identifier.withDefaultNamespace("swamp_hut"),
        Identifier.withDefaultNamespace("trial_chambers"),
        Identifier.withDefaultNamespace("abandoned_camp"),
        Identifier.withDefaultNamespace("ancient_city"),
        Identifier.withDefaultNamespace("desert_pyramid"),
        Identifier.withDefaultNamespace("mineshaft"),
        Identifier.withDefaultNamespace("ocean_ruin_warm")
    );

    private MapItemSavedDataUtils() {}

    public static byte calculateRotation(double yRot) {
        double adjustedYRot = yRot < 0.0 ? yRot - 8.0 : yRot + 8.0;
        return (byte) ((adjustedYRot * 16.0) / 360.0);
    }

    public static int calculateDistance(
        double fromX,
        double fromZ,
        double toX,
        double toZ
    ) {
        double deltaX = fromX - toX;
        double deltaZ = fromZ - toZ;
        return (int) Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
    }

    public static Component formatDistanceComponent(
        int distance,
        ModConfig config
    ) {
        String formattedString;

        if (
            config.isUseShortUnits() &&
            distance >= config.getShortUnitThreshold()
        ) {
            double shortDist = distance / 1000.0;
            String numberStr = String.format(Locale.ROOT, "%.1f", shortDist);

            if (numberStr.endsWith(".0")) {
                numberStr = numberStr.substring(0, numberStr.length() - 2);
            }
            numberStr += "k";

            formattedString = config
                .getDistanceFormat()
                .replace("%d", numberStr);
        } else {
            formattedString = config
                .getDistanceFormat()
                .replace("%d", String.valueOf(distance));
        }

        return Component.literal(formattedString);
    }

    public static Component appendDistanceToName(
        Component originalName,
        int distance,
        ModConfig config
    ) {
        Component distanceComponent = formatDistanceComponent(distance, config);

        if (originalName == null || originalName.getString().isEmpty()) {
            return distanceComponent;
        }

        return originalName
            .copy()
            .append(Component.literal(" - "))
            .append(distanceComponent);
    }

    public static boolean isSupportedStructure(Holder<MapDecorationType> type) {
        return type
            .unwrapKey()
            .map(key -> SUPPORTED_STRUCTURES.contains(key.identifier()))
            .orElse(false);
    }
}
