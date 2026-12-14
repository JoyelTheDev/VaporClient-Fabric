package xyz.lpvproject.vapor.screens.widgets;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.system.font.FontShader;

public class BlueButton extends Button {
   final @Nullable FontShader font;
   boolean enabled = true;
   float startCounter = -1.0F;
   float counter = -1.0F;

   public BlueButton(int pX, int pY, int pWidth, int pHeight, Button.OnPress pOnPress) {
      super(pX, pY, pWidth, pHeight, Component.empty(), pOnPress);
      this.font = null;
   }

   public BlueButton(int pX, int pY, int pWidth, int pHeight, Component pMessage, FontShader font, Button.OnPress pOnPress) {
      super(pX, pY, pWidth, pHeight, pMessage, pOnPress);
      this.font = font;
   }

   public BlueButton(int pX, int pY, int pWidth, int pHeight, Component pMessage, FontShader font, Button.OnPress pOnPress, boolean enabled) {
      super(pX, pY, pWidth, pHeight, pMessage, pOnPress);
      this.font = font;
      this.enabled = enabled;
   }

   public BlueButton(int pX, int pY, int pWidth, int pHeight, Component pMessage, FontShader font, Button.OnPress pOnPress, int counterEnabled) {
      super(pX, pY, pWidth, pHeight, pMessage, pOnPress);
      this.font = font;
      this.startCounter = this.counter = (float)counterEnabled;
   }

   public void renderButton(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      RenderHelper.fillBordered(pPoseStack, (float)this.x, (float)this.y, (float)(this.x + this.width), (float)(this.y + this.height), this.enabled ? -14770985 : -8484981, 2.0F, this.enabled ? -7680274 : -3090984);
      if (this.enabled && this.counter != -1.0F && this.counter > 0.0F) {
         float percentage = 100.0F - 100.0F * this.counter / this.startCounter;
         fill(pPoseStack, this.x, this.y, (int)((float)this.x + (float)this.width * percentage / 100.0F), this.y + this.height, 855638016);
         if ((this.counter = (float)((double)this.counter - 0.05)) <= 0.0F) {
            this.enabled = false;
         }
      }

      if (this.font != null) {
         String label = this.getMessage().getString();
         this.font.drawString(pPoseStack, label, (float)this.x + ((float)this.width - this.font.width(label)) / 2.0F, (float)(this.y + (this.height - this.font.height()) / 2), -1, false);
      }

   }

   public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers) {
      if (this.active && this.visible && this.enabled) {
         if (pKeyCode != 257 && pKeyCode != 32 && pKeyCode != 335) {
            return false;
         } else {
            this.onPress();
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean mouseClicked(double pMouseX, double p_93642_, int pMouseY) {
      if (this.active && this.visible) {
         if (this.isValidClickButton(pMouseY)) {
            boolean flag = this.clicked(pMouseX, p_93642_);
            if (flag && this.enabled) {
               this.onClick(pMouseX, p_93642_);
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public void setEnabled(boolean state) {
      this.enabled = state;
   }

   public void updateDimensions(float x, float y, float width, float height) {
      this.x = (int)x;
      this.y = (int)y;
      this.width = (int)width;
      this.height = (int)height;
   }
}
