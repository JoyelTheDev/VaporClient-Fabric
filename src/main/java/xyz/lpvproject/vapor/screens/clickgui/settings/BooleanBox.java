package xyz.lpvproject.vapor.screens.clickgui.settings;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import xyz.lpvproject.vapor.features.settings.type.BooleanSetting;
import xyz.lpvproject.vapor.screens.animation.Animate;
import xyz.lpvproject.vapor.screens.animation.Easing;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.screens.widgets.clickgui.FeatureFrame;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.font.FontShader;

public class BooleanBox extends SettingBox<BooleanSetting> {
   final Color color;
   final int width;
   final Animate animation;

   public BooleanBox(BooleanSetting setting) {
      super(setting);
      this.color = FeatureFrame.redish;
      this.width = 150;
      this.animation = (new Animate()).setMin(0.0F).setMax(3.0F).setSpeed(20.0F).setEase(Easing.LINEAR).setReversed(!setting.get());
   }

   public void render(PoseStack pPoseStack, int pMouseX, int pMouseY) {
      int offset = this.getOffset();
      this.animation.update();
      FontShader font = CustomFont.SF_REGULAR.S16;
      font.drawString(pPoseStack, ((BooleanSetting)this.setting).getName(), (float)(this.x + 3), (float)this.y + ((float)offset / 2.0F - ((float)font.height() - 1.0F)), -1, true);
      RenderHelper.drawCircle(pPoseStack, this.x + 150 - 7, (int)((float)(this.y - 3) + ((float)offset / 2.0F - (float)font.height() / 2.0F) + 6.75F), 3.0F, -16777216);
      boolean state = ((BooleanSetting)this.setting).get();
      if (!state && this.animation.getValue() == this.animation.getMax()) {
         this.animation.setReversed(true);
      }

      if (state || this.animation.getValue() != 0.0F) {
         RenderHelper.drawCircle(pPoseStack, this.x + 150 - 7, (int)((float)(this.y - 3) + ((float)offset / 2.0F - (float)font.height() / 2.0F) + 6.75F), this.animation.getValue(), this.color.getRGB());
      }

   }

   public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (mouseX >= (double)this.x && mouseX <= (double)(this.x + 150) && mouseY >= (double)this.y && mouseY <= (double)(this.y + this.getOffset())) {
         ((BooleanSetting)this.setting).toggle();
         this.animation.setReversed(!((BooleanSetting)this.setting).get());
         return true;
      } else {
         return false;
      }
   }

   public int getOffset() {
      return 15;
   }
}
