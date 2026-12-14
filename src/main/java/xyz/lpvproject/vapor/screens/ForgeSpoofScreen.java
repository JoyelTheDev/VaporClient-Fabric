package xyz.lpvproject.vapor.screens;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.Map;
import javax.swing.JFileChooser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import xyz.lpvproject.vapor.screens.animation.Animate;
import xyz.lpvproject.vapor.screens.animation.Easing;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.screens.widgets.RedButton;
import xyz.lpvproject.vapor.screens.widgets.RedTextLabel;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.enums.StaticResource;
import xyz.lpvproject.vapor.system.font.FontShader;

public class ForgeSpoofScreen extends Screen {
   static final File modsFolder;
   static final File deserializationFolder;
   static final ResourceLocation rectangle;
   static final int rectangleWidth = 250;
   static final int rectangleHeight = 300;
   static final FontShader titleFont;
   final Map<String, String> modsMap = Maps.newLinkedHashMap();
   String hoveredMod;
   String selectedMod;
   String savedConfig;
   String importedConfig;
   static final int addBoxWidth = 200;
   static final int addBoxHeight = 130;
   static final int modTextBoxWidth = 150;
   static final int modTextBoxHeight = 12;
   static final int modButtonWidth = 80;
   static final int modButtonHeight = 18;
   final Animate addAnimation = (new Animate()).setMin(0.0F).setMax(100.0F).setSpeed(200.0F);
   final RedTextLabel modNameLabel;
   final RedTextLabel modVersionLabel;
   RedButton addModButton;
   RedButton removeSelectedButton;
   boolean adding;
   boolean enabled;
   int ticks;

   public ForgeSpoofScreen() {
      super(Component.literal("Forge Spoof"));
      this.modNameLabel = new RedTextLabel(CustomFont.SF_REGULAR.S16, 0, 0, 0, 0, Component.literal("Name:"));
      this.modVersionLabel = new RedTextLabel(CustomFont.SF_REGULAR.S16, 0, 0, 0, 0, Component.literal("Version:"));
      this.modNameLabel.setMaxLength(50);
      this.modVersionLabel.setMaxLength(50);
      if (!deserializationFolder.exists()) {
         deserializationFolder.mkdirs();
      }

   }

   public void init() {
      this.adding = false;
      this.addAnimation.reset();
      this.modNameLabel.setVisible(false);
      this.modVersionLabel.setVisible(false);
      this.hoveredMod = this.selectedMod = null;
      Window window = super.minecraft.getWindow();
      int scaledWidth = window.getGuiScaledWidth();
      boolean noMods = this.modsMap.isEmpty();
      FontShader buttonFont = CustomFont.SF_REGULAR.S19;
      this.addRenderableWidget(new RedButton(scaledWidth - 150, 60, 100, 20, Component.literal(this.enabled ? "Enabled" : "Disabled"), buttonFont, (button) -> {
         this.enabled = !this.enabled;
         button.setMessage(Component.literal(this.enabled ? "Enabled" : "Disabled"));
      }));
      this.addRenderableWidget(new RedButton(scaledWidth - 150, 90, 100, 20, Component.literal("Add to list"), buttonFont, (button) -> this.toggleAdding()));
      RedButton saveModsButton = new RedButton(scaledWidth - 150, 180, 100, 20, Component.literal("Save config"), buttonFont, (button) -> {
         int i = 0;

         while(true) {
            File configFile = new File(modsFolder, "mods" + i + ".json");
            if (!configFile.exists()) {
               JsonObject object = new JsonObject();
               JsonArray modsArray = new JsonArray();

               for(String mod : this.modsMap.keySet()) {
                  JsonObject modObject = new JsonObject();
                  modObject.addProperty("name", mod);
                  modObject.addProperty("version", (String)this.modsMap.get(mod));
                  modsArray.add(modObject);
               }

               object.add("mods", modsArray);

               try {
                  FileWriter fileWriter = new FileWriter(configFile);

                  try {
                     fileWriter.write(object.toString());
                     this.savedConfig = configFile.getName();
                  } catch (Throwable var10) {
                     try {
                        fileWriter.close();
                     } catch (Throwable var9) {
                        var10.addSuppressed(var9);
                     }

                     throw var10;
                  }

                  fileWriter.close();
               } catch (Exception exception) {
                  exception.printStackTrace();
                  this.savedConfig = "unable";
               }

               this.ticks = 0;
               return;
            }

            ++i;
         }
      }, !noMods);
      RedButton clearButton = new RedButton(scaledWidth - 150, 150, 100, 20, Component.literal("Clear list"), buttonFont, (button) -> {
         ((RedButton)button).setEnabled(false);
         this.removeSelectedButton.setEnabled(false);
         saveModsButton.setEnabled(false);
         this.hoveredMod = this.selectedMod = null;
         this.modsMap.clear();
      }, !noMods);
      this.removeSelectedButton = new RedButton(scaledWidth - 150, 120, 100, 20, Component.literal("Remove selected"), buttonFont, (button) -> {
         this.modsMap.remove(this.selectedMod);
         boolean checkMods = this.modsMap.isEmpty();
         clearButton.setEnabled(!checkMods);
         saveModsButton.setEnabled(!checkMods);
         this.selectedMod = null;
         ((RedButton)button).setEnabled(false);
      }, false);
      this.addRenderableWidget(this.removeSelectedButton);
      this.addRenderableWidget(new RedButton(scaledWidth - 150, 240, 100, 20, Component.literal("Go back"), buttonFont, (button) -> this.onClose()));
      this.addModButton = new RedButton(0, 0, 0, 0, Component.literal("Add mod"), buttonFont, (button) -> {
         saveModsButton.setEnabled(true);
         clearButton.setEnabled(true);
         this.modsMap.put(this.modNameLabel.getValue().trim(), this.modVersionLabel.getValue().trim());
         this.toggleAdding();
      });
      this.addModButton.visible = false;
      this.addRenderableWidget(clearButton);
      this.addRenderableWidget(saveModsButton);
      this.addRenderableWidget(new RedButton(scaledWidth - 150, 210, 100, 20, Component.literal("Import config"), buttonFont, (button) -> {
         JFileChooser fileChooser = new JFileChooser();
         fileChooser.setCurrentDirectory(modsFolder);
         int result = fileChooser.showOpenDialog((java.awt.Component)null);
         if (result == 0) {
            File selectedFile = fileChooser.getSelectedFile();

            try {
               BufferedReader reader = new BufferedReader(new FileReader(selectedFile));

               label68: {
                  label67: {
                     try {
                        String json;
                        String line;
                        for(json = ""; (line = reader.readLine()) != null; json = json + line) {
                        }

                        JsonElement element = JsonParser.parseString(json);
                        if (!element.isJsonObject()) {
                           this.importedConfig = "unable";
                           break label67;
                        }

                        JsonObject object = element.getAsJsonObject();
                        JsonElement modsElement = object.get("mods");
                        if (modsElement != null && modsElement.isJsonArray()) {
                           JsonArray mods = modsElement.getAsJsonArray();
                           mods.forEach((e) -> {
                              if (e.isJsonObject()) {
                                 JsonObject mod = e.getAsJsonObject();
                                 String name = mod.get("name").getAsString();
                                 String version = mod.get("version").getAsString();
                                 this.modsMap.put(name, version);
                              }
                           });
                           this.importedConfig = selectedFile.getName();
                           break label68;
                        }

                        this.importedConfig = "unable";
                     } catch (Throwable var15) {
                        try {
                           reader.close();
                        } catch (Throwable var14) {
                           var15.addSuppressed(var14);
                        }

                        throw var15;
                     }

                     reader.close();
                     return;
                  }

                  reader.close();
                  return;
               }

               reader.close();
            } catch (Exception exception) {
               exception.printStackTrace();
               this.importedConfig = "unable";
            }

            boolean checkMods = !this.modsMap.isEmpty();
            saveModsButton.setEnabled(checkMods);
            clearButton.setEnabled(checkMods);
            this.ticks = 0;
         }

      }));
   }

   public void render(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      Window window = super.minecraft.getWindow();
      int scaledWidth = window.getGuiScaledWidth();
      int scaledHeight = window.getGuiScaledHeight();
      RenderHelper.renderBackground(pPoseStack, window);
      String titleString = this.title.getString();
      titleFont.drawString(pPoseStack, titleString, ((float)this.width - titleFont.width(titleString)) / 2.0F, (float)((scaledHeight - 300) / 2 - (window.isFullscreen() ? 105 : 90)), -1, true);
      this.addAnimation.setReversed(!this.adding);
      this.addAnimation.setEase(!this.adding ? Easing.EXPO_IN : Easing.EXPO_OUT);
      this.addAnimation.update();
      float scaledBoxWidth = 200.0F;
      float scaledBoxHeight = 130.0F;
      float scaledTextBoxWidth = 150.0F;
      float scaledTextBoxHeight = 12.0F;
      float scaledButtonWidth = 80.0F;
      float scaledButtonHeight = 18.0F;
      float x = ((float)scaledWidth - scaledBoxWidth) / 2.0F;
      float y = ((float)scaledHeight - scaledBoxHeight) / 2.0F;
      float textX = ((float)scaledWidth - scaledTextBoxWidth) / 2.0F;
      float textY = ((float)scaledHeight - scaledTextBoxHeight) / 2.0F - 10.0F;
      float buttonX = ((float)scaledWidth - scaledButtonWidth) / 2.0F;
      float buttonY = ((float)scaledHeight - scaledButtonHeight) / 2.0F;
      this.modNameLabel.updateDimensions(textX, textY, scaledTextBoxWidth, scaledTextBoxHeight);
      this.modVersionLabel.updateDimensions(textX, textY + 30.0F, scaledTextBoxWidth, scaledTextBoxHeight);
      this.addModButton.updateDimensions(buttonX, buttonY + 50.0F, scaledButtonWidth, scaledButtonHeight);
      int rectangleStartX = (scaledWidth - 250) / 2;
      int rectangleStartY = (scaledHeight - 300) / 2;
      RenderSystem.setShaderTexture(0, rectangle);
      RenderSystem.enableBlend();
      blit(pPoseStack, rectangleStartX, rectangleStartY, 0.0F, 0.0F, 250, 300, 250, 300);
      RenderSystem.disableBlend();
      enableScissor(rectangleStartX, rectangleStartY, rectangleStartX + 250, rectangleStartY + 300 - 15);
      int offsetY = 0;
      int labelX = rectangleStartX + 15;
      int labelWidth = labelX + 210;
      FontShader helvetica16 = CustomFont.HELVETICA_BLACK.S16;
      if (this.modsMap.isEmpty()) {
         this.hoveredMod = null;
      } else {
         boolean hasHovered = false;

         for(String mod : this.modsMap.keySet()) {
            String version = (String)this.modsMap.get(mod);
            int labelY = rectangleStartY + 15 + offsetY;
            int labelHeight = labelY + 15;
            boolean hovered = pMouseX >= labelX && pMouseX <= labelWidth && pMouseY >= labelY && pMouseY <= labelHeight;
            RenderHelper.fillBordered(pPoseStack, (float)labelX, (float)labelY, (float)labelWidth, (float)labelHeight, -2679266, 1.0F, -16777216);
            helvetica16.drawString(pPoseStack, mod, (float)(labelX + 5), (float)(labelY + 3), -1, true);
            helvetica16.drawString(pPoseStack, version, (float)(labelX + 205) - helvetica16.width(version), (float)(labelY + 3), -1, true);
            if (hovered || this.selectedMod != null && this.selectedMod.equals(mod)) {
               if (hovered) {
                  this.hoveredMod = mod;
                  hasHovered = true;
               }

               fill(pPoseStack, labelX, labelY, labelWidth, labelHeight, 452984831);
            }

            offsetY += 20;
         }

         if (!hasHovered) {
            this.hoveredMod = null;
         }
      }

      disableScissor();
      if (!this.modsMap.containsKey(this.hoveredMod)) {
         this.hoveredMod = null;
      }

      if (this.addAnimation.getValue() != 0.0F) {
         float percentage = this.addAnimation.getValue() / 100.0F;
         float scaledX = ((float)scaledWidth - scaledBoxWidth * percentage) / 2.0F;
         float scaledY = ((float)scaledHeight - scaledBoxHeight * percentage) / 2.0F;
         enableScissor((int)scaledX, (int)scaledY, (int)(scaledX + scaledBoxWidth * percentage), (int)(scaledY + scaledBoxHeight * percentage));
         RenderHelper.fillBordered(pPoseStack, x, y, x + scaledBoxWidth, y + scaledBoxHeight, -4776932, 0.5F, -16777216);
         this.modNameLabel.render(pPoseStack, pMouseX, pMouseY, pPartialTick);
         this.modVersionLabel.render(pPoseStack, pMouseX, pMouseY, pPartialTick);
         this.addModButton.render(pPoseStack, pMouseX, pMouseY, pPartialTick);
         FontShader font = CustomFont.SF_REGULAR.S20;
         String text = "Add mod";
         font.drawString(pPoseStack, text, ((float)scaledWidth - font.width(text)) / 2.0F, (float)((scaledHeight - 130) / 2 + 10), -1, true);
         disableScissor();
      }

      if (this.savedConfig != null) {
         this.importedConfig = null;
         String s = this.savedConfig.equals("unable") ? "An error occurred while saving config file" : "Saved config as " + this.savedConfig;
         helvetica16.drawString(pPoseStack, s, ((float)this.width - helvetica16.width(s)) / 2.0F, (float)(rectangleStartY - 20), -1, true);
         if (++this.ticks > 60) {
            this.savedConfig = null;
         }
      }

      if (this.importedConfig != null) {
         this.savedConfig = null;
         String s = this.importedConfig.equals("unable") ? "An error occurred while importing config file" : "Successfully imported " + this.importedConfig;
         helvetica16.drawString(pPoseStack, s, ((float)this.width - helvetica16.width(s)) / 2.0F, (float)(rectangleStartY - 20), -1, true);
         if (++this.ticks > 60) {
            this.importedConfig = null;
         }
      }

      if (this.selectedMod != null) {
         this.removeSelectedButton.setEnabled(true);
      }

      super.render(pPoseStack, pMouseX, pMouseY, pPartialTick);
   }

   void toggleAdding() {
      this.adding = !this.adding;
      this.modNameLabel.setVisible(!this.modNameLabel.isVisible());
      this.modVersionLabel.setVisible(!this.modVersionLabel.isVisible());
      this.modNameLabel.setValue("");
      this.modVersionLabel.setValue("");
      this.addModButton.visible = !this.addModButton.visible;
      this.addModButton.setEnabled(false);
   }

   public boolean mouseClicked(double pMouseX, double p_94696_, int pMouseY) {
      if (this.adding) {
         Window window = super.minecraft.getWindow();
         int scaledWidth = window.getGuiScaledWidth();
         int scaledHeight = window.getGuiScaledHeight();
         float scaledBoxWidth = 200.0F;
         float scaledBoxHeight = 130.0F;
         float x = ((float)scaledWidth - scaledBoxWidth) / 2.0F;
         float y = ((float)scaledHeight - scaledBoxHeight) / 2.0F;
         if (!(pMouseX < (double)x) && !(pMouseX > (double)(x + scaledBoxWidth)) && !(p_94696_ < (double)y) && !(p_94696_ > (double)(y + scaledBoxHeight))) {
            this.modNameLabel.mouseClicked(pMouseX, p_94696_, pMouseY);
            this.modVersionLabel.mouseClicked(pMouseX, p_94696_, pMouseY);
            this.addModButton.mouseClicked(pMouseX, p_94696_, pMouseY);
            return true;
         } else {
            this.toggleAdding();
            return true;
         }
      } else {
         if (this.hoveredMod != null) {
            this.selectedMod = this.hoveredMod;
         }

         return super.mouseClicked(pMouseX, p_94696_, pMouseY);
      }
   }

   boolean checkValidMod() {
      return !this.modNameLabel.getValue().isBlank() && !this.modVersionLabel.getValue().isBlank() && !this.modsMap.containsKey(this.modNameLabel.getValue());
   }

   public boolean charTyped(char pCodePoint, int pModifiers) {
      if (this.adding) {
         if (this.modNameLabel.isHoveredOrFocused()) {
            this.modNameLabel.charTyped(pCodePoint, pModifiers);
         } else if (this.modVersionLabel.isHoveredOrFocused()) {
            this.modVersionLabel.charTyped(pCodePoint, pModifiers);
         }
      }

      this.addModButton.setEnabled(this.checkValidMod());
      return super.charTyped(pCodePoint, pModifiers);
   }

   public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers) {
      if (this.adding) {
         if (this.modNameLabel.isHoveredOrFocused()) {
            this.modNameLabel.keyPressed(pKeyCode, pScanCode, pModifiers);
         } else if (this.modVersionLabel.isHoveredOrFocused()) {
            this.modVersionLabel.keyPressed(pKeyCode, pScanCode, pModifiers);
         }
      }

      this.addModButton.setEnabled(this.checkValidMod());
      return false;
   }

   public boolean isForgeSpoofEnabled() {
      return this.enabled;
   }

   public Map<String, String> getSpoofedModMap() {
      return this.modsMap;
   }

   static {
      modsFolder = new File(Minecraft.getInstance().gameDirectory, "mods");
      deserializationFolder = new File(modsFolder, "deserialize");
      rectangle = StaticResource.BIG_RECT.getResource();
      titleFont = CustomFont.SF_REGULAR.S30;
   }
}
