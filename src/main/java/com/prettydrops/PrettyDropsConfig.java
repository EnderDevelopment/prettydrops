package com.prettydrops;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Tunable physics constants. Values can be overridden from
 * config/prettydrops.properties (created on first load).
 */
public final class PrettyDropsConfig {
    /** Master switch, toggled with /prettydrops toggle. */
    public static boolean enabled = true;

    /** Fraction of vertical speed kept when an item bounces on a hard surface. */
    public static double bounceRestitution = 0.35;

    /** Extra horizontal damping per tick while the item flies through air. */
    public static double airDragHorizontal = 0.985;

    /** Vertical drag factor in air (higher = items fall more slowly and gently). */
    public static double airDragVertical = 0.995;

    /** Horizontal damping per tick while the item slides on the ground. */
    public static double groundFriction = 0.82;

    /** How much horizontal speed is converted into visual spin when rolling. */
    public static double rollingSpin = 1.5;

    /** Minimum downward speed (blocks/tick) needed for a bounce instead of a plain landing. */
    public static double minBounceSpeed = 0.12;

    /** Buoyancy push per tick while the item floats in water. */
    public static double waterBuoyancy = 0.06;

    private PrettyDropsConfig() {
    }

    public static void load() {
        Path file = FabricPaths.configFile("prettydrops.properties");
        if (!Files.exists(file)) {
            saveDefaults(file);
            return;
        }
        try {
            Properties props = new Properties();
            try (var in = Files.newInputStream(file)) {
                props.load(in);
            }
            enabled = readBool(props, "enabled", enabled);
            bounceRestitution = readBounded(props, "bounceRestitution", bounceRestitution, 0.0, 0.95);
            airDragHorizontal = readBounded(props, "airDragHorizontal", airDragHorizontal, 0.5, 1.0);
            airDragVertical = readBounded(props, "airDragVertical", airDragVertical, 0.5, 1.0);
            groundFriction = readBounded(props, "groundFriction", groundFriction, 0.05, 1.0);
            rollingSpin = readBounded(props, "rollingSpin", rollingSpin, 0.0, 4.0);
            minBounceSpeed = readBounded(props, "minBounceSpeed", minBounceSpeed, 0.0, 1.0);
            waterBuoyancy = readBounded(props, "waterBuoyancy", waterBuoyancy, 0.0, 0.5);
        } catch (IOException e) {
            PrettyDropsMod.LOGGER.warn("Could not read prettydrops.properties, keeping defaults", e);
        }
    }

    private static void saveDefaults(Path file) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Pretty Drops physics settings\n");
        sb.append("enabled=true\n");
        sb.append("# Fraction of vertical speed kept on a bounce (0 = no bounce)\n");
        sb.append("bounceRestitution=0.35\n");
        sb.append("# Horizontal air drag per tick (1 = no drag)\n");
        sb.append("airDragHorizontal=0.985\n");
        sb.append("# Vertical air drag per tick\n");
        sb.append("airDragVertical=0.995\n");
        sb.append("# Horizontal ground friction per tick\n");
        sb.append("groundFriction=0.82\n");
        sb.append("# Rolling spin strength\n");
        sb.append("rollingSpin=1.5\n");
        sb.append("# Minimum fall speed for a bounce\n");
        sb.append("minBounceSpeed=0.12\n");
        sb.append("# Upward push per tick while floating in water\n");
        sb.append("waterBuoyancy=0.06\n");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, sb.toString());
        } catch (IOException e) {
            PrettyDropsMod.LOGGER.warn("Could not write default prettydrops.properties", e);
        }
    }

    private static boolean readBool(Properties props, String key, boolean fallback) {
        String value = props.getProperty(key);
        if (value == null) {
            return fallback;
        }
        return Boolean.parseBoolean(value.trim());
    }

    private static double readBounded(Properties props, String key, double fallback, double min, double max) {
        String value = props.getProperty(key);
        if (value == null) {
            return fallback;
        }
        try {
            double parsed = Double.parseDouble(value.trim());
            return Math.clamp(parsed, min, max);
        } catch (NumberFormatException e) {
            PrettyDropsMod.LOGGER.warn("Invalid value for {} in prettydrops.properties: {}", key, value);
            return fallback;
        }
    }
}
