package com.mrerenk.mapdistancefix.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mrerenk.mapdistancefix.config.ModConfig;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

public class MapDistanceFixCommand {

    // Construct directly so the same bytecode works across 26.1-26.3 and 26.4+ where LEVEL_GAMEMASTERS moved.
    private static final PermissionCheck GAMEMASTER_PERMISSION =
        new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);

    // 26.4+ requires SerializableArgument wrappers instead of raw Brigadier argument types.
    private static final boolean USE_SERIALIZABLE_ARGUMENTS = hasClass(
        "net.minecraft.commands.arguments.SerializableArgument"
    );

    public static void register(
        CommandDispatcher<CommandSourceStack> dispatcher
    ) {
        ModConfig defaults = new ModConfig();
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(
            "mapdistancefix"
        ).requires(Commands.hasPermission(GAMEMASTER_PERMISSION));

        root.then(
            Commands.literal("status").executes(
                MapDistanceFixCommand::executeStatus
            )
        );

        root.then(
            Commands.literal("reload").executes(
                MapDistanceFixCommand::executeReload
            )
        );

        LiteralArgumentBuilder<CommandSourceStack> configNode =
            Commands.literal("config");

        registerBooleanConfig(
            configNode,
            "showDistance",
            ModConfig::isShowDistance,
            ModConfig::setShowDistance,
            defaults.isShowDistance()
        );
        registerBooleanConfig(
            configNode,
            "showDistanceWhenOffMap",
            ModConfig::isShowDistanceWhenOffMap,
            ModConfig::setShowDistanceWhenOffMap,
            defaults.isShowDistanceWhenOffMap()
        );
        registerBooleanConfig(
            configNode,
            "showDistanceInsideBoundaries",
            ModConfig::isShowDistanceInsideBoundaries,
            ModConfig::setShowDistanceInsideBoundaries,
            defaults.isShowDistanceInsideBoundaries()
        );
        registerBooleanConfig(
            configNode,
            "showStructureDistances",
            ModConfig::isShowStructureDistances,
            ModConfig::setShowStructureDistances,
            defaults.isShowStructureDistances()
        );
        registerBooleanConfig(
            configNode,
            "useShortUnits",
            ModConfig::isUseShortUnits,
            ModConfig::setUseShortUnits,
            defaults.isUseShortUnits()
        );

        configNode.then(
            Commands.literal("distanceFormat")
                .then(
                    Commands.literal("get").executes(ctx ->
                        sendGetResult(
                            ctx,
                            "distanceFormat",
                            ModConfig::getDistanceFormat
                        )
                    )
                )
                .then(
                    Commands.literal("set").then(
                        Commands.argument(
                            "value",
                            stringArgument()
                        ).executes(ctx ->
                            applySet(
                                ctx,
                                "distanceFormat",
                                StringArgumentType.getString(ctx, "value"),
                                ModConfig::setDistanceFormat,
                                ModConfig::getDistanceFormat
                            )
                        )
                    )
                )
                .then(
                    Commands.literal("reset").executes(ctx ->
                        applyReset(
                            ctx,
                            "distanceFormat",
                            defaults.getDistanceFormat(),
                            ModConfig::setDistanceFormat
                        )
                    )
                )
        );

        configNode.then(
            Commands.literal("shortUnitThreshold")
                .then(
                    Commands.literal("get").executes(ctx ->
                        sendGetResult(
                            ctx,
                            "shortUnitThreshold",
                            ModConfig::getShortUnitThreshold
                        )
                    )
                )
                .then(
                    Commands.literal("set").then(
                        Commands.argument(
                            "value",
                            integerArgument(
                                ModConfig.MIN_SHORT_UNIT_THRESHOLD,
                                ModConfig.MAX_SHORT_UNIT_THRESHOLD
                            )
                        ).executes(ctx ->
                            applySet(
                                ctx,
                                "shortUnitThreshold",
                                IntegerArgumentType.getInteger(ctx, "value"),
                                ModConfig::setShortUnitThreshold,
                                ModConfig::getShortUnitThreshold
                            )
                        )
                    )
                )
                .then(
                    Commands.literal("reset").executes(ctx ->
                        applyReset(
                            ctx,
                            "shortUnitThreshold",
                            defaults.getShortUnitThreshold(),
                            ModConfig::setShortUnitThreshold
                        )
                    )
                )
        );

        root.then(configNode);
        var registeredRoot = dispatcher.register(root);

        dispatcher.register(
            Commands.literal("mdf")
                .requires(Commands.hasPermission(GAMEMASTER_PERMISSION))
                .redirect(registeredRoot)
        );
    }

    private static void registerBooleanConfig(
        LiteralArgumentBuilder<CommandSourceStack> node,
        String name,
        Predicate<ModConfig> getter,
        BiConsumer<ModConfig, Boolean> setter,
        boolean defaultValue
    ) {
        node.then(
            Commands.literal(name)
                .then(
                    Commands.literal("get").executes(ctx ->
                        sendGetResult(ctx, name, getter::test)
                    )
                )
                .then(
                    Commands.literal("set").then(
                        Commands.argument(
                            "value",
                            boolArgument()
                        ).executes(ctx ->
                            applySet(
                                ctx,
                                name,
                                BoolArgumentType.getBool(ctx, "value"),
                                setter,
                                getter::test
                            )
                        )
                    )
                )
                .then(
                    Commands.literal("reset").executes(ctx ->
                        applyReset(ctx, name, defaultValue, setter)
                    )
                )
        );
    }

    private static int executeStatus(
        CommandContext<CommandSourceStack> context
    ) {
        ModConfig config = ModConfig.get();
        MutableComponent message = Component.translatableWithFallback(
            "command.mapdistancefix.status.header",
            "MapDistanceFix Configuration Status:"
        );
        appendStatusEntry(message, "showDistance", config.isShowDistance());
        appendStatusEntry(
            message,
            "showDistanceWhenOffMap",
            config.isShowDistanceWhenOffMap()
        );
        appendStatusEntry(
            message,
            "showDistanceInsideBoundaries",
            config.isShowDistanceInsideBoundaries()
        );
        appendStatusEntry(
            message,
            "showStructureDistances",
            config.isShowStructureDistances()
        );
        appendStatusEntry(
            message,
            "distanceFormat",
            config.getDistanceFormat()
        );
        appendStatusEntry(message, "useShortUnits", config.isUseShortUnits());
        appendStatusEntry(
            message,
            "shortUnitThreshold",
            config.getShortUnitThreshold()
        );
        context.getSource().sendSuccess(() -> message, false);
        return 1;
    }

    private static void appendStatusEntry(
        MutableComponent message,
        String option,
        Object value
    ) {
        message
            .append("\n")
            .append(
                Component.translatableWithFallback(
                    "command.mapdistancefix.status.entry",
                    "- %s: %s",
                    option,
                    String.valueOf(value)
                )
            );
    }

    private static int executeReload(
        CommandContext<CommandSourceStack> context
    ) {
        ModConfig.load();
        context
            .getSource()
            .sendSuccess(
                () ->
                    Component.translatableWithFallback(
                        "command.mapdistancefix.reload.success",
                        "MapDistanceFix configuration reloaded."
                    ),
                true
            );
        return 1;
    }

    private static int sendGetResult(
        CommandContext<CommandSourceStack> context,
        String option,
        Function<ModConfig, Object> getter
    ) {
        String value = String.valueOf(getter.apply(ModConfig.get()));
        context
            .getSource()
            .sendSuccess(
                () ->
                    Component.translatableWithFallback(
                        "command.mapdistancefix.config.get",
                        "%s is currently set to: %s",
                        option,
                        value
                    ),
                false
            );
        return 1;
    }

    private static <T> int applySet(
        CommandContext<CommandSourceStack> context,
        String option,
        T value,
        BiConsumer<ModConfig, T> setter,
        Function<ModConfig, Object> getter
    ) {
        ModConfig config = ModConfig.get();
        setter.accept(config, value);
        config.save();
        String appliedValue = String.valueOf(getter.apply(config));
        context
            .getSource()
            .sendSuccess(
                () ->
                    Component.translatableWithFallback(
                        "command.mapdistancefix.config.set",
                        "Set %s to %s",
                        option,
                        appliedValue
                    ),
                true
            );
        return 1;
    }

    private static <T> int applyReset(
        CommandContext<CommandSourceStack> context,
        String option,
        T defaultValue,
        BiConsumer<ModConfig, T> setter
    ) {
        ModConfig config = ModConfig.get();
        setter.accept(config, defaultValue);
        config.save();
        String finalValue = String.valueOf(defaultValue);
        context
            .getSource()
            .sendSuccess(
                () ->
                    Component.translatableWithFallback(
                        "command.mapdistancefix.config.reset",
                        "Reset %s to default: %s",
                        option,
                        finalValue
                    ),
                true
            );
        return 1;
    }

    private static boolean hasClass(String className) {
        try {
            Class.forName(
                className,
                false,
                MapDistanceFixCommand.class.getClassLoader()
            );
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static ArgumentType<Boolean> boolArgument() {
        return USE_SERIALIZABLE_ARGUMENTS
            ? Arguments264.bool()
            : BoolArgumentType.bool();
    }

    private static ArgumentType<Integer> integerArgument(int min, int max) {
        return USE_SERIALIZABLE_ARGUMENTS
            ? Arguments264.integer(min, max)
            : IntegerArgumentType.integer(min, max);
    }

    private static ArgumentType<String> stringArgument() {
        return USE_SERIALIZABLE_ARGUMENTS
            ? Arguments264.string()
            : StringArgumentType.string();
    }

    private static final class Arguments264 {

        private static ArgumentType<Boolean> bool() {
            return BooleanArgument.bool();
        }

        private static ArgumentType<Integer> integer(int min, int max) {
            return IntegerArgument.integer(min, max);
        }

        private static ArgumentType<String> string() {
            return StringArgument.string();
        }
    }
}
