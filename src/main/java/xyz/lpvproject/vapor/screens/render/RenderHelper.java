package xyz.lpvproject.vapor.screens.render;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.math.Matrix4f;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import xyz.lpvproject.vapor.system.enums.CustomShader;
import xyz.lpvproject.vapor.system.enums.StaticResource;

public class RenderHelper {
    static final ResourceLocation background;

    public static void drawModuleButton(PoseStack stack, int centerX, int centerY, int diameter, int radius, int color) {
        float f3 = (float)(color >> 24 & 255) / 255.0F;
        float f  = (float)(color >> 16 & 255) / 255.0F;
        float f1 = (float)(color >>  8 & 255) / 255.0F;
        float f2 = (float)(color       & 255) / 255.0F;
        BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        bufferbuilder.begin(Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        Matrix4f matrix = stack.last().pose();

        for (int i = 0; i < 180; ++i) {
            float angle = (float)((double)(i * 2) * Math.PI / (double)360.0F);
            float x = (float)((double)centerX + (double)radius * Math.sin((double)angle));
            float y = (float)((double)centerY + (double)radius * Math.cos((double)angle));
            bufferbuilder.vertex(matrix, x + (float)diameter, y, 0.0F).color(f, f1, f2, f3).endVertex();
        }

        for (int i = 180; i > 0; --i) {
            float angle = (float)((double)(i * 2) * Math.PI / (double)360.0F);
            float x = (float)((double)centerX - (double)radius * Math.sin((double)angle));
            float y = (float)((double)centerY + (double)radius * Math.cos((double)angle));
            bufferbuilder.vertex(matrix, x, y, 0.0F).color(f, f1, f2, f3).endVertex();
        }

        BufferUploader.drawWithShader(bufferbuilder.end());
        RenderSystem.disableBlend();
    }

    public static void drawCircle(PoseStack stack, int centerX, int centerY, float radius, int color) {
        float f3 = (float)(color >> 24 & 255) / 255.0F;
        float f  = (float)(color >> 16 & 255) / 255.0F;
        float f1 = (float)(color >>  8 & 255) / 255.0F;
        float f2 = (float)(color       & 255) / 255.0F;
        BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        bufferbuilder.begin(Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);

        for (int i = 360; i > 0; --i) {
            float angle = (float)((double)(i * 2) * Math.PI / (double)360.0F);
            float x = (float)((double)centerX + (double)radius * Math.cos((double)angle));
            float y = (float)((double)centerY + (double)radius * Math.cos((double)angle));
            bufferbuilder.vertex(stack.last().pose(), x, y, 0.0F).color(f, f1, f2, f3).endVertex();
        }

        BufferUploader.drawWithShader(bufferbuilder.end());
        RenderSystem.disableBlend();
    }

    public static void fillBordered(PoseStack pPoseStack, float pX1, float pY1, float pX2, float pY2, int pColor, float borderSize, int borderColor) {
        GuiComponent.fill(pPoseStack, (int)pX1, (int)pY1, (int)pX2, (int)pY2, pColor);
        GuiComponent.fill(pPoseStack, (int)(pX1 + borderSize), (int)pY1, (int)(pX2 - borderSize), (int)(pY1 + borderSize), borderColor);
        GuiComponent.fill(pPoseStack, (int)(pX1 + borderSize), (int)pY2, (int)(pX2 - borderSize), (int)(pY2 - borderSize), borderColor);
        GuiComponent.fill(pPoseStack, (int)pX1, (int)pY1, (int)(pX1 + borderSize), (int)pY2, borderColor);
        GuiComponent.fill(pPoseStack, (int)pX2, (int)pY1, (int)(pX2 - borderSize), (int)pY2, borderColor);
    }

    public static void fillBorderedH(PoseStack pPoseStack, float pX1, float pY1, float pX2, float pY2, int pColor, float borderSize, int borderColor) {
        GuiComponent.fill(pPoseStack, (int)pX1, (int)pY1, (int)pX2, (int)pY2, pColor);
        GuiComponent.fill(pPoseStack, (int)pX1, (int)pY1, (int)(pX1 + borderSize), (int)pY2, borderColor);
        GuiComponent.fill(pPoseStack, (int)pX2, (int)pY1, (int)(pX2 - borderSize), (int)pY2, borderColor);
    }

    public static void fillGradientBordered(PoseStack pPoseStack, int pX1, int pY1, int pX2, int pY2, int pColorFrom, int pColorTo, int borderSize, int borderColor) {
        GuiComponent.fillGradient(pPoseStack, pX1, pY1, pX2, pY2, pColorFrom, pColorTo, 0);
        GuiComponent.fill(pPoseStack, pX1, pY1, pX2, pY1 + borderSize, borderColor);
        GuiComponent.fill(pPoseStack, pX1, pY2, pX2, pY2 - borderSize, borderColor);
        GuiComponent.fill(pPoseStack, pX1, pY1, pX1 + borderSize, pY2, borderColor);
        GuiComponent.fill(pPoseStack, pX2, pY1, pX2 - borderSize, pY2, borderColor);
    }

    public static void fillRounded(PoseStack pPoseStack, int pX1, int pY1, int pX2, int pY2, int radius, int pColor) {
        BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
        bufferbuilder.begin(Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        float f3 = (float)(pColor >> 24 & 255) / 255.0F;
        float f  = (float)(pColor >> 16 & 255) / 255.0F;
        float f1 = (float)(pColor >>  8 & 255) / 255.0F;
        float f2 = (float)(pColor       & 255) / 255.0F;

        for (int l = 0; l < 4; ++l) {
            boolean even = l % 2 == 0;
            boolean inter = l == 1 | l == 2;
            int radX = inter ? -radius : radius;
            int radY = l <= 1 ? -radius : radius;
            int centerX = inter ? pX1 : pX2;
            int centerY = l <= 1 ? pY1 : pY2;
            int i = even ? 90 : 0;

            while (true) {
                if (even) {
                    if (i <= 0) break;
                } else if (i >= 90) break;

                float angle = (float)((double)(i * 2) * Math.PI / (double)360.0F);
                float x = (float)((double)centerX + (double)radX * Math.sin((double)angle));
                float y = (float)((double)centerY + (double)radY * Math.cos((double)angle));
                bufferbuilder.vertex(pPoseStack.last().pose(), x, y, 0.0F).color(f, f1, f2, f3).endVertex();
                i += even ? -1 : 1;
            }
        }

        BufferUploader.drawWithShader(bufferbuilder.end());
    }

    public static void fillRoundedBordered(PoseStack pPoseStack, int pX1, int pY1, int pX2, int pY2, int radius, int pColor, int borderSize, int borderColor) {
        fillRounded(pPoseStack, pX1 - borderSize, pY1 - borderSize, pX2 + borderSize, pY2 + borderSize, radius, borderColor);
        fillRounded(pPoseStack, pX1, pY1, pX2, pY2, radius, pColor);
    }

    public static void drawImage(ResourceLocation resource, PoseStack stack, float x, float y, float imageWidth, float imageHeight, boolean blend) {
        RenderSystem.setShaderTexture(0, resource);
        if (blend) {
            RenderSystem.enableBlend();
        }
        GuiComponent.blit(stack, (int)x, (int)y, (int)imageWidth, (int)imageHeight, 0.0F, 0.0F, (int)imageWidth, (int)imageHeight, (int)imageWidth, (int)imageHeight);
    }

    public static void renderBackground(PoseStack pPoseStack, Window window) {
        int scaledWidth  = window.getGuiScaledWidth();
        int scaledHeight = window.getGuiScaledHeight();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, background);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        GuiComponent.blit(pPoseStack, 0, 0, 0.0F, 0.0F, scaledWidth, scaledHeight, scaledWidth, scaledHeight);
        RenderSystem.disableBlend();
    }

    static {
        background = StaticResource.TITLE_BACKGROUND.getResource();
    }

    public static class ShaderBuilder {
        final long startTime = System.currentTimeMillis();

        public static ShaderBuilder init() {
            return new ShaderBuilder();
        }

        private ShaderBuilder() {
        }

        public void draw(CustomShader shader, Matrix4f matrix, Window window) {
            Objects.requireNonNull(shader);
            RenderSystem.setShader(shader::getHandle);
            ShaderInstance instance = RenderSystem.getShader();
            int width  = window.getScreenWidth();
            int height = window.getScreenHeight();
            instance.getUniform("iResolution").set((float)width, (float)height);
            instance.getUniform("iTime").set((float)(System.currentTimeMillis() - this.startTime) / 1000.0F);
            BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
            bufferbuilder.begin(Mode.QUADS, DefaultVertexFormat.POSITION);
            bufferbuilder.vertex(matrix, 0.0F, (float)height, 0.0F).endVertex();
            bufferbuilder.vertex(matrix, (float)width, (float)height, 0.0F).endVertex();
            bufferbuilder.vertex(matrix, (float)width, 0.0F, 0.0F).endVertex();
            bufferbuilder.vertex(matrix, 0.0F, 0.0F, 0.0F).endVertex();
            BufferUploader.drawWithShader(bufferbuilder.end());
        }
    }
}
