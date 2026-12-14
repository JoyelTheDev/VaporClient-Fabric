package xyz.lpvproject.vapor.screens.clickgui.settings;

import com.mojang.blaze3d.vertex.PoseStack;
import xyz.lpvproject.vapor.features.settings.type.ModeSetting;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.font.FontShader;

public class ModeBox extends SettingBox<ModeSetting> {
   final int width = 150;
   boolean hover;

   public ModeBox(ModeSetting setting) {
      super(setting);
   }

   public void render(PoseStack stack, int mouseX, int mouseY) {
      FontShader font = CustomFont.SF_REGULAR.S16;
      font.drawString(stack, ((ModeSetting)this.setting).getName(), (float)(this.x + 3), (float)this.y + ((float)this.getOffset() / 2.0F - ((float)font.height() - 1.5F)), -1, true);
      font.drawString(stack, ((ModeSetting)this.setting).get().toUpperCase(), (float)(this.x + 150) - font.width(((ModeSetting)this.setting).get().toUpperCase()) - 5.0F, (float)this.y + ((float)this.getOffset() / 2.0F - ((float)font.height() - 1.5F)), -1, true);
   }

   public boolean mouseClicked(double pMouseX, double p_94696_, int pMouseY) {
      if (pMouseX >= (double)this.x && pMouseX <= (double)(this.x + 150) && p_94696_ >= (double)this.y && p_94696_ <= (double)(this.y + this.getOffset())) {
         for(String _enum : ((ModeSetting)this.setting).getValues()) {
            if (_enum.equals(((ModeSetting)this.setting).get())) {
               break;
            }
         }

         if (pMouseY == 0) {
            ((ModeSetting)this.setting).increment();
         }

         return true;
      } else {
         return false;
      }
   }

   public int getOffset() {
      return 15;
   }
}
