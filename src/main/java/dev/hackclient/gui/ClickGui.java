package dev.hackclient.gui;

import dev.hackclient.ButtonSetting;
import dev.hackclient.Category;
import dev.hackclient.HackClient;
import dev.hackclient.Module;
import dev.hackclient.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Type to search | Enter = toggle first match | Left click = toggle module
 * Right click = open/close settings (sliders + key bind) | Middle click = quick bind | Drag header = move panel.
 */
public class ClickGui extends Screen {
    private static final int W = 100, HEADER_H = 12, ROW_H = 14, TOP = 26;
    private static final int BORDER = 0xFFC03030;
    private static final int HEADER_BG = 0xFFB03838;
    private static final int PANEL_BG = 0xFF1E1E1E;
    private static final int SETTINGS_BG = 0xFF161616;
    private static final int ON = 0xFFFF3B3B;
    private static final int OFF = 0xFFB4B4B4;

    private static final Map<Category, int[]> POS = new EnumMap<>(Category.class);
    private static Module expanded; // module whose settings are open

    private TextFieldWidget search;
    private String query = "";
    private Category dragging;
    private int dragDx, dragDy;
    private Module binding;
    private NumberSetting sliding;
    private int slideX;

    public ClickGui() { super(Text.literal("HackClient")); }

    private static int[] pos(Category c) {
        return POS.computeIfAbsent(c, k -> {
            int idx = 0;
            for (Category o : Category.values()) {
                if (o == k) break;
                if (!HackClient.modules.byCategory(o).isEmpty()) idx++;
            }
            return new int[]{idx * (W + 2) + 2, TOP};
        });
    }

    @Override
    protected void init() {
        search = new TextFieldWidget(textRenderer, width / 2 - 80, 4, 160, 16, Text.literal("Search"));
        search.setPlaceholder(Text.literal("Search modules..."));
        search.setMaxLength(32);
        search.setText(query);
        search.setChangedListener(s -> query = s.trim().toLowerCase(Locale.ROOT));
        addDrawableChild(search);
        setInitialFocus(search);
    }

    private List<Module> visible(Category cat) {
        List<Module> all = HackClient.modules.byCategory(cat);
        if (query.isEmpty()) return all;
        return all.stream().filter(m -> m.name.toLowerCase(Locale.ROOT).contains(query)).toList();
    }

    private boolean hidden(Category cat) { return visible(cat).isEmpty(); }

    /** Settings rows below an expanded module: one per slider + one for the key bind. */
    private int extraRows(Module m) { return m == expanded ? m.settings.size() + m.buttons.size() + 1 : 0; }

    private int panelHeight(List<Module> mods) {
        int rows = 0;
        for (Module m : mods) rows += 1 + extraRows(m);
        return HEADER_H + rows * ROW_H + 1;
    }

    private String keyName(Module m) {
        if (m == binding) return "...";
        if (m.key < 0) return "none";
        String k = GLFW.glfwGetKeyName(m.key, 0);
        return k != null ? k.toUpperCase() : "key " + m.key;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        search.render(ctx, mouseX, mouseY, delta);

        boolean any = false;
        for (Category cat : Category.values()) {
            if (hidden(cat)) continue;
            any = true;

            int[] p = pos(cat);
            int x = p[0], y = p[1];
            List<Module> mods = visible(cat);
            int h = panelHeight(mods);

            ctx.fill(x - 1, y - 1, x + W + 1, y + h + 1, BORDER);
            ctx.fill(x, y, x + W, y + h, PANEL_BG);
            ctx.fill(x, y, x + W, y + HEADER_H, HEADER_BG);

            ctx.drawText(textRenderer, cat.label, x + 2, y + 2, 0xFFFFFFFF, false);
            String count = "[" + mods.size() + "]";
            ctx.drawText(textRenderer, count, x + W - textRenderer.getWidth(count) - 2, y + 2, 0xFFDDDDDD, false);

            int ry = y + HEADER_H + 1;
            for (Module m : mods) {
                boolean hover = mouseX >= x && mouseX < x + W && mouseY >= ry && mouseY < ry + ROW_H;
                if (hover) ctx.fill(x, ry, x + W, ry + ROW_H, 0x22FFFFFF);

                ctx.drawText(textRenderer, m.name, x + 6, ry + 3, m.isEnabled() ? ON : OFF, false);
                if (!m.settings.isEmpty() || !m.buttons.isEmpty()) {
                    ctx.drawText(textRenderer, m == expanded ? "-" : "+", x + W - 10, ry + 3, 0xFF777777, false);
                }
                if (hover) ctx.drawTooltip(textRenderer, Text.literal(m.description), mouseX, mouseY);
                ry += ROW_H;

                if (m == expanded) {
                    ctx.fill(x, ry, x + W, ry + extraRows(m) * ROW_H, SETTINGS_BG);
                    for (NumberSetting s : m.settings) {
                        int fillW = (int) ((W - 4) * s.ratio());
                        ctx.fill(x + 2, ry + 1, x + 2 + fillW, ry + ROW_H - 1, 0x88B03838);
                        ctx.drawText(textRenderer, s.name, x + 5, ry + 3, 0xFFE0E0E0, false);
                        String v = s.display();
                        ctx.drawText(textRenderer, v, x + W - textRenderer.getWidth(v) - 4, ry + 3, 0xFFFFFFFF, false);
                        ry += ROW_H;
                    }
                    for (ButtonSetting b : m.buttons) {
                        boolean bh = mouseX >= x && mouseX < x + W && mouseY >= ry && mouseY < ry + ROW_H;
                        if (bh) ctx.fill(x, ry, x + W, ry + ROW_H, 0x22FFFFFF);
                        ctx.drawText(textRenderer, b.name, x + 5, ry + 3, 0xFFE0E0E0, false);
                        String st = textRenderer.trimToWidth(b.status.get(), W - 14 - textRenderer.getWidth(b.name));
                        ctx.drawText(textRenderer, st, x + W - textRenderer.getWidth(st) - 4, ry + 3, 0xFFFF8080, false);
                        ry += ROW_H;
                    }
                    ctx.drawText(textRenderer, "Bind", x + 5, ry + 3, 0xFFE0E0E0, false);
                    String k = keyName(m);
                    ctx.drawText(textRenderer, k, x + W - textRenderer.getWidth(k) - 4, ry + 3,
                            m == binding ? ON : 0xFFAAAAAA, false);
                    ry += ROW_H;
                }
            }
        }

        if (!any) ctx.drawCenteredTextWithShadow(textRenderer, "No modules found", width / 2, 40, 0xFFB4B4B4);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Category cat : Category.values()) {
            if (hidden(cat)) continue;
            int[] p = pos(cat);
            int x = p[0], y = p[1];

            if (mx >= x && mx < x + W && my >= y && my < y + HEADER_H && button == 0) {
                dragging = cat; dragDx = (int) mx - x; dragDy = (int) my - y;
                return true;
            }

            int ry = y + HEADER_H + 1;
            for (Module m : visible(cat)) {
                boolean inX = mx >= x && mx < x + W;
                if (inX && my >= ry && my < ry + ROW_H) {
                    if (button == 0) m.toggle();
                    else if (button == 1) expanded = (expanded == m) ? null : m;
                    else if (button == 2) binding = m;
                    return true;
                }
                ry += ROW_H;

                if (m == expanded) {
                    for (NumberSetting s : m.settings) {
                        if (inX && my >= ry && my < ry + ROW_H && button == 0) {
                            sliding = s; slideX = x;
                            updateSlider(mx);
                            return true;
                        }
                        ry += ROW_H;
                    }
                    for (ButtonSetting b : m.buttons) {
                        if (inX && my >= ry && my < ry + ROW_H && button == 0) {
                            b.action.run();
                            return true;
                        }
                        ry += ROW_H;
                    }
                    if (inX && my >= ry && my < ry + ROW_H && button == 0) {
                        binding = m;
                        return true;
                    }
                    ry += ROW_H;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void updateSlider(double mx) {
        double r = (mx - (slideX + 2)) / (double) (W - 4);
        r = Math.max(0, Math.min(1, r));
        sliding.set(sliding.min + r * (sliding.max - sliding.min));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (sliding != null) { updateSlider(mx); return true; }
        if (dragging != null) {
            int[] p = pos(dragging);
            p[0] = (int) mx - dragDx;
            p[1] = (int) my - dragDy;
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        sliding = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != null) {
            binding.key = (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) ? -1 : keyCode;
            binding = null;
            return true;
        }
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) && !query.isEmpty()) {
            for (Category cat : Category.values()) {
                List<Module> v = visible(cat);
                if (!v.isEmpty()) { v.get(0).toggle(); return true; }
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
