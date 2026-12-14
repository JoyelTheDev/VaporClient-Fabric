package xyz.lpvproject.vapor.screens;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.render.FClickGUI;
import xyz.lpvproject.vapor.screens.clickgui.CategoryPanel;

public class ClickScreen extends Screen {
   final List<CategoryPanel> panels = Lists.newArrayList();
   Feature.Category selectedCategory;
   Feature.Category pointedCategory;
   int x;
   int y;

   public ClickScreen() {
      super(Component.literal("Click GUI"));
      int index = -1;
      Feature.Category[] categories = Feature.Category.values();

      for(Feature.Category category : categories) {
         if (category != Feature.Category.UNDEFINED) {
            ++index;
            this.panels.add(new CategoryPanel(category, 10 + index * 160, 10));
         }
      }

      this.selectedCategory = categories[0];
   }

   protected void init() {
      this.panels.forEach(CategoryPanel::init);
   }

   public void onClose() {
      ((FClickGUI)Client.INSTANCE.getFeatureManager().getFeature(FClickGUI.class)).toggle();
   }

   public void render(PoseStack p_96562_, int mouseX, int mouseY, float partialTicks) {
      this.panels.forEach((panel) -> panel.render(p_96562_, mouseX, mouseY));
   }

   public boolean mouseReleased(double pMouseX, double p_94723_, int pMouseY) {
      this.panels.forEach((panel) -> panel.mouseReleased(pMouseX, p_94723_, pMouseY));
      return super.mouseReleased(pMouseX, p_94723_, pMouseY);
   }

   public boolean mouseClicked(double pMouseX, double p_94696_, int pMouseY) {
      this.panels.forEach((panel) -> panel.mouseClicked(pMouseX, p_94696_, pMouseY));
      return super.mouseClicked(pMouseX, p_94696_, pMouseY);
   }

   public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers) {
      this.panels.forEach((panel) -> panel.keyTyped(pKeyCode));
      return super.keyPressed(pKeyCode, pScanCode, pModifiers);
   }

   public boolean charTyped(char pCodePoint, int pModifiers) {
      this.panels.forEach((panel) -> panel.charTyped(pCodePoint, pModifiers));
      return super.charTyped(pCodePoint, pModifiers);
   }

   public boolean mouseScrolled(double pMouseX, double p_94687_, double pMouseY) {
      this.panels.forEach((panel) -> panel.mouseScrolled(pMouseX, p_94687_, pMouseY));
      return super.mouseScrolled(pMouseX, p_94687_, pMouseY);
   }
}
