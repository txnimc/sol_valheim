package vice.sol_valheim.legacy;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * 1.20's GuiGraphics for the versions before it, which draw with a PoseStack: the same methods with the same meaning,
 * so drawing code stays as it is. The game itself still calls render(PoseStack, ...): wrap it there with
 * {@code new GuiGraphics(poseStack)}.
 */
public final class GuiGraphics {
    private static final Deque<int[]> SCISSORS = new ArrayDeque<>();
    private final Minecraft minecraft = Minecraft.getInstance();
    private final PoseStack pose;

    public GuiGraphics(PoseStack pose) {
        this.pose = pose;
    }

    public PoseStack pose() {
        return pose;
    }

    public MultiBufferSource.BufferSource bufferSource() {
        return minecraft.renderBuffers().bufferSource();
    }

    public void flush() {
        RenderSystem.disableDepthTest();
        bufferSource().endBatch();
        RenderSystem.enableDepthTest();
    }

    public int guiWidth() {
        return minecraft.getWindow().getGuiScaledWidth();
    }

    public int guiHeight() {
        return minecraft.getWindow().getGuiScaledHeight();
    }

    public void setColor(float red, float green, float blue, float alpha) {
        //? if >=1.17 {
        RenderSystem.setShaderColor(red, green, blue, alpha);
        //?} else {
        /*RenderSystem.color4f(red, green, blue, alpha);
        *///?}
    }

    // --- shapes ---

    public void fill(int x1, int y1, int x2, int y2, int color) {
        GuiComponent.fill(pose, x1, y1, x2, y2, color);
    }

    public void fill(int x1, int y1, int x2, int y2, int z, int color) {
        pose.pushPose();
        pose.translate(0, 0, z);
        fill(x1, y1, x2, y2, color);
        pose.popPose();
    }

    public void hLine(int x1, int x2, int y, int color) {
        fill(Math.min(x1, x2), y, Math.max(x1, x2) + 1, y + 1, color);
    }

    public void vLine(int x, int y1, int y2, int color) {
        fill(x, Math.min(y1, y2) + 1, x + 1, Math.max(y1, y2), color);
    }

    public void renderOutline(int x, int y, int width, int height, int color) {
        fill(x, y, x + width, y + 1, color);
        fill(x, y + height - 1, x + width, y + height, color);
        fill(x, y + 1, x + 1, y + height - 1, color);
        fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public void fillGradient(int x1, int y1, int x2, int y2, int from, int to) {
        new GuiComponent() { // it is protected and no static method in these versions
            void draw() {
                fillGradient(pose, x1, y1, x2, y2, from, to);
            }
        }.draw();
    }

    // --- text ---

    public int drawString(Font font, String text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public int drawString(Font font, String text, int x, int y, int color, boolean shadow) {
        return text == null ? 0 : shadow ? font.drawShadow(pose, text, x, y, color) : font.draw(pose, text, x, y, color);
    }

    public int drawString(Font font, FormattedCharSequence text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public int drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        return shadow ? font.drawShadow(pose, text, x, y, color) : font.draw(pose, text, x, y, color);
    }

    public int drawString(Font font, Component text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public int drawString(Font font, Component text, int x, int y, int color, boolean shadow) {
        return drawString(font, text.getVisualOrderText(), x, y, color, shadow);
    }

    public void drawCenteredString(Font font, String text, int x, int y, int color) {
        drawString(font, text, x - font.width(text) / 2, y, color);
    }

    public void drawCenteredString(Font font, Component text, int x, int y, int color) {
        drawCenteredString(font, text.getVisualOrderText(), x, y, color);
    }

    public void drawCenteredString(Font font, FormattedCharSequence text, int x, int y, int color) {
        drawString(font, text, x - font.width(text) / 2, y, color);
    }

    public void drawWordWrap(Font font, FormattedText text, int x, int y, int width, int color) {
        for (FormattedCharSequence line : font.split(text, width)) {
            drawString(font, line, x, y, color, false);
            y += 9;
        }
    }

    // --- textures ---

    /** Makes a texture the one that is drawn next. */
    public void bind(ResourceLocation texture) {
        //? if >=1.17 {
        RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, texture);
        //?} else {
        /*minecraft.getTextureManager().bind(texture);
        *///?}
    }

    /** From a 256x256 texture. */
    public void blit(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        blit(texture, x, y, (float) u, (float) v, width, height, 256, 256);
    }

    public void blit(ResourceLocation texture, int x, int y, int z, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        pose.pushPose();
        pose.translate(0, 0, z);
        blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
        pose.popPose();
    }

    public void blit(ResourceLocation texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        bind(texture);
        GuiComponent.blit(pose, x, y, u, v, width, height, textureWidth, textureHeight);
    }

    /** A part of the texture ({@code regionWidth} x {@code regionHeight}) stretched to {@code width} x {@code height}. */
    public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight,
                     int textureWidth, int textureHeight) {
        bind(texture);
        GuiComponent.blit(pose, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
    }

    // --- items: these versions draw them without the PoseStack, so its transformation is handed over first ---

    public void renderItem(ItemStack stack, int x, int y) {
        withPose(() -> minecraft.getItemRenderer().renderAndDecorateItem(stack, x, y));
    }

    public void renderFakeItem(ItemStack stack, int x, int y) {
        withPose(() -> minecraft.getItemRenderer().renderAndDecorateFakeItem(stack, x, y));
    }

    public void renderItemDecorations(Font font, ItemStack stack, int x, int y) {
        withPose(() -> minecraft.getItemRenderer().renderGuiItemDecorations(font, stack, x, y));
    }

    public void renderItemDecorations(Font font, ItemStack stack, int x, int y, String text) {
        withPose(() -> minecraft.getItemRenderer().renderGuiItemDecorations(font, stack, x, y, text));
    }

    private void withPose(Runnable draw) {
        //? if >=1.17 {
        PoseStack view = RenderSystem.getModelViewStack();
        view.pushPose();
        view.mulPoseMatrix(pose.last().pose());
        RenderSystem.applyModelViewMatrix();
        draw.run();
        view.popPose();
        RenderSystem.applyModelViewMatrix();
        //?} else {
        /*RenderSystem.pushMatrix();
        RenderSystem.multMatrix(pose.last().pose());
        draw.run();
        RenderSystem.popMatrix();
        *///?}
    }

    // --- tooltips: the open screen draws them, so without a screen there are none ---

    public void renderTooltip(Font font, ItemStack stack, int x, int y) {
        if (minecraft.screen != null) renderComponentTooltip(font, minecraft.screen.getTooltipFromItem(stack), x, y);
    }

    public void renderTooltip(Font font, Component text, int x, int y) {
        renderComponentTooltip(font, List.of(text), x, y);
    }

    public void renderComponentTooltip(Font font, List<Component> lines, int x, int y) {
        if (minecraft.screen != null) minecraft.screen.renderComponentTooltip(pose, lines, x, y);
    }

    // --- scissor: in GUI coordinates, nested ones cut each other ---

    public void enableScissor(int x1, int y1, int x2, int y2) {
        int[] above = SCISSORS.peek();
        int[] now = above == null ? new int[] {x1, y1, x2, y2}
            : new int[] {Math.max(x1, above[0]), Math.max(y1, above[1]), Math.min(x2, above[2]), Math.min(y2, above[3])};
        SCISSORS.push(now);
        apply(now);
    }

    public void disableScissor() {
        SCISSORS.poll();
        apply(SCISSORS.peek());
    }

    private void apply(int[] area) {
        if (area == null) {
            RenderSystem.disableScissor();
            return;
        }
        double scale = minecraft.getWindow().getGuiScale();
        RenderSystem.enableScissor((int) (area[0] * scale), (int) (minecraft.getWindow().getHeight() - area[3] * scale),
            Math.max(0, (int) ((area[2] - area[0]) * scale)), Math.max(0, (int) ((area[3] - area[1]) * scale)));
    }
}
