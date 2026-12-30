package emberfx;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Render", "Display", "World", "Themes", "Extras"};
    private static int tab = 0;

    private record Setting(String name, Supplier<String> value, java.util.function.IntConsumer change) {}
    private record Row(String label, String info, Supplier<Object> value, Runnable click, List<Setting> settings) {}
    private final List<Row> rows = new ArrayList<>();
    private Row opened;

    public MenuScreen() { super(Text.literal("EmberFX")); }

    private void add(String label, String info, Supplier<Object> value, Runnable click, Setting... settings) {
        rows.add(new Row(label, info, value, click, List.of(settings)));
    }

    private static int wrap(int v, int min, int max) { return v > max ? min : v < min ? max : v; }

    private static Setting num(String name, java.util.function.IntSupplier get, java.util.function.IntConsumer set,
            int min, int max, int step) {
        return new Setting(name, () -> "" + get.getAsInt(), d -> set.accept(wrap(get.getAsInt() + d * step, min, max)));
    }

    private static Setting type(java.util.function.IntSupplier get, java.util.function.IntConsumer set) {
        String[] names = {"огонь", "искры", "душа"};
        return new Setting("Вид", () -> names[get.getAsInt()], d -> set.accept(wrap(get.getAsInt() + d, 0, 2)));
    }

    @Override
    protected void init() {
        rows.clear();
        opened = null;
        switch (tab) {
            case 0 -> {
                add("Атмосфера", "Огненный дождь", () -> EmberFX.enabled, () -> EmberFX.enabled ^= true,
                    num("Густота", () -> EmberFX.density, v -> EmberFX.density = v, 5, 60, 5),
                    num("Длина полос", () -> EmberFX.length, v -> EmberFX.length = v, 2, 16, 2),
                    num("Скорость", () -> EmberFX.fall, v -> EmberFX.fall = v, 2, 16, 2),
                    num("Наклон", () -> EmberFX.slant, v -> EmberFX.slant = v, 0, 6, 1));
                add("Искры", "Вспышка после гибели", () -> EmberFX.sparks, () -> EmberFX.sparks ^= true,
                    num("Количество", () -> EmberFX.sparkCount, v -> EmberFX.sparkCount = v, 20, 120, 20));
                add("След", "За персонажем", () -> EmberFX.trail, () -> EmberFX.trail ^= true,
                    type(() -> EmberFX.trailType, v -> EmberFX.trailType = v));
                add("Круг прыжка", "Кольцо при прыжке", () -> EmberFX.jumpCircle, () -> EmberFX.jumpCircle ^= true,
                    type(() -> EmberFX.ringType, v -> EmberFX.ringType = v),
                    num("Размер", () -> EmberFX.ringSize, v -> EmberFX.ringSize = v, 4, 24, 4));
                add("Эффект удара", "Частицы при ударе", () -> EmberFX.hitFx, () -> EmberFX.hitFx ^= true,
                    type(() -> EmberFX.hitType, v -> EmberFX.hitType = v),
                    num("Количество", () -> EmberFX.hitCount, v -> EmberFX.hitCount = v, 10, 60, 10));
            }
            case 1 -> {
                add("Информация", "FPS, пинг, координаты", () -> EmberFX.hud, () -> EmberFX.hud ^= true,
                    num("Фон панелей %", () -> EmberExtras.alpha, v -> EmberExtras.alpha = v, 20, 100, 10),
                    num("Зум (V), FOV", () -> EmberExtras.zoomFov, v -> EmberExtras.zoomFov = v, 30, 60, 5));
                add("Клавиши", "Нажатые кнопки", () -> EmberFX.keys, () -> EmberFX.keys ^= true);
                add("Эффекты", "Зелья и таймеры", () -> EmberFX.effects, () -> EmberFX.effects ^= true);
                add("Прицел", "Свой крест по центру", () -> EmberExtras.cross, () -> EmberExtras.cross ^= true,
                    num("Размер", () -> EmberExtras.size, v -> EmberExtras.size = v, 2, 12, 1),
                    num("Зазор", () -> EmberExtras.gap, v -> EmberExtras.gap = v, 0, 8, 1));
                add("Звук удара", "Звенит при ударе", () -> EmberExtras.sound, () -> EmberExtras.sound ^= true,
                    num("Громкость", () -> EmberExtras.volume, v -> EmberExtras.volume = v, 1, 10, 1),
                    num("Тон", () -> EmberExtras.pitch, v -> EmberExtras.pitch = v, 6, 20, 2));
            }
            case 2 -> {
                add("FullBright", "Видно в темноте", () -> EmberFX.fullBright, () -> EmberFX.fullBright ^= true);
                add("Небо", "Звёзды и туманность", () -> EmberSky.on, () -> EmberSky.on ^= true,
                    num("Звёзды", () -> EmberSky.stars, v -> EmberSky.stars = v, 1, 10, 1),
                    num("Туманность", () -> EmberSky.fog, v -> EmberSky.fog = v, 0, 28, 4));
            }
            case 4 -> {
                add("Нимб", "Кольцо над головой", () -> EmberFX.halo, () -> EmberFX.halo ^= true);
                add("Шляпа", "Конус на голове", () -> EmberFX.hat, () -> EmberFX.hat ^= true);
                add("Крылья", "За спиной", () -> EmberFX.wings, () -> EmberFX.wings ^= true);
                add("Позиция руки", "Сдвиг предмета", () -> EmberHand.on, () -> EmberHand.on ^= true,
                    num("Вбок", () -> EmberHand.x, v -> EmberHand.x = v, -10, 10, 1),
                    num("Высота", () -> EmberHand.y, v -> EmberHand.y = v, -10, 10, 1),
                    num("Глубина", () -> EmberHand.z, v -> EmberHand.z = v, -10, 10, 1));
                add("Вид предмета", "Размер и поворот", () -> EmberHand.on, () -> EmberHand.on ^= true,
                    num("Размер %", () -> EmberHand.scale, v -> EmberHand.scale = v, 40, 160, 10),
                    num("Наклон", () -> EmberHand.rotX, v -> EmberHand.rotX = v, -90, 90, 10),
                    num("Поворот", () -> EmberHand.rotY, v -> EmberHand.rotY = v, -90, 90, 10),
                    num("Крен", () -> EmberHand.rotZ, v -> EmberHand.rotZ = v, -90, 90, 10));
            }
            default -> {
                String[] names = {"Магма", "Лёд", "Яд"};
                for (int i = 0; i < names.length; i++) {
                    final int id = i;
                    add(names[i], "Цвет меню", () -> EmberFX.theme == id, () -> EmberFX.theme = id);
                }
            }
        }
    }

    private int left() { return width / 2 - 210; }
    private int top() { return height / 2 - 116; }
    private int tabY(int i) { return top() + 46 + i * 20 + (i >= 3 ? 16 : 0); }
    private int cardY(int i) { return top() + 34 + i * 38; }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // прямоугольник со скруглёнными углами
    private static void round(DrawContext c, int x, int y, int w, int h, int r, int color) {
        for (int i = 0; i < r; i++) {
            int cut = r - (int) Math.round(Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
            c.fill(x + cut, y + i, x + w - cut, y + i + 1, color);
            c.fill(x + cut, y + h - i - 1, x + w - cut, y + h - i, color);
        }
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    private void text(DrawContext c, String s, int x, int y, int color) {
        c.drawText(textRenderer, s, x, y, color, false);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        int x = left(), y = top(), accent = EmberFX.accent();
        round(c, x, y, 420, 232, 8, 0xF5141416);
        c.fill(x + 100, y + 8, x + 101, y + 224, 0xFF26262A);
        c.fill(x + 101, y + 25, x + 420, y + 26, 0xFF26262A);
        text(c, "EMBER FX", x + 14, y + 11, accent);
        text(c, "Визуалы", x + 12, y + 33, 0xFF6E6E76);
        text(c, "Прочее", x + 12, tabY(3) - 12, 0xFF6E6E76);
        for (int i = 0; i < TABS.length; i++) {
            int ty = tabY(i);
            if (i == tab) round(c, x + 7, ty, 87, 17, 4, 0xFF27272B);
            else if (in(mx, my, x + 7, ty, 87, 17)) round(c, x + 7, ty, 87, 17, 4, 0xFF1E1E21);
            round(c, x + 13, ty + 6, 5, 5, 2, i == tab ? accent : 0xFF55555C);
            text(c, TABS[i], x + 24, ty + 5, i == tab ? 0xFFFFFFFF : 0xFFA0A0A8);
        }
        text(c, "EmberFX / " + TABS[tab], x + 110, y + 10, 0xFFD0D0D6);
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int cx = x + 108, ry = cardY(i);
            boolean hot = r == opened || in(mx, my, cx, ry, 176, 34);
            round(c, cx, ry, 176, 34, 6, hot ? 0xFF2A2A2F : 0xFF222226);
            round(c, cx + 1, ry + 1, 174, 32, 5, hot ? 0xFF202024 : 0xFF19191C);
            text(c, r.label(), cx + 8, ry + 7, 0xFFF0F0F4);
            text(c, r.info(), cx + 8, ry + 21, 0xFF7C7C86);
            Object v = r.value().get();
            if (v instanceof Boolean on) {
                int tx = cx + (r.settings().isEmpty() ? 146 : 132);
                round(c, tx, ry + 6, 22, 12, 6, on ? accent : 0xFF3A3A41);
                round(c, on ? tx + 12 : tx + 2, ry + 8, 8, 8, 4, 0xFFFFFFFF);
            } else {
                text(c, v.toString(), cx + 154 - textRenderer.getWidth(v.toString()), ry + 8, accent);
            }
            if (!r.settings().isEmpty()) text(c, "›", cx + 164, ry + 8, 0xFFA0A0A8);
        }
        if (opened == null) return;
        round(c, x + 292, y + 34, 120, 24 + opened.settings().size() * 34, 6, 0xFF19191C);
        text(c, opened.label(), x + 300, y + 42, accent);
        for (int i = 0; i < opened.settings().size(); i++) {
            Setting st = opened.settings().get(i);
            int sy = y + 56 + i * 34;
            text(c, st.name(), x + 300, sy + 2, 0xFFA0A0A8);
            round(c, x + 298, sy + 13, 108, 16, 4, 0xFF27272B);
            text(c, "‹", x + 304, sy + 17, 0xFFA0A0A8);
            text(c, "›", x + 396, sy + 17, 0xFFA0A0A8);
            String val = st.value().get();
            text(c, val, x + 352 - textRenderer.getWidth(val) / 2, sy + 17, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int x = left(), y = top(), b = click.button();
        for (int i = 0; i < TABS.length; i++)
            if (b == 0 && in(mx, my, x + 7, tabY(i), 87, 17)) {
                tab = i;
                init();
                return true;
            }
        for (int i = 0; i < rows.size(); i++)
            if (in(mx, my, x + 108, cardY(i), 176, 34)) {
                Row r = rows.get(i);
                boolean arrow = mx >= x + 268 && !r.settings().isEmpty();
                if (b == 1 || (b == 0 && arrow)) opened = opened == r || r.settings().isEmpty() ? null : r;
                else if (b == 0) r.click().run();
                return true;
            }
        if (opened != null)
            for (int i = 0; i < opened.settings().size(); i++)
                if (in(mx, my, x + 298, y + 69 + i * 34, 108, 16)) {
                    opened.settings().get(i).change().accept(b == 1 || mx < x + 320 ? -1 : 1);
                    return true;
                }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void removed() { EmberConfig.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
