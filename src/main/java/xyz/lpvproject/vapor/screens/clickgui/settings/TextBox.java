package xyz.lpvproject.vapor.screens.clickgui.settings;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.function.Function;
import xyz.lpvproject.vapor.features.settings.type.StringSetting;
import xyz.lpvproject.vapor.screens.widgets.clickgui.FeatureFrame;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.font.FontShader;

public class TextBox extends SettingBox<StringSetting> {
   final int width = 150;
   final Color color;
   final Function<Character, Boolean> filter;
   boolean typing;

   public TextBox(StringSetting setting) {
      super(setting);
      this.color = FeatureFrame.redish;
      this.typing = false;
      this.filter = setting.getFilter();
   }

   public void render(PoseStack pPoseStack, int pMouseX, int pMouseY) {
      FontShader font = CustomFont.SF_REGULAR.S16;
      font.drawString(pPoseStack, ((StringSetting)this.setting).getName() + ": " + ((StringSetting)this.setting).get() + (this.typing ? "|" : ""), (float)(this.x + 3), (float)this.y + ((float)this.getOffset() / 2.0F - ((float)font.height() - 1.0F)), -1, true);
   }

   public boolean mouseClicked(double pMouseX, double p_94696_, int pMouseY) {
      if (pMouseX >= (double)this.x && pMouseX <= (double)(this.x + 150) && p_94696_ >= (double)this.y && p_94696_ <= (double)(this.y + this.getOffset()) && pMouseY == 0) {
         this.typing = !this.typing;
         return true;
      } else {
         return false;
      }
   }

   public void keyTyped(int keyCode) {
      if (keyCode != 344 && keyCode != 340) {
         if (keyCode == 257) {
            this.typing = false;
         } else {
            String value = ((StringSetting)this.setting).get();
            if (keyCode == 259 && this.typing) {
               if (value.length() == 0) {
                  return;
               }

               ((StringSetting)this.setting).set(value.substring(0, value.length() - 1));
            }

         }
      }
   }

   public void charTyped(char pCodePoint, int pModifiers) {
      if ((Boolean)((StringSetting)this.setting).getFilter().apply(pCodePoint)) {
         StringSetting var10000 = this.setting;
         String var10001 = ((StringSetting)this.setting).get();
         var10000.set(var10001 + pCodePoint);
      }
   }

   public int getOffset() {
      return 15;
   }
}
