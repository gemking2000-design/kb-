package kbmod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Reads config/kbdisplacement.properties, reloading it whenever it changes. */
public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("kbdisplacement.properties");
    private static final Properties PROPS = new Properties();
    private static long loaded = -1;

    public static String mode = "angle";
    public static double angle = 90;
    public static boolean enabled = true;

    public static synchronized void reload() {
        try {
            if (Files.notExists(FILE)) {
                Files.writeString(FILE, "# mode: angle, pull, random or off\nmode=angle\n# degrees, used by angle mode (90 = sideways)\nangle=90\n");
            }
            long modified = Files.getLastModifiedTime(FILE).toMillis();
            if (modified == loaded) return;
            loaded = modified;
            try (var in = Files.newInputStream(FILE)) {
                PROPS.load(in);
            }
            mode = PROPS.getProperty("mode", "angle").trim().toLowerCase();
            angle = Double.parseDouble(PROPS.getProperty("angle", "90").trim());
        } catch (IOException | NumberFormatException e) {
            System.err.println("[kbdisplacement] Bad config: " + e.getMessage());
        }
    }
}
