package xyz.lpvproject.vapor.screens.clickgui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.Collection;
import java.util.stream.Collectors;
import net.minecraft.client.gui.GuiComponent;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.screens.animation.Animate;
import xyz.lpvproject.vapor.screens.animation.Easing;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.screens.widgets.clickgui.FeatureFrame;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.font.FontShader;

public class CategoryPanel extends GuiComponent {
    public static final int defaultWidth = 150;
    public static final int defaultHeight = 300;
    public static final int moduleHeight = 13;
    public static final int categoryNameHeight = 17;
    public static final Color background = new Color(38, 38, 38);
    public static final Color darkerBG = new Color(32, 32, 32);
    final Feature.Category category;
    final Collection<FeatureFrame> frames;
    final Animate animation;
    int x;
    int y;
    int xDrag;
    int yDrag;
    int offCat;
    final int width;
    int height;
    int offset;
    boolean drag;

    public CategoryPanel(Feature.Category category, int x, int y) {
        this.category = category;
        this.frames = (Collection) Client.INSTANCE.getFeatureManager().getModulesByCategory(category).stream()
                .map((module) -> new FeatureFrame(module, this, 0, 0)).collect(Collectors.toList());
        this.animation = (new Animate()).setEase(Easing.CUBIC_OUT).setSpeed(250.0F).setMin(0.0F).setMax(75.0F);
        this.x = x;
        this.y = y;
        this.xDrag = 0;
        this.yDrag = 0;
        this.offset = 0;
        this.drag = false;
        this.width = 150;
        this.height = 300;
    }

    public void init() {
        this.animation.setSpeed(2.0E7F).reset();
    }

    public void render(PoseStack stack, int mouseX, int mouseY) {
        this.offCat = 0;
        this.frames.forEach((framex) -> this.offCat += framex.getOffset());
        this.height = Math.min(17 + this.offCat, 300);

        if (this.drag) {
            this.x = this.xDrag + mouseX;
            this.y = this.yDrag + mouseY;
        }

        fill(stack, this.x, this.y, this.x + this.width, this.y + this.height, background.getRGB());
        fill(stack, this.x, this.y, this.x + this.width, this.y + 17, Color.BLACK.getRGB());

        RenderSystem.enableBlend();
        RenderSystem.setShaderTexture(0, this.category.getLogo());
        blit(stack, this.x + 4, this.y + 2, 0.0F, 0.0F, 13, 13, 13, 13);
        RenderSystem.disableBlend();
        FontShader font = CustomFont.SANS.S20;
        font.drawString(stack, this.category.name(), (float)(this.x + 20), (float)this.y + 0.5F + (8.5F - (float)font.height() / 2.0F), -1, true);
        stack.pushPose();
        boolean revealing = this.animation.getValue() < this.animation.getMax();
        if (revealing) {
            float reveal = this.animation.update().getValue();
            enableScissor((int)((float)this.x + (float)this.width / 2.0F - reveal), this.y + 17, (int)((float)this.x + (float)this.width / 2.0F + reveal), this.y + this.height);
        }
        int i = 0;

        for (FeatureFrame frame : this.frames) {
            frame.setX(this.x);
            frame.setY(this.y + 17 + i - this.offset);
            frame.render(stack, mouseX, mouseY);
            i += frame.getOffset();
        }

        if (revealing) {
            RenderSystem.disableScissor();
        }
        stack.popPose();
        RenderHelper.fillBordered(stack, (float)this.x, (float)this.y, (float)(this.x + this.width), (float)(this.y + this.height), 16777215, 1.0F, Color.BLACK.getRGB());
    }

    public void mouseClicked(double mouseX, double mouseY, int type) {
        for (FeatureFrame frame : this.frames) {
            if (frame.mouseClicked(mouseX, mouseY, type)) {
                this.drag = false;
                return;
            }
        }

        if (mouseX >= (double) this.x && mouseX <= (double)(this.x + this.width) && mouseY >= (double) this.y && mouseY <= (double)(this.y + this.height)) {
            if (type == 0) {
                this.drag = true;
                this.xDrag = this.x - (int) mouseX;
                this.yDrag = this.y - (int) mouseY;
            }
        } else {
            this.drag = false;
        }
    }

    public void mouseReleased(double pMouseX, double p_94723_, int pMouseY) {
        this.drag = false;
        this.frames.forEach((frame) -> frame.mouseReleased(pMouseX, p_94723_));
    }

    public void mouseScrolled(double pMouseX, double p_94687_, double pMouseY) {
        if (pMouseX >= (double) this.x && pMouseX <= (double)(this.x + this.width) && p_94687_ >= (double) this.y && p_94687_ <= (double)(this.y + this.height)) {
            int underBorder = this.offCat - this.height + 17;
            if (pMouseY > (double) 0.0F && this.offset > 0) {
                this.offset = Math.max(0, this.offset - 13);
            } else if (pMouseY < (double) 0.0F && this.offset < underBorder) {
                this.offset = Math.min(this.offset + 13, underBorder);
            }
        }
    }

    public void keyTyped(int keyCode) {
        this.frames.forEach((frame) -> frame.keyTyped(keyCode));
    }

    public void charTyped(char pCodePoint, int pModifiers) {
        this.frames.forEach((frame) -> frame.charTyped(pCodePoint, pModifiers));
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }
}
