package com.hamtabot.obfutilities.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.util.function.IntConsumer;

/** Picks the colour of any pixel of the game: the menu stays visible, a left click takes the colour under the cursor. */
public class PipetteScreen extends Screen {

    private final Screen parent;
    private final IntConsumer picked;
    private int color = -1;

    public PipetteScreen(Screen parent, IntConsumer picked) {
        super(Text.literal("Pipette"));
        this.parent = parent;
        this.picked = picked;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // the menu is drawn as it was, without any hover, so that its colours can be picked too
        parent.render(ctx, -1, -1, delta);
        // everything behind has to be on the framebuffer before it is read, and the preview drawn after
        ctx.draw();
        color = read();

        String hex = String.format("#%06X", color);
        String help = "Clic gauche : choisir  -  Clic droit ou Échap : annuler";
        int w = 24 + textRenderer.getWidth(hex), h = 18;
        int px = mouseX + 12 + w > width ? mouseX - 12 - w : mouseX + 12;
        int py = mouseY + 12 + h > height ? mouseY - 12 - h : mouseY + 12;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 400); // above the item icons of the menu
        Draw.card(ctx, px, py, w, h, Theme.SURFACE, Theme.BORDER);
        Draw.card(ctx, px + 4, py + 4, 10, 10, 0xFF000000 | color, Theme.BORDER);
        ctx.drawText(textRenderer, hex, px + 18, py + 5, Theme.TEXT, false);
        ctx.drawCenteredTextWithShadow(textRenderer, help, width / 2, 6, 0xFFFFFFFF);
        ctx.getMatrices().pop();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        return parent.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public void resize(MinecraftClient client, int width, int height) {
        parent.resize(client, width, height);
        super.resize(client, width, height);
    }

    private int read() {
        var window = client.getWindow();
        int fw = window.getFramebufferWidth(), fh = window.getFramebufferHeight();
        int x = (int) (client.mouse.getX() * fw / window.getWidth());
        int y = fh - 1 - (int) (client.mouse.getY() * fh / window.getHeight());
        x = Math.max(0, Math.min(fw - 1, x));
        y = Math.max(0, Math.min(fh - 1, y));
        RenderSystem.assertOnRenderThread();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer pixel = stack.malloc(4);
            GL11.glReadPixels(x, y, 1, 1, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixel);
            return (pixel.get(0) & 0xFF) << 16 | (pixel.get(1) & 0xFF) << 8 | (pixel.get(2) & 0xFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && color >= 0) {
            picked.accept(color);
            Draw.playClick();
        }
        close();
        return true;
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
