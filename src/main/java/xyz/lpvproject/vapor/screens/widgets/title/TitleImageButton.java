package xyz.lpvproject.vapor.screens.widgets.title;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import xyz.lpvproject.vapor.screens.animation.Animate;
import xyz.lpvproject.vapor.screens.animation.Easing;
import xyz.lpvproject.vapor.system.enums.CustomFont;

public class TitleImageButton extends ImageButton {
   final Animate animation;
   final String text;
   final ResourceLocation resourceLocation;
   final int xTexStart;
   final int yTexStart;
   final int textureWidth;
   final int textureHeight;

   public TitleImageButton(Component text, int pX, int pY, int pWidth, int pHeight, int pXTexStart, int pYTexStart, int pYDiffTex, ResourceLocation pResourceLocation, int pTextureWidth, int pTextureHeight, Button.OnPress pOnPress) {
      super(pX, pY, pWidth, pHeight, pXTexStart, pYTexStart, pYDiffTex, pResourceLocation, pTextureWidth, pTextureHeight, pOnPress);
      this.animation = (new Animate()).setMax(10.0F).setMin(0.0F).setSpeed(60.0F).setEase(Easing.EXPO_OUT);
      this.text = text.getString();
      this.resourceLocation = pResourceLocation;
      this.xTexStart = pXTexStart;
      this.yTexStart = pYTexStart;
      this.textureWidth = pTextureWidth;
      this.textureHeight = pTextureHeight;
   }

   public void renderButton(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      RenderSystem.setShaderTexture(0, this.resourceLocation);
      RenderSystem.enableBlend();
      blit(pPoseStack, this.x, this.y, (float)this.xTexStart, (float)this.yTexStart, this.width, this.height, this.textureWidth, this.textureHeight);
      RenderSystem.disableBlend();
      this.animation.setReversed(!this.isHovered);
      this.animation.update();
      CustomFont.SANS.S20.drawString(pPoseStack, this.text, (float)(this.x + 8) + this.animation.getValue(), (float)(this.y + 14), -1, true);
   }
}
