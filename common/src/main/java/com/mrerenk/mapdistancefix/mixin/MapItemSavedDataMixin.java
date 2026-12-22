package com.mrerenk.mapdistancefix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mrerenk.mapdistancefix.config.ModConfig;
import com.mrerenk.mapdistancefix.util.MapItemSavedDataUtils;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin {

    @Shadow
    @Final
    private Map<String, MapDecoration> decorations;

    @Shadow
    @Final
    public int centerX;

    @Shadow
    @Final
    public int centerZ;

    @Shadow
    @Final
    public byte scale;

    @ModifyReturnValue(
        method = "decorationTypeForPlayerOutsideMap",
        at = @At("RETURN")
    )
    private Holder<MapDecorationType> mapdistancefix$keepPlayerMarkerOutsideLimits(
        Holder<MapDecorationType> original
    ) {
        return original != null
            ? original
            : MapDecorationTypes.PLAYER_OFF_LIMITS;
    }

    @SuppressWarnings("deprecation")
    @WrapOperation(
        method = "addDecoration",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/core/Holder;BBBLjava/util/Optional;)Lnet/minecraft/world/level/saveddata/maps/MapDecoration;"
        )
    )
    private MapDecoration mapdistancefix$wrapNewMapDecoration(
        Holder<MapDecorationType> decorationType,
        byte x,
        byte y,
        byte rot,
        Optional<Component> nameOptional,
        Operation<MapDecoration> original,
        @Local(argsOnly = true, ordinal = 0) double xPos,
        @Local(argsOnly = true, ordinal = 1) double zPos,
        @Local(argsOnly = true, ordinal = 2) double yRot
    ) {
        ModConfig config = ModConfig.get();
        boolean isOffMapPlayer =
            decorationType.is(MapDecorationTypes.PLAYER_OFF_MAP) ||
            decorationType.is(MapDecorationTypes.PLAYER_OFF_LIMITS);
        boolean isNormalPlayer = decorationType.is(MapDecorationTypes.PLAYER);

        if (isOffMapPlayer || isNormalPlayer) {
            boolean showDistance =
                config.isShowDistance() &&
                ((isOffMapPlayer && config.isShowDistanceWhenOffMap()) ||
                    (isNormalPlayer &&
                        config.isShowDistanceInsideBoundaries()));

            if (showDistance) {
                double targetX = this.centerX;
                double targetZ = this.centerZ;
                double closestDistanceSq = Double.MAX_VALUE;

                if (config.isShowStructureDistances()) {
                    int blocksPerPixel = 1 << this.scale;
                    for (MapDecoration dec : this.decorations.values()) {
                        if (
                            MapItemSavedDataUtils.isSupportedStructure(
                                dec.type()
                            )
                        ) {
                            double structWorldX =
                                ((dec.x() * blocksPerPixel) / 2.0) +
                                this.centerX;
                            double structWorldZ =
                                ((dec.y() * blocksPerPixel) / 2.0) +
                                this.centerZ;

                            double dx = xPos - structWorldX;
                            double dz = zPos - structWorldZ;
                            double distSq = dx * dx + dz * dz;

                            if (distSq < closestDistanceSq) {
                                closestDistanceSq = distSq;
                                targetX = structWorldX;
                                targetZ = structWorldZ;
                            }
                        }
                    }
                }

                int distance = MapItemSavedDataUtils.calculateDistance(
                    xPos,
                    zPos,
                    targetX,
                    targetZ
                );

                Component newName = MapItemSavedDataUtils.appendDistanceToName(
                    nameOptional.orElse(null),
                    distance,
                    config
                );
                nameOptional = Optional.of(newName);
            }
        }

        Holder<MapDecorationType> finalType = isOffMapPlayer
            ? MapDecorationTypes.PLAYER
            : decorationType;
        // Vanilla 26.1-26.2 passes rot=0 for off-map players instead of calculating rotation.
        byte finalRot = isOffMapPlayer
            ? MapItemSavedDataUtils.calculateRotation(yRot)
            : rot;
        return original.call(finalType, x, y, finalRot, nameOptional);
    }

    @ModifyExpressionValue(
        method = "calculateRotation",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;dimension:Lnet/minecraft/resources/ResourceKey;"
        )
    )
    private ResourceKey<Level> mapdistancefix$disableNetherSpin(
        ResourceKey<Level> original
    ) {
        return original == Level.NETHER ? Level.OVERWORLD : original;
    }
}
