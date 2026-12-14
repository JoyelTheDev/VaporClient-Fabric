package xyz.lpvproject.vapor.screens.widgets;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.font.FontShader;

public class RedButton extends Button {
   private final @Nullable FontShader font;
   private boolean enabled;
   private float startCounter;
   private float counter;
   private static final int PRIMARY_COLOR = -4776932;
   private static final int BORDER_COLOR = -3790808;
   private static final int DISABLED_COLOR = -8484981;
   private static final int DISABLED_BORDER = -3090984;
   private static final int OVERLAY_COLOR = 872415231;

   public RedButton(int pX, int pY, int pWidth, int pHeight, Button.OnPress pOnPress) {
      this(pX, pY, pWidth, pHeight, Component.empty(), (FontShader)null, pOnPress);
   }

   public RedButton(int pX, int pY, int pWidth, int pHeight, Component pMessage, Button.OnPress pOnPress) {
      super(pX, pY, pWidth, pHeight, pMessage, pOnPress);
      this.enabled = true;
      this.startCounter = -1.0F;
      this.counter = -1.0F;
      this.font = CustomFont.SF_REGULAR.S20;
   }

   public RedButton(int pX, int pY, int pWidth, int pHeight, Component pMessage, FontShader font, Button.OnPress pOnPress) {
      super(pX, pY, pWidth, pHeight, pMessage, pOnPress);
      this.enabled = true;
      this.startCounter = -1.0F;
      this.counter = -1.0F;
      this.font = font;
   }

   public RedButton(int pX, int pY, int pWidth, int pHeight, Component pMessage, FontShader font, Button.OnPress pOnPress, boolean enabled) {
      this(pX, pY, pWidth, pHeight, pMessage, font, pOnPress);
      this.enabled = enabled;
   }

   public RedButton(int pX, int pY, int pWidth, int pHeight, Component pMessage, FontShader font, Button.OnPress pOnPress, int counterEnabled) {
      this(pX, pY, pWidth, pHeight, pMessage, font, pOnPress);
      this.startCounter = this.counter = (float)counterEnabled;
   }

   public void renderButton(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      int fillColor = this.enabled ? -4776932 : -8484981;
      int borderColor = this.enabled ? -3790808 : -3090984;
      RenderHelper.fillBordered(pPoseStack, (float)this.x, (float)this.y, (float)(this.x + this.width), (float)(this.y + this.height), fillColor, 2.0F, borderColor);
      if (this.enabled && this.counter > 0.0F) {
         float percentage = 100.0F - 100.0F * this.counter / this.startCounter;
         fill(pPoseStack, this.x, this.y, (int)((float)this.x + (float)this.width * percentage / 100.0F), this.y + this.height, 872415231);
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
      if (!this.active || !this.visible || !this.enabled || pKeyCode != 257 && pKeyCode != 32 && pKeyCode != 335) {
         return false;
      } else {
         this.onPress();
         return true;
      }
   }

   public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
      if (this.active && this.visible && this.isValidClickButton(pButton) && this.clicked(pMouseX, pMouseY) && this.enabled) {
         this.onClick(pMouseX, pMouseY);
         return true;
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
