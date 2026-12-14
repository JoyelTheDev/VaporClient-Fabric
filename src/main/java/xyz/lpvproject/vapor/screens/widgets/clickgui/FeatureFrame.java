package xyz.lpvproject.vapor.screens.widgets.clickgui;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiComponent;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.settings.type.BooleanSetting;
import xyz.lpvproject.vapor.features.settings.type.ModeSetting;
import xyz.lpvproject.vapor.features.settings.type.SliderSetting;
import xyz.lpvproject.vapor.features.settings.type.StringSetting;
import xyz.lpvproject.vapor.screens.animation.Animate;
import xyz.lpvproject.vapor.screens.animation.Easing;
import xyz.lpvproject.vapor.screens.clickgui.CategoryPanel;
import xyz.lpvproject.vapor.screens.clickgui.settings.BooleanBox;
import xyz.lpvproject.vapor.screens.clickgui.settings.ModeBox;
import xyz.lpvproject.vapor.screens.clickgui.settings.SettingBox;
import xyz.lpvproject.vapor.screens.clickgui.settings.SliderBox;
import xyz.lpvproject.vapor.screens.clickgui.settings.TextBox;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.font.FontShader;

public class FeatureFrame extends GuiComponent {
   public static final Color redish = new Color(225, 77, 70);
   public static final Color darkerRedish = new Color(78, 41, 41);
   static final int width = 150;
   static final int height = 13;
   final FontShader font;
   final Feature feature;
   final List<SettingBox<?>> components;
   final CategoryPanel parent;
   final Animate moduleAnimation;
   int x;
   int y;
   int offset;
   boolean opened;
   boolean listening;

   public FeatureFrame(Feature module, CategoryPanel parent, int x, int y) {
      this.font = CustomFont.SF_REGULAR.S17;
      this.feature = module;
      this.components = new ArrayList();
      this.parent = parent;
      this.moduleAnimation = (new Animate()).setMin(0.0F).setMax(255.0F).setReversed(!module.isEnabled()).setEase(Easing.LINEAR);
      this.opened = false;
      this.listening = false;
      this.x = x;
      this.y = y;
      module.getSettings().forEach((setting) -> {
         switch (setting.getType()) {
            case BOOLEAN -> this.components.add(new BooleanBox((BooleanSetting)setting));
            case MODE -> this.components.add(new ModeBox((ModeSetting)setting));
            case SLIDER -> this.components.add(new SliderBox((SliderSetting)setting));
            case STRING -> this.components.add(new TextBox((StringSetting)setting));
         }

      });
   }

   public void render(PoseStack stack, int mouseX, int mouseY) {
      this.moduleAnimation.setReversed(!this.feature.isEnabled());
      this.moduleAnimation.setSpeed(1000.0F).update();
      if (mouseX >= this.x && mouseX <= this.x + 150 && mouseY >= this.y && mouseY <= this.y + 13) {
         fill(stack, this.x, this.y, this.x + 150, this.y + 13, CategoryPanel.background.brighter().getRGB());
      }

      String featureName = this.feature.getName();
      if (this.feature.isEnabled() && !this.listening) {
         this.font.drawString(stack, featureName, (float)(this.x + 3), (float)(this.y - 1) + (6.5F - (float)this.font.height() / 2.0F), darkerRedish, redish, 2, true);
      } else {
         this.font.drawString(stack, this.listening ? "Press a key..." : featureName, (float)(this.x + 3), (float)(this.y - 1) + (6.5F - (float)this.font.height() / 2.0F), -1, true);
      }

      if (!this.feature.getSettings().isEmpty()) {
         this.font.drawString(stack, this.opened ? "-" : "+", (float)(this.x + this.parent.getWidth() - 9), (float)(this.y - 1) + (6.5F - (float)this.font.height() / 2.0F), -1, true);
      }

      int offset = 0;
      if (this.opened) {
         for(SettingBox<?> component : this.components) {
            if (component.getSetting().isVisible()) {
               component.setX(this.x);
               component.setY(this.y + 13 + offset);
               int componentY = component.getY();
               int componentOffset = component.getOffset();
               fill(stack, this.x, componentY, this.x + 150, componentY + componentOffset, -15461356);
               component.render(stack, mouseX, mouseY);
               offset += componentOffset;
            }
         }

         RenderHelper.fillBordered(stack, (float)this.x, (float)(this.y + 13), (float)(this.x + 150), (float)(this.y + 13 + offset), 0, 0.5F, -1);
      }

      offset = 13 + offset;
   }

   public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
      int parentX = this.parent.getX();
      int parentY = this.parent.getY();
      boolean hoverParent = mouseX >= (double)parentX && mouseX <= (double)(parentX + 150) && mouseY >= (double)parentY && mouseY <= (double)(parentY + this.parent.getHeight());
      if (mouseX >= (double)this.x && mouseX <= (double)(this.x + 150) && mouseY >= (double)this.y && mouseY <= (double)(this.y + 13) && hoverParent) {
         switch (mouseButton) {
            case 0:
               this.feature.toggle();
               break;
            case 1:
               if (!this.components.isEmpty()) {
                  this.opened = !this.opened;
               }
               break;
            case 2:
               this.listening = true;
         }

         return true;
      } else {
         if (hoverParent && this.opened) {
            for(SettingBox<?> component : this.components) {
               if (component.getSetting().isVisible() && component.mouseClicked(mouseX, mouseY, mouseButton)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public void mouseReleased(double mouseX, double mouseY) {
      for(SettingBox<?> component : this.components) {
         component.mouseReleased(mouseX, mouseY);
      }

   }

   public int getOffset() {
      this.offset = 0;
      if (this.opened) {
         for(SettingBox<?> component : this.components) {
            if (component.getSetting().isVisible()) {
               this.offset += component.getOffset();
            }
         }
      }

      this.offset += 13;
      return this.offset;
   }

   public void keyTyped(int keycode) {
      for(SettingBox<?> component : this.components) {
         if (component.getSetting().isVisible()) {
            component.keyTyped(keycode);
         }
      }

      if (this.listening) {
         if (keycode == 256) {
            this.feature.bind(0);
         } else {
            this.feature.bind(keycode);
            this.listening = false;
         }
      }

   }

   public void charTyped(char pCodePoint, int pModifiers) {
      for(SettingBox<?> component : this.components) {
         if (component.getSetting().isVisible()) {
            component.charTyped(pCodePoint, pModifiers);
         }
      }

   }

   public void setX(int x) {
      this.x = x;
   }

   public void setY(int y) {
      this.y = y;
   }
}
