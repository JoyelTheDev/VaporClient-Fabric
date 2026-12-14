package xyz.lpvproject.vapor.screens.widgets.alt;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.User.Type;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.HttpTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import xyz.lpvproject.vapor.screens.AltScreen;
import xyz.lpvproject.vapor.screens.animation.Animate;
import xyz.lpvproject.vapor.screens.animation.Easing;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.screens.widgets.RedButton;
import xyz.lpvproject.vapor.system.alt.GenericAccount;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.enums.StaticResource;
import xyz.lpvproject.vapor.system.font.FontShader;

public class AltButton extends RedButton {
    final Animate animation;
    final FontShader font;
    public static final ResourceLocation cracked;
    public static final ResourceLocation check;
    final TextureManager textureManager;
    final ResourceLocation avatar;
    final GenericAccount account;
    final AltScreen parent;
    int index;
    boolean visible;
    boolean loaded;
    boolean hoverRemove;
    boolean hoverSelect;

    public AltButton(AltScreen parent, final GenericAccount account, int pX, int pY, TextureManager textureManager) {
        super(pX, pY, 170, 40, new Button.OnPress() {
            public void onPress(Button pButton) {
                account.login();
            }
        });
        this.animation = (new Animate()).setMax(1.0F).setMin(0.0F).setValue(0.0F).setSpeed(60.0F).setEase(Easing.LINEAR);
        this.font = CustomFont.SF_REGULAR.S15;
        this.parent = parent;
        this.account = account;
        this.textureManager = textureManager;
        String name = account.getName();
        if (!account.isResolved()) {
            this.avatar = StaticResource.UNKNOWN_ALT.getResource();
            this.loaded = true;
        } else {
            this.avatar = new ResourceLocation("argon/textures/cache" + name + ".png");
            HttpTexture texture = new HttpTexture(
                (File) null,
                String.format("https://mc-heads.net/avatar/%s/25", name),
                StaticResource.UNKNOWN_ALT.getResource(),
                false,
                () -> this.loaded = true
            );
            textureManager.register(this.avatar, texture);
            this.loaded = true;
        }
    }

    public void renderButton(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
        if (this.visible && this.loaded) {
            String name = this.account.getName();
            RenderHelper.fillBordered(pPoseStack, (float)this.x, (float)this.y, (float)(this.x + this.width), (float)(this.y + this.height), -2679266, 2.0F, -1144182);
            RenderHelper.fillBordered(pPoseStack, (float)this.x, (float)this.y, (float)(this.x + this.width), (float)(this.y + this.height), 16777215, 0.5F, -16777216);
            RenderSystem.setShaderTexture(0, this.avatar);
            blit(pPoseStack, this.x + 8, this.y + 7, 0.0F, 0.0F, 25, 25, 25, 25);
            CustomFont.SF_REGULAR.S20.drawString(pPoseStack, name, (float)(this.x + 50), (float)(this.y + 7), -1, false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.setShaderTexture(0, cracked);
            blit(pPoseStack, this.x + 145, this.y + 6, 0.0F, 0.0F, 18, 18, 18, 18);
            if (this.isHoveredOrFocused()) {
                fill(pPoseStack, this.x, this.y, this.x + this.width, this.y + this.height, 452984831);
            }
            RenderSystem.enableBlend();
            User user = Minecraft.getInstance().getUser();
            if (user.getName().equals(name) && user.getType() != Type.MSA) {
                RenderSystem.setShaderTexture(0, check);
                blit(pPoseStack, this.x + 150, this.y + 25, 0.0F, 0.0F, 10, 10, 10, 10);
            }
            RenderSystem.disableBlend();
        }
    }

    public void release() {
        this.textureManager.release(this.avatar);
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setY(int y) {
        this.y = y + 18 + 56 * this.index;
    }

    public void setVisible(boolean state) {
        this.visible = state;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public GenericAccount getAlt() {
        return this.account;
    }

    static {
        cracked = StaticResource.CRACKED_ALT.getResource();
        check = StaticResource.BOOLEAN_SETTING_CHECK.getResource();
    }
}
