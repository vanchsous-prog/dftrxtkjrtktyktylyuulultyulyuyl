package emberfx;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class EmberExtras {
    public static boolean cross = false, sound = true;
    public static int size = 5, gap = 3, zoomFov = 30, pitch = 16, volume = 4, alpha = 80;
    private static int oldFov = 0;

    public static void register() {
        KeyBinding zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding("EmberFX zoom",
            GLFW.GLFW_KEY_V, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var fov = mc.options.getFov();
            if (zoom.isPressed() && mc.currentScreen == null) {
                if (oldFov == 0) oldFov = fov.getValue();
                fov.setValue(zoomFov);
            } else if (oldFov != 0) {
                fov.setValue(oldFov);
                oldFov = 0;
            }
        });
        AttackEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (sound && world.isClient())
                player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, volume / 10f, pitch / 10f);
            return ActionResult.PASS;
        });
        HudElementRegistry.addLast(Identifier.of("emberfx", "panels"), (ctx, tick) -> draw(ctx));
    }

    private static void draw(DrawContext ctx) {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int y = 6;
        if (EmberFX.hud) {
            var entry = mc.getNetworkHandler() == null ? null
                : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            String line = "EMBER FX  |  " + mc.getCurrentFps() + " fps  |  "
                + (entry == null ? 0 : entry.getLatency()) + " ping  |  " + mc.player.getBlockPos().toShortString();
            panel(ctx, mc, y, line, List.of());
            y += 22;
        }
        if (EmberFX.keys) {
            var o = mc.options;
            List<String[]> list = new ArrayList<>();
            KeyBinding[] keys = {o.forwardKey, o.leftKey, o.backKey, o.rightKey, o.jumpKey, o.sneakKey};
            String[] names = {"Вперёд", "Влево", "Назад", "Вправо", "Прыжок", "Присесть"};
            for (int i = 0; i < keys.length; i++)
                if (keys[i].isPressed())
                    list.add(new String[]{names[i], keys[i].getBoundKeyLocalizedText().getString()});
            y += panel(ctx, mc, y, "Клавиши", list) + 4;
        }
        if (EmberFX.effects && !mc.player.getStatusEffects().isEmpty()) {
            List<String[]> list = new ArrayList<>();
            for (var fx : mc.player.getStatusEffects()) {
                int sec = fx.getDuration() / 20;
                list.add(new String[]{I18n.translate(fx.getTranslationKey()) + " " + (fx.getAmplifier() + 1),
                    fx.isInfinite() ? "∞" : String.format("%02d:%02d", sec / 60, sec % 60)});
            }
            panel(ctx, mc, y, "Эффекты", list);
        }
        if (cross && mc.options.getPerspective().isFirstPerson()) {
            int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2, c = EmberFX.accent();
            ctx.fill(cx - gap - size, cy, cx - gap, cy + 1, c);
            ctx.fill(cx + gap + 1, cy, cx + gap + size + 1, cy + 1, c);
            ctx.fill(cx, cy - gap - size, cx + 1, cy - gap, c);
            ctx.fill(cx, cy + gap + 1, cx + 1, cy + gap + size + 1, c);
        }
    }

    // тёмная панель с заголовком и строками "название - значение"; возвращает высоту
    private static int panel(DrawContext ctx, MinecraftClient mc, int y, String title, List<String[]> rows) {
        var font = mc.textRenderer;
        int w = Math.max(110, font.getWidth(title) + 16), h = 18 + rows.size() * 12;
        for (String[] r : rows) w = Math.max(w, font.getWidth(r[0]) + font.getWidth(r[1]) + 28);
        ctx.fill(7, y, 5 + w, y + h, (alpha * 255 / 100 << 24 | 0x141416));
        ctx.fill(6, y + 1, 6 + w, y + h - 1, (alpha * 255 / 100 << 24 | 0x141416));
        ctx.fill(6, y + 4, 8, y + 14, EmberFX.accent());
        ctx.drawText(font, title, 13, y + 5, 0xFFF0F0F4, false);
        for (int i = 0; i < rows.size(); i++) {
            int ry = y + 18 + i * 12;
            ctx.drawText(font, rows.get(i)[0], 13, ry, 0xFFB0B0B8, false);
            ctx.drawText(font, rows.get(i)[1], w - 1 - font.getWidth(rows.get(i)[1]), ry, EmberFX.accent(), false);
        }
        return h;
    }
}
