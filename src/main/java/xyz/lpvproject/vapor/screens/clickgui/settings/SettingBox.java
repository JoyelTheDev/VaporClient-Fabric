package xyz.lpvproject.vapor.screens.clickgui.settings;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import xyz.lpvproject.vapor.features.settings.Setting;
import xyz.lpvproject.vapor.system.enums.CustomFont;

public abstract class SettingBox<T extends Setting<?>> extends GuiComponent {
   final CustomFont font;
   int x;
   int y;
   final T setting;

   public SettingBox(T setting) {
      this.font = CustomFont.SEGOE_UI_REGULAR;
      this.x = 0;
      this.y = 0;
      this.setting = setting;
   }

   public abstract void render(PoseStack var1, int var2, int var3);

   public abstract int getOffset();

   public void mouseReleased(double pMouseX, double pMouseY) {
   }

   public boolean mouseClicked(double pMouseX, double p_94696_, int pMouseY) {
      return false;
   }

   public void mouseDragged(double mouseX, double mouseY) {
   }

   public void charTyped(char pCodePoint, int pModifiers) {
   }

   public void onClose() {
   }

   public void keyTyped(int keyCode) {
   }

   public T getSetting() {
      return this.setting;
   }

   public void setX(int x) {
      this.x = x;
   }

   public void setY(int y) {
      this.y = y;
   }

   public int getY() {
      return this.y;
   }
}
