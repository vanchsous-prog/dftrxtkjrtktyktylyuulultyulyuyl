package emberfx;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public class EmberSky extends BillboardParticle {
    public static boolean on = true;
    public static int stars = 4, fog = 16;
    private static final SimpleParticleType STAR = FabricParticleTypes.simple(true);
    private static final SimpleParticleType NEBULA = FabricParticleTypes.simple(true);

    // смещение от игрока: купол движется вместе с ним
    private final double ox, oy, oz;

    public static void register() {
        add("star", STAR, 0.3f);
        add("nebula", NEBULA, 16f);
        Random r = Random.create();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!on || mc.world == null || mc.player == null || mc.isPaused()) return;
            for (int i = 0; i < stars; i++) spawn(mc, STAR, r);
            if (mc.player.age % 8 == 0 && fog > 0) spawn(mc, NEBULA, r);
        });
    }

    private static void add(String name, SimpleParticleType type, float size) {
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("emberfx", name), type);
        ParticleFactoryRegistry.getInstance().register(type, sprites ->
            (t, world, x, y, z, ox, oy, oz, random) ->
                new EmberSky(world, x, y, z, ox, oy, oz, size, sprites.getSprite(random)));
    }

    private static void spawn(MinecraftClient mc, SimpleParticleType type, Random r) {
        double angle = r.nextDouble() * Math.PI * 2, up = 0.1 + r.nextDouble() * 0.9;
        double flat = Math.sqrt(1 - up * up) * 60;
        double ox = Math.cos(angle) * flat, oy = up * 60, oz = Math.sin(angle) * flat;
        var p = mc.player;
        // скорость используется как смещение от игрока
        mc.world.addParticleClient(type, p.getX() + ox, p.getY() + oy, p.getZ() + oz, ox, oy, oz);
    }

    private EmberSky(ClientWorld world, double x, double y, double z,
                     double ox, double oy, double oz, float size, Sprite sprite) {
        super(world, x, y, z, sprite);
        this.ox = ox;
        this.oy = oy;
        this.oz = oz;
        maxAge = 200;
        scale = size > 1 ? fog : size;
        collidesWithWorld = false;
        int c = EmberFX.accent();
        float mix = size < 1 ? 0.3f : 1f; // звёзды почти белые
        setColor(1 - mix + mix * (c >> 16 & 255) / 255f,
                 1 - mix + mix * (c >> 8 & 255) / 255f,
                 1 - mix + mix * (c & 255) / 255f);
    }

    @Override
    public void tick() {
        var p = MinecraftClient.getInstance().player;
        if (!on || p == null || age++ >= maxAge) {
            markDead();
            return;
        }
        lastX = x;
        lastY = y;
        lastZ = z;
        x = p.getX() + ox;
        y = p.getY() + oy;
        z = p.getZ() + oz;
    }

    @Override
    protected RenderType getRenderType() { return RenderType.PARTICLE_ATLAS_TRANSLUCENT; }

    @Override
    protected int getBrightness(float tickProgress) { return 0xF000F0; }
}
