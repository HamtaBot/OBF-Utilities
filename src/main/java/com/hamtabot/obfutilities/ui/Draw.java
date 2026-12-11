package com.hamtabot.obfutilities.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public final class Draw {

    private Draw() {}

    public enum ButtonStyle { PRIMARY, SECONDARY, DANGER, GHOST }

    private static boolean glass() { return Theme.GLASS && Glass.ready(); }

    /** A thin line that stays close to one and a half screen pixels at every GUI scale. */
    private static float hairline() {
        float scale = (float) MinecraftClient.getInstance().getWindow().getScaleFactor();
        return Math.max(0.5f, Math.min(1f, 1.5f / scale));
    }

    private static float radius(int w, int h) { return Math.min(5f, Math.min(w, h) / 2f); }

    private static float panelRadius(int w, int h) { return Math.min(h >= 40 ? 8f : 6f, Math.min(w, h) / 2f); }

    /** {@code ctx.fill}, but batched with the glass shapes so a HUD stays a single draw. */
    public static void fill(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        if (glass()) Glass.shape(ctx, x1, y1, x2 - x1, y2 - y1, 0f, 0f, color, color);
        else ctx.fill(x1, y1, x2, y2, color);
    }

    public static void round(DrawContext ctx, int x, int y, int w, int h, int color) {
        if (glass()) { Glass.shape(ctx, x, y, w, h, radius(w, h), 0f, color, color); return; }
        if (w <= 2 || h <= 2) { ctx.fill(x, y, x + w, y + h, color); return; }
        ctx.fill(x + 1, y, x + w - 1, y + h, color);
        ctx.fill(x, y + 1, x + 1, y + h - 1, color);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /**
     * A rounded card. The border is drawn as a ring around the fill rather than under it, so a see-through
     * fill shows what is behind the card and not the border colour.
     */
    public static void card(DrawContext ctx, int x, int y, int w, int h, int fill, int border) {
        if (glass()) {
            float r = radius(w, h);
            Glass.shape(ctx, x, y, w, h, r, 0f, fill, fill);
            Glass.shape(ctx, x, y, w, h, r, hairline(), border, border);
            return;
        }
        if (w <= 4 || h <= 4) {
            round(ctx, x, y, w, h, border);
            round(ctx, x + 1, y + 1, w - 2, h - 2, fill);
            return;
        }
        ctx.fill(x + 1, y, x + w - 1, y + 1, border);
        ctx.fill(x + 1, y + h - 1, x + w - 1, y + h, border);
        ctx.fill(x, y + 1, x + 1, y + h - 1, border);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, border);
        // the rounded fill leaves these four corner pixels to the border
        ctx.fill(x + 1, y + 1, x + 2, y + 2, border);
        ctx.fill(x + w - 2, y + 1, x + w - 1, y + 2, border);
        ctx.fill(x + 1, y + h - 2, x + 2, y + h - 1, border);
        ctx.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, border);
        round(ctx, x + 1, y + 1, w - 2, h - 2, fill);
    }

    /**
     * The background of a window or a HUD: tinted glass with a rim of light, or the classic opaque card.
     * {@code opacity} fades it out, {@code border} replaces the rim with a solid colour (0 keeps the rim).
     */
    public static void panel(DrawContext ctx, int x, int y, int w, int h, float opacity, int border) {
        if (!glass()) {
            card(ctx, x, y, w, h, withOpacity(Theme.WINDOW, opacity), border != 0 ? border : withOpacity(Theme.WINDOW_BORDER, opacity));
            return;
        }
        float r = panelRadius(w, h);
        int top = withOpacity(Theme.WINDOW_TOP, opacity), bottom = withOpacity(Theme.WINDOW, opacity);
        if (Glass.hasBackdrop()) Glass.frosted(ctx, x, y, w, h, r, top, bottom);
        else Glass.shape(ctx, x, y, w, h, r, 0f, top, bottom);
        if (border != 0) { Glass.shape(ctx, x, y, w, h, r, hairline(), border, border); return; }
        // the rim outlives a faint background a little, then fades with it
        float rim = Math.min(1f, opacity * 2.5f);
        Glass.shape(ctx, x, y, w, h, r, hairline(), withOpacity(Theme.RIM_TOP, rim), withOpacity(Theme.RIM_BOTTOM, rim));
    }

    public static void shadow(DrawContext ctx, int x, int y, int w, int h) {
        if (glass()) { Glass.shadow(ctx, x, y, w, h, panelRadius(w, h), 10f, 0x4D000000); return; }
        for (int i = 1; i <= 4; i++) {
            int alpha = 0x18 - i * 4;
            round(ctx, x - i, y - i + 2, w + i * 2, h + i * 2, alpha << 24);
        }
    }

    /** A horizontal gradient through {@code stops}, clipped to a pill. */
    public static void gradient(DrawContext ctx, int x, int y, int w, int h, int[] stops) {
        int n = stops.length - 1;
        for (int i = 0; i < n; i++) {
            int x0 = x + w * i / n, x1 = x + w * (i + 1) / n;
            if (glass()) {
                Glass.quad(ctx, x, y, w, h, h / 2f, 0f, 0f, x0 - (i == 0 ? 0.5f : 0f), y - 0.5f, x1 + (i == n - 1 ? 0.5f : 0f), y + h + 0.5f,
                        stops[i], stops[i + 1], stops[i + 1], stops[i]);
            } else {
                for (int px = x0; px < x1; px++) ctx.fill(px, y, px + 1, y + h, lerpColor(stops[i], stops[i + 1], (px - x0) / (float) (x1 - x0)));
            }
        }
    }

    private static final int ACCENT_BG = 0xFF1F7AA8;

    public static void button(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h,
                              String label, ButtonStyle style, boolean hovered, boolean enabled) {
        int bg, border, text;
        switch (style) {
            case PRIMARY -> {
                boolean stock = !Theme.GLASS && (Theme.ACCENT & 0xFFFFFF) == Theme.DEF_ACCENT;
                bg = stock ? (hovered ? 0xFF2B8DBF : ACCENT_BG)
                        : withOpacity(lerpColor(Theme.ACCENT_DARK, Theme.ACCENT, hovered ? 0.40f : 0.15f), Theme.GLASS ? 0.88f : 1f);
                border = stock ? 0xFF3AA7DD : lerpColor(Theme.ACCENT_DARK, Theme.ACCENT, 0.70f);
                text = 0xFFFFFFFF;
            }
            case DANGER  -> {
                boolean stock = !Theme.GLASS && (Theme.DANGER & 0xFFFFFF) == Theme.DEF_DANGER;
                bg = stock && hovered ? 0xFF9B2C2C : hovered ? lerpColor(Theme.DANGER_DARK, Theme.DANGER_STRONG, 0.45f) : Theme.DANGER_DARK;
                border = stock ? 0xFFB93838 : lerpColor(Theme.DANGER_DARK, Theme.DANGER, 0.60f) | 0xFF000000;
                text = 0xFFFFE4E4;
            }
            case GHOST   -> { bg = hovered ? Theme.SURFACE_HOVER : 0x00000000; border = hovered ? Theme.BORDER : 0x00000000; text = hovered ? Theme.TEXT : Theme.TEXT_MUTED; }
            default      -> { bg = hovered ? Theme.SURFACE_ACTIVE : Theme.SURFACE_HOVER; border = hovered && !Theme.GLASS ? 0xFF3C4250 : Theme.BORDER; text = Theme.TEXT; }
        }
        if (!enabled) { bg = Theme.SURFACE; border = Theme.DIVIDER; text = Theme.TEXT_DIM; }
        card(ctx, x, y, w, h, bg, border);
        String shown = ellipsize(tr, label, w - 6);
        ctx.drawText(tr, shown, x + (w - tr.getWidth(shown)) / 2, y + (h - 8) / 2 + 1, text, false);
    }

    public static void closeButton(DrawContext ctx, int x, int y, int size, boolean hovered) {
        card(ctx, x, y, size, size, hovered ? Theme.DANGER_STRONG : Theme.DANGER_SURFACE,
                hovered ? Theme.DANGER : Theme.DANGER_LINE);
        cross(ctx, x + size / 2f, y + size / 2f, size * 0.42f, hovered ? 0xFFFFFFFF : Theme.DANGER);
    }

    private static void cross(DrawContext ctx, float cx, float cy, float extent, int color) {
        int half = Math.round(extent * 0.7071f * 4);
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(cx, cy, 0);
        m.scale(0.25f, 0.25f, 1f);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45));
        fill(ctx, -half, -3, half, 3, color);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90));
        fill(ctx, -half, -3, half, 3, color);
        m.pop();
    }

    public static void item(DrawContext ctx, ItemStack stack, float x, float y, float size) {
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(size / 16f, size / 16f, 1f);
        ctx.drawItem(stack, 0, 0);
        m.pop();
    }

    /**
     * Draws an item's flat texture as one quad in the text batch. Much cheaper than {@link #item} for HUDs drawn
     * every frame: no item renderer, no lighting setup and no flush, and it fades with the shader colour like text.
     * Meant for flat items; a block or a 3D model shows its particle texture.
     */
    public static void itemSprite(DrawContext ctx, ItemStack stack, float x, float y, float size) {
        Sprite s = MinecraftClient.getInstance().getItemRenderer().getModels().getModel(stack).getParticleSprite();
        VertexConsumer vc = ctx.getVertexConsumers().getBuffer(RenderLayer.getText(s.getAtlasId()));
        Matrix4f m = ctx.getMatrices().peek().getPositionMatrix();
        int light = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        vc.vertex(m, x, y, 0).color(255, 255, 255, 255).texture(s.getMinU(), s.getMinV()).light(light).next();
        vc.vertex(m, x, y + size, 0).color(255, 255, 255, 255).texture(s.getMinU(), s.getMaxV()).light(light).next();
        vc.vertex(m, x + size, y + size, 0).color(255, 255, 255, 255).texture(s.getMaxU(), s.getMaxV()).light(light).next();
        vc.vertex(m, x + size, y, 0).color(255, 255, 255, 255).texture(s.getMaxU(), s.getMinV()).light(light).next();
    }

    private interface Mask { boolean contains(float x, float y); }

    private static final int[] RESTART_RUNS = runs(18, restartMask());
    private static final int[] EDIT_RUNS = runs(18, (x, y) -> {
        float u = (x - y) * 0.7071f, v = Math.abs(x + y) * 0.7071f;
        if (u >= -8 && u <= 8 && v <= 3.75f) return true;
        if (u >= 10 && u <= 14 && v <= 3.75f) return true;
        return u >= -15.5f && u <= -9.5f && v <= 3.75f * (u + 15.5f) / 6f;
    });

    private static int[] runs(int r, Mask m) {
        List<Integer> out = new ArrayList<>();
        for (int y = -r; y < r; y++) {
            int start = Integer.MIN_VALUE;
            for (int x = -r; x <= r; x++) {
                boolean in = x < r && m.contains(x + 0.5f, y + 0.5f);
                if (in && start == Integer.MIN_VALUE) start = x;
                else if (!in && start != Integer.MIN_VALUE) {
                    out.add(y); out.add(start); out.add(x);
                    start = Integer.MIN_VALUE;
                }
            }
        }
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    private static void drawRuns(DrawContext ctx, float cx, float cy, int color, int[] runs) {
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(cx, cy, 0);
        ms.scale(0.25f, 0.25f, 1f);
        for (int i = 0; i < runs.length; i += 3) fill(ctx, runs[i + 1], runs[i], runs[i + 2], runs[i] + 1, color);
        ms.pop();
    }

    private static Mask restartMask() {
        float inner = 9.5f, outer = 14.5f, mid = (inner + outer) / 2f;
        double end = Math.toRadians(60);
        float px = (float) (mid * Math.cos(end)), py = (float) (-mid * Math.sin(end));
        float nx = (float) Math.cos(end), ny = (float) -Math.sin(end);
        float tx = (float) Math.sin(end), ty = (float) Math.cos(end);
        float[] a = { px + nx * 7.5f, py + ny * 7.5f };
        float[] b = { px - nx * 7.5f, py - ny * 7.5f };
        float[] c = { px + tx * 8f, py + ty * 8f };
        return (x, y) -> {
            float d = (float) Math.sqrt(x * x + y * y);
            double deg = Math.toDegrees(Math.atan2(-y, x));
            if (deg < 0) deg += 360;
            boolean ring = d >= inner && d <= outer && deg >= 60 && deg <= 350;
            return ring || inTriangle(x, y, a, b, c);
        };
    }

    public static void playIcon(DrawContext ctx, int cx, int cy, int color) {
        for (int i = 0; i < 4; i++) fill(ctx, cx - 2 + i, cy - 3 + i, cx - 1 + i, cy + 4 - i, color);
    }

    public static void arrowIcon(DrawContext ctx, int cx, int cy, boolean up, int color) {
        for (int i = 0; i < 3; i++) {
            int row = up ? cy - 1 + i : cy + 1 - i;
            fill(ctx, cx - i, row, cx + i + 1, row + 1, color);
        }
    }

    public static void pauseIcon(DrawContext ctx, int cx, int cy, int color) {
        fill(ctx, cx - 3, cy - 3, cx - 1, cy + 4, color);
        fill(ctx, cx + 1, cy - 3, cx + 3, cy + 4, color);
    }

    public static void restartIcon(DrawContext ctx, float cx, float cy, int color) {
        drawRuns(ctx, cx, cy, color, RESTART_RUNS);
    }

    public static void editIcon(DrawContext ctx, float cx, float cy, int color) {
        drawRuns(ctx, cx, cy, color, EDIT_RUNS);
    }

    public static void tintedCard(DrawContext ctx, int x, int y, int w, int h, int color) {
        if (glass()) {
            card(ctx, x, y, w, h, withOpacity(color, 0.10f), withOpacity(color, 0.32f));
            return;
        }
        round(ctx, x, y, w, h, (color & 0x00FFFFFF) | 0x1A000000);
        ctx.fill(x, y + 1, x + 2, y + h - 1, color);
    }

    private static boolean inTriangle(float x, float y, float[] a, float[] b, float[] c) {
        float d1 = (x - b[0]) * (a[1] - b[1]) - (a[0] - b[0]) * (y - b[1]);
        float d2 = (x - c[0]) * (b[1] - c[1]) - (b[0] - c[0]) * (y - c[1]);
        float d3 = (x - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (y - a[1]);
        boolean neg = d1 < 0 || d2 < 0 || d3 < 0, pos = d1 > 0 || d2 > 0 || d3 > 0;
        return !(neg && pos);
    }

    private static final Identifier LOGO =new Identifier("obfutilities", "textures/gui/logo.png");
    private static final int LOGO_RES = 64;

    private static void logo(DrawContext ctx, int x, int y, int size) {
        RenderSystem.enableBlend();
        ctx.drawTexture(LOGO, x, y, size, size, 0, 0, LOGO_RES, LOGO_RES, LOGO_RES, LOGO_RES);
        RenderSystem.disableBlend();
    }

    public static int brand(DrawContext ctx, TextRenderer tr, int x, int y, int h, int logoSize, int gap) {
        logo(ctx, x, y + (h - logoSize) / 2 + 1, logoSize);
        int tx = x + logoSize + gap, ty = y + (h - 8) / 2 + 1;
        ctx.drawText(tr, "OBF", tx, ty, Theme.ACCENT, true);
        ctx.drawText(tr, " Utilities", tx + tr.getWidth("OBF"), ty, Theme.TEXT, true);
        return tx + tr.getWidth("OBF Utilities");
    }

    public static void window(DrawContext ctx, int screenW, int screenH, int x, int y, int w, int h, int headerH) {
        Glass.capture(ctx);
        fill(ctx, 0, 0, screenW, screenH, Theme.OVERLAY);
        shadow(ctx, x, y, w, h);
        panel(ctx, x, y, w, h, 1f, 0);
        round(ctx, x + 1, y + 1, w - 2, headerH, Theme.HEADER);
        accentLine(ctx, x + 1, y + headerH, w - 2);
    }

    public static void inputFrame(DrawContext ctx, int x, int y, int w, int h, boolean focused) {
        card(ctx, x, y, w, h, Theme.INPUT, focused ? Theme.ACCENT_DARK : Theme.BORDER);
    }

    public static void segments(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h,
                                String[] labels, int selected, int mouseX, int mouseY) {
        card(ctx, x, y, w, h, Theme.INPUT, Theme.BORDER);
        int n = labels.length;
        for (int i = 0; i < n; i++) {
            int sx = x + w * i / n + 2, sw = w * (i + 1) / n - w * i / n - 4;
            boolean sel = i == selected;
            if (sel) round(ctx, sx, y + 2, sw, h - 4, Theme.ACCENT_DARK);
            else if (inside(mouseX, mouseY, sx, y, sw, h)) round(ctx, sx, y + 2, sw, h - 4, Theme.SURFACE_HOVER);
            String l = ellipsize(tr, labels[i], sw - 4);
            ctx.drawText(tr, l, sx + (sw - tr.getWidth(l)) / 2, y + (h - 8) / 2, sel ? Theme.TEXT : Theme.TEXT_MUTED, false);
        }
    }

    public static int segmentAt(double mouseX, double mouseY, int x, int y, int w, int h, int count) {
        if (!inside(mouseX, mouseY, x, y, w, h)) return -1;
        return Math.min(count - 1, (int) ((mouseX - x) * count / w));
    }

    public static final int RESIZE_GRIP = 8;

    public static void resizeGrip(DrawContext ctx, int right, int bottom) {
        int gx = right - RESIZE_GRIP, gy = bottom - RESIZE_GRIP;
        fill(ctx, gx + 2, gy + 6, gx + 4, gy + 8, Theme.ACCENT);
        fill(ctx, gx + 4, gy + 4, gx + 6, gy + 6, Theme.ACCENT);
        fill(ctx, gx + 6, gy + 2, gx + 8, gy + 4, Theme.ACCENT);
    }

    public static boolean inResizeGrip(double mx, double my, int right, int bottom) {
        return inside(mx, my, right - RESIZE_GRIP, bottom - RESIZE_GRIP, RESIZE_GRIP, RESIZE_GRIP);
    }

    public static void title(String title, int color, String subtitle) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.inGameHud == null) return;
        client.inGameHud.setTitle(Text.literal(title).styled(s -> s.withColor(color & 0xFFFFFF)));
        client.inGameHud.setSubtitle(Text.literal(subtitle).styled(s -> s.withColor(Theme.TEXT_MUTED & 0xFFFFFF)));
        client.inGameHud.setTitleTicks(10, 70, 20);
    }

    /** The background of a small HUD card, with anti-aliased corners whenever the shader is loaded. */
    public static void overlayCard(DrawContext ctx, int x, int y, int w, int h, boolean editing) {
        if (glass() || !Glass.ready()) { panel(ctx, x, y, w, h, 1f, editing ? Theme.ACCENT : 0); return; }
        smoothCard(ctx, x, y, w, h, panelRadius(w, h), Theme.WINDOW, editing ? Theme.ACCENT : Theme.WINDOW_BORDER);
    }

    /**
     * A card washed with {@code color}: a faint tint of it over the surface and a border leaning towards it,
     * with anti-aliased corners whenever the shader is loaded.
     */
    public static void accentCard(DrawContext ctx, int x, int y, int w, int h, int color) {
        int fill, border;
        if (Theme.GLASS) {
            fill = withOpacity(color | 0xFF000000, 0.10f);
            border = withOpacity(color | 0xFF000000, 0.30f);
        } else {
            fill = tint(Theme.SURFACE, color, 0.07f);
            border = tint(Theme.BORDER, color, 0.30f);
        }
        if (Glass.ready()) smoothCard(ctx, x, y, w, h, radius(w, h), fill, border);
        else card(ctx, x, y, w, h, fill, border);
    }

    private static void smoothCard(DrawContext ctx, int x, int y, int w, int h, float r, int fill, int border) {
        Glass.shape(ctx, x, y, w, h, r, 0f, fill, fill);
        Glass.shape(ctx, x, y, w, h, r, hairline(), border, border);
    }

    /** {@code base} with its colour moved towards {@code color} by {@code t}, keeping the alpha of {@code base}. */
    private static int tint(int base, int color, float t) {
        return (base & 0xFF000000) | (lerpColor(base | 0xFF000000, color | 0xFF000000, t) & 0x00FFFFFF);
    }

    public static void headerTitle(DrawContext ctx, TextRenderer tr, int x, int y, int headerH, String text, int barColor) {
        int ty = y + (headerH - 8) / 2 + 1;
        round(ctx, x, ty - 1, 3, 10, barColor);
        ctx.drawText(tr, text, x + 8, ty, Theme.TEXT, true);
    }

    private static final int ACCENT_STEPS = 24;

    public static void accentLine(DrawContext ctx, int x, int y, int w) {
        if (glass()) {
            Glass.quad(ctx, x, y, w, 1, 0f, 0f, 0f, x, y, x + w, y + 1, Theme.ACCENT, Theme.ACCENT_LINE, Theme.ACCENT_LINE, Theme.ACCENT);
            return;
        }
        int steps = Math.max(1, Math.min(w, ACCENT_STEPS));
        for (int i = 0; i < steps; i++) {
            int x0 = x + w * i / steps, x1 = x + w * (i + 1) / steps;
            ctx.fill(x0, y, x1, y + 1, lerpColor(Theme.ACCENT, Theme.ACCENT_LINE, (i * ACCENT_STEPS / steps) / (float) ACCENT_STEPS));
        }
    }

    public static void playClick() {
        MinecraftClient.getInstance().getSoundManager()
                .play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
    }

    public static final int SWITCH_W = 22, SWITCH_H = 12;

    public static void toggle(DrawContext ctx, int x, int y, float progress, boolean hovered) {
        int track = lerpColor(Theme.SWITCH_OFF, Theme.ACCENT_DARK, progress);
        if (hovered) track = lerpColor(track, 0xFFFFFFFF, 0.08f);
        round(ctx, x, y, SWITCH_W, SWITCH_H, track);
        int knobX = x + 2 + Math.round((SWITCH_W - 12) * progress);
        int knob = lerpColor(0xFFB8BEC8, 0xFFFFFFFF, progress);
        round(ctx, knobX, y + 2, 8, 8, knob);
    }

    public static String ellipsize(TextRenderer tr, String s, int maxW) {
        if (maxW <= 0) return "";
        if (tr.getWidth(s) <= maxW) return s;
        return tr.trimToWidth(s, Math.max(0, maxW - tr.getWidth("…"))) + "…";
    }

    public static List<OrderedText> wrap(TextRenderer tr, String s, int maxW) {
        return tr.wrapLines(Text.literal(s), Math.max(10, maxW));
    }

    public static int drawWrapped(DrawContext ctx, TextRenderer tr, List<OrderedText> lines, int x, int y, int color) {
        for (OrderedText line : lines) {
            ctx.drawText(tr, line, x, y, color, false);
            y += Theme.LINE_H;
        }
        return y;
    }

    /** The colour with its alpha scaled by {@code opacity} (0..1). */
    public static int withOpacity(int color, float opacity) {
        int a = Math.round((color >>> 24) * Math.max(0f, Math.min(1f, opacity)));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    public static int lerpColor(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = a >>> 24, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = b >>> 24, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return (Math.round(aa + (ba - aa) * t) << 24) | (Math.round(ar + (br - ar) * t) << 16)
                | (Math.round(ag + (bg - ag) * t) << 8) | Math.round(ab + (bb - ab) * t);
    }

    public static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
