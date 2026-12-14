package xyz.lpvproject.vapor.screens.widgets.alt;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Widget;
import xyz.lpvproject.vapor.screens.AltScreen;

public class AltScrollbar implements Widget {
   final AltScreen parent;
   final int startY;
   final int endY;
   final int x;
   final int width;
   final int outsideHeight;
   int outsideY;
   int insideY;
   int colorOutside;
   int colorInside;
   int delta;
   int switchTicks;
   int lastPercentage;
   boolean scrolling;

   public AltScrollbar(AltScreen parent, int x, int y, int width, int height, int delta, int colorOutside, int colorInside) {
      this.x = x;
      this.outsideY = y - 1;
      this.insideY = this.startY = y + 1;
      this.width = width;
      this.outsideHeight = height + 2;
      this.endY = this.outsideY + this.outsideHeight - 2;
      this.delta = delta;
      this.colorOutside = colorOutside;
      this.colorInside = colorInside;
      this.parent = parent;
   }

   public void render(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      GuiComponent.fill(pPoseStack, this.x, this.outsideY, this.x + this.width, this.outsideY + this.outsideHeight, this.colorOutside);
      GuiComponent.fill(pPoseStack, this.x + 2, this.insideY, this.x + this.width - 2, this.insideY + this.delta, this.colorInside);
   }

   public boolean mouseScrolled(double pMouseX, double p_94687_, double pMouseY) {
      this.scroll(pMouseY > (double)0.0F ? AltScrollbar.ScrollDirection.UPWARDS : AltScrollbar.ScrollDirection.DOWNWARDS, this.delta);
      return false;
   }

   public boolean mouseDragged(double pMouseX, double p_94741_, int pMouseY, double p_94743_, double deltaY) {
      if (this.handleMouseOver(pMouseX, p_94741_, (double)pMouseY) || this.scrolling) {
         this.scroll(deltaY < (double)0.0F ? AltScrollbar.ScrollDirection.UPWARDS : AltScrollbar.ScrollDirection.DOWNWARDS, (int)deltaY);
      }

      return false;
   }

   public boolean mouseReleased(double pMouseX, double p_94723_, int pMouseY) {
      this.scrolling = false;
      return false;
   }

   boolean handleMouseOver(double pMouseX, double pMouseY, double pButton) {
      return pMouseX >= (double)(this.x + 2) & pMouseX <= (double)(this.x + this.width - 2) & pMouseY >= (double)this.insideY & pMouseY <= (double)(this.insideY + this.delta) & pButton == (double)0.0F;
   }

   void scroll(ScrollDirection direction, int increment) {
      this.scrolling = true;
      int belowSide = this.insideY + this.delta;
      if (direction == AltScrollbar.ScrollDirection.UPWARDS && increment != this.delta) {
         increment *= -1;
      }

      switch (direction) {
         case UPWARDS:
            if (this.insideY > this.startY) {
               int next = this.insideY - increment;
               this.insideY -= next < this.startY ? this.insideY - this.startY : increment;
            }
            break;
         case DOWNWARDS:
            if (belowSide < this.endY) {
               int next = belowSide + increment;
               this.insideY += next > this.endY ? this.endY - belowSide : increment;
            }
      }

      int percentage = this.getHeightPercentage();
      if (Math.abs(percentage - this.lastPercentage) > 5 || percentage == 100 || percentage <= 6) {
         this.parent.updateStartIndex();
         this.lastPercentage = percentage;
      }

   }

   public int getHeightPercentage() {
      return 100 * (this.insideY + this.delta - this.outsideY) / (this.endY - this.startY);
   }

   public void setDelta(int delta) {
      this.delta = delta;
   }

   static enum ScrollDirection {
      UPWARDS,
      DOWNWARDS;

      // $FF: synthetic method
      private static ScrollDirection[] $values() {
         return new ScrollDirection[]{UPWARDS, DOWNWARDS};
      }
   }
}
