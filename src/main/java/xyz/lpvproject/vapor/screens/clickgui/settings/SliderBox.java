package xyz.lpvproject.vapor.screens.clickgui.settings;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.util.Mth;
import xyz.lpvproject.vapor.features.settings.type.SliderSetting;
import xyz.lpvproject.vapor.screens.widgets.clickgui.FeatureFrame;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.font.FontShader;

public class SliderBox extends SettingBox<SliderSetting> {
   final Color color;
   final double min;
   final double max;
   final int width;
   boolean drag;

   public SliderBox(SliderSetting setting) {
      super(setting);
      this.color = FeatureFrame.redish;
      this.width = 150;
      this.min = setting.getMin().doubleValue();
      this.max = setting.getMax().doubleValue();
   }

   public void render(PoseStack stack, int pMouseX, int pMouseY) {
      if (this.drag) {
         double diff = (double)Math.min(155, Math.max(0, pMouseX - this.x));
         if (diff == (double)0.0F) {
            ((SliderSetting)this.setting).setValue(this.min);
         } else {
            double newValue = this.roundToPlace(diff / (double)150.0F * (this.max - this.min) + this.min, 2);
            if (newValue <= this.max) {
               this.setValue(newValue);
            }
         }
      }

      double renderWidth = (double)150.0F * (((SliderSetting)this.setting).get().doubleValue() - this.min) / (this.max - this.min);
      fill(stack, this.x, this.y, this.x + (int)renderWidth, this.y + this.getOffset(), this.color.getRGB());
      FontShader font = CustomFont.SF_REGULAR.S16;
      font.drawString(stack, ((SliderSetting)this.getSetting()).getName() + ": " + this.roundToPlace(((SliderSetting)this.getSetting()).get().doubleValue(), 2), (float)(this.x + 3), (float)this.y + ((float)this.getOffset() / 2.0F - ((float)font.height() - 1.5F)), -1, true);
   }

   public boolean mouseClicked(double pMouseX, double p_94696_, int pMouseY) {
      return this.drag = pMouseX >= (double)this.x && pMouseX <= (double)(this.x + 150) && p_94696_ >= (double)this.y && p_94696_ <= (double)(this.y + this.getOffset()) && pMouseY == 0;
   }

   public void mouseReleased(double pMouseX, double pMouseY) {
      this.drag = false;
   }

   double roundToPlace(double value, int places) {
      if (places < 0) {
         throw new IllegalArgumentException();
      } else {
         BigDecimal bd = new BigDecimal(value);
         bd = bd.setScale(places, RoundingMode.HALF_UP);
         return bd.doubleValue();
      }
   }

   double snapToStep(double value, double valueStep) {
      return valueStep > (double)0.0F ? valueStep * (double)Math.round(value / valueStep) : value;
   }

   void setValue(Number value) {
      SliderSetting set = (SliderSetting)this.getSetting();
      if (set.getIncrement() instanceof Double) {
         set.setValue(Mth.clamp(this.snapToStep(value.doubleValue(), set.getIncrement().doubleValue()), set.getMin().doubleValue(), set.getMax().doubleValue()));
      }

      if (set.getIncrement() instanceof Integer) {
         set.setValue(Mth.clamp((int)this.snapToStep(value.doubleValue(), set.getIncrement().doubleValue()), set.getMin().intValue(), set.getMax().intValue()));
      }

      if (set.getIncrement() instanceof Float) {
         set.setValue(Mth.clamp((float)this.snapToStep(value.doubleValue(), set.getIncrement().doubleValue()), set.getMin().floatValue(), set.getMax().floatValue()));
      }

      if (set.getIncrement() instanceof Long) {
         set.setValue(Mth.clamp((int)this.snapToStep(value.doubleValue(), set.getIncrement().doubleValue()), set.getMin().intValue(), set.getMax().intValue()));
      }

   }

   public int getOffset() {
      return 15;
   }
}
