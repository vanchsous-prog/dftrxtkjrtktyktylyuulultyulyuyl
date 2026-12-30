package emberfx.hand;

import com.llamalad7.mixinextras.sugar.Local;
import emberfx.EmberHand;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class ViewModelMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void emberfx$before(CallbackInfo ci, @Local(argsOnly = true) MatrixStack matrices,
                                @Local(argsOnly = true) Hand hand) {
        matrices.push();
        if (!EmberHand.on) return;
        float side = hand == Hand.MAIN_HAND ? 1 : -1;
        matrices.translate(side * EmberHand.x * 0.05f, EmberHand.y * 0.05f, EmberHand.z * 0.05f);
        // поворот и размер вокруг самого предмета
        matrices.translate(side * 0.56f, -0.52f, -0.72f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(EmberHand.rotX));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * EmberHand.rotY));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * EmberHand.rotZ));
        float s = EmberHand.scale / 100f;
        matrices.scale(s, s, s);
        matrices.translate(-side * 0.56f, 0.52f, 0.72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void emberfx$after(CallbackInfo ci, @Local(argsOnly = true) MatrixStack matrices) {
        matrices.pop();
    }
}
