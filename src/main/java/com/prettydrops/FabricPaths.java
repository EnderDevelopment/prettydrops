package com.prettydrops;

import java.nio.file.Path;

/**
 * Small helper that resolves paths inside the game directory,
 * working on both the dedicated server and the client.
 */
public final class FabricPaths {
    private static Path gameDir;

    private FabricPaths() {
    }

    public static void setGameDir(Path dir) {
        gameDir = dir;
    }

    public static Path configFile(String name) {
        return gameDir().resolve("config").resolve(name);
    }

    private static Path gameDir() {
        if (gameDir == null) {
            gameDir = Path.of("").toAbsolutePath();
        }
        return gameDir;
    }
}
