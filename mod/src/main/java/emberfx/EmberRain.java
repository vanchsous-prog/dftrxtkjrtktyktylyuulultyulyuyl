package emberfx;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.texture.Sprite;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class EmberRain extends BillboardParticle {
    public static final SimpleParticleType STREAK = FabricParticleTypes.simple(true);

    public static void register() {
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("emberfx", "streak"), STREAK);
        ParticleFactoryRegistry.getInstance().register(STREAK, sprites ->
            (type, world, x, y, z, vx, vy, vz, random) ->
                new EmberRain(world, x, y, z, vx, vy, vz, sprites.getSprite(random)));
    }

    private EmberRain(ClientWorld world, double x, double y, double z,
                      double vx, double vy, double vz, Sprite sprite) {
        super(world, x, y, z, sprite);
        velocityX = vx;
        velocityY = vy;
        velocityZ = vz;
        gravityStrength = 0;
        velocityMultiplier = 1;
        collidesWithWorld = false;
        maxAge = 30;
        scale = EmberFX.length * 0.07f;
        zRotation = lastZRotation = (float) Math.atan2(vx, -vy);
    }

    @Override
    protected RenderType getRenderType() { return RenderType.PARTICLE_ATLAS_TRANSLUCENT; }

    @Override
    protected int getBrightness(float tickProgress) { return 0xF000F0; } // светится ночью
}
