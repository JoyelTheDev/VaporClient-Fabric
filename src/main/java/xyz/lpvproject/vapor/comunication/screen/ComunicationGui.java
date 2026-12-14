package xyz.lpvproject.vapor.comunication.screen;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import xyz.lpvproject.vapor.screens.animation.Animate;
import xyz.lpvproject.vapor.screens.animation.Easing;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.enums.StaticResource;
import xyz.lpvproject.vapor.system.font.FontShader;

public class ComunicationGui extends AbstractWidget {
   final Animate bounceButtonAnimation;
   float x;
   float y;
   float width;
   float height;
   GuiScreen currentScreen;
   GuiScreen hoveredScreen;
   boolean opened;
   boolean hovered;
   static final int extraOffset = 15;

   public ComunicationGui() {
      super(0, 0, 0, 0, Component.empty());
      this.bounceButtonAnimation = (new Animate()).setEase(Easing.BOUNCE_IN);
      this.currentScreen = ComunicationGui.GuiScreen.VAPOR;
      this.opened = false;
      this.hovered = false;
   }

   public void updateNarration(NarrationElementOutput pNarrationElementOutput) {
   }

   public boolean mouseClicked(double pMouseX, double p_94738_, int pMouseY) {
      float buttonWidth = (this.width - 15.0F) / (float)ComunicationGui.GuiScreen.values().length;
      float focuserX = this.x + (this.opened ? 4.0F : 3.5F) + 3.0F * buttonWidth;
      if (pMouseX >= (double)focuserX && pMouseX <= (double)(focuserX + 7.0F) && p_94738_ >= (double)(this.y + 2.0F) && p_94738_ <= (double)(this.y + 10.0F)) {
         this.opened = !this.opened;
      }

      if (this.hoveredScreen != null && this.hoveredScreen != this.currentScreen) {
         this.currentScreen = this.hoveredScreen;
      }

      return super.mouseClicked(pMouseX, p_94738_, pMouseY);
   }

   public boolean mouseDragged(double pMouseX, double p_94741_, int pMouseY, double p_94743_, double pButton) {
      if (this.hovered && pMouseY == 0) {
         this.x = (float)((double)this.x + p_94743_);
         this.y = (float)((double)this.y + pButton);
      }

      return super.mouseDragged(pMouseX, p_94741_, pMouseY, p_94743_, pButton);
   }

   public void renderButton(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      Window window = Minecraft.getInstance().getWindow();
      if (this.width == 0.0F && this.height == 0.0F) {
         this.width = 215.0F;
         this.height = 200.0F;
         this.x = (float)window.getGuiScaledWidth() - this.width - 30.0F;
         this.y = (float)window.getGuiScaledHeight() - this.height - 20.0F;
      }

      if (this.opened) {
         RenderHelper.fillBordered(pPoseStack, this.x, this.y, this.x + this.width - 15.0F + 0.5F, this.y + this.height, -2143997127, 0.5F, -2145352560);
      }

      GuiScreen[] screens = ComunicationGui.GuiScreen.values();
      int screenSize = screens.length;
      float buttonWidth = (this.width - 15.0F) / (float)screenSize;
      float buttonHeight = 12.0F;
      FontShader buttonFont = CustomFont.SF_REGULAR.S12;
      GuiScreen hoveredScreen = null;

      for(int i = 0; i < screenSize; ++i) {
         GuiScreen screen = screens[i];
         String sName = screen.name();
         float startX = this.x + (float)i * buttonWidth;
         RenderHelper.fillBordered(pPoseStack, startX, this.y, startX + buttonWidth + 0.5F, this.y + buttonHeight, 1711276032, 0.5F, -14646128);
         buttonFont.drawString(pPoseStack, sName, startX + (buttonWidth - buttonFont.width(sName)) / 2.0F, this.y + (buttonHeight - 7.0F) / 2.0F, -1, true);
         if ((float)pMouseX >= startX && (float)pMouseX <= startX + buttonWidth + 0.5F && (float)pMouseY >= this.y && (float)pMouseY <= this.y + buttonHeight) {
            hoveredScreen = screen;
            fill(pPoseStack, (int)startX, (int)this.y, (int)(startX + buttonWidth + 0.5F), (int)(this.y + buttonHeight), 234881023);
         }

         if (screen.notify) {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, StaticResource.BUTTON_SPHERE.getResource());
            RenderSystem.enableBlend();
            blit(pPoseStack, (int)(startX + buttonWidth - 10.0F), (int)(this.y + (buttonHeight - 4.5F) / 2.0F), 0.0F, 0.0F, 5, 5, 5, 5);
            RenderSystem.disableBlend();
         }
      }

      this.hoveredScreen = hoveredScreen;
      String crosshover = this.opened ? "-" : "+";
      this.hovered = (float)pMouseX >= this.x && (float)pMouseX <= this.x + 3.0F * buttonWidth && (float)pMouseY >= this.y && (float)pMouseY <= this.y + (this.opened ? this.height : buttonHeight);
      CustomFont.SF_REGULAR.S20.drawString(pPoseStack, crosshover, this.x + (this.opened ? 4.0F : 3.5F) + 3.0F * buttonWidth, this.y - 6.0F + buttonHeight / 2.0F, -1, true);
   }

   static enum GuiScreen {
      VAPOR(true),
      IRC(false),
      PARTY(true);

      final boolean notify;
      boolean news = false;

      private GuiScreen(boolean notifications) {
         this.notify = notifications;
      }

      public void toggleNews() {
         this.news = true;
      }

      // $FF: synthetic method
      private static GuiScreen[] $values() {
         return new GuiScreen[]{VAPOR, IRC, PARTY};
      }
   }
}
