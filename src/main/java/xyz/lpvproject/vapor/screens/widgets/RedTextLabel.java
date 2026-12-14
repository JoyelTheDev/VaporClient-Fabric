package xyz.lpvproject.vapor.screens.widgets;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.system.font.FontShader;

public class RedTextLabel extends EditBox {
   final FontShader font;
   static final int MARKER_UPDATE_TICKS = 20;
   boolean privacy;
   int ticks;
   int overlengthIndex = 0;
   char privacyChar;

   public RedTextLabel(FontShader pFont, int pX, int pY, int pWidth, int pHeight, Component p_94119_) {
      super(Minecraft.getInstance().font, pX, pY, pWidth, pHeight, p_94119_);
      this.font = pFont;
   }

   public void renderButton(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      if (this.isVisible()) {
         int fontHeight = this.font.height();
         String title = this.getMessage().getString();
         this.font.drawString(pPoseStack, title, (float)this.x + ((float)this.width - this.font.width(title)) / 2.0F, (float)(this.y - fontHeight - 2), -1, false);
         RenderHelper.fillBordered(pPoseStack, (float)this.x, (float)this.y, (float)(this.x + this.width), (float)(this.y + this.height), -2679266, 1.0F, -1144182);
         String value = this.getValue().substring(this.overlengthIndex);
         if (this.privacy) {
            value = value.replaceAll(".", String.valueOf(this.privacyChar));
         }

         this.font.drawString(pPoseStack, value, (float)(this.x + fontHeight / 4), (float)(this.y + fontHeight / 10), -1, true);
         int highlightPos = this.highlightPos;
         int cursorPos = super.getCursorPosition();
         if (highlightPos != cursorPos) {
            float startX = (float)(this.x + 3) + this.font.width(value);
            float startY = (float)(this.y + (this.height - fontHeight) / 2);
            fill(pPoseStack, (int)startX, (int)startY, (int)(highlightPos < this.overlengthIndex ? (float)(this.x + 2) : startX - this.font.width(value.substring(highlightPos))), (int)(startY + (float)fontHeight), -2139062144);
         }

         if (this.isFocused() && this.ticks++ >= 20) {
            int cursor = this.getCursorPosition();
            boolean inside = cursor < value.length();
            this.font.drawString(pPoseStack, inside ? "|" : "_", (float)this.x + (inside ? this.font.width(value.substring(0, cursor)) : (float)(fontHeight / 3) + this.font.width(value)), (float)(this.y + fontHeight / 10), -1, true);
            if (this.ticks >= 40) {
               this.ticks = 0;
            }
         }

      }
   }

   public void setPrivacy(boolean privacy) {
      this.privacy = privacy;
   }

   public void setPrivacyChar(char character) {
      this.privacyChar = character;
   }

   public void insertText(String pTextToWrite) {
      super.insertText(pTextToWrite);
      String value = this.getValue();
      String fixedValue = this.privacy ? value.replaceAll(".", String.valueOf(this.privacyChar)) : value;
      if (fixedValue.length() == 0 || this.font.width(fixedValue) < (float)(this.width - 10)) {
         this.overlengthIndex = 0;
      }

      while(!(this.font.width(fixedValue.substring(this.overlengthIndex)) < (float)(this.width - 10))) {
         ++this.overlengthIndex;
      }

   }

   public void updateDimensions(float x, float y, float width, float height) {
      this.x = (int)x;
      this.y = (int)y;
      this.width = (int)width;
      this.height = (int)height;
   }

   public void deleteChars(int pNum) {
      super.deleteChars(pNum);
      int finalIndex = this.overlengthIndex + pNum;
      this.overlengthIndex = this.getValue().length() != 0 && finalIndex >= 0 ? finalIndex : 0;
   }
}
