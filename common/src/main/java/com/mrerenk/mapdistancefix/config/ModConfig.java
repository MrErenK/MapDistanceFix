package com.mrerenk.mapdistancefix.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModConfig {

    public static final int MIN_SHORT_UNIT_THRESHOLD = 100;
    public static final int MAX_SHORT_UNIT_THRESHOLD = 10000;
    private static final String DEFAULT_DISTANCE_FORMAT = "%dm";
    private static final String CONFIG_FILE_NAME = "mapdistancefix.json";
    private static final Logger LOGGER = LoggerFactory.getLogger(
        "MapDistanceFix"
    );
    private static final Gson GSON = new GsonBuilder()
        .setPrettyPrinting()
        .create();

    private static volatile Path configDir = Paths.get("config");
    private static volatile ModConfig instance;

    private boolean showDistance = true;
    private boolean showDistanceWhenOffMap = true;
    private boolean showDistanceInsideBoundaries = false;
    private boolean showStructureDistances = true;
    private String distanceFormat = DEFAULT_DISTANCE_FORMAT;
    private boolean useShortUnits = true;
    private int shortUnitThreshold = 1000;

    public static void setConfigDir(Path dir) {
        if (dir != null) {
            configDir = dir;
        }
    }

    private static Path getConfigPath() {
        return configDir.resolve(CONFIG_FILE_NAME);
    }

    public static ModConfig get() {
        ModConfig current = instance;
        if (current == null) {
            synchronized (ModConfig.class) {
                current = instance;
                if (current == null) {
                    load();
                    current = instance;
                }
            }
        }
        return current;
    }

    public static synchronized void load() {
        Path configPath = getConfigPath();
        if (Files.exists(configPath)) {
            try (
                Reader reader = Files.newBufferedReader(
                    configPath,
                    StandardCharsets.UTF_8
                )
            ) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded == null) {
                    loaded = new ModConfig();
                }
                loaded.sanitize();
                instance = loaded;
            } catch (Exception e) {
                LOGGER.error(
                    "Failed to load MapDistanceFix config from {}, using defaults.",
                    configPath,
                    e
                );
                instance = new ModConfig();
            }
        } else {
            ModConfig defaults = new ModConfig();
            defaults.save();
            instance = defaults;
        }
    }

    public void save() {
        synchronized (ModConfig.class) {
            sanitize();
            Path configPath = getConfigPath();
            try {
                Path parent = configPath.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                try (
                    Writer writer = Files.newBufferedWriter(
                        configPath,
                        StandardCharsets.UTF_8
                    )
                ) {
                    GSON.toJson(this, writer);
                }
            } catch (IOException e) {
                LOGGER.error(
                    "Failed to save MapDistanceFix config to {}.",
                    configPath,
                    e
                );
            }
        }
    }

    private void sanitize() {
        if (distanceFormat == null || distanceFormat.isEmpty()) {
            distanceFormat = DEFAULT_DISTANCE_FORMAT;
        }
        shortUnitThreshold = Math.clamp(
            shortUnitThreshold,
            MIN_SHORT_UNIT_THRESHOLD,
            MAX_SHORT_UNIT_THRESHOLD
        );
    }

    public boolean isShowDistance() {
        return showDistance;
    }

    public void setShowDistance(boolean showDistance) {
        this.showDistance = showDistance;
    }

    public boolean isShowDistanceWhenOffMap() {
        return showDistanceWhenOffMap;
    }

    public void setShowDistanceWhenOffMap(boolean showDistanceWhenOffMap) {
        this.showDistanceWhenOffMap = showDistanceWhenOffMap;
    }

    public boolean isShowDistanceInsideBoundaries() {
        return showDistanceInsideBoundaries;
    }

    public void setShowDistanceInsideBoundaries(
        boolean showDistanceInsideBoundaries
    ) {
        this.showDistanceInsideBoundaries = showDistanceInsideBoundaries;
    }

    public boolean isShowStructureDistances() {
        return showStructureDistances;
    }

    public void setShowStructureDistances(boolean showStructureDistances) {
        this.showStructureDistances = showStructureDistances;
    }

    public String getDistanceFormat() {
        return distanceFormat;
    }

    public void setDistanceFormat(String distanceFormat) {
        this.distanceFormat =
            distanceFormat == null || distanceFormat.isEmpty()
                ? DEFAULT_DISTANCE_FORMAT
                : distanceFormat;
    }

    public boolean isUseShortUnits() {
        return useShortUnits;
    }

    public void setUseShortUnits(boolean useShortUnits) {
        this.useShortUnits = useShortUnits;
    }

    public int getShortUnitThreshold() {
        return shortUnitThreshold;
    }

    public void setShortUnitThreshold(int shortUnitThreshold) {
        this.shortUnitThreshold = Math.clamp(
            shortUnitThreshold,
            MIN_SHORT_UNIT_THRESHOLD,
            MAX_SHORT_UNIT_THRESHOLD
        );
    }
}
