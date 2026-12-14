package xyz.lpvproject.vapor.screens;

import com.google.common.collect.Lists;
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
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JFileChooser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.screens.alt.AddAltSection;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.screens.widgets.RedButton;
import xyz.lpvproject.vapor.screens.widgets.alt.AltButton;
import xyz.lpvproject.vapor.screens.widgets.alt.AltScrollbar;
import xyz.lpvproject.vapor.system.alt.GenericAccount;
import xyz.lpvproject.vapor.system.alt.types.CrackedAccount;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.enums.StaticResource;
import xyz.lpvproject.vapor.system.font.FontShader;

public class AltScreen extends Screen {
   static final File altsFolder;
   static final FontShader titleFont;
   static final int rectangleWidth = 250;
   static final int rectangleHeight = 300;
   static final int k = 5;
   static final ResourceLocation rectangle;
   final List<AltButton> buttons = Lists.newArrayList();
   final Window window;
   final AddAltSection addSection;
   int startIndex = 0;
   int ticks;
   AltScrollbar scrollBar;
   String lastSavedAlts;

   public AltScreen(Window window) {
      super(Component.literal("Account Manager"));
      if (!altsFolder.exists()) {
         altsFolder.mkdir();
      }

      this.window = window;
      this.addSection = new AddAltSection(this, AddAltSection.Selected.MICROSOFT);
      this.loadButtons();
   }

   void loadButtons() {
      int scaledHeight = this.window.getGuiScaledHeight();
      int scaledWidth = this.window.getGuiScaledWidth();
      int rectangleStartX = (scaledWidth - 250) / 2;
      int rectangleStartY = (scaledHeight - 300) / 2;
      TextureManager textureManager = Minecraft.getInstance().getTextureManager();
      this.buttons.addAll((Collection)Client.INSTANCE.getAltManager().getAlts().values().stream().map((alt) -> new AltButton(this, alt, rectangleStartX + 30, rectangleStartY, textureManager)).collect(Collectors.toList()));
   }

   protected void init() {
      int scaledHeight = this.window.getGuiScaledHeight();
      int scaledWidth = this.window.getGuiScaledWidth();
      int rectangleStartX = (scaledWidth - 250) / 2;
      int rectangleStartY = (scaledHeight - 300) / 2;
      this.scrollBar = new AltScrollbar(this, rectangleStartX + 217, rectangleStartY + 17, 10, 268, 266 / (this.buttons.size() < 5 ? 1 : this.buttons.size() + 1 - 5), -2679266, -1144182);
      this.addRenderableWidget(new RedButton(rectangleStartX - 250, 110, 100, 20, Component.literal("Add Alt"), CustomFont.SF_REGULAR.S19, new Button.OnPress() {
         public void onPress(Button pButton) {
            AltScreen.access$001(AltScreen.this).setScreen(AltScreen.this.addSection);
         }
      }));
      this.addRenderableWidget(new RedButton(rectangleStartX - 250, 140, 100, 20, Component.literal("Save list"), CustomFont.SF_REGULAR.S19, new Button.OnPress() {
         public void onPress(Button pButton) {
            int i = 0;

            while(true) {
               File configFile = new File(AltScreen.altsFolder, "alts" + i + ".json");
               if (!configFile.exists()) {
                  JsonObject object = new JsonObject();
                  JsonArray altArray = new JsonArray();

                  for(AltButton alt : AltScreen.this.buttons) {
                     JsonObject altObject = new JsonObject();
                     altObject.addProperty("Name", alt.getAlt().getName());
                     altArray.add(altObject);
                  }

                  object.add("alts", altArray);

                  try {
                     FileWriter fileWriter = new FileWriter(configFile);

                     try {
                        fileWriter.write(object.toString());
                        AltScreen.this.lastSavedAlts = configFile.getName();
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
                     AltScreen.this.lastSavedAlts = "unable";
                  }

                  AltScreen.this.ticks = 0;
                  return;
               }

               ++i;
            }
         }
      }, !this.buttons.isEmpty()));
      this.addRenderableWidget(new RedButton(rectangleStartX - 250, 170, 100, 20, Component.literal("Import list"), CustomFont.SF_REGULAR.S19, new Button.OnPress() {
         public void onPress(Button pButton) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setCurrentDirectory(AltScreen.altsFolder);
            int result = fileChooser.showOpenDialog((java.awt.Component)null);
            if (result == 0) {
               File selectedFile = fileChooser.getSelectedFile();

               try {
                  BufferedReader reader = new BufferedReader(new FileReader(selectedFile));

                  label58: {
                     label75: {
                        try {
                           String json;
                           String line;
                           for(json = ""; (line = reader.readLine()) != null; json = json + line) {
                           }

                           JsonElement element = JsonParser.parseString(json);
                           if (!element.isJsonObject()) {
                              break label58;
                           }

                           JsonObject object = element.getAsJsonObject();
                           JsonElement altsElement = object.get("alts");
                           if (altsElement == null || !altsElement.isJsonArray()) {
                              break label75;
                           }

                           JsonArray alts = altsElement.getAsJsonArray();
                           alts.forEach((e) -> {
                              if (e.isJsonObject()) {
                                 JsonObject alt = e.getAsJsonObject();
                                 String name = alt.get("Name").getAsString();
                                 AltScreen.this.addAlt(new CrackedAccount(name));
                              }
                           });
                        } catch (Throwable var13) {
                           try {
                              reader.close();
                           } catch (Throwable var12) {
                              var13.addSuppressed(var12);
                           }

                           throw var13;
                        }

                        reader.close();
                        return;
                     }

                     reader.close();
                     return;
                  }

                  reader.close();
                  return;
               } catch (Exception exception) {
                  exception.printStackTrace();
               }
            }

         }
      }));
      this.addRenderableWidget(new RedButton(rectangleStartX - 250, 200, 100, 20, Component.literal("Go back"), CustomFont.SF_REGULAR.S19, (button) -> this.onClose()));
      this.addRenderableOnly(this.scrollBar);
      this.updateStartIndex();
   }

   public void render(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      Window window = super.minecraft.getWindow();
      int scaledWidth = window.getGuiScaledWidth();
      int scaledHeight = window.getGuiScaledHeight();
      RenderHelper.renderBackground(pPoseStack, window);
      String titleString = this.title.getString();
      titleFont.drawString(pPoseStack, titleString, ((float)this.width - titleFont.width(titleString)) / 2.0F, (float)((scaledHeight - 300) / 2 - (window.isFullscreen() ? 105 : 90)), -1, true);
      int rectangleStartX = (scaledWidth - 250) / 2;
      int rectangleStartY = (scaledHeight - 300) / 2;
      RenderSystem.setShaderTexture(0, rectangle);
      RenderSystem.enableBlend();
      blit(pPoseStack, rectangleStartX, rectangleStartY, 0.0F, 0.0F, 250, 300, 250, 300);
      RenderSystem.disableBlend();
      if (this.lastSavedAlts != null) {
         FontShader helvetica16 = CustomFont.HELVETICA_BLACK.S16;
         String s = this.lastSavedAlts.equals("unable") ? "An error occurred while saving config file" : "Saved alts as " + this.lastSavedAlts;
         helvetica16.drawString(pPoseStack, s, ((float)this.width - helvetica16.width(s)) / 2.0F, (float)(rectangleStartY - 20), -1, true);
         if (++this.ticks > 60) {
            this.lastSavedAlts = null;
         }
      }

      super.render(pPoseStack, pMouseX, pMouseY, pPartialTick);
   }

   public boolean mouseDragged(double pMouseX, double p_94741_, int pMouseY, double p_94743_, double pButton) {
      return this.scrollBar.mouseDragged(pMouseX, p_94741_, pMouseY, p_94743_, pButton);
   }

   public boolean mouseScrolled(double pMouseX, double p_94687_, double pMouseY) {
      return this.scrollBar.mouseScrolled(pMouseX, p_94687_, pMouseY);
   }

   public boolean mouseReleased(double pMouseX, double p_94723_, int pMouseY) {
      return this.scrollBar.mouseReleased(pMouseX, p_94723_, pMouseY);
   }

   public void updateStartIndex() {
      if (!this.buttons.isEmpty()) {
         int n = this.buttons.size();

         for(int i = this.startIndex; i < this.startIndex + 5 && i <= n - 1; ++i) {
            ((AltButton)this.buttons.get(i)).setVisible(false);
         }

         this.startIndex = n < 5 ? 0 : (n - 5) * this.scrollBar.getHeightPercentage() / 100;

         for(int i = this.startIndex; i < this.startIndex + 5 && i <= n - 1; ++i) {
            ((AltButton)this.buttons.get(i)).setVisible(true);
         }

         int index = 0;

         for(AltButton button : this.buttons) {
            if (button.isVisible()) {
               button.setIndex(index);
               button.setX((this.window.getGuiScaledWidth() - 250) / 2 + 30);
               button.setY((this.window.getGuiScaledHeight() - 300) / 2);
               if (!this.children().contains(button)) {
                  this.addRenderableWidget(button);
               }

               ++index;
            }
         }

      }
   }

   public void addAlt(GenericAccount account) {
      int scaledHeight = this.window.getGuiScaledHeight();
      int scaledWidth = this.window.getGuiScaledWidth();
      int rectangleStartX = (scaledWidth - 250) / 2;
      int rectangleStartY = (scaledHeight - 300) / 2;
      this.buttons.add(new AltButton(this, account, rectangleStartX + 30, rectangleStartY, Minecraft.getInstance().getTextureManager()));
   }

   // $FF: synthetic method
   static Minecraft access$001(AltScreen x0) {
      return x0.minecraft;
   }

   static {
      altsFolder = new File(Minecraft.getInstance().gameDirectory, "alts");
      titleFont = CustomFont.SF_REGULAR.S30;
      rectangle = StaticResource.BIG_RECT.getResource();
   }
}
