package emberfx;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

// сохраняет все public static настройки в config/emberfx.properties
public final class EmberConfig {
    private static final Class<?>[] OWNERS = {EmberFX.class, EmberExtras.class, EmberSky.class, EmberHand.class};

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("emberfx.properties"); }

    private static boolean isSetting(Field f) {
        int m = f.getModifiers();
        return Modifier.isPublic(m) && Modifier.isStatic(m) && !Modifier.isFinal(m)
            && (f.getType() == int.class || f.getType() == boolean.class);
    }

    public static void save() {
        Properties p = new Properties();
        try {
            for (Class<?> c : OWNERS)
                for (Field f : c.getDeclaredFields())
                    if (isSetting(f)) p.setProperty(c.getSimpleName() + "." + f.getName(), String.valueOf(f.get(null)));
            try (var out = Files.newOutputStream(file())) { p.store(out, "EmberFX"); }
        } catch (IOException | IllegalAccessException e) {
            System.err.println("EmberFX: настройки не сохранены: " + e);
        }
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(file())) {
            p.load(in);
            for (Class<?> c : OWNERS)
                for (Field f : c.getDeclaredFields()) {
                    String v = p.getProperty(c.getSimpleName() + "." + f.getName());
                    if (v == null || !isSetting(f)) continue;
                    if (f.getType() == int.class) f.setInt(null, Integer.parseInt(v));
                    else f.setBoolean(null, Boolean.parseBoolean(v));
                }
        } catch (IOException | IllegalAccessException | NumberFormatException e) {
            System.err.println("EmberFX: настройки не загружены: " + e);
        }
    }
}
