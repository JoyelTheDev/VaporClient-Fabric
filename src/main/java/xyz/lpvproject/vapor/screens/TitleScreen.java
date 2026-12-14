package xyz.lpvproject.vapor.screens;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.screens.widgets.RedButton;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.enums.StaticResource;
import xyz.lpvproject.vapor.system.font.FontShader;

public class TitleScreen extends Screen {
    final ResourceLocation skin;
    final FontShader font;
    protected static final ResourceLocation amButton;
    protected static final ResourceLocation watermark;
    final boolean fade;
    long fadeStart;

    private static final int WM_TEXTURE_SIZE = 2240;
    private static final int WM_CONTENT_X    = 292;
    private static final int WM_CONTENT_Y    = 703;
    private static final int WM_CONTENT_W    = 1577;
    private static final int WM_CONTENT_H    = 784;

    public TitleScreen() {
        this(false);
    }

    public TitleScreen(boolean fade) {
        super(Component.literal("Vapor title screen"));
        this.font = CustomFont.SANS.S20;
        this.fade = fade;
        this.skin = new ResourceLocation("vapor", "textures/cache/" + Minecraft.getInstance().getUser().getName());
    }

    protected void init() {
        Window window = super.minecraft.getWindow();
        int width  = window.getGuiScaledWidth();
        int height = window.getGuiScaledHeight();
        float scaledDimX = 180.0F;
        float scaledDimY = 16.0F;
        FontShader buttonFont = CustomFont.SF_REGULAR.S18;
        Function<Integer, Integer> INTRA_SPACE = (n) -> (height - 45 * n) / 2 + 70;
        this.addRenderableWidget(new RedButton((int)((float)width - scaledDimX) / 2, INTRA_SPACE.apply(4), (int)scaledDimX, (int)scaledDimY, Component.translatable("menu.singleplayer"), buttonFont, (button) -> super.minecraft.setScreen(new SelectWorldScreen(this))));
        this.addRenderableWidget(new RedButton((int)((float)width - scaledDimX) / 2, INTRA_SPACE.apply(3), (int)scaledDimX, (int)scaledDimY, Component.translatable("menu.multiplayer"), buttonFont, (button) -> super.minecraft.setScreen(new JoinMultiplayerScreen(this))));
        this.addRenderableWidget(new RedButton((int)((float)width - scaledDimX) / 2, INTRA_SPACE.apply(2), (int)scaledDimX, (int)scaledDimY, Component.translatable("Account"), buttonFont, (button) -> super.minecraft.setScreen(new AltScreen(window))));
    }

    public void render(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
        if (this.fadeStart == 0L && this.fade) {
            this.fadeStart = Util.getMillis();
        }

        float f = this.fade ? (float)(Util.getMillis() - this.fadeStart) / 1000.0F : 1.0F;
        float alpha = this.fade ? Mth.clamp(f, 0.0F, 1.0F) : 1.0F;

        Window window = super.minecraft.getWindow();
        int scaledWidth  = window.getGuiScaledWidth();
        int scaledHeight = window.getGuiScaledHeight();

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        RenderHelper.renderBackground(pPoseStack, window);

        int displayW = scaledWidth * 24 / 100;
        float logoScale = (float) displayW / WM_CONTENT_W;
        int displayH = (int)(WM_CONTENT_H * logoScale);
        int wmX = (scaledWidth - displayW) / 2;
        int buttonTop = (scaledHeight - 45 * 4) / 2 + 70;
        int wmY = Math.max(5, buttonTop - displayH - 20);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderTexture(0, watermark);
        pPoseStack.pushPose();
        pPoseStack.translate(wmX, wmY, 0.0);
        pPoseStack.scale(logoScale, logoScale, 1.0f);
        blit(pPoseStack, 0, 0,
                (float) WM_CONTENT_X, (float) WM_CONTENT_Y,
                WM_CONTENT_W, WM_CONTENT_H,
                WM_TEXTURE_SIZE, WM_TEXTURE_SIZE);
        pPoseStack.popPose();
        RenderSystem.disableBlend();

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        super.render(pPoseStack, pMouseX, pMouseY, pPartialTick);
    }

    @Override
    public void onClose() {
    }

    static {
        amButton  = StaticResource.ALTMANAGER_BUTTON.getResource();
        watermark = StaticResource.AR_WATERMARK.getResource();
    }
}
